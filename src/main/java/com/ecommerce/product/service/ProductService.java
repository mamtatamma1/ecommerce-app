package com.ecommerce.product.service;

import com.ecommerce.product.model.Product;
import com.ecommerce.product.dto.ProductRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private Long nextId = 4L;

    final List<Product> products = new ArrayList<>(
            List.of(
                    new Product(1L, "Laptop", 55000),
                    new Product(2L, "Mobile", 25000),
                    new Product(3L, "Headphones", 3000)
            ));

    public List<Product> getAllProducts() {

        return products;
    }

    public Optional<Product> getProductById(Long id) {
        return products.stream()
                .filter(product -> product.getId().equals(id))
                .findFirst();

    }

    public Product createProduct(ProductRequest request) {
        Product newProduct = new Product(nextId++, request.getName(), request.getPrice());
        products.add(newProduct);
        return newProduct;
    }

    public Optional<Product> updateProduct(Long id, ProductRequest request){
        Optional<Product> existingProductById = getProductById(id);
        if(existingProductById.isEmpty())
        {
            return Optional.empty();
        }
        Product product = existingProductById.get();
        product.setName(request.getName());
        product.setPrice(request.getPrice());

        return Optional.of(product);

    }

    public boolean deleteProduct(Long id){
        return products.removeIf(
                product -> product.getId().equals(id)
        );
    }
}
