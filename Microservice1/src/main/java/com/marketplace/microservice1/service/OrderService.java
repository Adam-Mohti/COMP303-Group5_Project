package com.marketplace.microservice1.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;

import com.marketplace.microservice1.model.Order;
import com.marketplace.microservice1.model.OrderItem;
import com.marketplace.microservice1.repository.CustomerRepository;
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
    private final CustomerRepository customerRepository;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        CustomerRepository customerRepository) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.customerRepository = customerRepository;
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
            return Mono.error(new RuntimeException("Order must contain at least one product."));
        }

        return customerRepository.findById(order.getCustomerId())
                .switchIfEmpty(Mono.error(
                        new RuntimeException("Customer does not exist.")))
                .thenMany(Flux.fromIterable(order.getPurchasedProducts())
                        .concatMap(item -> {

                            if (item.getQuantity() < 1) {
                                return Mono.error(new RuntimeException(
                                        "Quantity must be at least 1."));
                            }

                            return productRepository.findById(item.getProductId())
                                    .switchIfEmpty(Mono.error(
                                            new RuntimeException("Product does not exist.")))
                                    .flatMap(product -> {

                                        if (product.getQuantityAvailable() < item.getQuantity()) {
                                            return Mono.error(new RuntimeException(
                                                    "Not enough product stock."));
                                        }

                                        item.setUnitPrice(product.getPrice());

                                        product.setQuantityAvailable(
                                                product.getQuantityAvailable() - item.getQuantity());

                                        return productRepository.save(product);
                                    });
                        }))
                .then(Mono.defer(() -> {

                    double total = 0;

                    for (OrderItem item : order.getPurchasedProducts()) {
                        total += item.getUnitPrice() * item.getQuantity();
                    }

                    order.setTotalAmount(total);
                    order.setOrderDate(LocalDateTime.now());
                    order.setStatus("Placed");

                    return orderRepository.save(order);
                }));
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

                    if (order.getStatus().equals("Cancelled")) {
                        return Mono.just(order);
                    }

                    return Flux.fromIterable(order.getPurchasedProducts())
                            .concatMap(item ->
                                    productRepository.findById(item.getProductId())
                                            .flatMap(product -> {

                                                product.setQuantityAvailable(
                                                        product.getQuantityAvailable()
                                                                + item.getQuantity());

                                                return productRepository.save(product);
                                            })
                            )
                            .then(Mono.defer(() -> {
                                order.setStatus("Cancelled");
                                return orderRepository.save(order);
                            }));
                });
    }

    // Delete order
    public Mono<Void> deleteOrder(String id) {
        return orderRepository.deleteById(id);
    }
}
