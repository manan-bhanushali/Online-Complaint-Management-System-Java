package com.enterprise.cms.exception;

/**
 * Thrown when inputs fail validation rules.
 */
public class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}
