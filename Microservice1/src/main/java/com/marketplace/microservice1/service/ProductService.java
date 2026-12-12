package com.marketplace.microservice1.service;

import org.springframework.stereotype.Service;

import com.marketplace.microservice1.model.Product;
import com.marketplace.microservice1.repository.ProductRepository;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/*
 * Eskim Trilles - 301434046
 * COMP303 - Sec.402 
 * Group 5 Final Project
 * Microservice1
 * December 15, 2026
 */

@Service
public class ProductService {
	private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // Get all products
    public Flux<Product> getAllProducts() {
        return productRepository.findAll();
    }

    // Get product by ID
    public Mono<Product> getProductById(String id) {
        return productRepository.findById(id);
    }

    // Get products by seller ID
    public Flux<Product> getProductsBySeller(String sellerId) {
        return productRepository.findAll()
                .filter(product -> product.getSellerId().equals(sellerId));
    }

    // Add product
    public Mono<Product> addProduct(Product product) {
        return productRepository.save(product);
    }

    // Update product
    public Mono<Product> updateProduct(String id, Product product) {
        return productRepository.findById(id)
                .flatMap(existingProduct -> {
                    existingProduct.setProductName(product.getProductName());
                    existingProduct.setDescription(product.getDescription());
                    existingProduct.setCategory(product.getCategory());
                    existingProduct.setPrice(product.getPrice());
                    existingProduct.setQuantityAvailable(product.getQuantityAvailable());
                    existingProduct.setImageUrl(product.getImageUrl());
                    existingProduct.setSellerId(product.getSellerId());
                    existingProduct.setStatus(product.getStatus());

                    return productRepository.save(existingProduct);
                });
    }

    // Delete product
    public Mono<Void> deleteProduct(String id) {
        return productRepository.deleteById(id);
    }
    
    public Flux<Product> searchProductsByName(String name) {
        return productRepository.findAll()
                .filter(product -> product.getProductName()
                        .toLowerCase()
                        .contains(name.toLowerCase()));
    }

    public Flux<Product> searchProductsByCategory(String category) {
        return productRepository.findAll()
                .filter(product -> product.getCategory()
                        .equalsIgnoreCase(category));
    }
}
