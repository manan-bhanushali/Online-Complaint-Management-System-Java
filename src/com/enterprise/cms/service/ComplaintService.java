package com.enterprise.cms.service;

import com.enterprise.cms.exception.ComplaintNotFoundException;
import com.enterprise.cms.exception.InvalidInputException;
import com.enterprise.cms.exception.UnauthorizedException;
import com.enterprise.cms.model.*;
import com.enterprise.cms.repository.ComplaintRepository;
import com.enterprise.cms.utility.InputValidator;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

/**
 * Service orchestrating Complaint workflows, ticket lifecycle transitions, and search capabilities.
 */
public class ComplaintService {
    private final ComplaintRepository complaintRepository;
    private final Random random = new Random();

    public ComplaintService(ComplaintRepository complaintRepository) {
        this.complaintRepository = complaintRepository;
    }

    /**
     * Submits a new customer complaint. Automatically generates a structured ID.
     */
    public synchronized Complaint submitComplaint(String userId, String title, String description,
                                                 ComplaintCategory category, ComplaintPriority priority)
            throws InvalidInputException {
        
        if (InputValidator.isBlank(userId)) {
            throw new InvalidInputException("User ID is required.");
        }
        if (InputValidator.isBlank(title)) {
            throw new InvalidInputException("Complaint title cannot be blank.");
        }
        if (InputValidator.isBlank(description)) {
            throw new InvalidInputException("Complaint description cannot be blank.");
        }
        if (category == null) {
            category = ComplaintCategory.OTHER;
        }
        if (priority == null) {
            priority = ComplaintPriority.MEDIUM;
        }

        String complaintId = generateComplaintId();
        LocalDateTime now = LocalDateTime.now();

        Complaint complaint = new Complaint(
                complaintId,
                userId,
                title.trim(),
                description.trim(),
                category,
                priority,
                ComplaintStatus.OPEN,
                now,
                now,
                "", // Unassigned admin
                "", // No resolution yet
                "", // No feedback yet
                0   // Unrated
        );

        complaintRepository.save(complaint);
        return complaint;
    }

    /**
     * Assigns an administrator to manage the complaint. Updates status to ASSIGNED.
     */
    public synchronized void assignComplaint(String complaintId, String adminId)
            throws ComplaintNotFoundException, InvalidInputException {
        
        if (InputValidator.isBlank(adminId)) {
            throw new InvalidInputException("Admin ID cannot be blank.");
        }

        Complaint complaint = complaintRepository.findById(complaintId);
        if (complaint == null) {
            throw new ComplaintNotFoundException("Complaint ID " + complaintId + " not found.");
        }

        // Validate state transition
        if (complaint.getStatus() == ComplaintStatus.CLOSED || complaint.getStatus() == ComplaintStatus.REJECTED) {
            throw new InvalidInputException("Cannot assign a ticket that is already Closed or Rejected.");
        }

        complaint.setAssignedAdminId(adminId);
        complaint.setStatus(ComplaintStatus.ASSIGNED);
        complaint.setUpdatedAt(LocalDateTime.now());
        complaintRepository.save(complaint);
    }

    /**
     * Updates complaint status. Restricts based on valid lifecycle paths.
     */
    public synchronized void updateStatus(String complaintId, String adminId, ComplaintStatus newStatus)
            throws ComplaintNotFoundException, InvalidInputException, UnauthorizedException {
        
        Complaint complaint = complaintRepository.findById(complaintId);
        if (complaint == null) {
            throw new ComplaintNotFoundException("Complaint ID " + complaintId + " not found.");
        }

        // Check if admin is the one assigned or if the ticket was unassigned
        if (!complaint.getAssignedAdminId().isEmpty() && !complaint.getAssignedAdminId().equals(adminId)) {
            throw new UnauthorizedException("You are not authorized to update status for a ticket assigned to another administrator.");
        }

        // Handle states
        ComplaintStatus current = complaint.getStatus();
        if (current == ComplaintStatus.CLOSED) {
            throw new InvalidInputException("Cannot modify status. This complaint has already been Closed.");
        }

        if (newStatus == ComplaintStatus.CLOSED && current != ComplaintStatus.RESOLVED) {
            throw new InvalidInputException("A ticket can only be Closed after it has been marked as Resolved.");
        }

        complaint.setStatus(newStatus);
        complaint.setUpdatedAt(LocalDateTime.now());
        complaintRepository.save(complaint);
    }

