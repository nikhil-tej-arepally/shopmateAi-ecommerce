
package com.shopmate.service;

import com.shopmate.cache.CatalogCache;
import com.shopmate.dto.*;
import com.shopmate.entity.*;
import com.shopmate.event.*;
import com.shopmate.exception.ApiException;
import com.shopmate.mapper.ProductMapper;
import com.shopmate.repository.*;

import java.util.List;

import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final ProductRepository products;
    private final CategoryRepository categories;
    private final ProductMapper mapper;
    private final CatalogCache cache;
    private final OutboxService outbox;

    public ProductService(
            ProductRepository products,
            CategoryRepository categories,
            ProductMapper mapper,
            CatalogCache cache,
            OutboxService outbox) {

        this.products = products;
        this.categories = categories;
        this.mapper = mapper;
        this.cache = cache;
        this.outbox = outbox;
    }

    public PageResponse<ProductResponse> search(
            ProductFilter filter,
            String sortBy,
            int page,
            int size) {

        if (filter.minPrice() != null && filter.maxPrice() != null
                && filter.minPrice().compareTo(filter.maxPrice()) > 0) {
            throw ApiException.badRequest("minPrice cannot exceed maxPrice");
        }

        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 50),
                sort(sortBy)
        );

        return PageResponse.of(
                products.findAll(ProductSpecifications.matching(filter), pageable),
                mapper::toResponse
        );
    }

    public ProductResponse get(Long id) {
        return mapper.toResponse(active(id));
    }

    public CompareResponse compare(List<Long> ids) {

        List<Long> distinct = ids.stream().distinct().toList();

        if (distinct.size() < 2) {
            throw ApiException.badRequest(
                    "Choose at least two different products"
            );
        }

        return new CompareResponse(
                distinct.stream()
                        .map(id -> mapper.toResponse(active(id)))
                        .toList()
        );
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {

        Product product = new Product();

        apply(product, request);

        products.save(product);

        outbox.add(
                ProductCreatedEvent.of(product.getId(), product.getName())
        );

        cache.evictProduct(product.getId());

        return mapper.toResponse(product);
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {

        Product product = lock(id);

        int oldStock = product.getStockQuantity();

        apply(product, request);

        if (oldStock != product.getStockQuantity()) {
            outbox.add(
                    InventoryUpdatedEvent.of(id, product.getStockQuantity())
            );
        }

        cache.evictProduct(id);

        return mapper.toResponse(product);
    }

    @Transactional
    public ProductResponse updateStock(Long id, int stock) {

        Product product = lock(id);

        product.setStockQuantity(stock);

        outbox.add(
                InventoryUpdatedEvent.of(id, stock)
        );

        cache.evictProduct(id);

        return mapper.toResponse(product);
    }

    @Transactional
    public void delete(Long id) {

        lock(id).setActive(false);

        cache.evictProduct(id);
    }

    private Product active(Long id) {

        return products.findById(id)
                .filter(Product::isActive)
                .orElseThrow(() ->
                        ApiException.notFound("Product " + id + " not found")
                );
    }

    private Product lock(Long id) {

        return products.lockAllById(List.of(id))
                .stream()
                .filter(Product::isActive)
                .findFirst()
                .orElseThrow(() ->
                        ApiException.notFound("Product " + id + " not found")
                );
    }

    private void apply(Product p, ProductRequest r) {

        if (r.discountPrice() != null
                && r.discountPrice().compareTo(r.price()) > 0) {
            throw ApiException.badRequest(
                    "discountPrice cannot exceed price"
            );
        }

        p.setName(r.name().trim());
        p.setBrand(r.brand().trim());
        p.setDescription(r.description());
        p.setPrice(r.price());
        p.setDiscountPrice(r.discountPrice());
        p.setStockQuantity(r.stockQuantity());
        p.setRating(r.rating() == null ? 0 : r.rating());
        p.setImageUrl(r.imageUrl());

        p.setCategory(
                categories.findById(r.categoryId())
                        .orElseThrow(() ->
                                ApiException.badRequest("Unknown categoryId")
                        )
        );
    }

    private Sort sort(String sortBy) {

        Sort primary = switch (sortBy == null ? "newest" : sortBy) {

            case "newest" ->
                    Sort.by(Sort.Direction.DESC, "createdAt");

            case "price_asc" ->
                    Sort.by(Sort.Direction.ASC, "effectivePrice");

            case "price_desc" ->
                    Sort.by(Sort.Direction.DESC, "effectivePrice");

            case "rating" ->
                    Sort.by(Sort.Direction.DESC, "rating");

            case "name" ->
                    Sort.by(Sort.Direction.ASC, "name");

            default ->
                    throw ApiException.badRequest(
                            "sortBy must be newest, price_asc, price_desc, rating or name"
                    );
        };

        return primary.and(Sort.by("id"));
    }
}
