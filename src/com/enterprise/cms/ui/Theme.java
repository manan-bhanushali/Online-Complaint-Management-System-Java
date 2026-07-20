package com.enterprise.cms.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Design system containing colors, fonts, and custom components
 * for a premium dark-themed interface.
 */
public class Theme {
    // Colors
    public static final Color COLOR_BG = new Color(0x121214);
    public static final Color COLOR_CARD = new Color(0x1D1D22);
    public static final Color COLOR_INPUT = new Color(0x282830);
    public static final Color COLOR_BORDER = new Color(0x383844);
    
    // Accents
    public static final Color COLOR_PRIMARY = new Color(0x6366F1);     // Indigo
    public static final Color COLOR_PRIMARY_HOVER = new Color(0x4F46E5);
    public static final Color COLOR_PRIMARY_PRESS = new Color(0x4338CA);
    
    public static final Color COLOR_SECONDARY = new Color(0x3B82F6);   // Blue
    public static final Color COLOR_SECONDARY_HOVER = new Color(0x2563EB);
    
    public static final Color COLOR_SUCCESS = new Color(0x10B981);     // Emerald Green
    public static final Color COLOR_WARNING = new Color(0xF59E0B);     // Amber
    public static final Color COLOR_DANGER = new Color(0xEF4444);      // Red
    public static final Color COLOR_MUTED = new Color(0x6B7280);       // Grey
    
    // Text
    public static final Color COLOR_TEXT_MAIN = new Color(0xF4F4F5);
    public static final Color COLOR_TEXT_MUTED = new Color(0xA1A1AA);
    public static final Color COLOR_TEXT_DARK = new Color(0x1F2937);

