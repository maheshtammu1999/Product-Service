package com.example.demo.exception;

/**
 * Exception thrown when a product is not found.
 */
public class ProductNotFoundException extends RuntimeException {
    
    public ProductNotFoundException(final String message) {
        super(message);
    }
}