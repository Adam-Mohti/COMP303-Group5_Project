package com.marketplace.microservice1.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.marketplace.microservice1.model.AppUser;
import com.marketplace.microservice1.repository.AppUserRepository;

import reactor.core.publisher.Mono;

/*
 * Eskim Trilles - 301434046
 * COMP303 - Sec.402 
 * Group 5 Final Project
 * Microservice1
 * December 15, 2026
 */

@Service
public class AppUserService {
	private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AppUserService(AppUserRepository userRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Mono<AppUser> registerUser(AppUser user) {
        return userRepository.findAll()
                .filter(existingUser -> existingUser.getUsername()
                        .equals(user.getUsername()))
                .hasElements()
                .flatMap(exists -> {
                    if (exists) {
                        return Mono.error(new RuntimeException("Username already exists"));
                    }

                    user.setPassword(passwordEncoder.encode(user.getPassword()));
                    return userRepository.save(user);
                })
                .doOnSuccess(savedUser ->
                System.out.println("USER SAVED: " + savedUser.getUsername()));
    }
}
