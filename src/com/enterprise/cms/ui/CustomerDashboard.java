package com.enterprise.cms.ui;

import com.enterprise.cms.exception.ComplaintNotFoundException;
import com.enterprise.cms.exception.InvalidInputException;
import com.enterprise.cms.exception.UnauthorizedException;
import com.enterprise.cms.model.*;
import com.enterprise.cms.service.ComplaintService;
import com.enterprise.cms.service.UserService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Modern dashboard for customers to lodge complaints, track progress,
 * and close resolved tickets with feedback.
 */
public class CustomerDashboard extends JFrame {
    private final User currentUser;
    private final UserService userService;
    private final ComplaintService complaintService;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private JPanel contentCards;
    private CardLayout cardLayout;
    
    // Ticket submission fields
    private Theme.StyledTextField txtTitle;
    private JTextArea txtDesc;
    private JComboBox<ComplaintCategory> comboCategory;
    private JComboBox<ComplaintPriority> comboPriority;

    // Ticket tracking fields
    private JTable tblComplaints;
    private DefaultTableModel tableModel;
    private JLabel lblDetailId, lblDetailStatus, lblDetailCategory, lblDetailPriority, lblDetailCreated, lblDetailUpdated, lblDetailAdmin;
    private JTextArea txtDetailDesc, txtDetailResolution;
    
    // Feedback components (visible only for RESOLVED tickets)
    private JPanel feedbackSection;
    private JComboBox<Integer> comboRating;
    private JTextArea txtFeedback;
    private Theme.StyledButton btnCloseTicket;

