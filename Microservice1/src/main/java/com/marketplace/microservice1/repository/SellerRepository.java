package com.marketplace.microservice1.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;

import com.marketplace.microservice1.model.Seller;

/*
 * Eskim Trilles - 301434046
 * COMP303 - Sec.402 
 * Group 5 Final Project
 * Microservice1
 * December 15, 2026
 */

public interface SellerRepository extends ReactiveMongoRepository<Seller, String> {

}
