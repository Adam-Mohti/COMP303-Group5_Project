package com.marketplace.microservice1.controller;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.marketplace.microservice1.model.Order;
import com.marketplace.microservice1.model.OrderItem;
import com.marketplace.microservice1.service.OrderService;

import reactor.core.publisher.Mono;

/*
 * Eskim Trilles - 301434046
 * COMP303 - Sec.402 
 * Group 5 Final Project
 * Microservice1
 * December 15, 2026
 */

@Controller
@RequestMapping("/orders")
public class OrderPageController {
	private final OrderService orderService;

    public OrderPageController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Display all orders
    @GetMapping
    public Mono<String> getAllOrders(Model model) {
        return orderService.getAllOrders()
                .collectList()
                .doOnNext(orders -> model.addAttribute("orders", orders))
                .thenReturn("orders");
    }

    // Display the order form
    @GetMapping("/add")
    public String showAddOrderForm() {
        return "add-order";
    }

    // Place a new order
    @PostMapping("/save")
    public Mono<String> saveOrder(
            @RequestParam String customerId,
            @RequestParam String productId,
            @RequestParam int quantity,
            @RequestParam String shippingAddress) {

        OrderItem item = new OrderItem();
        item.setProductId(productId);
        item.setQuantity(quantity);

        List<OrderItem> items = new ArrayList<>();
        items.add(item);

        Order order = new Order();
        order.setCustomerId(customerId);
        order.setPurchasedProducts(items);
        order.setShippingAddress(shippingAddress);

        return orderService.placeOrder(order)
                .thenReturn("redirect:/orders");
    }

    // Display order details
    @GetMapping("/view/{id}")
    public Mono<String> viewOrder(@PathVariable String id, Model model) {
        return orderService.getOrderById(id)
                .map(order -> {
                    model.addAttribute("order", order);
                    return "order-details";
                })
                .defaultIfEmpty("redirect:/orders");
    }

    // Update order status
    @PostMapping("/update-status/{id}")
    public Mono<String> updateOrderStatus(
            @PathVariable String id,
            @RequestParam String status) {

        return orderService.updateOrderStatus(id, status)
                .thenReturn("redirect:/orders");
    }

    // Cancel an order
    @PostMapping("/cancel/{id}")
    public Mono<String> cancelOrder(@PathVariable String id) {
        return orderService.cancelOrder(id)
                .thenReturn("redirect:/orders");
    }
}
