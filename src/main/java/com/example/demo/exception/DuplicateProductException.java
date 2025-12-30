package com.example.demo.exception;

/**
 * Exception thrown when attempting to create a duplicate product.
 */
public class DuplicateProductException extends RuntimeException {
    
    public DuplicateProductException(final String message) {
        super(message);
    }
}