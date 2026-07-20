package com.enterprise.cms;

import com.enterprise.cms.exception.*;
import com.enterprise.cms.model.*;
import com.enterprise.cms.repository.ComplaintRepository;
import com.enterprise.cms.repository.UserRepository;
import com.enterprise.cms.service.ComplaintService;
import com.enterprise.cms.service.UserService;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Automates system verification tests checking business logic,
 * validation constraints, and file persistence.
 */
public class SystemTest {
    private static final String TEST_DIR = "data_test";
    private static final String USERS_TEST_FILE = TEST_DIR + File.separator + "users_test.csv";
    private static final String COMPLAINTS_TEST_FILE = TEST_DIR + File.separator + "complaints_test.csv";

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println(" RUNNING SYSTEM INTEGRATION & VERIFICATION TESTS ");
        System.out.println("==================================================");

        setupTestEnvironment();

        UserRepository userRepository = new UserRepository(USERS_TEST_FILE);
        ComplaintRepository complaintRepository = new ComplaintRepository(COMPLAINTS_TEST_FILE);
        UserService userService = new UserService(userRepository);
        ComplaintService complaintService = new ComplaintService(complaintRepository);

        int passed = 0;
        int total = 0;

        // Test 1: User Registration
        total++;
        try {
            User customer = userService.registerUser("Test Customer", "test@cms.com", "testpassword", UserRole.CUSTOMER);
            assertNotNull(customer, "User registration should return a non-null object.");
            assertEquals("test@cms.com", customer.getEmail(), "Registered email should match input.");
            System.out.println("[PASS] Test 1: Successful User Registration");
            passed++;
        } catch (Exception e) {
            System.err.println("[FAIL] Test 1: User Registration failed. Message: " + e.getMessage());
        }

        // Test 2: Duplicate Registration Prevention
        total++;
        try {
            userService.registerUser("Another Name", "test@cms.com", "anotherpass", UserRole.CUSTOMER);
            System.err.println("[FAIL] Test 2: Allowed duplicate email registration!");
        } catch (InvalidInputException e) {
            System.out.println("[PASS] Test 2: Prevented Duplicate Email Registration");
            passed++;
        }

        // Test 3: Invalid Email Pattern Validation
        total++;
        try {
            userService.registerUser("Bad Email", "invalid-email-format", "password", UserRole.CUSTOMER);
            System.err.println("[FAIL] Test 3: Allowed invalid email registration!");
        } catch (InvalidInputException e) {
            System.out.println("[PASS] Test 3: Successfully caught invalid email syntax");
            passed++;
        }

        // Test 4: Successful User Login
        total++;
        try {
            User loggedIn = userService.loginUser("test@cms.com", "testpassword");
            assertNotNull(loggedIn, "Login should return user object.");
            assertEquals(UserRole.CUSTOMER, loggedIn.getRole(), "User role should be CUSTOMER.");
            System.out.println("[PASS] Test 4: Successful Authentication & Role check");
            passed++;
        } catch (Exception e) {
            System.err.println("[FAIL] Test 4: Login failed. Message: " + e.getMessage());
        }

        // Test 5: Wrong Password Authentication Failure
        total++;
        try {
            userService.loginUser("test@cms.com", "wrongpassword");
            System.err.println("[FAIL] Test 5: Logged in with incorrect password!");
        } catch (UserNotFoundException e) {
            System.err.println("[FAIL] Test 5: Expected password error but user not found!");
        } catch (InvalidInputException e) {
            System.out.println("[PASS] Test 5: Handled bad credentials failure");
            passed++;
        }

        // Test 6: Complaint Lodging & ID Assignment
        total++;
        Complaint complaint = null;
        try {
            complaint = complaintService.submitComplaint(
                    "USR-TEST",
                    "Slow Server Connection",
                    "The backend server response times exceed 10 seconds under load.",
                    ComplaintCategory.TECHNICAL,
                    ComplaintPriority.HIGH
            );
            assertNotNull(complaint, "Submission should return a valid Complaint object.");
            assertNotNull(complaint.getComplaintId(), "Complaint ID must be generated.");
            assertTrue(complaint.getComplaintId().startsWith("CMP-"), "ID must start with CMP-");
            assertEquals(ComplaintStatus.OPEN, complaint.getStatus(), "Initial status must be OPEN.");
            System.out.println("[PASS] Test 6: Ticket lodging & tracking ID generation");
            passed++;
        } catch (Exception e) {
            System.err.println("[FAIL] Test 6: Complaint submission failed. Message: " + e.getMessage());
        }

        // Test 7: Admin Claiming & Status Updates
        total++;
        try {
            if (complaint != null) {
                complaintService.assignComplaint(complaint.getComplaintId(), "ADM-WORKER");
                complaintService.updateStatus(complaint.getComplaintId(), "ADM-WORKER", ComplaintStatus.IN_PROGRESS);
                Complaint updated = complaintService.getComplaintById(complaint.getComplaintId());
                assertEquals("ADM-WORKER", updated.getAssignedAdminId(), "Assigned Admin mismatch.");
                assertEquals(ComplaintStatus.IN_PROGRESS, updated.getStatus(), "Status should be IN_PROGRESS.");
                System.out.println("[PASS] Test 7: Ticket workflow claim & IN_PROGRESS update");
                passed++;
            } else {
                System.err.println("[FAIL] Test 7: Skipped due to submission failure.");
            }
        } catch (Exception e) {
            System.err.println("[FAIL] Test 7: Ticket claiming failed: " + e.getMessage());
        }

