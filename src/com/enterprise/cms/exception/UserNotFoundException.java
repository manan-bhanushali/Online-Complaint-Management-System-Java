package com.enterprise.cms.exception;

/**
 * Thrown when a user cannot be found in the database.
 */
public class UserNotFoundException extends Exception {
    public UserNotFoundException(String message) {
        super(message);
    }
}
