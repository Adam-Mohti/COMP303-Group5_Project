package com.marketplace.microservice1;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.core.userdetails.MapReactiveUserDetailsService;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;

import com.marketplace.microservice1.repository.AppUserRepository;

import org.springframework.security.config.web.server.ServerHttpSecurity;

/*
 * Eskim Trilles - 301434046
 * COMP303 - Sec.402 
 * Group 5 Final Project
 * Microservice1
 * December 15, 2026
 */

@Configuration
@EnableWebFluxSecurity
public class WebSecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public ReactiveUserDetailsService userDetailsService(AppUserRepository userRepository) {

        return username -> userRepository.findAll()
        		.filter(user -> user.getUsername().equals(username))
        		.next()
                .map(user -> User.withUsername(user.getUsername())
                        .password(user.getPassword())
                        .roles("USER")
                        .build());
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {

        return http
                .csrf(csrf -> csrf.disable())

                .authorizeExchange(exchange -> exchange
                        .pathMatchers("/", "/home", "/login", "/register").permitAll()
                        .anyExchange().authenticated()
                )

                .formLogin(form -> form
                        .loginPage("/login")

                        // Redirect after successful login
                        .authenticationSuccessHandler((webFilterExchange, authentication) -> {
                            var response = webFilterExchange.getExchange().getResponse();

                            response.setStatusCode(
                                    org.springframework.http.HttpStatus.SEE_OTHER);

                            response.getHeaders().setLocation(
                                    java.net.URI.create("/home"));

                            return response.setComplete();
                        })

                        // Redirect after incorrect username or password
                        .authenticationFailureHandler((webFilterExchange, exception) -> {
                            var response = webFilterExchange.getExchange().getResponse();

                            response.setStatusCode(
                                    org.springframework.http.HttpStatus.SEE_OTHER);

                            response.getHeaders().setLocation(
                                    java.net.URI.create("/login?error"));

                            return response.setComplete();
                        })
                )

                .logout(logout -> logout
                        .logoutSuccessHandler((webFilterExchange, authentication) -> {
                            var response = webFilterExchange.getExchange().getResponse();

                            response.setStatusCode(
                                    org.springframework.http.HttpStatus.SEE_OTHER);

                            response.getHeaders().setLocation(
                                    java.net.URI.create("/login?logout"));

                            return response.setComplete();
                        })
                )

                .httpBasic(Customizer.withDefaults())

                .build();
    }
}
