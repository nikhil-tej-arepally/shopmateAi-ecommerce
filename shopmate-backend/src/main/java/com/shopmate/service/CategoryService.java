
package com.shopmate.service;

import com.shopmate.cache.CatalogCache;
import com.shopmate.dto.*;
import com.shopmate.entity.Category;
import com.shopmate.exception.ApiException;
import com.shopmate.mapper.ProductMapper;
import com.shopmate.repository.*;

import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categories;
    private final ProductRepository products;
    private final ProductMapper mapper;
    private final CatalogCache cache;

    public CategoryService(
            CategoryRepository categories,
            ProductRepository products,
            ProductMapper mapper,
            CatalogCache cache) {

        this.categories = categories;
        this.products = products;
        this.mapper = mapper;
        this.cache = cache;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> list() {

        return categories.findAll(Sort.by("name"))
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public void requireExists(Long id) {
        find(id);
    }

    public CategoryResponse create(CategoryRequest request) {

        return save(new Category(), request);
    }

    public CategoryResponse update(Long id, CategoryRequest request) {

        return save(find(id), request);
    }

    public void delete(Long id) {

        if (products.existsByCategoryId(id)) {
            throw ApiException.conflict(
                    "Category still has products"
            );
        }

        categories.delete(find(id));

        cache.evictCategories();
    }

    private CategoryResponse save(
            Category category,
            CategoryRequest request) {

        category.setName(request.name().trim());
        category.setDescription(request.description());

        categories.save(category);

        cache.evictCategories();

        return mapper.toResponse(category);
    }

    private Category find(Long id) {

        return categories.findById(id)
                .orElseThrow(() ->
                        ApiException.notFound("Category not found")
                );
    }
}
