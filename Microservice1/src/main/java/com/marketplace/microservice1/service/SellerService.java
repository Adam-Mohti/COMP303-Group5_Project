package com.marketplace.microservice1.service;

import org.springframework.stereotype.Service;

import com.marketplace.microservice1.model.Seller;
import com.marketplace.microservice1.repository.SellerRepository;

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
public class SellerService {
	private final SellerRepository sellerRepository;

    public SellerService(SellerRepository sellerRepository) {
        this.sellerRepository = sellerRepository;
    }

    // Get all sellers
    public Flux<Seller> getAllSellers() {
        return sellerRepository.findAll();
    }

    // Get seller by ID
    public Mono<Seller> getSellerById(String id) {
        return sellerRepository.findById(id);
    }

    // Add a new seller
    public Mono<Seller> addSeller(Seller seller) {
        return sellerRepository.save(seller)
        		.doOnSuccess(savedSeller ->
                System.out.println("SELLER SAVED: " + savedSeller.getSellerName()));
    }

    // Update an existing seller
    public Mono<Seller> updateSeller(String id, Seller seller) {
        return sellerRepository.findById(id)
                .flatMap(existingSeller -> {
                    existingSeller.setSellerName(seller.getSellerName());
                    existingSeller.setBusinessName(seller.getBusinessName());
                    existingSeller.setEmail(seller.getEmail());
                    existingSeller.setPhone(seller.getPhone());
                    existingSeller.setBusinessAddress(seller.getBusinessAddress());
                    existingSeller.setRegistrationDate(seller.getRegistrationDate());
                    existingSeller.setStatus(seller.getStatus());

                    return sellerRepository.save(existingSeller);
                });
    }

    // Delete seller
    public Mono<Void> deleteSeller(String id) {
        return sellerRepository.deleteById(id);
    }
}
