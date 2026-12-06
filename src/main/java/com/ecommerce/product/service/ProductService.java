package com.ecommerce.product.service;

import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.product.model.Product;
import com.ecommerce.product.dto.ProductRequest;
import com.ecommerce.product.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Get all products
    @Transactional(readOnly = true)
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Get product by ID
    @Transactional(readOnly = true)
    public Product getProductById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
    }

    // Create product
    @Transactional
    public Product createProduct(ProductRequest request) {
        Product newProduct = new Product(
                null,
                request.getName(),
                request.getPrice()
        );

        return productRepository.save(newProduct);
    }

    // Update product
    @Transactional
    public Optional<Product> updateProduct(Long id, ProductRequest request){
        Optional<Product> existingProductById =
                productRepository.findById(id);

        if (existingProductById.isEmpty()) {
            return Optional.empty();
        }

        Product product = existingProductById.get();

        product.setName(request.getName());
        product.setPrice(request.getPrice());

        return Optional.of(productRepository.save(product));

    }

    // Delete product
    public boolean deleteProduct(Long id) {

        if (!productRepository.existsById(id)) {
            return false;
        }

        productRepository.deleteById(id);

        return true;
    }
}
