package com.marketplace.microservice1.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.marketplace.microservice1.model.Customer;
import com.marketplace.microservice1.service.CustomerService;

import reactor.core.publisher.Mono;

/*
 * Eskim Trilles - 301434046
 * COMP303 - Sec.402 
 * Group 5 Final Project
 * Microservice1
 * December 15, 2026
 */

@Controller
@RequestMapping("/customers")
public class CustomerPageController {
	private final CustomerService customerService;

    public CustomerPageController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // Display all customers
    @GetMapping
    public Mono<String> getAllCustomers(Model model) {

        return customerService.getAllCustomers()
                .collectList()
                .doOnNext(customers -> model.addAttribute("customers", customers))
                .thenReturn("customers");
    }

    // Display the registration form
    @GetMapping("/add")
    public String showAddCustomerForm(Model model) {

        model.addAttribute("customer", new Customer());

        return "add-customer";
    }

    // Save a new customer
    @PostMapping("/save")
    public Mono<String> saveCustomer(@ModelAttribute Customer customer) {

        return customerService.addCustomer(customer)
                .thenReturn("redirect:/customers");
    }

    // Display customer details
    @GetMapping("/view/{id}")
    public Mono<String> viewCustomer(@PathVariable String id, Model model) {

        return customerService.getCustomerById(id)
                .map(customer -> {
                    model.addAttribute("customer", customer);
                    return "customer-details";
                })
                .defaultIfEmpty("redirect:/customers");
    }

    // Display the edit customer form
    @GetMapping("/edit/{id}")
    public Mono<String> showEditCustomerForm(@PathVariable String id, Model model) {

        return customerService.getCustomerById(id)
                .map(customer -> {
                    model.addAttribute("customer", customer);
                    return "edit-customer";
                })
                .defaultIfEmpty("redirect:/customers");
    }

    // Update customer information
    @PostMapping("/update/{id}")
    public Mono<String> updateCustomer(@PathVariable String id,
                                       @ModelAttribute Customer customer) {

        return customerService.updateCustomer(id, customer)
                .thenReturn("redirect:/customers");
    }

    // Delete a customer
    @GetMapping("/delete/{id}")
    public Mono<String> deleteCustomer(@PathVariable String id) {

        return customerService.deleteCustomer(id)
                .thenReturn("redirect:/customers");
    }

}
