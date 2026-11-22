package com.matchmaker.ui;

import com.matchmaker.dao.AdminDAO;
import com.matchmaker.dao.UserDAO;
import com.matchmaker.exception.InvalidInputException;
import com.matchmaker.model.User;
import com.matchmaker.util.UITheme;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class AdminDashboardFrame extends JFrame {
    private AdminDAO adminDAO = new AdminDAO();
    private UserDAO userDAO = new UserDAO();
    private DefaultTableModel usersModel, reportsModel;

    public AdminDashboardFrame(User admin) {
        setTitle("SoulSync - Administrator Dashboard (" + admin.getFullName() + ")");
        setSize(840, 540);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_DARK);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.CARD_BG);
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_COLOR),
            new EmptyBorder(10, 16, 10, 16)
        ));
        topBar.add(UITheme.createLabel("SoulSync Admin Control Panel", UITheme.FONT_HEADING, UITheme.ACCENT), BorderLayout.WEST);

        JButton btnLogout = new JButton("Logout");
        UITheme.styleButton(btnLogout, UITheme.SECONDARY);
        btnLogout.addActionListener(e -> { new LoginFrame().setVisible(true); dispose(); });
        topBar.add(btnLogout, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BOLD);
        tabs.addTab("  Manage & Verify Members  ", buildUsersTab());
        tabs.addTab("  Moderation & Reports  ", buildReportsTab());
        add(tabs, BorderLayout.CENTER);

        loadData();
    }

    private JPanel buildUsersTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UITheme.BG_DARK);
        panel.setBorder(new EmptyBorder(14, 16, 14, 16));

        usersModel = new DefaultTableModel(new String[]{"ID", "Name", "University", "Role", "Uni ID", "Verified", "Status"}, 0);
        JTable tblUsers = new JTable(usersModel);
        JScrollPane scrollUsers = new JScrollPane(tblUsers);
        UITheme.styleTable(tblUsers, scrollUsers);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        btns.setBackground(UITheme.BG_DARK);
        JButton btnViewId = new JButton("View University ID");
        JButton btnVerify = new JButton("Approve Verification");
        JButton btnDeactivate = new JButton("Deactivate Account");

        UITheme.styleButton(btnViewId, UITheme.SECONDARY);
        UITheme.styleButton(btnVerify, UITheme.SUCCESS);
        UITheme.styleButton(btnDeactivate, UITheme.DANGER);

        btns.add(btnViewId);
        btns.add(btnVerify);
        btns.add(btnDeactivate);

        btnViewId.addActionListener(e -> {
            int row = tblUsers.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a member first.");
                return;
            }
            int userId = Integer.parseInt(usersModel.getValueAt(row, 0).toString());
            String studentName = usersModel.getValueAt(row, 1).toString();
            showUniIdDialog(userId, studentName);
        });

        btnVerify.addActionListener(e -> {
            int row = tblUsers.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a member first.");
                return;
            }
            int userId = Integer.parseInt(usersModel.getValueAt(row, 0).toString());
            try {
                adminDAO.verifyUser(userId);
                loadData();
                JOptionPane.showMessageDialog(this, "User verified!");
            } catch (InvalidInputException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Verification Blocked", JOptionPane.WARNING_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        btnDeactivate.addActionListener(e -> {
            int row = tblUsers.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(this, "Select a member first.");
                return;
            }
            int userId = Integer.parseInt(usersModel.getValueAt(row, 0).toString());
            try {
                userDAO.deactivateUser(userId);
                loadData();
                JOptionPane.showMessageDialog(this, "User account deactivated.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        panel.add(scrollUsers, BorderLayout.CENTER);
        panel.add(btns, BorderLayout.SOUTH);
        return panel;
    }

    private void showUniIdDialog(int userId, String studentName) {
        try {
            String path = adminDAO.getUserUniIdPath(userId);
            if (path == null || path.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, studentName + " has not uploaded a University ID picture.", "No ID Found", JOptionPane.WARNING_MESSAGE);
                return;
            }
            File imgFile = new File(path);
            if (!imgFile.exists()) {
                JOptionPane.showMessageDialog(this, "University ID file not found on disk: " + path, "File Missing", JOptionPane.ERROR_MESSAGE);
                return;
            }

            BufferedImage img = ImageIO.read(imgFile);
            int maxW = 520;
            int maxH = 340;
            double scale = Math.min((double) maxW / img.getWidth(), (double) maxH / img.getHeight());
            int newW = (int) (img.getWidth() * scale);
            int newH = (int) (img.getHeight() * scale);
            Image scaled = img.getScaledInstance(newW, newH, Image.SCALE_SMOOTH);

            JDialog dialog = new JDialog(this, "University ID - " + studentName, true);
            dialog.getContentPane().setBackground(UITheme.BG_DARK);
            dialog.setLayout(new BorderLayout(10, 10));
            ((JPanel) dialog.getContentPane()).setBorder(new EmptyBorder(14, 14, 14, 14));

            JLabel lblImg = new JLabel(new ImageIcon(scaled), SwingConstants.CENTER);
            lblImg.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));
            dialog.add(lblImg, BorderLayout.CENTER);

            JButton btnClose = new JButton("Close");
            UITheme.styleButton(btnClose, UITheme.SECONDARY);
            btnClose.addActionListener(ev -> dialog.dispose());
            dialog.add(btnClose, BorderLayout.SOUTH);

            dialog.pack();
            dialog.setLocationRelativeTo(this);
            dialog.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not open University ID image: " + ex.getMessage());
        }
    }

    private JPanel buildReportsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(UITheme.BG_DARK);
        panel.setBorder(new EmptyBorder(14, 16, 14, 16));

        reportsModel = new DefaultTableModel(new String[]{"Report ID", "Reporter", "Reported ID", "Reported User", "Reason", "Status"}, 0);
        JTable tblReports = new JTable(reportsModel);
        JScrollPane scrollReports = new JScrollPane(tblReports);
        UITheme.styleTable(tblReports, scrollReports);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        btns.setBackground(UITheme.BG_DARK);
        JButton btnBan = new JButton("Resolve & Deactivate User");
        JButton btnDismiss = new JButton("Mark Resolved Only");
        UITheme.styleButton(btnBan, UITheme.DANGER);
        UITheme.styleButton(btnDismiss, UITheme.SECONDARY);
        btns.add(btnBan);
        btns.add(btnDismiss);

        btnBan.addActionListener(e -> {
            int row = tblReports.getSelectedRow();
            if (row == -1) return;
            int reportId = Integer.parseInt(reportsModel.getValueAt(row, 0).toString());
            int reportedUserId = Integer.parseInt(reportsModel.getValueAt(row, 2).toString());
            try {
                userDAO.deactivateUser(reportedUserId);
                adminDAO.resolveReport(reportId);
                loadData();
                JOptionPane.showMessageDialog(this, "Reported user deactivated and case closed.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        btnDismiss.addActionListener(e -> {
            int row = tblReports.getSelectedRow();
            if (row == -1) return;
            int reportId = Integer.parseInt(reportsModel.getValueAt(row, 0).toString());
            try {
                adminDAO.resolveReport(reportId);
                loadData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        });

        panel.add(scrollReports, BorderLayout.CENTER);
        panel.add(btns, BorderLayout.SOUTH);
        return panel;
    }

    private void loadData() {
        try {
            usersModel.setRowCount(0);
            for (String[] row : adminDAO.getAllMembers()) usersModel.addRow(row);

            reportsModel.setRowCount(0);
            for (String[] row : adminDAO.getAllReports()) reportsModel.addRow(row);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Load Error: " + ex.getMessage());
        }
    }
}