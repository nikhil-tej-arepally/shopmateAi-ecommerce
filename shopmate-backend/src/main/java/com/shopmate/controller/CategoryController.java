package com.shopmate.controller;

import com.shopmate.dto.*;
import com.shopmate.service.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    private final CategoryService categories;
    private final ProductService products;

    public CategoryController(CategoryService categories, ProductService products) {
        this.categories = categories;
        this.products = products;
    }

    @GetMapping
    public List<CategoryResponse> list() {
        return categories.list();
    }

    @GetMapping("/{id}/products")
    public PageResponse<ProductResponse> products(@PathVariable Long id,
                                                  @RequestParam(required = false) String sortBy,
                                                  @RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "10") int size) {
        categories.requireExists(id);
        ProductFilter filter = new ProductFilter(null, id.toString(), null, null, null, null);
        return products.search(filter, sortBy, page, size);
    }
}
