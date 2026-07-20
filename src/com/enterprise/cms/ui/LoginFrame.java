package com.enterprise.cms.ui;

import com.enterprise.cms.exception.InvalidInputException;
import com.enterprise.cms.exception.UserNotFoundException;
import com.enterprise.cms.model.User;
import com.enterprise.cms.model.UserRole;
import com.enterprise.cms.service.ComplaintService;
import com.enterprise.cms.service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Modern login and registration frame that redirects users
 * to their respective dashboard after authentication.
 */
public class LoginFrame extends JFrame {
    private final UserService userService;
    private final ComplaintService complaintService;

    private JPanel cardPanel;
    private CardLayout cardLayout;

    // Login components
    private Theme.StyledTextField loginEmailField;
    private Theme.StyledPasswordField loginPasswordField;

    // Register components
    private Theme.StyledTextField registerNameField;
    private Theme.StyledTextField registerEmailField;
    private Theme.StyledPasswordField registerPasswordField;
    private JComboBox<UserRole> registerRoleCombo;

    public LoginFrame(UserService userService, ComplaintService complaintService) {
        this.userService = userService;
        this.complaintService = complaintService;

        setTitle("Secure Portal Access - Complaint Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 580);
        setLocationRelativeTo(null); // Center on screen
        setResizable(false);

        // Setup Main Container
        JPanel mainContainer = new JPanel(new BorderLayout());
        mainContainer.setBackground(Theme.COLOR_BG);
        mainContainer.setBorder(new EmptyBorder(25, 30, 25, 30));
        setContentPane(mainContainer);

        // Header Panel
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 5, 0));
        headerPanel.setBackground(Theme.COLOR_BG);
        headerPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel titleLabel = new JLabel("COMPLAINT PORTAL", SwingConstants.CENTER);
        titleLabel.setFont(Theme.FONT_TITLE);
        titleLabel.setForeground(Theme.COLOR_PRIMARY);

        JLabel subtitleLabel = new JLabel("Secure Workspace Access", SwingConstants.CENTER);
        subtitleLabel.setFont(Theme.FONT_SMALL);
        subtitleLabel.setForeground(Theme.COLOR_TEXT_MUTED);

        headerPanel.add(titleLabel);
        headerPanel.add(subtitleLabel);
        mainContainer.add(headerPanel, BorderLayout.NORTH);

        // CardLayout Panel
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setOpaque(false);

        cardPanel.add(createLoginPanel(), "LOGIN");
        cardPanel.add(createRegisterPanel(), "REGISTER");

        mainContainer.add(cardPanel, BorderLayout.CENTER);
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weightx = 1.0;

