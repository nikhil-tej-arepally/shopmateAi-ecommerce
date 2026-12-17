package com.shopmate.repository;

import com.shopmate.entity.*;
import org.springframework.data.jpa.repository.*;
import java.util.Optional;
import org.springframework.data.domain.*;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    Page<User> findByRole(Role role, Pageable pageable);
    long countByRole(Role role);
}
