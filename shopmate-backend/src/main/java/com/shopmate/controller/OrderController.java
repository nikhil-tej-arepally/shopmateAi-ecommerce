package com.shopmate.controller;

import com.shopmate.dto.*;
import com.shopmate.service.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.shopmate.security.AuthUser;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.http.HttpStatus;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse place(@AuthenticationPrincipal AuthUser user,
                               @RequestHeader(name = "Idempotency-Key", required = false) String idempotencyKey,
                               @Valid @RequestBody CreateOrderRequest request) {
        return service.place(user.id(), request, idempotencyKey);
    }

    @GetMapping("/my")
    public PageResponse<OrderResponse> mine(@AuthenticationPrincipal AuthUser user,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int size) {
        return service.mine(user.id(), page, size);
    }

    @GetMapping("/{id}")
    public OrderResponse get(@AuthenticationPrincipal AuthUser user, @PathVariable Long id) {
        return service.get(user.id(), id);
    }

    @GetMapping("/{id}/track")
    public TrackingResponse track(@AuthenticationPrincipal AuthUser user, @PathVariable Long id) {
        return service.track(user.id(), id);
    }

    @PostMapping("/{id}/cancel")
    public OrderResponse cancel(@AuthenticationPrincipal AuthUser user, @PathVariable Long id) {
        return service.cancel(user.id(), id);
    }
}
