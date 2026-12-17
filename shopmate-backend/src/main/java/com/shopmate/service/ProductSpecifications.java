package com.shopmate.service;

import com.shopmate.dto.ProductFilter;
import com.shopmate.entity.Product;
import jakarta.persistence.criteria.*;
import java.util.*;
import org.springframework.data.jpa.domain.Specification;

final class ProductSpecifications {

    private ProductSpecifications() {
    }

    static Specification<Product> matching(ProductFilter f) {
        return (root, query, cb) -> {
            List<Predicate> where = new ArrayList<>();
            where.add(cb.isTrue(root.get("active")));
            if (hasText(f.keyword())) {
                // every word must appear in the name, brand, description or category
                for (String word : f.keyword().trim().toLowerCase(Locale.ROOT).split("\\s+")) {
                    String like = "%" + word.replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
                    where.add(cb.or(
                            cb.like(cb.lower(root.get("name")), like, '!'),
                            cb.like(cb.lower(root.get("brand")), like, '!'),
                            cb.like(cb.lower(root.get("description")), like, '!'),
                            cb.like(cb.lower(root.get("category").get("name")), like, '!')));
                }
            }
            if (hasText(f.category())) {
                String category = f.category().trim();
                where.add(category.matches("\\d{1,18}")
                        ? cb.equal(root.get("category").get("id"), Long.valueOf(category))
                        : cb.equal(cb.lower(root.get("category").get("name")), category.toLowerCase(Locale.ROOT)));
            }
            if (hasText(f.brand())) {
                where.add(cb.equal(cb.lower(root.get("brand")), f.brand().trim().toLowerCase(Locale.ROOT)));
            }
            if (f.minPrice() != null) {
                where.add(cb.greaterThanOrEqualTo(root.get("effectivePrice"), f.minPrice()));
            }
            if (f.maxPrice() != null) {
                where.add(cb.lessThanOrEqualTo(root.get("effectivePrice"), f.maxPrice()));
            }
            if (f.minRating() != null) {
                where.add(cb.greaterThanOrEqualTo(root.get("rating"), f.minRating()));
            }
            return cb.and(where.toArray(Predicate[]::new));
        };
    }

    private static boolean hasText(String s) {
        return s != null && !s.isBlank();
    }
}
