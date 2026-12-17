package com.shopmate.controller;

import com.shopmate.dto.*;
import com.shopmate.service.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.shopmate.security.AuthUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    private final CartService service;

    public CartController(CartService service) {
        this.service = service;
    }

    @GetMapping
    public CartResponse get(@AuthenticationPrincipal AuthUser user) {
        return service.get(user.id());
    }

    @PostMapping("/items")
    @ResponseStatus(HttpStatus.CREATED)
    public CartResponse add(@AuthenticationPrincipal AuthUser user, @Valid @RequestBody AddCartItemRequest request) {
        return service.add(user.id(), request.productId(), request.quantity());
    }

    @PutMapping("/items/{cartItemId}")
    public CartResponse update(@AuthenticationPrincipal AuthUser user, @PathVariable Long cartItemId,
                               @Valid @RequestBody UpdateCartItemRequest request) {
        return service.update(user.id(), cartItemId, request.quantity());
    }

    @DeleteMapping("/items/{cartItemId}")
    public CartResponse remove(@AuthenticationPrincipal AuthUser user, @PathVariable Long cartItemId) {
        return service.remove(user.id(), cartItemId);
    }

    @DeleteMapping
    public CartResponse clear(@AuthenticationPrincipal AuthUser user) {
        return service.clear(user.id());
    }
}
