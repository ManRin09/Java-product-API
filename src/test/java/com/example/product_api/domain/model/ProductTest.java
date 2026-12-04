package com.example.product_api.domain.model;

import com.example.product_api.domain.exception.InvalidProductDataException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductTest {

    @Test
    void shouldCreateValidProductWithDefaultActiveTrue() {
        Product product = new Product("Laptop", "Gaming laptop", new BigDecimal("1499.99"), 10, null);

        assertEquals("Laptop", product.getName());
        assertEquals("Gaming laptop", product.getDescription());
        assertEquals(new BigDecimal("1499.99"), product.getPrice());
        assertEquals(10, product.getStock());
        assertTrue(product.getActive());
    }

    @Test
    void shouldThrowWhenNameIsBlankOrNull() {
        assertThrows(InvalidProductDataException.class,
                () -> new Product("   ", "desc", new BigDecimal("10.00"), 5, true));
        assertThrows(InvalidProductDataException.class,
                () -> new Product(null, "desc", new BigDecimal("10.00"), 5, true));
    }

    @Test
    void shouldThrowWhenPriceIsZeroOrNegativeOrNull() {
        assertThrows(InvalidProductDataException.class,
                () -> new Product("Item", "desc", BigDecimal.ZERO, 5, true));
        assertThrows(InvalidProductDataException.class,
                () -> new Product("Item", "desc", new BigDecimal("-1.00"), 5, true));
        assertThrows(InvalidProductDataException.class,
                () -> new Product("Item", "desc", null, 5, true));
    }

    @Test
    void shouldThrowWhenStockIsNegativeOrNull() {
        assertThrows(InvalidProductDataException.class,
                () -> new Product("Item", "desc", new BigDecimal("10.00"), -1, true));
        assertThrows(InvalidProductDataException.class,
                () -> new Product("Item", "desc", new BigDecimal("10.00"), null, true));
    }

    @Test
    void shouldPreserveIdCreatedAtAndImageWhenUpdatingDetails() {
        LocalDateTime createdAt = LocalDateTime.now().minusDays(2);
        Product product = new Product(
                1L,
                "Old Name",
                "Old Desc",
                new BigDecimal("50.00"),
                3,
                "existing-blob.png",
                true,
                createdAt,
                createdAt
        );

        product.updateDetails("New Name", "New Desc", new BigDecimal("75.00"), 8, false);

        assertEquals(1L, product.getId());
        assertEquals("New Name", product.getName());
        assertEquals("New Desc", product.getDescription());
        assertEquals(new BigDecimal("75.00"), product.getPrice());
        assertEquals(8, product.getStock());
        assertEquals(false, product.getActive());
        assertEquals("existing-blob.png", product.getImageBlobName());
        assertEquals(createdAt, product.getCreatedAt());
        assertNotNull(product.getUpdatedAt());
    }
}