    // Fonts
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BODY_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 12);

    /**
     * A panel with rounded corners.
     */
    public static class RoundedPanel extends JPanel {
        private int radius;
        private Color bgColor;

        public RoundedPanel(int radius, Color bgColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            setOpaque(false);
            setLayout(new BorderLayout());
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
        }
    }

    /**
     * Custom styled flat button with hover animations and rounded corners.
     */
    public static class StyledButton extends JButton {
        private Color bgNormal;
        private Color bgHover;
        private Color bgPress;

        public StyledButton(String text, Color bgNormal, Color bgHover, Color bgPress) {
            super(text);
            this.bgNormal = bgNormal;
            this.bgHover = bgHover;
            this.bgPress = bgPress;
            
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setForeground(COLOR_TEXT_MAIN);
            setFont(FONT_BODY_BOLD);
            setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(10, 20, 10, 20));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            if (getModel().isPressed()) {
                g2.setColor(bgPress);
            } else if (getModel().isRollover()) {
                g2.setColor(bgHover);
            } else {
                g2.setColor(bgNormal);
            }
            
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Flat UI Rounded Text Field.
     */
    public static class StyledTextField extends JTextField {
        private String placeholder;

        public StyledTextField(String placeholder) {
            this.placeholder = placeholder;
            setBackground(COLOR_INPUT);
            setForeground(COLOR_TEXT_MUTED);
            setFont(FONT_BODY);
            setCaretColor(COLOR_TEXT_MAIN);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(COLOR_BORDER, 1, true),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)
            ));
            setText(placeholder);

            addFocusListener(new FocusListener() {
                @Override
                public void focusGained(FocusEvent e) {
                    if (getText().equals(placeholder)) {
                        setText("");
                        setForeground(COLOR_TEXT_MAIN);
                        setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(COLOR_PRIMARY, 1, true),
                                BorderFactory.createEmptyBorder(8, 12, 8, 12)
                        ));
                    }
                }

                @Override
                public void focusLost(FocusEvent e) {
                    if (getText().trim().isEmpty()) {
                        setText(placeholder);
                        setForeground(COLOR_TEXT_MUTED);
                        setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(COLOR_BORDER, 1, true),
                                BorderFactory.createEmptyBorder(8, 12, 8, 12)
                        ));
                    } else {
                        setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(COLOR_BORDER, 1, true),
                                BorderFactory.createEmptyBorder(8, 12, 8, 12)
                        ));
                    }
                }
            });
        }

        public String getCleanText() {
            String text = getText().trim();
            return text.equals(placeholder) ? "" : text;
        }

        public void reset() {
            setText(placeholder);
            setForeground(COLOR_TEXT_MUTED);
        }
    }

    /**
     * Flat UI Rounded Password Field.
     */
    public static class StyledPasswordField extends JPasswordField {
        private String placeholder;

        public StyledPasswordField(String placeholder) {
            this.placeholder = placeholder;
            setBackground(COLOR_INPUT);
            setForeground(COLOR_TEXT_MUTED);
            setFont(FONT_BODY);
            setCaretColor(COLOR_TEXT_MAIN);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(COLOR_BORDER, 1, true),
                    BorderFactory.createEmptyBorder(8, 12, 8, 12)
            ));
            setText(placeholder);
            setEchoChar((char) 0); // Display as regular text initially

            addFocusListener(new FocusListener() {
                @Override
                public void focusGained(FocusEvent e) {
                    String pwd = new String(getPassword());
                    if (pwd.equals(placeholder)) {
                        setText("");
                        setForeground(COLOR_TEXT_MAIN);
                        setEchoChar('•');
                        setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(COLOR_PRIMARY, 1, true),
                                BorderFactory.createEmptyBorder(8, 12, 8, 12)
                        ));
                    }
                }

                @Override
                public void focusLost(FocusEvent e) {
                    String pwd = new String(getPassword());
                    if (pwd.trim().isEmpty()) {
                        setText(placeholder);
                        setForeground(COLOR_TEXT_MUTED);
                        setEchoChar((char) 0);
                        setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(COLOR_BORDER, 1, true),
                                BorderFactory.createEmptyBorder(8, 12, 8, 12)
                        ));
                    } else {
                        setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(COLOR_BORDER, 1, true),
                                BorderFactory.createEmptyBorder(8, 12, 8, 12)
                        ));
                    }
                }
            });
        }

        public String getCleanPassword() {
            String pwd = new String(getPassword()).trim();
            return pwd.equals(placeholder) ? "" : pwd;
        }

        public void reset() {
            setText(placeholder);
            setForeground(COLOR_TEXT_MUTED);
            setEchoChar((char) 0);
        }
    }

    /**
     * Stylizes JTable for a modern SaaS datagrid.
     */
    public static void styleTable(JTable table) {
        table.setBackground(COLOR_CARD);
        table.setForeground(COLOR_TEXT_MAIN);
        table.setFont(FONT_BODY);
        table.setRowHeight(35);
        table.setGridColor(COLOR_BORDER);
        table.setSelectionBackground(COLOR_INPUT);
        table.setSelectionForeground(COLOR_PRIMARY);
        table.setShowVerticalLines(false);

        // Header Styling
        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BODY_BOLD);
        header.setBackground(COLOR_INPUT);
        header.setForeground(COLOR_TEXT_MAIN);
        
        // Custom Table Header Cell Renderer to bypass OS L&F drawing
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                                                           boolean isSel, boolean hasFoc,
                                                           int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSel, hasFoc, row, col);
                if (c instanceof JLabel) {
                    JLabel label = (JLabel) c;
                    label.setBackground(COLOR_INPUT);
                    label.setForeground(COLOR_TEXT_MAIN);
                    label.setFont(FONT_BODY_BOLD);
                    label.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 1, 1, COLOR_BORDER),
                            BorderFactory.createEmptyBorder(6, 10, 6, 10)
                    ));
                    label.setOpaque(true);
                }
                return c;
            }
        });

        // Cell Renderer for margins and center/left alignment
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus,
                                                           int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (c instanceof JLabel) {
                    JLabel label = (JLabel) c;
                    label.setBorder(new EmptyBorder(0, 10, 0, 10));
                    label.setBackground(isSelected ? COLOR_INPUT : COLOR_CARD);
                    label.setForeground(isSelected ? COLOR_PRIMARY : COLOR_TEXT_MAIN);
                }
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, renderer);
    }
}
