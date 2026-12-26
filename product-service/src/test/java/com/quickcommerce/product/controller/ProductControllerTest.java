package com.quickcommerce.product.controller;

import com.quickcommerce.product.dto.ProductRequest;
import com.quickcommerce.product.dto.ProductResponse;
import com.quickcommerce.product.exception.GlobalExceptionHandler;
import com.quickcommerce.product.exception.ProductNotFoundException;
import com.quickcommerce.product.service.ProductService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@Import(GlobalExceptionHandler.class)
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProductService productService;

    @Test
    void shouldReturnProductsWithStatusOk() throws Exception {
        List<ProductResponse> products = List.of(
                new ProductResponse(
                        1L, "Amul Milk", "Full cream milk 500ml",
                        new BigDecimal("35.00"), "Dairy", true
                )
        );

        when(productService.getAllProducts()).thenReturn(products);

        mockMvc.perform(get("/api/v1/products"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Amul Milk"))
                .andExpect(jsonPath("$[0].price").value(35.00))
                .andExpect(jsonPath("$[0].available").value(true));
    }

    @Test
    void shouldReturnUpdatedProduct() throws Exception {
        ProductResponse updatedProduct = new ProductResponse(
                1L, "Amul Gold Milk", "Full cream milk 500ml",
                new BigDecimal("38.00"), "Dairy", true
        );

        when(productService.updateProduct(
                eq(1L), any(ProductRequest.class)
        )).thenReturn(updatedProduct);

        String requestJson = """
                {
                    "name": "Amul Gold Milk",
                    "description": "Full cream milk 500ml",
                    "price": 38.00,
                    "category": "Dairy",
                    "available": true
                }
                """;

        mockMvc.perform(put("/api/v1/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Amul Gold Milk"))
                .andExpect(jsonPath("$.price").value(38.00));
    }

    @Test
    void shouldReturnNotFoundWhenUpdatingMissingProduct() throws Exception {
        when(productService.updateProduct(
                eq(999L), any(ProductRequest.class)
        )).thenThrow(new ProductNotFoundException(999L));

        String requestJson = """
                {
                    "name": "Test Milk",
                    "description": "Test description",
                    "price": 20.00,
                    "category": "Dairy",
                    "available": true
                }
                """;

        mockMvc.perform(put("/api/v1/products/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message")
                        .value("Product not found with id: 999"));
    }

    @Test
    void shouldReturnBadRequestForInvalidUpdateRequest() throws Exception {
        String requestJson = """
                {
                    "name": "",
                    "description": "Test description",
                    "price": 0,
                    "category": "Dairy",
                    "available": true
                }
                """;

        mockMvc.perform(put("/api/v1/products/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void shouldReturnStructuredErrorForInvalidProduct() throws Exception {
        String requestJson = """
                {
                    "name": "",
                    "description": "Test product",
                    "price": 0,
                    "category": "Grocery",
                    "available": true
                }
                """;

        mockMvc.perform(post("/api/v1/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.details").isArray())
                .andExpect(jsonPath("$.details").value(
                        org.hamcrest.Matchers.hasItems(
                                "Product name is required",
                                "Price must be greater than zero"
                        )
                ));
    }

    @Test
    void shouldDeleteProductAndReturnNoContent() throws Exception {
        doNothing().when(productService).deleteProduct(1L);

        mockMvc.perform(delete("/api/v1/products/1"))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));
    }

    @Test
    void shouldReturnNotFoundWhenDeletingMissingProduct() throws Exception {
        doThrow(new ProductNotFoundException(999L))
                .when(productService).deleteProduct(999L);

        mockMvc.perform(delete("/api/v1/products/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message")
                        .value("Product not found with id: 999"));
    }
}
