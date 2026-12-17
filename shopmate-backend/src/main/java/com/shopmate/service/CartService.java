package com.shopmate.service;

import com.shopmate.dto.CartResponse;
import com.shopmate.entity.*;
import com.shopmate.exception.ApiException;
import com.shopmate.mapper.CartMapper;
import com.shopmate.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CartService {

    static final int MAX_PER_ITEM = 10;

    private final CartRepository carts;
    private final ProductRepository products;
    private final UserRepository users;
    private final CartMapper mapper;

    public CartService(CartRepository carts, ProductRepository products, UserRepository users, CartMapper mapper) {
        this.carts = carts;
        this.products = products;
        this.users = users;
        this.mapper = mapper;
    }

    public CartResponse get(Long userId) {
        return mapper.toResponse(cart(userId));
    }

    public CartResponse add(Long userId, Long productId, int quantity) {
        Cart cart = cart(userId);
        Product product = products.findById(productId).filter(Product::isActive)
                .orElseThrow(() -> ApiException.notFound("Product not found"));
        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst().orElse(null);
        int total = quantity + (item == null ? 0 : item.getQuantity());
        check(product, total);
        if (item == null) {
            item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            cart.getItems().add(item);
        }
        item.setQuantity(total);
        carts.flush();
        return mapper.toResponse(cart);
    }

    public CartResponse update(Long userId, Long cartItemId, int quantity) {
        Cart cart = cart(userId);
        CartItem item = item(cart, cartItemId);
        check(item.getProduct(), quantity);
        item.setQuantity(quantity);
        return mapper.toResponse(cart);
    }

    public CartResponse remove(Long userId, Long cartItemId) {
        Cart cart = cart(userId);
        cart.getItems().remove(item(cart, cartItemId));
        return mapper.toResponse(cart);
    }

    public CartResponse clear(Long userId) {
        Cart cart = cart(userId);
        cart.getItems().clear();
        return mapper.toResponse(cart);
    }

    /** Looks the item up inside the caller's own cart, which enforces ownership. */
    private CartItem item(Cart cart, Long cartItemId) {
        return cart.getItems().stream().filter(i -> i.getId().equals(cartItemId)).findFirst()
                .orElseThrow(() -> ApiException.notFound("Cart item not found"));
    }

    private void check(Product product, int quantity) {
        if (quantity > MAX_PER_ITEM) {
            throw ApiException.badRequest("Maximum " + MAX_PER_ITEM + " units per product");
        }
        if (!product.isActive() || quantity > product.getStockQuantity()) {
            throw ApiException.conflict("Insufficient stock for " + product.getName());
        }
    }

    private Cart cart(Long userId) {
        return carts.lockByUserId(userId).orElseGet(() -> {
            Cart cart = new Cart();
            cart.setUser(users.getReferenceById(userId));
            return carts.save(cart);
        });
    }
}
