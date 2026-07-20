package com.enterprise.cms.service;

import com.enterprise.cms.exception.InvalidInputException;
import com.enterprise.cms.exception.UserNotFoundException;
import com.enterprise.cms.model.User;
import com.enterprise.cms.model.UserRole;
import com.enterprise.cms.repository.UserRepository;
import com.enterprise.cms.utility.InputValidator;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.UUID;

/**
 * Service handling user account lifecycle, authentication, and security.
 */
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Registers a new user. Performs checks on duplicate emails and invalid input strings.
     */
    public synchronized User registerUser(String name, String email, String password, UserRole role)
            throws InvalidInputException {
        
        if (InputValidator.isBlank(name)) {
            throw new InvalidInputException("Name cannot be blank.");
        }
        if (!InputValidator.isValidEmail(email)) {
            throw new InvalidInputException("Invalid email format.");
        }
        if (!InputValidator.isValidPassword(password)) {
            throw new InvalidInputException("Password must be at least 6 characters long.");
        }
        if (role == null) {
            throw new InvalidInputException("Role must be specified.");
        }

        // Email uniqueness check
        if (userRepository.findByEmail(email) != null) {
            throw new InvalidInputException("A user with this email already exists.");
        }

        String userId = "USR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        String passwordHash = hashPassword(password);

        User newUser = new User(userId, name.trim(), email.trim().toLowerCase(), passwordHash, role);
        userRepository.save(newUser);

        return newUser;
    }

    /**
     * Authenticates a user email and password. Returns user object on success.
     */
    public synchronized User loginUser(String email, String password)
            throws UserNotFoundException, InvalidInputException {
        
        if (InputValidator.isBlank(email) || InputValidator.isBlank(password)) {
            throw new InvalidInputException("Email and password fields are required.");
        }

        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new UserNotFoundException("No user found with the email: " + email);
        }

        String computedHash = hashPassword(password);
        if (!user.getPasswordHash().equals(computedHash)) {
            throw new InvalidInputException("Incorrect password. Please try again.");
        }

        return user;
    }

    /**
     * Look up a user by their unique ID.
     */
    public User getUserById(String userId) throws UserNotFoundException {
        User user = userRepository.findById(userId);
        if (user == null) {
            throw new UserNotFoundException("User with ID " + userId + " does not exist.");
        }
        return user;
    }

    /**
     * Hashes password using SHA-256 algorithm.
     */
    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) {
                    hexString.append('0');
                }
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("CRITICAL: SHA-256 digest algorithm not available on this JVM.", e);
        }
    }
}
