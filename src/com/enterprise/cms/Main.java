package com.enterprise.cms;

import com.enterprise.cms.model.UserRole;
import com.enterprise.cms.repository.ComplaintRepository;
import com.enterprise.cms.repository.UserRepository;
import com.enterprise.cms.service.ComplaintService;
import com.enterprise.cms.service.UserService;
import com.enterprise.cms.ui.LoginFrame;

import javax.swing.*;
import java.io.File;

/**
 * System Entry Point. Initializes services, seeds default workspace credentials,
 * and launches the Swing GUI thread.
 */
public class Main {
    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = DATA_DIR + File.separator + "users.csv";
    private static final String COMPLAINTS_FILE = DATA_DIR + File.separator + "complaints.csv";

    public static void main(String[] args) {
        System.out.println("[INFO] Bootstrapping Complaint Workflow Portal Services...");

        // Ensure directories exist
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (created) {
                System.out.println("[INFO] Persistent storage folder created: " + DATA_DIR);
            }
        }

        // Initialize Layered Architecture
        UserRepository userRepository = new UserRepository(USERS_FILE);
        ComplaintRepository complaintRepository = new ComplaintRepository(COMPLAINTS_FILE);
        
        UserService userService = new UserService(userRepository);
        ComplaintService complaintService = new ComplaintService(complaintRepository);

        // Seed default administrator and customer accounts if database is empty
        seedDatabase(userService, userRepository);

        // Launch UI (Swing Event Dispatch Thread)
        SwingUtilities.invokeLater(() -> {
            try {
                // Set default system look and feel or keep custom themed borders
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fallback to cross-platform standard
            }

            System.out.println("[INFO] Initializing UI frame...");
            LoginFrame loginFrame = new LoginFrame(userService, complaintService);
            loginFrame.setVisible(true);
        });
    }

    /**
     * Seeds initial login data for development and demonstration purposes.
     */
    private static void seedDatabase(UserService userService, UserRepository userRepository) {
        if (userRepository.findAll().isEmpty()) {
            System.out.println("[INFO] No users detected. Seeding default credentials...");
            try {
                // Seed Administrator
                userService.registerUser(
                        "Operations Admin",
                        "admin@cms.com",
                        "adminpassword",
                        UserRole.ADMINISTRATOR
                );
                System.out.println("[SEED] Administrator seeded: admin@cms.com | adminpassword");

                // Seed Customer
                userService.registerUser(
                        "Jane Doe",
                        "customer@cms.com",
                        "customerpassword",
                        UserRole.CUSTOMER
                );
                System.out.println("[SEED] Standard Customer seeded: customer@cms.com | customerpassword");

                System.out.println("[SEED] Database seeding completed successfully.");
            } catch (Exception e) {
                System.err.println("[ERROR] Failed to seed database initial values: " + e.getMessage());
            }
        } else {
            System.out.println("[INFO] User accounts loaded. Seeding bypassed.");
        }
    }
}
