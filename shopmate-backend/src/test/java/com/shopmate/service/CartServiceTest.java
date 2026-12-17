package com.shopmate.service;

import com.shopmate.entity.*;
import com.shopmate.exception.ApiException;
import com.shopmate.mapper.CartMapper;
import com.shopmate.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock CartRepository carts;
    @Mock ProductRepository products;
    @Mock UserRepository users;

    CartService service;
    Cart cart = new Cart();
    Product product = new Product();

    @BeforeEach
    void setUp() {
        service = new CartService(carts, products, users, new CartMapper());
        product.setId(101L);
        product.setName("Laptop");
        product.setEffectivePrice(new BigDecimal("62000"));
        product.setStockQuantity(3);
        when(carts.lockByUserId(1L)).thenReturn(Optional.of(cart));
    }

    @Test
    void addingSameProductMergesQuantity() {
        when(products.findById(101L)).thenReturn(Optional.of(product));
        service.add(1L, 101L, 1);
        cart.getItems().get(0).setId(1L);
        var response = service.add(1L, 101L, 2);

        assertEquals(1, response.items().size());
        assertEquals(3, response.totalItems());
        assertEquals(new BigDecimal("186000"), response.totalAmount());
    }

    @Test
    void cannotExceedStock() {
        when(products.findById(101L)).thenReturn(Optional.of(product));
        assertThrows(ApiException.class, () -> service.add(1L, 101L, 4));
    }

    @Test
    void cannotRemoveItemThatIsNotInOwnCart() {
        assertThrows(ApiException.class, () -> service.remove(1L, 999L));
    }
}
