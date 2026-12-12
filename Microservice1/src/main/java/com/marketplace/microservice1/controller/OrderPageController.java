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
import org.springframework.web.server.ServerWebExchange;

import com.marketplace.microservice1.model.Customer;
import com.marketplace.microservice1.model.Order;
import com.marketplace.microservice1.model.OrderItem;
<<<<<<< HEAD
<<<<<<< HEAD
import com.marketplace.microservice1.model.Product;
=======
>>>>>>> 53edba7 (Implemented the order history.)
=======
>>>>>>> 53edba7 (Implemented the order history.)
import com.marketplace.microservice1.service.CustomerService;
import com.marketplace.microservice1.service.OrderService;
import com.marketplace.microservice1.service.ProductService;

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
@RequestMapping("/orders")
public class OrderPageController {
	private final OrderService orderService;
	private final CustomerService customerService;
<<<<<<< HEAD
<<<<<<< HEAD
	private final ProductService productService;

	public OrderPageController(OrderService orderService,
	                           CustomerService customerService,
	                           ProductService productService) {
	    this.orderService = orderService;
	    this.customerService = customerService;
	    this.productService = productService;
	}
=======

=======

>>>>>>> 53edba7 (Implemented the order history.)
    public OrderPageController(OrderService orderService, CustomerService customerService) {
        this.orderService = orderService;
        this.customerService = customerService;
    }
>>>>>>> 53edba7 (Implemented the order history.)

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
    public Mono<String> showAddOrderForm(Model model) {

        Order order = new Order();
        order.setPurchasedProducts(
            new ArrayList<>(List.of(new OrderItem()))
        );

        model.addAttribute("order", order);

        Mono<List<Customer>> customers = customerService.getAllCustomers()
                .collectList();

        Mono<List<Product>> products = productService.getAllProducts()
                .collectList();

        return Mono.zip(customers, products)
                .doOnNext(data -> {
                    model.addAttribute("customers", data.getT1());
                    model.addAttribute("products", data.getT2());
                })
                .thenReturn("add-order");
    }

    // Place a new order
    @PostMapping("/save")
    public Mono<String> saveOrder(ServerWebExchange exchange) {

        return exchange.getFormData()
                .flatMap(formData -> {

                    String customerId = formData.getFirst("customerId");
                    String productId = formData.getFirst("productId");
                    String quantityValue = formData.getFirst("quantity");
                    String shippingAddress = formData.getFirst("shippingAddress");

                    OrderItem item = new OrderItem();
                    item.setProductId(productId);
                    item.setQuantity(Integer.parseInt(quantityValue));

                    List<OrderItem> items = new ArrayList<>();
                    items.add(item);

                    Order order = new Order();
                    order.setCustomerId(customerId);
                    order.setPurchasedProducts(items);
                    order.setShippingAddress(shippingAddress);

                    return orderService.placeOrder(order)
                            .thenReturn("redirect:/orders");
                });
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
            ServerWebExchange exchange) {

        return exchange.getFormData()
                .flatMap(formData -> {
                    String status = formData.getFirst("status");

                    return orderService.updateOrderStatus(id, status)
                            .thenReturn("redirect:/orders");
                });
    }

    // Cancel an order
    @PostMapping("/cancel/{id}")
    public Mono<String> cancelOrder(@PathVariable String id) {
        return orderService.cancelOrder(id)
                .thenReturn("redirect:/orders");
    }
    
    @GetMapping("/history")
    public Mono<String> showOrderHistory(
            @RequestParam(required = false) String customerId,
            Model model) {

        Mono<List<Customer>> customers = customerService.getAllCustomers()
                .collectList();

        Flux<Order> orders;

        if (customerId != null && !customerId.isBlank()) {
            orders = orderService.getOrdersByCustomer(customerId);
        } else {
            orders = Flux.empty();
        }

        return Mono.zip(customers, orders.collectList())
                .doOnNext(data -> {
                    model.addAttribute("customers", data.getT1());
                    model.addAttribute("orders", data.getT2());
                    model.addAttribute("selectedCustomerId", customerId);
                })
                .thenReturn("order-history");
    }
}
