package com.enterprise.cms.repository;

import com.enterprise.cms.model.User;
import com.enterprise.cms.model.UserRole;
import com.enterprise.cms.utility.FileManager;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles persistence and CRUD operations for Users in data/users.csv.
 */
public class UserRepository {
    private final String filePath;
    private final List<User> cache;

    public UserRepository(String filePath) {
        this.filePath = filePath;
        this.cache = new ArrayList<>();
        load();
    }

    /**
     * Loads user data from the CSV file into memory.
     */
    public synchronized void load() {
        cache.clear();
        try {
            List<List<String>> records = FileManager.loadData(filePath);
            for (List<String> record : records) {
                if (record.size() < 5) continue; // Skip malformed rows
                User user = new User(
                        record.get(0), // ID
                        record.get(1), // Name
                        record.get(2), // Email
                        record.get(3), // PasswordHash
                        UserRole.valueOf(record.get(4)) // Role
                );
                cache.add(user);
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Failed to load user repository data: " + e.getMessage());
        }
    }

    /**
     * Saves user data from memory back to the CSV file.
     */
    public synchronized void saveAll() {
        List<List<String>> records = new ArrayList<>();
        for (User user : cache) {
            List<String> record = new ArrayList<>();
            record.add(user.getId());
            record.add(user.getName());
            record.add(user.getEmail());
            record.add(user.getPasswordHash());
            record.add(user.getRole().name());
            records.add(record);
        }
        try {
            FileManager.saveData(filePath, records);
        } catch (IOException e) {
            System.err.println("[ERROR] Failed to save user repository data: " + e.getMessage());
        }
    }

    /**
     * Finds a user by their email (case-insensitive).
     */
    public synchronized User findByEmail(String email) {
        if (email == null) return null;
        for (User u : cache) {
            if (u.getEmail().equalsIgnoreCase(email.trim())) {
                return u;
            }
        }
        return null;
    }

    /**
     * Finds a user by their ID.
     */
    public synchronized User findById(String id) {
        if (id == null) return null;
        for (User u : cache) {
            if (u.getId().equals(id)) {
                return u;
            }
        }
        return null;
    }

    /**
     * Saves a new user or updates an existing one, triggering a file write.
     */
    public synchronized void save(User user) {
        User existing = findById(user.getId());
        if (existing != null) {
            cache.remove(existing);
        }
        cache.add(user);
        saveAll();
    }

    /**
     * Returns a list of all administrators.
     */
    public synchronized List<User> findAllAdmins() {
        List<User> admins = new ArrayList<>();
        for (User u : cache) {
            if (u.getRole() == UserRole.ADMINISTRATOR) {
                admins.add(u);
            }
        }
        return admins;
    }

    /**
     * Returns all registered users (read-only list).
     */
    public synchronized List<User> findAll() {
        return new ArrayList<>(cache);
    }
}
