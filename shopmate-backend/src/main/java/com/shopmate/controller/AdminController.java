package com.shopmate.controller;

import com.shopmate.dto.*;
import com.shopmate.service.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import com.shopmate.entity.OrderStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.format.annotation.DateTimeFormat;

/** Every route here requires ROLE_ADMIN (see SecurityConfig). */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final ProductService products;
    private final CategoryService categories;
    private final OrderService orders;
    private final AdminService admin;

    public AdminController(ProductService products, CategoryService categories, OrderService orders,
                           AdminService admin) {
        this.products = products;
        this.categories = categories;
        this.orders = orders;
        this.admin = admin;
    }

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(@Valid @RequestBody ProductRequest request) {
        return products.create(request);
    }

    @PutMapping("/products/{id}")
    public ProductResponse updateProduct(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        return products.update(id, request);
    }

    @PatchMapping("/products/{id}/stock")
    public ProductResponse updateStock(@PathVariable Long id, @Valid @RequestBody StockUpdateRequest request) {
        return products.updateStock(id, request.stockQuantity());
    }

    @DeleteMapping("/products/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Long id) {
        products.delete(id);
    }

    @PostMapping("/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse createCategory(@Valid @RequestBody CategoryRequest request) {
        return categories.create(request);
    }

    @PutMapping("/categories/{id}")
    public CategoryResponse updateCategory(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        return categories.update(id, request);
    }

    @DeleteMapping("/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCategory(@PathVariable Long id) {
        categories.delete(id);
    }

    @GetMapping("/orders")
    public PageResponse<OrderResponse> orders(@RequestParam(required = false) OrderStatus status,
                                              @RequestParam(defaultValue = "0") int page,
                                              @RequestParam(defaultValue = "10") int size) {
        return orders.all(status, page, size);
    }

    @PatchMapping("/orders/{id}/status")
    public OrderResponse updateStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        return orders.updateStatus(id, request.status());
    }

    @PostMapping("/orders/{id}/payment")
    public OrderResponse completePayment(@PathVariable Long id) {
        return orders.completePayment(id);
    }

    @GetMapping("/customers")
    public PageResponse<UserResponse> customers(@RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "10") int size) {
        return admin.customers(page, size);
    }

    @GetMapping("/dashboard")
    public DashboardResponse dashboard() {
        return admin.dashboard();
    }

    @GetMapping("/analytics/sales")
    public List<SalesStatResponse> sales(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        return admin.sales(from, to);
    }
    

@GetMapping("/products")
public PageResponse<ProductResponse> allProducts(
        @RequestParam(required = false) String sortBy,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "10") int size) {

    return products.search(
        new ProductFilter(null, null, null, null, null, null),
        sortBy,
        page,
        size
    );
}

}
