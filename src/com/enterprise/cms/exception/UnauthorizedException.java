package com.enterprise.cms.exception;

/**
 * Thrown when an operations request violates authorization roles.
 */
public class UnauthorizedException extends Exception {
    public UnauthorizedException(String message) {
        super(message);
    }
}
