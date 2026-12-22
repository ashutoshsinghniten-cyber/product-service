package com.acme.product.exception;

public class InvalidSearchPatternException extends RuntimeException {

    public InvalidSearchPatternException(String message) {
        super(message);
    }
}