    public CustomerDashboard(User currentUser, UserService userService, ComplaintService complaintService) {
        this.currentUser = currentUser;
        this.userService = userService;
        this.complaintService = complaintService;

        setTitle("Customer Service Center - Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 680);
        setLocationRelativeTo(null);

        // Main Layout
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Theme.COLOR_BG);
        setContentPane(mainPanel);

        // 1. Sidebar Panel
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(200, 680));
        sidebar.setBackground(Theme.COLOR_CARD);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.COLOR_BORDER));

        // Profile display in sidebar
        JPanel profilePanel = new JPanel(new GridLayout(2, 1, 0, 5));
        profilePanel.setBackground(Theme.COLOR_CARD);
        profilePanel.setBorder(new EmptyBorder(25, 15, 25, 15));
        
        JLabel lblUser = new JLabel(currentUser.getName());
        lblUser.setFont(Theme.FONT_BODY_BOLD);
        lblUser.setForeground(Theme.COLOR_TEXT_MAIN);
        
        JLabel lblRole = new JLabel(currentUser.getRole().getDisplayName());
        lblRole.setFont(Theme.FONT_SMALL);
        lblRole.setForeground(Theme.COLOR_PRIMARY);
        
        profilePanel.add(lblUser);
        profilePanel.add(lblRole);
        sidebar.add(profilePanel);

        // Sidebar Navigation Buttons
        JButton btnNewTicket = createSidebarButton("File New Ticket");
        JButton btnMyTickets = createSidebarButton("Track My Tickets");
        JButton btnLogout = createSidebarButton("Sign Out");
        btnLogout.setForeground(Theme.COLOR_DANGER);

        sidebar.add(btnNewTicket);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnMyTickets);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnLogout);
        sidebar.add(Box.createRigidArea(new Dimension(0, 20)));

        mainPanel.add(sidebar, BorderLayout.WEST);

        // 2. Right Content Cards Area
        cardLayout = new CardLayout();
        contentCards = new JPanel(cardLayout);
        contentCards.setOpaque(false);
        contentCards.setBorder(new EmptyBorder(20, 25, 20, 25));

        contentCards.add(createSubmitPanel(), "SUBMIT");
        contentCards.add(createHistoryPanel(), "HISTORY");

        mainPanel.add(contentCards, BorderLayout.CENTER);

        // Navigation Actions
        btnNewTicket.addActionListener(e -> cardLayout.show(contentCards, "SUBMIT"));
        btnMyTickets.addActionListener(e -> {
            refreshTableData();
            cardLayout.show(contentCards, "HISTORY");
        });
        btnLogout.addActionListener(e -> {
            new LoginFrame(userService, complaintService).setVisible(true);
            this.dispose();
        });

        // Show Ticket History tab by default
        refreshTableData();
        cardLayout.show(contentCards, "HISTORY");
    }

    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(180, 40));
        btn.setPreferredSize(new Dimension(180, 40));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setFont(Theme.FONT_BODY_BOLD);
        btn.setForeground(Theme.COLOR_TEXT_MUTED);
        btn.setBackground(Theme.COLOR_CARD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setForeground(Theme.COLOR_PRIMARY);
            }
            @Override
            public void mouseExited(MouseEvent e) {
                btn.setForeground(Theme.COLOR_TEXT_MUTED);
            }
        });
        return btn;
    }

    private JPanel createSubmitPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);

        JLabel lblTitle = new JLabel("Lodge a New Complaint");
        lblTitle.setFont(Theme.FONT_TITLE);
        lblTitle.setForeground(Theme.COLOR_TEXT_MAIN);
        lblTitle.setBorder(new EmptyBorder(0, 0, 20, 0));
        panel.add(lblTitle, BorderLayout.NORTH);

        Theme.RoundedPanel card = new Theme.RoundedPanel(16, Theme.COLOR_CARD);
        card.setBorder(new EmptyBorder(25, 25, 25, 25));
        card.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.weightx = 1.0;

        // Fields
        txtTitle = new Theme.StyledTextField("Brief summary of your complaint");
        
        txtDesc = new JTextArea(8, 30);
        txtDesc.setBackground(Theme.COLOR_INPUT);
        txtDesc.setForeground(Theme.COLOR_TEXT_MAIN);
        txtDesc.setFont(Theme.FONT_BODY);
        txtDesc.setCaretColor(Theme.COLOR_TEXT_MAIN);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.COLOR_BORDER, 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        comboCategory = new JComboBox<>(ComplaintCategory.values());
        comboCategory.setBackground(Color.WHITE);
        comboCategory.setForeground(Color.BLACK);
        comboCategory.setFont(Theme.FONT_BODY);

        comboPriority = new JComboBox<>(ComplaintPriority.values());
        comboPriority.setBackground(Color.WHITE);
        comboPriority.setForeground(Color.BLACK);
        comboPriority.setFont(Theme.FONT_BODY);
        comboPriority.setSelectedItem(ComplaintPriority.MEDIUM);

        // Add labels & fields to GridBag
        card.add(createFieldLabel("Title"), gbc);
        card.add(txtTitle, gbc);

        // Category & Priority row
        JPanel rowPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        rowPanel.setOpaque(false);
        
        JPanel pCat = new JPanel(new BorderLayout(0, 5));
        pCat.setOpaque(false);
        pCat.add(createFieldLabel("Category"), BorderLayout.NORTH);
        pCat.add(comboCategory, BorderLayout.CENTER);
        
        JPanel pPri = new JPanel(new BorderLayout(0, 5));
        pPri.setOpaque(false);
        pPri.add(createFieldLabel("Priority"), BorderLayout.NORTH);
        pPri.add(comboPriority, BorderLayout.CENTER);

        rowPanel.add(pCat);
        rowPanel.add(pPri);
        card.add(rowPanel, gbc);

        card.add(createFieldLabel("Full Description"), gbc);
        card.add(new JScrollPane(txtDesc), gbc);

        Theme.StyledButton btnSubmit = new Theme.StyledButton(
                "Submit Complaint",
                Theme.COLOR_PRIMARY,
                Theme.COLOR_PRIMARY_HOVER,
                Theme.COLOR_PRIMARY_PRESS
        );
        btnSubmit.addActionListener(e -> handleSubmitTicket());
        card.add(btnSubmit, gbc);

        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setOpaque(false);

        JLabel lblTitle = new JLabel("Complaint History & Status Tracking");
        lblTitle.setFont(Theme.FONT_TITLE);
        lblTitle.setForeground(Theme.COLOR_TEXT_MAIN);
        panel.add(lblTitle, BorderLayout.NORTH);

        // Split Pane: Upper is JTable, Lower is Selected Details
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setOpaque(false);
        splitPane.setBorder(null);
        splitPane.setDividerLocation(200);

        // Table Setup
        String[] columnNames = {"Ticket ID", "Title", "Category", "Priority", "Status", "Date Submitted"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblComplaints = new JTable(tableModel);
        Theme.styleTable(tblComplaints);
        JScrollPane scrollTable = new JScrollPane(tblComplaints);
        scrollTable.getViewport().setBackground(Theme.COLOR_BG);
        scrollTable.setBorder(BorderFactory.createLineBorder(Theme.COLOR_BORDER));

        splitPane.setTopComponent(scrollTable);

        // Details Panel Setup
        Theme.RoundedPanel detailsCard = new Theme.RoundedPanel(16, Theme.COLOR_CARD);
        detailsCard.setBorder(new EmptyBorder(15, 20, 15, 20));
        detailsCard.setLayout(new BorderLayout(15, 10));

        // Details Header Info Grid
        JPanel infoGrid = new JPanel(new GridLayout(2, 4, 10, 5));
        infoGrid.setOpaque(false);

        lblDetailId = createDetailLabel("ID: --", Theme.FONT_BODY_BOLD, Theme.COLOR_PRIMARY);
        lblDetailStatus = createDetailLabel("Status: --", Theme.FONT_BODY_BOLD, Theme.COLOR_SUCCESS);
        lblDetailCategory = createDetailLabel("Category: --", Theme.FONT_SMALL, Theme.COLOR_TEXT_MAIN);
        lblDetailPriority = createDetailLabel("Priority: --", Theme.FONT_SMALL, Theme.COLOR_TEXT_MAIN);
        lblDetailCreated = createDetailLabel("Created: --", Theme.FONT_SMALL, Theme.COLOR_TEXT_MUTED);
        lblDetailUpdated = createDetailLabel("Updated: --", Theme.FONT_SMALL, Theme.COLOR_TEXT_MUTED);
        lblDetailAdmin = createDetailLabel("Assigned Agent: --", Theme.FONT_SMALL, Theme.COLOR_TEXT_MUTED);

        infoGrid.add(lblDetailId);
        infoGrid.add(lblDetailStatus);
        infoGrid.add(lblDetailCategory);
        infoGrid.add(lblDetailPriority);
        infoGrid.add(lblDetailCreated);
        infoGrid.add(lblDetailUpdated);
        infoGrid.add(lblDetailAdmin);
        infoGrid.add(new JLabel("")); // Spacer

        detailsCard.add(infoGrid, BorderLayout.NORTH);

        // Textfields panel
        JPanel textsPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        textsPanel.setOpaque(false);

        JPanel pDesc = new JPanel(new BorderLayout(0, 5));
        pDesc.setOpaque(false);
        pDesc.add(createFieldLabel("Description Context"), BorderLayout.NORTH);
        txtDetailDesc = new JTextArea();
        configureReadOnlyTextArea(txtDetailDesc);
        pDesc.add(new JScrollPane(txtDetailDesc), BorderLayout.CENTER);

        JPanel pRes = new JPanel(new BorderLayout(0, 5));
        pRes.setOpaque(false);
        pRes.add(createFieldLabel("Resolution Log"), BorderLayout.NORTH);
        txtDetailResolution = new JTextArea();
        configureReadOnlyTextArea(txtDetailResolution);
        pRes.add(new JScrollPane(txtDetailResolution), BorderLayout.CENTER);

        textsPanel.add(pDesc);
        textsPanel.add(pRes);
        detailsCard.add(textsPanel, BorderLayout.CENTER);

        // 3. User Feedback Dialog/Panel (bottom of card)
        feedbackSection = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        feedbackSection.setOpaque(false);
        feedbackSection.setBorder(new EmptyBorder(10, 0, 0, 0));

        JLabel lblRate = new JLabel("Rate Resolution:");
        lblRate.setFont(Theme.FONT_BODY_BOLD);
        lblRate.setForeground(Theme.COLOR_TEXT_MAIN);
        feedbackSection.add(lblRate);

        comboRating = new JComboBox<>(new Integer[]{5, 4, 3, 2, 1});
        comboRating.setFont(Theme.FONT_BODY);
        comboRating.setBackground(Color.WHITE);
        comboRating.setForeground(Color.BLACK);
        feedbackSection.add(comboRating);

        txtFeedback = new JTextArea(1, 25);
        txtFeedback.setBackground(Theme.COLOR_INPUT);
        txtFeedback.setForeground(Theme.COLOR_TEXT_MAIN);
        txtFeedback.setFont(Theme.FONT_BODY);
        txtFeedback.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.COLOR_BORDER, 1),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        feedbackSection.add(new JLabel("Feedback Note:"));
        feedbackSection.add(txtFeedback);

        btnCloseTicket = new Theme.StyledButton(
                "Approve & Close Ticket",
                Theme.COLOR_SUCCESS,
                new Color(0x059669),
                new Color(0x047857)
        );
        btnCloseTicket.addActionListener(e -> handleCloseTicket());
        feedbackSection.add(btnCloseTicket);

        feedbackSection.setVisible(false); // Hidden by default
        detailsCard.add(feedbackSection, BorderLayout.SOUTH);

        splitPane.setBottomComponent(detailsCard);
        panel.add(splitPane, BorderLayout.CENTER);

        // Row Selection Event Listener
        tblComplaints.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                handleRowSelection();
            }
        });

        return panel;
    }

    private JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(Theme.FONT_SMALL_BOLD);
        lbl.setForeground(Theme.COLOR_TEXT_MUTED);
        return lbl;
    }

    private JLabel createDetailLabel(String text, Font font, Color color) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(font);
        lbl.setForeground(color);
        return lbl;
    }

    private void configureReadOnlyTextArea(JTextArea area) {
        area.setBackground(Theme.COLOR_INPUT);
        area.setForeground(Theme.COLOR_TEXT_MUTED);
        area.setFont(Theme.FONT_BODY);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
    }

    private void handleSubmitTicket() {
        String title = txtTitle.getCleanText();
        String desc = txtDesc.getText().trim();
        ComplaintCategory cat = (ComplaintCategory) comboCategory.getSelectedItem();
        ComplaintPriority pri = (ComplaintPriority) comboPriority.getSelectedItem();

        if (title.isEmpty() || desc.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Both Title and Description are required to submit a complaint.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Complaint complaint = complaintService.submitComplaint(currentUser.getId(), title, desc, cat, pri);
            JOptionPane.showMessageDialog(this,
                    "Complaint submitted successfully!\n\nTracking ID: " + complaint.getComplaintId() +
                            "\nCategory: " + complaint.getCategory().getDisplayName() +
                            "\nPriority: " + complaint.getPriority().getDisplayName() +
                            "\nStatus: " + complaint.getStatus().getDisplayName(),
                    "Ticket Submitted",
                    JOptionPane.INFORMATION_MESSAGE);

            // Reset Submission Fields
            txtTitle.reset();
            txtDesc.setText("");
            comboCategory.setSelectedIndex(0);
            comboPriority.setSelectedItem(ComplaintPriority.MEDIUM);

            // Move to history table
            refreshTableData();
            cardLayout.show(contentCards, "HISTORY");

        } catch (InvalidInputException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refreshTableData() {
        tableModel.setRowCount(0);
        List<Complaint> myComplaints = complaintService.getComplaintsForUser(currentUser.getId());
        
        // Populate
        for (Complaint c : myComplaints) {
            tableModel.addRow(new Object[]{
                    c.getComplaintId(),
                    c.getTitle(),
                    c.getCategory().getDisplayName(),
                    c.getPriority().getDisplayName(),
                    c.getStatus().getDisplayName(),
                    c.getCreatedAt().format(dateFormatter)
            });
        }

        // Hide feedback panel
        feedbackSection.setVisible(false);
        clearDetailsView();
    }

    private void clearDetailsView() {
        lblDetailId.setText("ID: --");
        lblDetailStatus.setText("Status: --");
        lblDetailCategory.setText("Category: --");
        lblDetailPriority.setText("Priority: --");
        lblDetailCreated.setText("Created: --");
        lblDetailUpdated.setText("Updated: --");
        lblDetailAdmin.setText("Assigned Agent: --");
        txtDetailDesc.setText("");
        txtDetailResolution.setText("");
    }

    private void handleRowSelection() {
        int selectedRow = tblComplaints.getSelectedRow();
        if (selectedRow == -1) {
            feedbackSection.setVisible(false);
            return;
        }

        String complaintId = (String) tblComplaints.getValueAt(selectedRow, 0);
        try {
            Complaint c = complaintService.getComplaintById(complaintId);
            
            lblDetailId.setText("ID: " + c.getComplaintId());
            lblDetailStatus.setText("Status: " + c.getStatus().getDisplayName());
            lblDetailCategory.setText("Category: " + c.getCategory().getDisplayName());
            lblDetailPriority.setText("Priority: " + c.getPriority().getDisplayName());
            lblDetailCreated.setText("Created: " + c.getCreatedAt().format(dateFormatter));
            lblDetailUpdated.setText("Updated: " + c.getUpdatedAt().format(dateFormatter));
            
            String adminName = "Unassigned";
            if (!c.getAssignedAdminId().isEmpty()) {
                try {
                    User admin = userService.getUserById(c.getAssignedAdminId());
                    adminName = admin.getName();
                } catch (Exception ex) {
                    adminName = c.getAssignedAdminId();
                }
            }
            lblDetailAdmin.setText("Agent: " + adminName);

            txtDetailDesc.setText(c.getDescription());
            
            if (c.getResolutionNote().isEmpty()) {
                txtDetailResolution.setText("No agent resolution notes provided yet.");
            } else {
                txtDetailResolution.setText(c.getResolutionNote());
            }

            // Color coding status
            if (c.getStatus() == ComplaintStatus.OPEN) {
                lblDetailStatus.setForeground(Theme.COLOR_MUTED);
            } else if (c.getStatus() == ComplaintStatus.IN_PROGRESS || c.getStatus() == ComplaintStatus.ASSIGNED) {
                lblDetailStatus.setForeground(Theme.COLOR_WARNING);
            } else if (c.getStatus() == ComplaintStatus.RESOLVED) {
                lblDetailStatus.setForeground(Theme.COLOR_SUCCESS);
            } else if (c.getStatus() == ComplaintStatus.CLOSED) {
                lblDetailStatus.setForeground(Theme.COLOR_SECONDARY);
            } else if (c.getStatus() == ComplaintStatus.REJECTED) {
                lblDetailStatus.setForeground(Theme.COLOR_DANGER);
            }

            // Show feedback controls if ticket is RESOLVED
            if (c.getStatus() == ComplaintStatus.RESOLVED) {
                feedbackSection.setVisible(true);
                txtFeedback.setText("");
                comboRating.setSelectedIndex(0);
            } else {
                feedbackSection.setVisible(false);
            }

            // Request layout updates
            feedbackSection.revalidate();
            feedbackSection.repaint();

        } catch (ComplaintNotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleCloseTicket() {
        int selectedRow = tblComplaints.getSelectedRow();
        if (selectedRow == -1) return;

        String complaintId = (String) tblComplaints.getValueAt(selectedRow, 0);
        String feedback = txtFeedback.getText().trim();
        int rating = (int) comboRating.getSelectedItem();

        try {
            complaintService.closeComplaint(complaintId, currentUser.getId(), feedback, rating);
            JOptionPane.showMessageDialog(this,
                    "Thank you! The complaint ticket " + complaintId + " has been closed with feedback rating of " + rating + "/5 stars.",
                    "Ticket Closed",
                    JOptionPane.INFORMATION_MESSAGE);

            refreshTableData();

        } catch (ComplaintNotFoundException | InvalidInputException | UnauthorizedException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
