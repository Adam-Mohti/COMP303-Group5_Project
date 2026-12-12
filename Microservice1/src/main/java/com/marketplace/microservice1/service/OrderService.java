package com.marketplace.microservice1.service;

import org.springframework.stereotype.Service;

import com.marketplace.microservice1.model.Order;
import com.marketplace.microservice1.model.OrderItem;
import com.marketplace.microservice1.repository.OrderRepository;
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
public class OrderService {
	private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    // Get all orders
    public Flux<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    // Get order by ID
    public Mono<Order> getOrderById(String id) {
        return orderRepository.findById(id);
    }

    // Get orders by customer ID
    public Flux<Order> getOrdersByCustomer(String customerId) {
        return orderRepository.findAll()
                .filter(order -> order.getCustomerId().equals(customerId));
    }

    // Place a new order
    public Mono<Order> placeOrder(Order order) {

        if (order.getPurchasedProducts() == null ||
                order.getPurchasedProducts().isEmpty()) {
            return Mono.error(new RuntimeException("An order must contain at least one product."));
        }

        // Check for duplicate products and invalid quantities
        java.util.Set<String> productIds = new java.util.HashSet<>();

        for (OrderItem item : order.getPurchasedProducts()) {

            if (item.getQuantity() < 1) {
                return Mono.error(new RuntimeException("Product quantity must be at least 1."));
            }

            if (!productIds.add(item.getProductId())) {
                return Mono.error(new RuntimeException(
                        "The same product cannot be added more than once."
                ));
            }
        }

        // Check all products and their stock before changing inventory
        return Flux.fromIterable(order.getPurchasedProducts())
                .concatMap(item ->
                        productRepository.findById(item.getProductId())
                                .switchIfEmpty(Mono.error(new RuntimeException(
                                        "Product not found: " + item.getProductId()
                                )))
                                .flatMap(product -> {

                                    if (product.getQuantityAvailable() < item.getQuantity()) {
                                        return Mono.error(new RuntimeException(
                                                "Insufficient stock for: " + product.getProductName()
                                        ));
                                    }

                                    // Store the current product price
                                    item.setUnitPrice(product.getPrice());

                                    // Prepare the updated stock quantity
                                    product.setQuantityAvailable(
                                            product.getQuantityAvailable() - item.getQuantity()
                                    );

                                    return Mono.just(product);
                                })
                )
                .collectList()
                .flatMap(products -> {

                    // Calculate the order total
                    double total = order.getPurchasedProducts().stream()
                            .mapToDouble(item ->
                                    item.getUnitPrice() * item.getQuantity()
                            )
                            .sum();

                    order.setTotalAmount(total);
                    order.setOrderDate(java.time.LocalDateTime.now());
                    order.setStatus("Placed");

                    // Save the updated product quantities
                    return Flux.fromIterable(products)
                            .concatMap(productRepository::save)
                            .then(orderRepository.save(order));
                });
    }

    // Update order status
    public Mono<Order> updateOrderStatus(String id, String status) {
        return orderRepository.findById(id)
                .flatMap(order -> {
                    order.setStatus(status);
                    return orderRepository.save(order);
                });
    }

    // Cancel an order
    public Mono<Order> cancelOrder(String id) {
        return orderRepository.findById(id)
                .flatMap(order -> {
                    order.setStatus("Cancelled");
                    return orderRepository.save(order);
                });
    }

    // Delete order
    public Mono<Void> deleteOrder(String id) {
        return orderRepository.deleteById(id);
    }
}