        // Test 8: Ticket Resolution & Integrity Constraints
        total++;
        try {
            if (complaint != null) {
                complaintService.resolveComplaint(complaint.getComplaintId(), "ADM-WORKER", "Fixed network buffer size.");
                Complaint resolved = complaintService.getComplaintById(complaint.getComplaintId());
                assertEquals(ComplaintStatus.RESOLVED, resolved.getStatus(), "Status must be RESOLVED.");
                assertEquals("Fixed network buffer size.", resolved.getResolutionNote(), "Resolution mismatch.");
                System.out.println("[PASS] Test 8: Resolution logic and status update");
                passed++;
            } else {
                System.err.println("[FAIL] Test 8: Skipped.");
            }
        } catch (Exception e) {
            System.err.println("[FAIL] Test 8: Ticket resolution failed: " + e.getMessage());
        }

        // Test 9: Resolution Authorization Lock (Security Check)
        total++;
        try {
            if (complaint != null) {
                // Try resolving ticket assigned to ADM-WORKER using a different admin: ADM-THIEF
                complaintService.resolveComplaint(complaint.getComplaintId(), "ADM-THIEF", "Hijacking resolution.");
                System.err.println("[FAIL] Test 9: Security breach! Unauthorized admin was allowed to resolve ticket.");
            } else {
                System.err.println("[FAIL] Test 9: Skipped.");
            }
        } catch (UnauthorizedException e) {
            System.out.println("[PASS] Test 9: Locked out unauthorized admin edit successfully");
            passed++;
        } catch (Exception e) {
            System.err.println("[FAIL] Test 9: Unexpected error: " + e.getMessage());
        }

        // Test 10: Customer Closure, Feedback, and Ratings
        total++;
        try {
            if (complaint != null) {
                complaintService.closeComplaint(complaint.getComplaintId(), "USR-TEST", "Superb speed!", 5);
                Complaint closed = complaintService.getComplaintById(complaint.getComplaintId());
                assertEquals(ComplaintStatus.CLOSED, closed.getStatus(), "Status must be CLOSED.");
                assertEquals(5, closed.getRating(), "Rating should be 5.");
                assertEquals("Superb speed!", closed.getFeedbackNote(), "Feedback note mismatch.");
                System.out.println("[PASS] Test 10: Customer satisfaction logging & closure");
                passed++;
            } else {
                System.err.println("[FAIL] Test 10: Skipped.");
            }
        } catch (Exception e) {
            System.err.println("[FAIL] Test 10: Customer ticket closure failed: " + e.getMessage());
        }

        // Test 11: File Reload Persistence Check
        total++;
        try {
            // Re-instantiate repositories to simulate system reload from disk
            UserRepository reloadedUsers = new UserRepository(USERS_TEST_FILE);
            ComplaintRepository reloadedComplaints = new ComplaintRepository(COMPLAINTS_TEST_FILE);

            User reloadedUser = reloadedUsers.findByEmail("test@cms.com");
            assertNotNull(reloadedUser, "User data should be reloaded from disk.");
            assertEquals("Test Customer", reloadedUser.getName(), "Name mismatch after reload.");

            if (complaint != null) {
                Complaint reloadedComp = reloadedComplaints.findById(complaint.getComplaintId());
                assertNotNull(reloadedComp, "Complaint should be reloaded from disk.");
                assertEquals(ComplaintStatus.CLOSED, reloadedComp.getStatus(), "Complaint status mismatch after reload.");
                assertEquals(5, reloadedComp.getRating(), "Complaint rating mismatch after reload.");
            }

            System.out.println("[PASS] Test 11: Disk persistence reload and integrity check");
            passed++;
        } catch (Exception e) {
            System.err.println("[FAIL] Test 11: Disk persistence reload test failed: " + e.getMessage());
        }

        // Clean up test database
        cleanupTestEnvironment();

        System.out.println("--------------------------------------------------");
        System.out.printf("RESULTS: %d / %d TESTS PASSED SUCCESSFULLY.\n", passed, total);
        System.out.println("==================================================");
    }

    private static void setupTestEnvironment() {
        File dir = new File(TEST_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        cleanupTestFiles();
    }

    private static void cleanupTestFiles() {
        try {
            Files.deleteIfExists(Paths.get(USERS_TEST_FILE));
            Files.deleteIfExists(Paths.get(COMPLAINTS_TEST_FILE));
        } catch (IOException ignored) {}
    }

    private static void cleanupTestEnvironment() {
        cleanupTestFiles();
        File dir = new File(TEST_DIR);
        if (dir.exists()) {
            dir.delete();
        }
    }

    // Assertion helpers
    private static void assertNotNull(Object obj, String message) throws AssertionError {
        if (obj == null) {
            throw new AssertionError("Assertion Failed: Object is null. " + message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) throws AssertionError {
        if (expected == null && actual == null) return;
        if (expected == null || !expected.equals(actual)) {
            throw new AssertionError("Assertion Failed: Expected [" + expected + "], but got [" + actual + "]. " + message);
        }
    }

    private static void assertTrue(boolean condition, String message) throws AssertionError {
        if (!condition) {
            throw new AssertionError("Assertion Failed: Condition is false. " + message);
        }
    }
}
