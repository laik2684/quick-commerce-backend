package com.quickcommerce.product.service;

import com.quickcommerce.product.dto.ProductRequest;
import com.quickcommerce.product.dto.ProductResponse;
import com.quickcommerce.product.exception.ProductNotFoundException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ProductService {

    private final List<ProductResponse> products = new ArrayList<>();

    private final AtomicLong idGenerator = new AtomicLong(3);

    public ProductService() {
        products.add(new ProductResponse(
                1L, "Amul Milk", "Full cream milk 500ml",
                new BigDecimal("35.00"), "Dairy", true
        ));

        products.add(new ProductResponse(
                2L, "Brown Bread", "Whole wheat brown bread",
                new BigDecimal("45.00"), "Bakery", true
        ));

        products.add(new ProductResponse(
                3L, "Farm Eggs", "Pack of 6 fresh eggs",
                new BigDecimal("60.00"), "Eggs", true
        ));
    }

    public List<ProductResponse> getAllProducts() {
        return List.copyOf(products);
    }

    public ProductResponse getProductById(Long id) {
        return products.stream()
                .filter(product -> product.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public ProductResponse createProduct(ProductRequest request) {
        Long id = idGenerator.incrementAndGet();

        ProductResponse product = new ProductResponse(
                id,
                request.name(),
                request.description(),
                request.price(),
                request.category(),
                request.available()
        );

        products.add(product);
        return product;
    }

    public ProductResponse updateProduct(Long id, ProductRequest request) {
        int productIndex = -1;

        for (int i = 0; i < products.size(); i++) {
            if (products.get(i).id().equals(id)) {
                productIndex = i;
                break;
            }
        }

        if (productIndex == -1) {
            throw new ProductNotFoundException(id);
        }

        ProductResponse updatedProduct = new ProductResponse(
                id,
                request.name(),
                request.description(),
                request.price(),
                request.category(),
                request.available()
        );

        products.set(productIndex, updatedProduct);
        return updatedProduct;
    }

    public void deleteProduct(Long id) {
        boolean removed = products.removeIf(
                product -> product.id().equals(id)
        );

        if (!removed) {
            throw new ProductNotFoundException(id);
        }
    }
}
