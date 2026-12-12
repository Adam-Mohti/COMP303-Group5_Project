package com.marketplace.microservice1.model;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/*
 * Eskim Trilles - 301434046
 * COMP303 - Sec.402 
 * Group 5 Final Project
 * Microservice1
 * December 15, 2026
 */

@Data
@Builder
@AllArgsConstructor
@Document(collection = "orders")
public class Order {
	//properties
	@Id
    private String id;

    @NotBlank(message = "Customer ID is required")
    private String customerId;

    @NotEmpty(message = "An order must contain at least one product")
    @Valid
    private List<OrderItem> purchasedProducts;

    @NotNull(message = "Total amount is required")
    @DecimalMin(value = "0.00", message = "Total cannot be negative")
    private double totalAmount;

    @NotNull(message = "Order date is required")
    private LocalDateTime orderDate;

    @NotBlank(message = "Shipping address is required")
    private String shippingAddress;

    @NotBlank(message = "Order status is required")
    @Pattern(regexp = "Placed|Processing|Shipped|Delivered|Cancelled",
             message = "Invalid order status")
    private String status;

    //default constructor
	public Order() {
		super();
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getCustomerId() {
		return customerId;
	}

	public void setCustomerId(String customerId) {
		this.customerId = customerId;
	}

	public List<OrderItem> getPurchasedProducts() {
		return purchasedProducts;
	}

	public void setPurchasedProducts(List<OrderItem> purchasedProducts) {
		this.purchasedProducts = purchasedProducts;
	}

	public double getTotalAmount() {
		return totalAmount;
	}

	public void setTotalAmount(double totalAmount) {
		this.totalAmount = totalAmount;
	}

	public LocalDateTime getOrderDate() {
		return orderDate;
	}

	public void setOrderDate(LocalDateTime orderDate) {
		this.orderDate = orderDate;
	}

	public String getShippingAddress() {
		return shippingAddress;
	}

	public void setShippingAddress(String shippingAddress) {
		this.shippingAddress = shippingAddress;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}
}
