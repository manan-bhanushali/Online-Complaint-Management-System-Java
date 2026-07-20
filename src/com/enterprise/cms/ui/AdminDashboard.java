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
 * Enterprise dashboard for System Administrators to assign, audit,
 * reject, and resolve user complaints.
 */
public class AdminDashboard extends JFrame {
    private final User currentAdmin;
    private final UserService userService;
    private final ComplaintService complaintService;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private JPanel contentCards;
    private CardLayout cardLayout;

    // KPI Metric Labels
    private JLabel lblKpiTotal, lblKpiOpen, lblKpiResolved, lblKpiClosed;

    // Filter components
    private JComboBox<String> filterStatus;
    private JComboBox<String> filterCategory;
    private JComboBox<String> filterPriority;

    // Table components
    private JTable tblComplaints;
    private DefaultTableModel tableModel;

    // Detail Panel components
    private JLabel lblDetailId, lblDetailStatus, lblDetailCategory, lblDetailPriority, lblDetailCreated, lblDetailCustomer, lblDetailAdmin;
    private JTextArea txtDetailDesc;
    private JTextArea txtResolutionArea;
    private JLabel lblFeedbackText;

    // Action buttons
    private Theme.StyledButton btnAssignToMe, btnResolve, btnReject;

    public AdminDashboard(User currentAdmin, UserService userService, ComplaintService complaintService) {
        this.currentAdmin = currentAdmin;
        this.userService = userService;
        this.complaintService = complaintService;

        setTitle("Operations Command Center - Administrator Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 720);
        setLocationRelativeTo(null);

        // Main Layout
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Theme.COLOR_BG);
        setContentPane(mainPanel);

        // 1. Sidebar Panel
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(200, 720));
        sidebar.setBackground(Theme.COLOR_CARD);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.COLOR_BORDER));

        // Profile Panel
        JPanel profilePanel = new JPanel(new GridLayout(2, 1, 0, 5));
        profilePanel.setBackground(Theme.COLOR_CARD);
        profilePanel.setBorder(new EmptyBorder(25, 15, 25, 15));
        
        JLabel lblUser = new JLabel(currentAdmin.getName());
        lblUser.setFont(Theme.FONT_BODY_BOLD);
        lblUser.setForeground(Theme.COLOR_TEXT_MAIN);
        
        JLabel lblRole = new JLabel(currentAdmin.getRole().getDisplayName());
        lblRole.setFont(Theme.FONT_SMALL);
        lblRole.setForeground(Theme.COLOR_PRIMARY);
        
        profilePanel.add(lblUser);
        profilePanel.add(lblRole);
        sidebar.add(profilePanel);

        // Navigation Buttons
        JButton btnOverview = createSidebarButton("Dashboard Overview");
        JButton btnManage = createSidebarButton("Manage Tickets");
        JButton btnLogout = createSidebarButton("Sign Out");
        btnLogout.setForeground(Theme.COLOR_DANGER);

        sidebar.add(btnOverview);
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(btnManage);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnLogout);
        sidebar.add(Box.createRigidArea(new Dimension(0, 20)));

        mainPanel.add(sidebar, BorderLayout.WEST);

        // 2. Right Content Cards Area
        cardLayout = new CardLayout();
        contentCards = new JPanel(cardLayout);
        contentCards.setOpaque(false);
        contentCards.setBorder(new EmptyBorder(20, 25, 20, 25));

        contentCards.add(createOverviewPanel(), "OVERVIEW");
        contentCards.add(createManagePanel(), "MANAGE");

        mainPanel.add(contentCards, BorderLayout.CENTER);

        // Nav Actions
        btnOverview.addActionListener(e -> {
            refreshKPIs();
            cardLayout.show(contentCards, "OVERVIEW");
        });
        btnManage.addActionListener(e -> {
            refreshTableData();
            cardLayout.show(contentCards, "MANAGE");
        });
        btnLogout.addActionListener(e -> {
            new LoginFrame(userService, complaintService).setVisible(true);
            this.dispose();
        });

        // Initialize KPIs and default view
        refreshKPIs();
        cardLayout.show(contentCards, "OVERVIEW");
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

    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setOpaque(false);

        JLabel lblTitle = new JLabel("System Operational Overview");
        lblTitle.setFont(Theme.FONT_TITLE);
        lblTitle.setForeground(Theme.COLOR_TEXT_MAIN);
        panel.add(lblTitle, BorderLayout.NORTH);

        // Grid of KPI cards
        JPanel gridPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        gridPanel.setOpaque(false);

        lblKpiTotal = new JLabel("0", SwingConstants.CENTER);
        lblKpiOpen = new JLabel("0", SwingConstants.CENTER);
        lblKpiResolved = new JLabel("0", SwingConstants.CENTER);
        lblKpiClosed = new JLabel("0", SwingConstants.CENTER);

        gridPanel.add(createKpiCard("TOTAL COMPLAINTS RECORDED", lblKpiTotal, Theme.COLOR_PRIMARY));
        gridPanel.add(createKpiCard("UNRESOLVED TICKETS (OPEN/ASSIGNED)", lblKpiOpen, Theme.COLOR_WARNING));
        gridPanel.add(createKpiCard("SUCCESSFULLY RESOLVED TICKETS", gridPanel, lblKpiResolved, Theme.COLOR_SUCCESS));
        gridPanel.add(createKpiCard("CLOSED TICKETS (ARCHIVED)", lblKpiClosed, Theme.COLOR_SECONDARY));

        panel.add(gridPanel, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createKpiCard(String title, JLabel label, Color accentColor) {
        Theme.RoundedPanel card = new Theme.RoundedPanel(16, Theme.COLOR_CARD);
        card.setBorder(new EmptyBorder(25, 25, 25, 25));
        card.setLayout(new BorderLayout());

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(Theme.FONT_SMALL_BOLD);
        lblTitle.setForeground(Theme.COLOR_TEXT_MUTED);
        card.add(lblTitle, BorderLayout.NORTH);

        label.setFont(new Font("Segoe UI", Font.BOLD, 48));
        label.setForeground(accentColor);
        card.add(label, BorderLayout.CENTER);

        return card;
    }
    
    // Overloaded helper for nested layouts
    private JPanel createKpiCard(String title, JPanel parent, JLabel label, Color accentColor) {
        return createKpiCard(title, label, accentColor);
    }

    private JPanel createManagePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setOpaque(false);

        // Filter Header Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filterPanel.setBackground(Theme.COLOR_CARD);
        filterPanel.setBorder(BorderFactory.createLineBorder(Theme.COLOR_BORDER));

        JLabel lblFilters = new JLabel("Filters:");
        lblFilters.setFont(Theme.FONT_BODY_BOLD);
        lblFilters.setForeground(Theme.COLOR_TEXT_MAIN);
        filterPanel.add(lblFilters);

        // Build status list for filter
        filterStatus = new JComboBox<>();
        filterStatus.addItem("All Statuses");
        for (ComplaintStatus s : ComplaintStatus.values()) {
            filterStatus.addItem(s.name());
        }
        filterPanel.add(createFilterLabel("Status:"));
        filterPanel.add(filterStatus);

        // Categories filter
        filterCategory = new JComboBox<>();
        filterCategory.addItem("All Categories");
        for (ComplaintCategory c : ComplaintCategory.values()) {
            filterCategory.addItem(c.name());
        }
        filterPanel.add(createFilterLabel("Category:"));
        filterPanel.add(filterCategory);

        // Priorities filter
        filterPriority = new JComboBox<>();
        filterPriority.addItem("All Priorities");
        for (ComplaintPriority p : ComplaintPriority.values()) {
            filterPriority.addItem(p.name());
        }
        filterPanel.add(createFilterLabel("Priority:"));
        filterPanel.add(filterPriority);

        // Action listener for live filtering
        filterStatus.addActionListener(e -> refreshTableData());
        filterCategory.addActionListener(e -> refreshTableData());
        filterPriority.addActionListener(e -> refreshTableData());

        panel.add(filterPanel, BorderLayout.NORTH);

        // Split Pane (Table on top, Details on bottom)
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setOpaque(false);
        splitPane.setBorder(null);
        splitPane.setDividerLocation(180);

        // Table JScrollPane
        String[] columnNames = {"Ticket ID", "Customer ID", "Title", "Category", "Priority", "Status"};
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

        // Details Panel Card
        Theme.RoundedPanel detailsCard = new Theme.RoundedPanel(16, Theme.COLOR_CARD);
        detailsCard.setBorder(new EmptyBorder(15, 20, 15, 20));
        detailsCard.setLayout(new BorderLayout(15, 10));

        // Details Grid Panel
        JPanel infoGrid = new JPanel(new GridLayout(2, 4, 10, 5));
        infoGrid.setOpaque(false);

        lblDetailId = createDetailLabel("ID: --", Theme.FONT_BODY_BOLD, Theme.COLOR_PRIMARY);
        lblDetailStatus = createDetailLabel("Status: --", Theme.FONT_BODY_BOLD, Theme.COLOR_SUCCESS);
        lblDetailCustomer = createDetailLabel("Client: --", Theme.FONT_SMALL, Theme.COLOR_TEXT_MAIN);
        lblDetailCategory = createDetailLabel("Category: --", Theme.FONT_SMALL, Theme.COLOR_TEXT_MAIN);
        lblDetailPriority = createDetailLabel("Priority: --", Theme.FONT_SMALL, Theme.COLOR_TEXT_MAIN);
        lblDetailCreated = createDetailLabel("Lodged Date: --", Theme.FONT_SMALL, Theme.COLOR_TEXT_MUTED);
        lblDetailAdmin = createDetailLabel("Assigned Agent: --", Theme.FONT_SMALL, Theme.COLOR_TEXT_MUTED);

        infoGrid.add(lblDetailId);
        infoGrid.add(lblDetailStatus);
        infoGrid.add(lblDetailCustomer);
        infoGrid.add(lblDetailCategory);
        infoGrid.add(lblDetailPriority);
        infoGrid.add(lblDetailCreated);
        infoGrid.add(lblDetailAdmin);
        infoGrid.add(new JLabel("")); // Spacer

        detailsCard.add(infoGrid, BorderLayout.NORTH);

        // Textfields panel
        JPanel textsPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        textsPanel.setOpaque(false);

        JPanel pDesc = new JPanel(new BorderLayout(0, 5));
        pDesc.setOpaque(false);
        pDesc.add(createFieldLabel("Customer Problem Context"), BorderLayout.NORTH);
        txtDetailDesc = new JTextArea();
        configureReadOnlyTextArea(txtDetailDesc);
        pDesc.add(new JScrollPane(txtDetailDesc), BorderLayout.CENTER);

        JPanel pRes = new JPanel(new BorderLayout(0, 5));
        pRes.setOpaque(false);
        pRes.add(createFieldLabel("Submit Work Resolution Log"), BorderLayout.NORTH);
        txtResolutionArea = new JTextArea();
        txtResolutionArea.setBackground(Theme.COLOR_INPUT);
        txtResolutionArea.setForeground(Theme.COLOR_TEXT_MAIN);
        txtResolutionArea.setFont(Theme.FONT_BODY);
        txtResolutionArea.setCaretColor(Theme.COLOR_TEXT_MAIN);
        txtResolutionArea.setLineWrap(true);
        txtResolutionArea.setWrapStyleWord(true);
        txtResolutionArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.COLOR_BORDER, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        pRes.add(new JScrollPane(txtResolutionArea), BorderLayout.CENTER);

        textsPanel.add(pDesc);
        textsPanel.add(pRes);
        detailsCard.add(textsPanel, BorderLayout.CENTER);

        // Feedback / Action Buttons Strip at bottom
        JPanel actionStrip = new JPanel(new BorderLayout());
        actionStrip.setOpaque(false);
        actionStrip.setBorder(new EmptyBorder(10, 0, 0, 0));

        lblFeedbackText = new JLabel("Audit Log / Feedback: No customer feedback recorded yet.");
        lblFeedbackText.setFont(Theme.FONT_SMALL_BOLD);
        lblFeedbackText.setForeground(Theme.COLOR_TEXT_MUTED);
        actionStrip.add(lblFeedbackText, BorderLayout.WEST);

        // Right side Action Buttons
        JPanel buttonGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonGroup.setOpaque(false);

        btnAssignToMe = new Theme.StyledButton(
                "Claim Ticket",
                Theme.COLOR_SECONDARY,
                Theme.COLOR_SECONDARY_HOVER,
                new Color(0x1d4ed8)
        );
        
        btnResolve = new Theme.StyledButton(
                "Resolve Ticket",
                Theme.COLOR_SUCCESS,
                new Color(0x059669),
                new Color(0x047857)
        );

        btnReject = new Theme.StyledButton(
                "Reject Ticket",
                Theme.COLOR_DANGER,
                new Color(0xdc2626),
                new Color(0xb91c1c)
        );

        btnAssignToMe.addActionListener(e -> handleAssignTicket());
        btnResolve.addActionListener(e -> handleResolveTicket());
        btnReject.addActionListener(e -> handleRejectTicket());

        buttonGroup.add(btnAssignToMe);
        buttonGroup.add(btnReject);
        buttonGroup.add(btnResolve);
        actionStrip.add(buttonGroup, BorderLayout.EAST);

        detailsCard.add(actionStrip, BorderLayout.SOUTH);
        splitPane.setBottomComponent(detailsCard);
        
        panel.add(splitPane, BorderLayout.CENTER);

        // Row select listener
        tblComplaints.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                handleRowSelection();
            }
        });

        return panel;
    }

    private JLabel createFilterLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(Theme.FONT_SMALL_BOLD);
        lbl.setForeground(Theme.COLOR_TEXT_MUTED);
        return lbl;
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

    private void refreshKPIs() {
        List<Complaint> complaints = complaintService.getAllComplaints();
        int total = complaints.size();
        
        long unresolved = complaints.stream()
                .filter(c -> c.getStatus() == ComplaintStatus.OPEN ||
                        c.getStatus() == ComplaintStatus.ASSIGNED ||
                        c.getStatus() == ComplaintStatus.IN_PROGRESS)
                .count();

        long resolved = complaints.stream()
                .filter(c -> c.getStatus() == ComplaintStatus.RESOLVED)
                .count();

        long closed = complaints.stream()
                .filter(c -> c.getStatus() == ComplaintStatus.CLOSED)
                .count();

        lblKpiTotal.setText(String.valueOf(total));
        lblKpiOpen.setText(String.valueOf(unresolved));
        lblKpiResolved.setText(String.valueOf(resolved));
        lblKpiClosed.setText(String.valueOf(closed));
    }

    private void refreshTableData() {
        tableModel.setRowCount(0);

        String selStatus = (String) filterStatus.getSelectedItem();
        String selCategory = (String) filterCategory.getSelectedItem();
        String selPriority = (String) filterPriority.getSelectedItem();

        ComplaintStatus status = "All Statuses".equals(selStatus) ? null : ComplaintStatus.valueOf(selStatus);
        ComplaintCategory category = "All Categories".equals(selCategory) ? null : ComplaintCategory.valueOf(selCategory);
        ComplaintPriority priority = "All Priorities".equals(selPriority) ? null : ComplaintPriority.valueOf(selPriority);

        List<Complaint> filteredList = complaintService.filterComplaints(null, status, category, priority);

        for (Complaint c : filteredList) {
            tableModel.addRow(new Object[]{
                    c.getComplaintId(),
                    c.getUserId(),
                    c.getTitle(),
                    c.getCategory().getDisplayName(),
                    c.getPriority().getDisplayName(),
                    c.getStatus().getDisplayName()
            });
        }

        clearDetailsView();
    }

    private void clearDetailsView() {
        lblDetailId.setText("ID: --");
        lblDetailStatus.setText("Status: --");
        lblDetailCustomer.setText("Client: --");
        lblDetailCategory.setText("Category: --");
        lblDetailPriority.setText("Priority: --");
        lblDetailCreated.setText("Lodged Date: --");
        lblDetailAdmin.setText("Assigned Agent: --");
        
        txtDetailDesc.setText("");
        txtResolutionArea.setText("");
        txtResolutionArea.setEditable(false);
        lblFeedbackText.setText("Audit Log / Feedback: No record selected.");

        btnAssignToMe.setEnabled(false);
        btnResolve.setEnabled(false);
        btnReject.setEnabled(false);
    }

    private void handleRowSelection() {
        int selectedRow = tblComplaints.getSelectedRow();
        if (selectedRow == -1) {
            clearDetailsView();
            return;
        }

        String complaintId = (String) tblComplaints.getValueAt(selectedRow, 0);
        try {
            Complaint c = complaintService.getComplaintById(complaintId);
            
            lblDetailId.setText("ID: " + c.getComplaintId());
            lblDetailStatus.setText("Status: " + c.getStatus().getDisplayName());
            lblDetailCategory.setText("Category: " + c.getCategory().getDisplayName());
            lblDetailPriority.setText("Priority: " + c.getPriority().getDisplayName());
            lblDetailCreated.setText("Lodged: " + c.getCreatedAt().format(dateFormatter));
            
            // Client Lookup
            String clientName = c.getUserId();
            try {
                User client = userService.getUserById(c.getUserId());
                clientName = client.getName() + " (" + client.getId() + ")";
            } catch (Exception ignored) {}
            lblDetailCustomer.setText("Client: " + clientName);

            // Assigned Agent
            String agentName = "Unassigned";
            if (!c.getAssignedAdminId().isEmpty()) {
                try {
                    User agent = userService.getUserById(c.getAssignedAdminId());
                    agentName = agent.getName();
                } catch (Exception ignored) {}
            }
            lblDetailAdmin.setText("Agent: " + agentName);

            txtDetailDesc.setText(c.getDescription());
            txtResolutionArea.setText(c.getResolutionNote());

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

            // Enable actions conditionally
            boolean isClosed = c.getStatus() == ComplaintStatus.CLOSED;
            boolean isRejected = c.getStatus() == ComplaintStatus.REJECTED;
            boolean isResolved = c.getStatus() == ComplaintStatus.RESOLVED;

            // Resolve controls activity
            txtResolutionArea.setEditable(!isClosed && !isRejected && !isResolved);

            // Button Activity states
            btnAssignToMe.setEnabled(!isClosed && !isRejected && !isResolved && c.getAssignedAdminId().isEmpty());
            btnResolve.setEnabled(!isClosed && !isRejected && !isResolved && (c.getAssignedAdminId().equals(currentAdmin.getId()) || c.getAssignedAdminId().isEmpty()));
            btnReject.setEnabled(!isClosed && !isRejected && !isResolved && (c.getAssignedAdminId().equals(currentAdmin.getId()) || c.getAssignedAdminId().isEmpty()));

            // Display Feedback info if closed
            if (isClosed) {
                String ratingStr = c.getRating() > 0 ? " [" + c.getRating() + "/5 stars]" : "";
                String fbText = c.getFeedbackNote().isEmpty() ? "No comment left." : c.getFeedbackNote();
                lblFeedbackText.setText("Customer Audit feedback" + ratingStr + ": " + fbText);
                lblFeedbackText.setForeground(Theme.COLOR_SUCCESS);
            } else {
                lblFeedbackText.setText("Audit Log / Feedback: Ticket is still in " + c.getStatus().getDisplayName() + " state.");
                lblFeedbackText.setForeground(Theme.COLOR_TEXT_MUTED);
            }

        } catch (ComplaintNotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleAssignTicket() {
        int selectedRow = tblComplaints.getSelectedRow();
        if (selectedRow == -1) return;

        String complaintId = (String) tblComplaints.getValueAt(selectedRow, 0);
        try {
            complaintService.assignComplaint(complaintId, currentAdmin.getId());
            complaintService.updateStatus(complaintId, currentAdmin.getId(), ComplaintStatus.IN_PROGRESS);
            
            JOptionPane.showMessageDialog(this,
                    "Ticket " + complaintId + " has been assigned to you. Status updated to IN PROGRESS.",
                    "Ticket Claimed",
                    JOptionPane.INFORMATION_MESSAGE);

            refreshTableData();

        } catch (ComplaintNotFoundException | InvalidInputException | UnauthorizedException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleResolveTicket() {
        int selectedRow = tblComplaints.getSelectedRow();
        if (selectedRow == -1) return;

        String complaintId = (String) tblComplaints.getValueAt(selectedRow, 0);
        String resolutionNote = txtResolutionArea.getText().trim();

        if (resolutionNote.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please input resolution notes in the text area before resolving.",
                    "Input Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            complaintService.resolveComplaint(complaintId, currentAdmin.getId(), resolutionNote);
            JOptionPane.showMessageDialog(this,
                    "Ticket " + complaintId + " marked as RESOLVED.",
                    "Ticket Resolved",
                    JOptionPane.INFORMATION_MESSAGE);

            refreshTableData();

        } catch (ComplaintNotFoundException | InvalidInputException | UnauthorizedException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRejectTicket() {
        int selectedRow = tblComplaints.getSelectedRow();
        if (selectedRow == -1) return;

        String complaintId = (String) tblComplaints.getValueAt(selectedRow, 0);
        String reason = JOptionPane.showInputDialog(this,
                "Enter ticket rejection reason:",
                "Reject Ticket",
                JOptionPane.WARNING_MESSAGE);

        if (reason == null) return; // Action cancelled
        if (reason.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Rejection reason is mandatory.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            complaintService.rejectComplaint(complaintId, currentAdmin.getId(), reason);
            JOptionPane.showMessageDialog(this,
                    "Ticket " + complaintId + " marked as REJECTED.",
                    "Ticket Rejected",
                    JOptionPane.INFORMATION_MESSAGE);

            refreshTableData();

        } catch (ComplaintNotFoundException | InvalidInputException | UnauthorizedException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