    /**
     * Resolves a complaint, appending a resolution note. Status is updated to RESOLVED.
     */
    public synchronized void resolveComplaint(String complaintId, String adminId, String resolutionNote)
            throws ComplaintNotFoundException, InvalidInputException, UnauthorizedException {
        
        if (InputValidator.isBlank(resolutionNote)) {
            throw new InvalidInputException("Resolution note cannot be blank.");
        }

        Complaint complaint = complaintRepository.findById(complaintId);
        if (complaint == null) {
            throw new ComplaintNotFoundException("Complaint ID " + complaintId + " not found.");
        }

        // Validation checks
        if (!complaint.getAssignedAdminId().isEmpty() && !complaint.getAssignedAdminId().equals(adminId)) {
            throw new UnauthorizedException("You are not authorized to resolve a ticket assigned to another administrator.");
        }

        if (complaint.getStatus() == ComplaintStatus.CLOSED || complaint.getStatus() == ComplaintStatus.REJECTED) {
            throw new InvalidInputException("Cannot resolve a ticket that is already Closed or Rejected.");
        }

        complaint.setResolutionNote(resolutionNote.trim());
        complaint.setStatus(ComplaintStatus.RESOLVED);
        // Automatically make sure the resolving admin is set
        if (complaint.getAssignedAdminId().isEmpty()) {
            complaint.setAssignedAdminId(adminId);
        }
        complaint.setUpdatedAt(LocalDateTime.now());
        complaintRepository.save(complaint);
    }

    /**
     * Closes a resolved complaint, applying user rating and feedback.
     */
    public synchronized void closeComplaint(String complaintId, String userId, String feedbackNote, int rating)
            throws ComplaintNotFoundException, InvalidInputException, UnauthorizedException {
        
        Complaint complaint = complaintRepository.findById(complaintId);
        if (complaint == null) {
            throw new ComplaintNotFoundException("Complaint ID " + complaintId + " not found.");
        }

        if (!complaint.getUserId().equals(userId)) {
            throw new UnauthorizedException("Only the customer who submitted the complaint can mark it as Closed.");
        }

        if (complaint.getStatus() != ComplaintStatus.RESOLVED) {
            throw new InvalidInputException("Complaint must be marked as RESOLVED before closing. Current status: " + complaint.getStatus());
        }

        if (rating < 1 || rating > 5) {
            throw new InvalidInputException("Satisfaction rating must be an integer between 1 and 5.");
        }

        complaint.setFeedbackNote(feedbackNote == null ? "" : feedbackNote.trim());
        complaint.setRating(rating);
        complaint.setStatus(ComplaintStatus.CLOSED);
        complaint.setUpdatedAt(LocalDateTime.now());
        complaintRepository.save(complaint);
    }

    /**
     * Admin reject action.
     */
    public synchronized void rejectComplaint(String complaintId, String adminId, String rejectionReason)
            throws ComplaintNotFoundException, InvalidInputException, UnauthorizedException {
        
        if (InputValidator.isBlank(rejectionReason)) {
            throw new InvalidInputException("Rejection reason is required.");
        }

        Complaint complaint = complaintRepository.findById(complaintId);
        if (complaint == null) {
            throw new ComplaintNotFoundException("Complaint ID " + complaintId + " not found.");
        }

        if (!complaint.getAssignedAdminId().isEmpty() && !complaint.getAssignedAdminId().equals(adminId)) {
            throw new UnauthorizedException("You are not authorized to reject a ticket assigned to another administrator.");
        }

        if (complaint.getStatus() == ComplaintStatus.CLOSED) {
            throw new InvalidInputException("Cannot reject a ticket that has already been Closed.");
        }

        complaint.setResolutionNote("REJECTED: " + rejectionReason.trim());
        complaint.setStatus(ComplaintStatus.REJECTED);
        if (complaint.getAssignedAdminId().isEmpty()) {
            complaint.setAssignedAdminId(adminId);
        }
        complaint.setUpdatedAt(LocalDateTime.now());
        complaintRepository.save(complaint);
    }

    /**
     * Gets all complaints in the database.
     */
    public List<Complaint> getAllComplaints() {
        return complaintRepository.findAll();
    }

    /**
     * Gets all complaints for a customer.
     */
    public List<Complaint> getComplaintsForUser(String userId) {
        return complaintRepository.findByUserId(userId);
    }

    /**
     * Look up ticket by ID.
     */
    public Complaint getComplaintById(String complaintId) throws ComplaintNotFoundException {
        Complaint complaint = complaintRepository.findById(complaintId);
        if (complaint == null) {
            throw new ComplaintNotFoundException("Complaint ID " + complaintId + " does not exist.");
        }
        return complaint;
    }

    /**
     * Search and Filter Complaints dynamically.
     */
    public List<Complaint> filterComplaints(String userId, ComplaintStatus status,
                                           ComplaintCategory category, ComplaintPriority priority) {
        return complaintRepository.findAll().stream()
                .filter(c -> userId == null || c.getUserId().equals(userId))
                .filter(c -> status == null || c.getStatus() == status)
                .filter(c -> category == null || c.getCategory() == category)
                .filter(c -> priority == null || c.getPriority() == priority)
                .collect(Collectors.toList());
    }

    /**
     * Generates a unique tracking ID using format CMP-YYYYMMDD-XXXX.
     */
    private String generateComplaintId() {
        String dateStr = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        int randVal = random.nextInt(9000) + 1000; // 1000 to 9999
        return "CMP-" + dateStr + "-" + randVal;
    }
}
