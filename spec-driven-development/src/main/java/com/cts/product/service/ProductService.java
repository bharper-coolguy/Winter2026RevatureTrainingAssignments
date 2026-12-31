package com.cts.product.service;

import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.cts.product.dto.ProductRequest;
import com.cts.product.dto.ProductResponse;
import com.cts.product.entity.Product;
import com.cts.product.repository.ProductRepository;

@Service
public class ProductService {

    private static final double MAX_PRICE = 100000.0;
    private static final int MAX_QUANTITY = 1000;
    private static final Set<String> ALLOWED_CATEGORIES = Set.of("ELECTRONICS", "BOOKS", "CLOTHING", "GROCERY");

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        validate(request);
        if (productRepository.existsByNameIgnoreCaseAndCategory(request.getName(), request.getCategory())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A product with this name and category already exists");
        }

        Product product = new Product(request.getName(), request.getDescription(), request.getPrice(),
                request.getQuantity(), request.getCategory());
        return toResponse(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> getAllProducts() {
        return productRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(Long id) {
        return toResponse(findProduct(id));
    }

    @Transactional
    public ProductResponse updateProduct(Long id, ProductRequest request) {
        Product product = findProduct(id);
        validate(request);

        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
        product.setCategory(request.getCategory());
        return toResponse(productRepository.save(product));
    }

    @Transactional
    public void deleteProduct(Long id) {
        Product product = findProduct(id);
        productRepository.delete(product);
    }

    private Product findProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    private void validate(ProductRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Product request is required");
        }

        String name = request.getName();
        if (name == null || name.trim().length() < 3 || name.trim().length() > 50) {
            throw new IllegalArgumentException("Product name must be between 3 and 50 characters");
        }

        Double price = request.getPrice();
        if (price == null || !(price > 0 && price <= MAX_PRICE)) {
            throw new IllegalArgumentException("Product price must be greater than 0 and at most 100000");
        }

        Integer quantity = request.getQuantity();
        if (quantity == null || quantity < 0 || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Product quantity must be between 0 and 1000");
        }

        if (request.getCategory() == null || !ALLOWED_CATEGORIES.contains(request.getCategory())) {
            throw new IllegalArgumentException("Product category is required and must be an allowed category");
        }
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getDescription(), product.getPrice(),
                product.getQuantity(), product.getCategory());
    }
}
