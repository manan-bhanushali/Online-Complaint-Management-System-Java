package com.enterprise.cms.exception;

/**
 * Thrown when a complaint cannot be found.
 */
public class ComplaintNotFoundException extends Exception {
    public ComplaintNotFoundException(String message) {
        super(message);
    }
}
