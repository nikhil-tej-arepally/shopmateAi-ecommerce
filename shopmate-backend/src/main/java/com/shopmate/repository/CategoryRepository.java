package com.shopmate.repository;

import com.shopmate.entity.*;
import org.springframework.data.jpa.repository.*;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByNameIgnoreCase(String name);
}
