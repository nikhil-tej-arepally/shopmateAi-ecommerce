package com.shopmate.config;

import com.shopmate.entity.*;
import com.shopmate.repository.*;
import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeeder implements ApplicationRunner {

    private final UserRepository users;
    private final CategoryRepository categories;
    private final ProductRepository products;
    private final PasswordEncoder encoder;
    private final String adminEmail;
    private final String adminPassword;
    private final boolean seed;

    public DataSeeder(UserRepository users, CategoryRepository categories, ProductRepository products,
                      PasswordEncoder encoder, @Value("${app.admin.email}") String adminEmail,
                      @Value("${app.admin.password}") String adminPassword,
                      @Value("${app.seed-demo-data}") boolean seed) {
        this.users = users;
        this.categories = categories;
        this.products = products;
        this.encoder = encoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        this.seed = seed;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!adminEmail.isBlank() && !adminPassword.isBlank() && !users.existsByEmailIgnoreCase(adminEmail)) {
            User admin = new User();
            admin.setName("Admin");
            admin.setEmail(adminEmail.toLowerCase());
            admin.setPasswordHash(encoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            users.save(admin);
        }
        if (seed && products.count() == 0) {
            Category laptops = category("Laptops");
            Category phones = category("Phones");
            product("Lenovo IdeaPad Gaming", "Lenovo", "Gaming laptop with 16GB RAM", "65000", "62000", 12, 4.5, laptops);
            product("ASUS TUF Gaming A15", "ASUS", "Gaming laptop with 16GB RAM and RTX graphics", "78000", null, 8, 4.4, laptops);
            product("HP Pavilion 14", "HP", "Everyday laptop with 8GB RAM", "55000", "52000", 15, 4.1, laptops);
            product("Samsung Galaxy A55", "Samsung", "5G phone with 8GB RAM", "39999", "36999", 20, 4.3, phones);
            product("OnePlus 12R", "OnePlus", "5G phone with 8GB RAM", "42999", "39999", 18, 4.4, phones);
        }
    }

    private Category category(String name) {
        return categories.findByNameIgnoreCase(name).orElseGet(() -> {
            Category c = new Category();
            c.setName(name);
            return categories.save(c);
        });
    }

    private void product(String name, String brand, String description, String price, String discount,
                         int stock, double rating, Category category) {
        Product p = new Product();
        p.setName(name);
        p.setBrand(brand);
        p.setDescription(description);
        p.setPrice(new BigDecimal(price));
        p.setDiscountPrice(discount == null ? null : new BigDecimal(discount));
        p.setStockQuantity(stock);
        p.setRating(rating);
        p.setCategory(category);
        products.save(p);
    }
}
