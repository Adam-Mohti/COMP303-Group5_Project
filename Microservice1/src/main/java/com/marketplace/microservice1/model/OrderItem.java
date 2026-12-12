package com.marketplace.microservice1.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

/*
 * Eskim Trilles - 301434046
 * COMP303 - Sec.402 
 * Group 5 Final Project
 * Microservice1
 * December 15, 2026
 */


public class OrderItem {
	@NotBlank(message = "Product ID is required")
    private String productId;

    @Min(value = 1, message = "Quantity must be at least 1")
    private int quantity;
    
    private double unitPrice;

    //default constructor
    public OrderItem() {
    }

    //getter and setter methods
	public String getProductId() {
		return productId;
	}

	public void setProductId(String productId) {
		this.productId = productId;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}
    
	public double getUnitPrice() {
	    return unitPrice;
	}

	public void setUnitPrice(double unitPrice) {
	    this.unitPrice = unitPrice;
	}
}
