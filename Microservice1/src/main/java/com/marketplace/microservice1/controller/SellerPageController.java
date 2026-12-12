package com.marketplace.microservice1.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.marketplace.microservice1.model.Seller;
import com.marketplace.microservice1.service.SellerService;

import reactor.core.publisher.Mono;

/*
 * Eskim Trilles - 301434046
 * COMP303 - Sec.402 
 * Group 5 Final Project
 * Microservice1
 * December 15, 2026
 */

@Controller
@RequestMapping("/sellers")
public class SellerPageController {
	
	private final SellerService sellerService;

    public SellerPageController(SellerService sellerService) {
        this.sellerService = sellerService;
    }

    // Display all sellers
    @GetMapping
    public Mono<String> getAllSellers(Model model) {

        return sellerService.getAllSellers()
                .collectList()
                .doOnNext(sellers -> model.addAttribute("sellers", sellers))
                .thenReturn("sellers");
    }

    // Display the add seller form
    @GetMapping("/add")
    public String showAddSellerForm(Model model) {

        model.addAttribute("seller", new Seller());

        return "add-seller";
    }

    // Save a new seller
    @PostMapping("/save")
    public Mono<String> saveSeller(@ModelAttribute Seller seller) {

        return sellerService.addSeller(seller)
                .thenReturn("redirect:/sellers");
    }

    // Display seller details
    @GetMapping("/view/{id}")
    public Mono<String> viewSeller(@PathVariable String id, Model model) {

        return sellerService.getSellerById(id)
                .map(seller -> {
                    model.addAttribute("seller", seller);
                    return "seller-details";
                })
                .defaultIfEmpty("redirect:/sellers");
    }

    // Display the edit seller form
    @GetMapping("/edit/{id}")
    public Mono<String> showEditSellerForm(@PathVariable String id, Model model) {

        return sellerService.getSellerById(id)
                .map(seller -> {
                    model.addAttribute("seller", seller);
                    return "edit-seller";
                })
                .defaultIfEmpty("redirect:/sellers");
    }

    // Update seller information
    @PostMapping("/update/{id}")
    public Mono<String> updateSeller(@PathVariable String id,
                                     @ModelAttribute Seller seller) {

        return sellerService.updateSeller(id, seller)
                .thenReturn("redirect:/sellers");
    }

    // Delete a seller
    @GetMapping("/delete/{id}")
    public Mono<String> deleteSeller(@PathVariable String id) {

        return sellerService.deleteSeller(id)
                .thenReturn("redirect:/sellers");
    }
}
