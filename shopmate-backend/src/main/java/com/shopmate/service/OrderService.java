package com.shopmate.service;

import com.shopmate.cache.CatalogCache;
import com.shopmate.dto.*;
import com.shopmate.entity.*;
import com.shopmate.event.*;
import com.shopmate.exception.ApiException;
import com.shopmate.mapper.OrderMapper;
import com.shopmate.repository.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(isolation = Isolation.READ_COMMITTED)
public class OrderService {

    private static final Map<OrderStatus, Set<OrderStatus>> TRANSITIONS = Map.of(
            OrderStatus.PLACED, Set.of(OrderStatus.CONFIRMED, OrderStatus.CANCELLED),
            OrderStatus.CONFIRMED, Set.of(OrderStatus.SHIPPED, OrderStatus.CANCELLED),
            OrderStatus.SHIPPED, Set.of(OrderStatus.DELIVERED),
            OrderStatus.DELIVERED, Set.of(),
            OrderStatus.CANCELLED, Set.of());

    private final OrderRepository orders;
    private final CartRepository carts;
    private final ProductRepository products;
    private final UserRepository users;
    private final OrderMapper mapper;
    private final OutboxService outbox;
    private final CatalogCache cache;

    public OrderService(OrderRepository orders, CartRepository carts, ProductRepository products,
                        UserRepository users, OrderMapper mapper, OutboxService outbox, CatalogCache cache) {
        this.orders = orders;
        this.carts = carts;
        this.products = products;
        this.users = users;
        this.mapper = mapper;
        this.outbox = outbox;
        this.cache = cache;
    }

