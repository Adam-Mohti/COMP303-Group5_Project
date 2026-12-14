package com.marketplace.microservice1.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.ui.Model;

/*
 * Eskim Trilles - 301434046
 * COMP303 - Sec.402 
 * Group 5 Final Project
 * Microservice1
 * December 15, 2026
 */

@Controller
public class HomeController {
	@GetMapping("/")
    public String home() {
        return "home";
    }

    @GetMapping("/home")
    public String homePage() {
        return "home";
    }

    @GetMapping("/login")
    public String login(ServerWebExchange exchange, Model model) {

        if (exchange.getRequest().getQueryParams().containsKey("error")) {
            model.addAttribute("errorMessage",
                    "Invalid username or password.");
        }

        if (exchange.getRequest().getQueryParams().containsKey("logout")) {
            model.addAttribute("logoutMessage",
                    "You have been logged out.");
        }

        return "login";
    }
}

