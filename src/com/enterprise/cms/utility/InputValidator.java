package com.enterprise.cms.utility;

import java.util.regex.Pattern;

/**
 * Validates system inputs such as emails, passwords, and name inputs.
 */
public class InputValidator {
    // Standard email matching regex pattern
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$"
    );

    /**
     * Validates whether the email format is correct.
     */
    public static boolean isValidEmail(String email) {
        if (email == null) return false;
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Validates that password is at least 6 characters.
     */
    public static boolean isValidPassword(String password) {
        if (password == null) return false;
        return password.trim().length() >= 6;
    }

    /**
     * Checks if a string is null or whitespace-only.
     */
    public static boolean isBlank(String input) {
        return input == null || input.trim().isEmpty();
    }
}
