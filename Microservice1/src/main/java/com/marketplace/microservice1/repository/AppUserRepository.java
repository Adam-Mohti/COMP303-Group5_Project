package com.marketplace.microservice1.repository;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;

import com.marketplace.microservice1.model.AppUser;

public interface AppUserRepository extends ReactiveMongoRepository<AppUser, String>{

}
