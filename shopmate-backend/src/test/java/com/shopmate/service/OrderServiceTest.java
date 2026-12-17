package com.shopmate.service;

import com.shopmate.cache.CatalogCache;
import com.shopmate.dto.CreateOrderRequest;
import com.shopmate.entity.*;
import com.shopmate.event.OutboxService;
import com.shopmate.exception.ApiException;
import com.shopmate.mapper.OrderMapper;
import com.shopmate.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock OrderRepository orders;
    @Mock CartRepository carts;
    @Mock ProductRepository products;
    @Mock UserRepository users;
    @Mock OutboxService outbox;
    @Mock CatalogCache cache;

    OrderService service;

    @BeforeEach
    void setUp() {
        service = new OrderService(orders, carts, products, users, new OrderMapper(), outbox, cache);
    }

    private Product product(int stock) {
        Product p = new Product();
        p.setId(101L);
        p.setName("Laptop");
        p.setPrice(new BigDecimal("65000"));
        p.setEffectivePrice(new BigDecimal("62000"));
        p.setStockQuantity(stock);
        return p;
    }

    private Cart cartWith(Product p, int quantity) {
        Cart cart = new Cart();
        CartItem item = new CartItem();
        item.setProduct(p);
        item.setQuantity(quantity);
        cart.getItems().add(item);
        return cart;
    }

    @Test
    void placesOrderUsingBackendPricesAndReducesStock() {
        Product p = product(5);
        Cart cart = cartWith(p, 2);
        when(carts.lockByUserId(1L)).thenReturn(Optional.of(cart));
        when(products.lockAllById(any())).thenReturn(List.of(p));

        var response = service.place(1L, new CreateOrderRequest("Hyderabad", true), null);

        assertEquals(new BigDecimal("124000"), response.totalAmount());
        assertEquals(3, p.getStockQuantity());
        assertTrue(cart.getItems().isEmpty());
        verify(orders).save(any(Order.class));
    }

    @Test
    void rejectsInsufficientStock() {
        Product p = product(1);
        when(carts.lockByUserId(1L)).thenReturn(Optional.of(cartWith(p, 2)));
        when(products.lockAllById(any())).thenReturn(List.of(p));

        assertThrows(ApiException.class,
                () -> service.place(1L, new CreateOrderRequest("Hyderabad", true), null));
        verify(orders, never()).save(any());
    }

    @Test
    void rejectsUnconfirmedOrder() {
        assertThrows(ApiException.class,
                () -> service.place(1L, new CreateOrderRequest("Hyderabad", false), null));
        verifyNoInteractions(carts, orders);
    }

    @Test
    void repeatedIdempotencyKeyReturnsExistingOrder() {
        Order existing = new Order();
        existing.setId(7L);
        existing.setTotalAmount(BigDecimal.TEN);
        when(carts.lockByUserId(1L)).thenReturn(Optional.of(new Cart()));
        when(orders.findByUserIdAndIdempotencyKey(1L, "abc")).thenReturn(Optional.of(existing));

        assertEquals(7L, service.place(1L, new CreateOrderRequest("Hyderabad", true), "abc").id());
        verify(orders, never()).save(any());
    }

    @Test
    void hidesOtherCustomersOrders() {
        when(orders.findByIdAndUserId(9L, 1L)).thenReturn(Optional.empty());
        assertThrows(ApiException.class, () -> service.get(1L, 9L));
    }
}
