package com.quickcommerce.product.service;

import com.quickcommerce.product.dto.ProductRequest;
import com.quickcommerce.product.dto.ProductResponse;
import com.quickcommerce.product.exception.ProductNotFoundException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProductServiceTest {

    private final ProductService productService = new ProductService();

    @Test
    void shouldReturnAllProducts() {
        List<ProductResponse> products = productService.getAllProducts();
        assertEquals(3, products.size());
    }

    @Test
    void shouldReturnCorrectFirstProduct() {
        ProductResponse product = productService.getProductById(1L);

        assertEquals("Amul Milk", product.name());
        assertEquals("Dairy", product.category());
        assertEquals(new BigDecimal("35.00"), product.price());
        assertTrue(product.available());
    }

    @Test
    void shouldUpdateExistingProduct() {
        ProductRequest request = new ProductRequest(
                "Amul Gold Milk",
                "Full cream milk 500ml",
                new BigDecimal("38.00"),
                "Dairy",
                true
        );

        ProductResponse updatedProduct =
                productService.updateProduct(1L, request);

        assertEquals(1L, updatedProduct.id());
        assertEquals("Amul Gold Milk", updatedProduct.name());
        assertEquals(new BigDecimal("38.00"), updatedProduct.price());

        ProductResponse savedProduct = productService.getProductById(1L);

        assertEquals("Amul Gold Milk", savedProduct.name());
        assertEquals(new BigDecimal("38.00"), savedProduct.price());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingProduct() {
        ProductRequest request = new ProductRequest(
                "Test Milk",
                "Test description",
                new BigDecimal("20.00"),
                "Dairy",
                true
        );

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.updateProduct(999L, request)
        );
    }

    @Test
    void shouldDeleteExistingProduct() {
        productService.deleteProduct(1L);

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.getProductById(1L)
        );
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingProduct() {
        assertThrows(
                ProductNotFoundException.class,
                () -> productService.deleteProduct(999L)
        );
    }
}
