package com.matchmaker.ui;

import com.matchmaker.dao.UserDAO;
import com.matchmaker.exception.UnauthorizedAccessException;
import com.matchmaker.model.User;
import com.matchmaker.util.UITheme;
import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class LoginFrame extends JFrame {
    private JTextField txtEmail;
    private JPasswordField txtPassword;

    public LoginFrame() {
        setTitle("SoulSync Matchmaker - Login");
        setSize(430, 380);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_DARK);
        setLayout(new GridBagLayout());

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(UITheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1),
            new EmptyBorder(25, 30, 25, 30)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;

        JLabel lblTitle = new JLabel("SoulSync", SwingConstants.CENTER);
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.ACCENT);
        gbc.gridy = 0;
        card.add(lblTitle, gbc);

        JLabel lblSub = new JLabel("Sign in to find your match", SwingConstants.CENTER);
        lblSub.setFont(UITheme.FONT_BODY);
        lblSub.setForeground(UITheme.TEXT_MUTED);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 16, 0);
        card.add(lblSub, gbc);

        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.gridy = 2;
        card.add(UITheme.createLabel("Email Address", UITheme.FONT_BOLD, UITheme.TEXT_MUTED), gbc);

        txtEmail = new JTextField(20);
        UITheme.styleField(txtEmail);
        gbc.gridy = 3;
        card.add(txtEmail, gbc);

        gbc.gridy = 4;
        card.add(UITheme.createLabel("Password", UITheme.FONT_BOLD, UITheme.TEXT_MUTED), gbc);

        txtPassword = new JPasswordField(20);
        UITheme.styleField(txtPassword);
        gbc.gridy = 5;
        card.add(txtPassword, gbc);

        JButton btnLogin = new JButton("Sign In");
        UITheme.styleButton(btnLogin, UITheme.ACCENT);
        gbc.gridy = 6;
        gbc.insets = new Insets(16, 0, 6, 0);
        card.add(btnLogin, gbc);

        JButton btnRegister = new JButton("Create New Account");
        UITheme.styleButton(btnRegister, UITheme.SECONDARY);
        gbc.gridy = 7;
        gbc.insets = new Insets(4, 0, 0, 0);
        card.add(btnRegister, gbc);

        add(card);

        btnLogin.addActionListener(e -> handleLogin());
        btnRegister.addActionListener(e -> {
            new RegisterFrame().setVisible(true);
            dispose();
        });
    }

    private void handleLogin() {
        try {
            UserDAO dao = new UserDAO();
            User loggedInUser = dao.login(txtEmail.getText(), new String(txtPassword.getPassword()));

            if ("ADMIN".equals(loggedInUser.getRoleName())) {
                new AdminDashboardFrame(loggedInUser).setVisible(true);
            } else {
                new MemberDashboardFrame(loggedInUser).setVisible(true);
            }
            dispose();
        } catch (UnauthorizedAccessException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Access Denied", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}


//m=gg
