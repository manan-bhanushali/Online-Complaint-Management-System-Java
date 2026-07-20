package com.enterprise.cms.model;

/**
 * Defines authentication and authorization access levels.
 */
public enum UserRole {
    CUSTOMER("Customer"),
    ADMINISTRATOR("Administrator");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
