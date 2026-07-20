package com.enterprise.cms.repository;

import com.enterprise.cms.model.*;
import com.enterprise.cms.utility.FileManager;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Handles database operations for Complaints in data/complaints.csv.
 */
public class ComplaintRepository {
    private final String filePath;
    private final List<Complaint> cache;

    public ComplaintRepository(String filePath) {
        this.filePath = filePath;
        this.cache = new ArrayList<>();
        load();
    }

    /**
     * Loads complaints from the CSV file into memory.
     */
    public synchronized void load() {
        cache.clear();
        try {
            List<List<String>> records = FileManager.loadData(filePath);
            for (List<String> record : records) {
                if (record.size() < 13) continue; // Skip malformed rows
                
                Complaint complaint = new Complaint(
                        record.get(0), // ID
                        record.get(1), // UserId
                        record.get(2), // Title
                        record.get(3), // Description
                        ComplaintCategory.valueOf(record.get(4)), // Category
                        ComplaintPriority.valueOf(record.get(5)), // Priority
                        ComplaintStatus.valueOf(record.get(6)), // Status
                        LocalDateTime.parse(record.get(7)), // CreatedAt
                        LocalDateTime.parse(record.get(8)), // UpdatedAt
                        record.get(9), // AssignedAdminId
                        record.get(10), // ResolutionNote
                        record.get(11), // FeedbackNote
                        Integer.parseInt(record.get(12)) // Rating
                );
                cache.add(complaint);
            }
        } catch (IOException e) {
            System.err.println("[ERROR] Failed to load complaints repository data: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("[ERROR] Parsing error in complaints repository: " + e.getMessage());
        }
    }

    /**
     * Saves complaints from memory back to the CSV file.
     */
    public synchronized void saveAll() {
        List<List<String>> records = new ArrayList<>();
        for (Complaint c : cache) {
            List<String> record = new ArrayList<>();
            record.add(c.getComplaintId());
            record.add(c.getUserId());
            record.add(c.getTitle());
            record.add(c.getDescription());
            record.add(c.getCategory().name());
            record.add(c.getPriority().name());
            record.add(c.getStatus().name());
            record.add(c.getCreatedAt().toString());
            record.add(c.getUpdatedAt().toString());
            record.add(c.getAssignedAdminId() == null ? "" : c.getAssignedAdminId());
            record.add(c.getResolutionNote() == null ? "" : c.getResolutionNote());
            record.add(c.getFeedbackNote() == null ? "" : c.getFeedbackNote());
            record.add(String.valueOf(c.getRating()));
            records.add(record);
        }
        try {
            FileManager.saveData(filePath, records);
        } catch (IOException e) {
            System.err.println("[ERROR] Failed to save complaints repository data: " + e.getMessage());
        }
    }

    /**
     * Finds a complaint by ID.
     */
    public synchronized Complaint findById(String complaintId) {
        if (complaintId == null) return null;
        for (Complaint c : cache) {
            if (c.getComplaintId().equalsIgnoreCase(complaintId.trim())) {
                return c;
            }
        }
        return null;
    }

    /**
     * Finds all complaints submitted by a specific user.
     */
    public synchronized List<Complaint> findByUserId(String userId) {
        if (userId == null) return new ArrayList<>();
        return cache.stream()
                .filter(c -> c.getUserId().equals(userId))
                .collect(Collectors.toList());
    }

    /**
     * Saves a new complaint or updates an existing one, triggering a file write.
     */
    public synchronized void save(Complaint complaint) {
        Complaint existing = findById(complaint.getComplaintId());
        if (existing != null) {
            cache.remove(existing);
        }
        cache.add(complaint);
        saveAll();
    }

    /**
     * Returns a read-only list of all complaints.
     */
    public synchronized List<Complaint> findAll() {
        return new ArrayList<>(cache);
    }
}
