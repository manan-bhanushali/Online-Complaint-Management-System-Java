package com.enterprise.cms.model;

/**
 * Defines the operational categories for ticket routing.
 */
public enum ComplaintCategory {
    TECHNICAL("Technical Support"),
    BILLING("Billing & Accounts"),
    SERVICE("Service Degradation"),
    PRODUCT("Product Defect"),
    INFRASTRUCTURE("Infrastructure Facilities"),
    OTHER("Unclassified / Other");

    private final String displayName;

    ComplaintCategory(String displayName) {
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
