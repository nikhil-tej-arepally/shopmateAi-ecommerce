
package com.shopmate.cache;

import org.springframework.stereotype.Component;

@Component
public class CatalogCache {

    public void evictProduct(Long productId) {
        // Caching disabled.
    }

    public void evictCategories() {
        // Caching disabled.
    }
}
