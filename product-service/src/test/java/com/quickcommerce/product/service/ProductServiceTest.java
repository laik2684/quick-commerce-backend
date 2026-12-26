package com.quickcommerce.product.service;

import com.quickcommerce.product.dto.ProductRequest;
import com.quickcommerce.product.dto.ProductResponse;
import com.quickcommerce.product.entity.Product;
import com.quickcommerce.product.exception.ProductNotFoundException;
import com.quickcommerce.product.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void shouldReturnAllProducts() {
        Product milk = createProduct(1L, "Amul Milk", "Dairy");
        Product bread = createProduct(2L, "Brown Bread", "Bakery");

        when(productRepository.findAll()).thenReturn(List.of(milk, bread));

        List<ProductResponse> result = productService.getAllProducts();

        assertEquals(2, result.size());
        assertEquals("Amul Milk", result.get(0).name());
        assertEquals("Brown Bread", result.get(1).name());
    }

    @Test
    void shouldReturnProductById() {
        Product milk = createProduct(1L, "Amul Milk", "Dairy");

        when(productRepository.findById(1L)).thenReturn(Optional.of(milk));

        ProductResponse result = productService.getProductById(1L);

        assertEquals(1L, result.id());
        assertEquals("Amul Milk", result.name());
    }

    @Test
    void shouldThrowExceptionWhenProductDoesNotExist() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.getProductById(999L)
        );
    }

    @Test
    void shouldCreateProduct() {
        ProductRequest request = new ProductRequest(
                "Tata Salt",
                "Iodized salt 1kg",
                new BigDecimal("28.00"),
                "Grocery",
                true
        );

        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product product = invocation.getArgument(0);
            product.setId(1L);
            return product;
        });

        ProductResponse result = productService.createProduct(request);

        assertEquals(1L, result.id());
        assertEquals("Tata Salt", result.name());
        assertEquals(new BigDecimal("28.00"), result.price());

        verify(productRepository).save(any(Product.class));
    }

    @Test
    void shouldUpdateExistingProduct() {
        Product existingProduct = createProduct(1L, "Amul Milk", "Dairy");

        ProductRequest request = new ProductRequest(
                "Amul Gold Milk",
                "Full cream milk 500ml",
                new BigDecimal("38.00"),
                "Dairy",
                true
        );

        when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct));
        when(productRepository.save(any(Product.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ProductResponse result = productService.updateProduct(1L, request);

        assertEquals("Amul Gold Milk", result.name());
        assertEquals(new BigDecimal("38.00"), result.price());
        verify(productRepository).save(existingProduct);
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistingProduct() {
        ProductRequest request = new ProductRequest(
                "Amul Gold Milk",
                "Full cream milk 500ml",
                new BigDecimal("38.00"),
                "Dairy",
                true
        );

        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.updateProduct(999L, request)
        );

        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void shouldDeleteExistingProduct() {
        Product existingProduct = createProduct(1L, "Amul Milk", "Dairy");

        when(productRepository.findById(1L)).thenReturn(Optional.of(existingProduct));

        productService.deleteProduct(1L);

        verify(productRepository).delete(existingProduct);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingProduct() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(
                ProductNotFoundException.class,
                () -> productService.deleteProduct(999L)
        );

        verify(productRepository, never()).delete(any(Product.class));
    }

    private Product createProduct(Long id, String name, String category) {
        Product product = new Product(
                name,
                "Test product description",
                new BigDecimal("35.00"),
                category,
                true
        );
        product.setId(id);
        return product;
    }
}