package com.marketplace.microservice1.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ServerWebExchange;

import com.marketplace.microservice1.model.AppUser;
import com.marketplace.microservice1.service.AppUserService;

import reactor.core.publisher.Mono;

/*
 * Eskim Trilles - 301434046
 * COMP303 - Sec.402 
 * Group 5 Final Project
 * Microservice1
 * December 15, 2026
 */

@Controller
public class RegistrationController {
	private final AppUserService appUserService;

    public RegistrationController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    @GetMapping("/register")
    public String showRegistrationPage() {
        return "register";
    }

    @PostMapping("/register")
    public Mono<String> registerUser(ServerWebExchange exchange, Model model) {

        return exchange.getFormData()
                .flatMap(formData -> {

                    String username = formData.getFirst("username");
                    String password = formData.getFirst("password");
                    String confirmPassword = formData.getFirst("confirmPassword");

                    // Check if passwords match
                    if (!password.equals(confirmPassword)) {
                        model.addAttribute("error", "Passwords do not match.");
                        return Mono.just("register");
                    }

                    AppUser user = new AppUser();
                    user.setUsername(username);
                    user.setPassword(password);

                    return appUserService.registerUser(user)
                            .thenReturn("redirect:/login?registered");
                })
                .onErrorResume(error -> {
                    model.addAttribute("error",
                            "Registration failed. Username may already exist.");
                    return Mono.just("register");
                });
    }

}
