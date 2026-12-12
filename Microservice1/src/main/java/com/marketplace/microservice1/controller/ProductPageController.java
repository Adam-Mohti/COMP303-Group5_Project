package com.marketplace.microservice1.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.marketplace.microservice1.model.Product;
import com.marketplace.microservice1.service.ProductService;
import com.marketplace.microservice1.service.SellerService;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

/*
 * Eskim Trilles - 301434046
 * COMP303 - Sec.402 
 * Group 5 Final Project
 * Microservice1
 * December 15, 2026
 */

@Controller
@RequestMapping("/products")
public class ProductPageController {
	private final ProductService productService;
	
	private final SellerService sellerService;

    public ProductPageController(ProductService productService,
    		SellerService sellerService) {
        this.productService = productService;
        this.sellerService = sellerService;
    }

    // Display all products
    @GetMapping
    public Mono<String> getAllProducts(Model model) {

        return productService.getAllProducts()
                .collectList()
                .doOnNext(products -> model.addAttribute("products", products))
                .thenReturn("products");
    }

    // Display the add product form
    @GetMapping("/add")
    public Mono<String> showAddProductForm(Model model) {
    	model.addAttribute("product", new Product());
    	return sellerService.getAllSellers()
                .collectList()
                .doOnNext(sellers -> model.addAttribute("sellers", sellers))
                .thenReturn("add-product");
    }

    // Save a new product
    @PostMapping("/save")
    public Mono<String> saveProduct(@ModelAttribute Product product) {

        return productService.addProduct(product)
                .thenReturn("redirect:/products");
    }

    // Display product details
    @GetMapping("/view/{id}")
    public Mono<String> viewProduct(@PathVariable String id, Model model) {

        return productService.getProductById(id)
                .map(product -> {
                    model.addAttribute("product", product);
                    return "product-details";
                })
                .defaultIfEmpty("redirect:/products");
    }

    // Display the edit product form
    @GetMapping("/edit/{id}")
    public Mono<String> showEditProductForm(@PathVariable String id, Model model) {

        return productService.getProductById(id)
                .map(product -> {
                    model.addAttribute("product", product);
                    return "edit-product";
                })
                .defaultIfEmpty("redirect:/products");
    }

    // Update product information
    @PostMapping("/update/{id}")
    public Mono<String> updateProduct(@PathVariable String id,
                                      @ModelAttribute Product product) {

        return productService.updateProduct(id, product)
                .thenReturn("redirect:/products");
    }

    // Delete a product
    @GetMapping("/delete/{id}")
    public Mono<String> deleteProduct(@PathVariable String id) {

        return productService.deleteProduct(id)
                .thenReturn("redirect:/products");
    }

    // Display products from one seller
    @GetMapping("/seller/{sellerId}")
    public Mono<String> getProductsBySeller(@PathVariable String sellerId, Model model) {

        return productService.getProductsBySeller(sellerId)
                .collectList()
                .doOnNext(products -> {
                    model.addAttribute("products", products);
                    model.addAttribute("sellerId", sellerId);
                })
                .thenReturn("seller-products");
    }
    
    @GetMapping("/search")
    public Mono<String> searchProducts(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category,
            Model model) {

        Flux<Product> products;

        if (name != null && !name.isBlank()) {
            products = productService.searchProductsByName(name);
        } else if (category != null && !category.isBlank()) {
            products = productService.searchProductsByCategory(category);
        } else {
            products = productService.getAllProducts();
        }

        return products.collectList()
                .doOnNext(result -> model.addAttribute("products", result))
                .thenReturn("products");
    }
}