        // Welcoming Card
        Theme.RoundedPanel card = new Theme.RoundedPanel(16, Theme.COLOR_CARD);
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(25, 20, 25, 20));

        GridBagConstraints cardGbc = new GridBagConstraints();
        cardGbc.fill = GridBagConstraints.HORIZONTAL;
        cardGbc.insets = new Insets(10, 0, 10, 0);
        cardGbc.gridwidth = GridBagConstraints.REMAINDER;
        cardGbc.weightx = 1.0;

        JLabel signinLabel = new JLabel("Sign In");
        signinLabel.setFont(Theme.FONT_SUBTITLE);
        signinLabel.setForeground(Theme.COLOR_TEXT_MAIN);
        card.add(signinLabel, cardGbc);

        loginEmailField = new Theme.StyledTextField("Email Address");
        card.add(loginEmailField, cardGbc);

        loginPasswordField = new Theme.StyledPasswordField("Password");
        card.add(loginPasswordField, cardGbc);

        Theme.StyledButton btnLogin = new Theme.StyledButton(
                "Sign In",
                Theme.COLOR_PRIMARY,
                Theme.COLOR_PRIMARY_HOVER,
                Theme.COLOR_PRIMARY_PRESS
        );
        btnLogin.addActionListener(e -> handleLogin());
        card.add(btnLogin, cardGbc);

        panel.add(card, gbc);

        // Toggle text link
        JLabel toggleLabel = new JLabel("Don't have an account? Register here", SwingConstants.CENTER);
        toggleLabel.setFont(Theme.FONT_SMALL);
        toggleLabel.setForeground(Theme.COLOR_TEXT_MUTED);
        toggleLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        toggleLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cardLayout.show(cardPanel, "REGISTER");
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                toggleLabel.setForeground(Theme.COLOR_PRIMARY);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                toggleLabel.setForeground(Theme.COLOR_TEXT_MUTED);
            }
        });

        gbc.insets = new Insets(15, 0, 0, 0);
        panel.add(toggleLabel, gbc);

        return panel;
    }

    private JPanel createRegisterPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weightx = 1.0;

        // Card Panel
        Theme.RoundedPanel card = new Theme.RoundedPanel(16, Theme.COLOR_CARD);
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(25, 20, 25, 20));

        GridBagConstraints cardGbc = new GridBagConstraints();
        cardGbc.fill = GridBagConstraints.HORIZONTAL;
        cardGbc.insets = new Insets(8, 0, 8, 0);
        cardGbc.gridwidth = GridBagConstraints.REMAINDER;
        cardGbc.weightx = 1.0;

        JLabel registerLabel = new JLabel("Create Account");
        registerLabel.setFont(Theme.FONT_SUBTITLE);
        registerLabel.setForeground(Theme.COLOR_TEXT_MAIN);
        card.add(registerLabel, cardGbc);

        registerNameField = new Theme.StyledTextField("Full Name");
        card.add(registerNameField, cardGbc);

        registerEmailField = new Theme.StyledTextField("Email Address");
        card.add(registerEmailField, cardGbc);

        registerPasswordField = new Theme.StyledPasswordField("Password (min 6 chars)");
        card.add(registerPasswordField, cardGbc);

        // Role Dropdown
        JPanel comboPanel = new JPanel(new BorderLayout());
        comboPanel.setOpaque(false);
        JLabel roleLabel = new JLabel("System Role");
        roleLabel.setFont(Theme.FONT_SMALL_BOLD);
        roleLabel.setForeground(Theme.COLOR_TEXT_MUTED);
        roleLabel.setBorder(new EmptyBorder(0, 0, 5, 0));
        comboPanel.add(roleLabel, BorderLayout.NORTH);

        registerRoleCombo = new JComboBox<>(UserRole.values());
        registerRoleCombo.setFont(Theme.FONT_BODY);
        registerRoleCombo.setBackground(Color.WHITE);
        registerRoleCombo.setForeground(Color.BLACK);
        registerRoleCombo.setBorder(BorderFactory.createLineBorder(Theme.COLOR_BORDER, 1));
        comboPanel.add(registerRoleCombo, BorderLayout.CENTER);
        
        cardGbc.insets = new Insets(5, 0, 10, 0);
        card.add(comboPanel, cardGbc);

        Theme.StyledButton btnRegister = new Theme.StyledButton(
                "Register",
                Theme.COLOR_SUCCESS,
                new Color(0x059669), // Hover Green
                new Color(0x047857)  // Press Green
        );
        btnRegister.addActionListener(e -> handleRegister());
        cardGbc.insets = new Insets(10, 0, 8, 0);
        card.add(btnRegister, cardGbc);

        panel.add(card, gbc);

        // Toggle text link
        JLabel toggleLabel = new JLabel("Already have an account? Sign in", SwingConstants.CENTER);
        toggleLabel.setFont(Theme.FONT_SMALL);
        toggleLabel.setForeground(Theme.COLOR_TEXT_MUTED);
        toggleLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        toggleLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cardLayout.show(cardPanel, "LOGIN");
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                toggleLabel.setForeground(Theme.COLOR_PRIMARY);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                toggleLabel.setForeground(Theme.COLOR_TEXT_MUTED);
            }
        });

        gbc.insets = new Insets(15, 0, 0, 0);
        panel.add(toggleLabel, gbc);

        return panel;
    }

    private void handleLogin() {
        String email = loginEmailField.getCleanText();
        String password = loginPasswordField.getCleanPassword();

        try {
            User authenticatedUser = userService.loginUser(email, password);
            JOptionPane.showMessageDialog(this,
                    "Access Granted. Welcome back, " + authenticatedUser.getName() + "!",
                    "Access Approved",
                    JOptionPane.INFORMATION_MESSAGE);

            // Redirect based on Role
            if (authenticatedUser.getRole() == UserRole.ADMINISTRATOR) {
                new AdminDashboard(authenticatedUser, userService, complaintService).setVisible(true);
            } else {
                new CustomerDashboard(authenticatedUser, userService, complaintService).setVisible(true);
            }
            this.dispose(); // Close login frame

        } catch (UserNotFoundException | InvalidInputException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Authentication Failed",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRegister() {
        String name = registerNameField.getCleanText();
        String email = registerEmailField.getCleanText();
        String password = registerPasswordField.getCleanPassword();
        UserRole role = (UserRole) registerRoleCombo.getSelectedItem();

        try {
            User newUser = userService.registerUser(name, email, password, role);
            JOptionPane.showMessageDialog(this,
                    "Account registration successful for " + newUser.getName() + " (" + newUser.getRole().getDisplayName() + "). You can now sign in.",
                    "Account Created",
                    JOptionPane.INFORMATION_MESSAGE);
            
            // Clear fields and switch back to Login View
            registerNameField.reset();
            registerEmailField.reset();
            registerPasswordField.reset();
            cardLayout.show(cardPanel, "LOGIN");
            
            // Prefill email
            loginEmailField.setText(newUser.getEmail());
            loginEmailField.setForeground(Theme.COLOR_TEXT_MAIN);
            
        } catch (InvalidInputException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Registration Blocked",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