    public OrderResponse place(Long userId, CreateOrderRequest request, String idempotencyKey) {
        if (!request.confirmed()) {
            throw ApiException.badRequest("Order must be confirmed");
        }
        if (idempotencyKey != null && idempotencyKey.length() > 100) {
            throw ApiException.badRequest("Idempotency-Key is too long");
        }
        // Locking the cart serializes concurrent checkouts by the same customer
        Cart cart = carts.lockByUserId(userId).orElseThrow(() -> ApiException.badRequest("Cart is empty"));
        if (idempotencyKey != null) {
            Optional<Order> previous = orders.findByUserIdAndIdempotencyKey(userId, idempotencyKey);
            if (previous.isPresent()) {
                return mapper.toResponse(previous.get());
            }
        }
        if (cart.getItems().isEmpty()) {
            throw ApiException.badRequest("Cart is empty");
        }
        Map<Long, Product> locked = lockProducts(cart.getItems().stream().map(i -> i.getProduct().getId()).toList());

        Order order = new Order();
        order.setUser(users.getReferenceById(userId));
        order.setShippingAddress(request.shippingAddress().trim());
        order.setIdempotencyKey(idempotencyKey);

        BigDecimal total = BigDecimal.ZERO;
        for (CartItem cartItem : cart.getItems()) {
            Product product = locked.get(cartItem.getProduct().getId());
            int quantity = cartItem.getQuantity();
            if (!product.isActive() || product.getStockQuantity() < quantity) {
                throw ApiException.conflict("Insufficient stock for " + product.getName());
            }
            product.setStockQuantity(product.getStockQuantity() - quantity);

            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setUnitPrice(product.getEffectivePrice());
            item.setQuantity(quantity);
            order.getItems().add(item);
            total = total.add(product.getEffectivePrice().multiply(BigDecimal.valueOf(quantity)));
        }
        order.setTotalAmount(total);
        orders.save(order);
        cart.getItems().clear();

        outbox.add(OrderPlacedEvent.of(order.getId(), userId, total));
        locked.values().forEach(this::stockChanged);
        return mapper.toResponse(order);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> mine(Long userId, int page, int size) {
        return PageResponse.of(orders.findByUserId(userId, newestFirst(page, size)), mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public OrderResponse get(Long userId, Long orderId) {
        return mapper.toResponse(owned(userId, orderId));
    }

    @Transactional(readOnly = true)
    public TrackingResponse track(Long userId, Long orderId) {
        Order order = owned(userId, orderId);
        List<TrackingResponse.Step> steps = order.getStatus() == OrderStatus.CANCELLED
                ? List.of(new TrackingResponse.Step(OrderStatus.PLACED, true),
                          new TrackingResponse.Step(OrderStatus.CANCELLED, true))
                : Arrays.stream(OrderStatus.values())
                        .filter(s -> s != OrderStatus.CANCELLED)
                        .map(s -> new TrackingResponse.Step(s, s.ordinal() <= order.getStatus().ordinal()))
                        .toList();
        return new TrackingResponse(order.getId(), order.getStatus(), order.getPaymentStatus(),
                order.getCreatedAt(), order.getUpdatedAt(), steps);
    }

    public OrderResponse cancel(Long userId, Long orderId) {
        Order order = orders.lockById(orderId).filter(o -> o.getUser().getId().equals(userId))
                .orElseThrow(() -> ApiException.notFound("Order not found"));
        changeStatus(order, OrderStatus.CANCELLED);
        return mapper.toResponse(order);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> all(OrderStatus status, int page, int size) {
        Pageable pageable = newestFirst(page, size);
        Page<Order> result = status == null ? orders.findAll(pageable) : orders.findByStatus(status, pageable);
        return PageResponse.of(result, mapper::toResponse);
    }

    public OrderResponse updateStatus(Long orderId, OrderStatus status) {
        Order order = lock(orderId);
        changeStatus(order, status);
        return mapper.toResponse(order);
    }

    /** Admin-recorded payment (no payment gateway yet). Repeating the call has no effect. */
    public OrderResponse completePayment(Long orderId) {
        Order order = lock(orderId);
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw ApiException.conflict("Order is cancelled");
        }
        if (order.getPaymentStatus() == PaymentStatus.PENDING) {
            order.setPaymentStatus(PaymentStatus.PAID);
            order.setUpdatedAt(Instant.now());
            outbox.add(PaymentCompletedEvent.of(order.getId(), order.getUser().getId(), order.getTotalAmount()));
        }
        return mapper.toResponse(order);
    }

    private void changeStatus(Order order, OrderStatus next) {
        if (!TRANSITIONS.get(order.getStatus()).contains(next)) {
            throw ApiException.conflict("Cannot change order from " + order.getStatus() + " to " + next);
        }
        order.setStatus(next);
        order.setUpdatedAt(Instant.now());
        if (next == OrderStatus.CANCELLED) {
            restock(order);
        }
    }

    private void restock(Order order) {
        Map<Long, Product> locked = lockProducts(order.getItems().stream().map(OrderItem::getProductId).toList());
        for (OrderItem item : order.getItems()) {
            Product product = locked.get(item.getProductId());
            product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
        }
        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            order.setPaymentStatus(PaymentStatus.REFUND_PENDING);
        }
        outbox.add(OrderCancelledEvent.of(order.getId(), order.getUser().getId(), order.getTotalAmount()));
        locked.values().forEach(this::stockChanged);
    }

    private Map<Long, Product> lockProducts(List<Long> ids) {
        return products.lockAllById(ids).stream().collect(Collectors.toMap(Product::getId, Function.identity()));
    }

    private void stockChanged(Product product) {
        outbox.add(InventoryUpdatedEvent.of(product.getId(), product.getStockQuantity()));
        cache.evictProduct(product.getId());
    }

    private Order owned(Long userId, Long orderId) {
        return orders.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> ApiException.notFound("Order not found"));
    }

    private Order lock(Long orderId) {
        return orders.lockById(orderId).orElseThrow(() -> ApiException.notFound("Order not found"));
    }

    private Pageable newestFirst(int page, int size) {
        return PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50),
                Sort.by(Sort.Direction.DESC, "createdAt", "id"));
    }
}
