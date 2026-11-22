package com.matchmaker.ui;

import com.matchmaker.dao.UserDAO;
import com.matchmaker.exception.DuplicateRecordException;
import com.matchmaker.exception.InvalidInputException;
import com.matchmaker.util.UITheme;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;

public class RegisterFrame extends JFrame {
    private JTextField txtName, txtEmail, txtCity, txtDob, txtContact, txtUniversity, txtFaculty, txtInterests;
    private JPasswordField txtPassword;
    private JComboBox<String> cmbGender, cmbPreference, cmbYear;
    private JLabel lblPhotoName, lblUniIdName;
    private File selectedPhotoFile = null;
    private File selectedUniIdFile = null;

    public RegisterFrame() {
        setTitle("SoulSync - Create Profile");
        setSize(540, 680);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_DARK);
        setLayout(new BorderLayout(10, 12));
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(16, 22, 16, 22));

        JLabel lblHeader = new JLabel("Create Your SoulSync Profile", SwingConstants.CENTER);
        lblHeader.setFont(UITheme.FONT_TITLE);
        lblHeader.setForeground(UITheme.ACCENT);
        add(lblHeader, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridLayout(14, 2, 10, 8));
        formPanel.setBackground(UITheme.CARD_BG);
        formPanel.setBorder(new EmptyBorder(14, 16, 14, 16));

        formPanel.add(UITheme.createLabel("Full Name:", UITheme.FONT_BOLD, UITheme.TEXT_PRIMARY));
        txtName = new JTextField(); UITheme.styleField(txtName); formPanel.add(txtName);

        formPanel.add(UITheme.createLabel("Email:", UITheme.FONT_BOLD, UITheme.TEXT_PRIMARY));
        txtEmail = new JTextField(); UITheme.styleField(txtEmail); formPanel.add(txtEmail);

        formPanel.add(UITheme.createLabel("Password:", UITheme.FONT_BOLD, UITheme.TEXT_PRIMARY));
        txtPassword = new JPasswordField(); UITheme.styleField(txtPassword); formPanel.add(txtPassword);

        formPanel.add(UITheme.createLabel("My Gender:", UITheme.FONT_BOLD, UITheme.TEXT_PRIMARY));
        cmbGender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        styleCombo(cmbGender);
        formPanel.add(cmbGender);

        formPanel.add(UITheme.createLabel("Show Me On Feed:", UITheme.FONT_BOLD, UITheme.ACCENT));
        cmbPreference = new JComboBox<>(new String[]{"Boys", "Girls", "Both"});
        styleCombo(cmbPreference);
        formPanel.add(cmbPreference);

        formPanel.add(UITheme.createLabel("City:", UITheme.FONT_BOLD, UITheme.TEXT_PRIMARY));
        txtCity = new JTextField(); UITheme.styleField(txtCity); formPanel.add(txtCity);

        formPanel.add(UITheme.createLabel("Date of Birth (YYYY-MM-DD):", UITheme.FONT_BOLD, UITheme.TEXT_PRIMARY));
        txtDob = new JTextField("2004-01-15"); UITheme.styleField(txtDob); formPanel.add(txtDob);

        formPanel.add(UITheme.createLabel("Contact (Phone / IG):", UITheme.FONT_BOLD, UITheme.TEXT_PRIMARY));
        txtContact = new JTextField(); UITheme.styleField(txtContact); formPanel.add(txtContact);

        formPanel.add(UITheme.createLabel("University Name:", UITheme.FONT_BOLD, UITheme.TEXT_PRIMARY));
        txtUniversity = new JTextField(); UITheme.styleField(txtUniversity); formPanel.add(txtUniversity);

        formPanel.add(UITheme.createLabel("Faculty Name:", UITheme.FONT_BOLD, UITheme.TEXT_PRIMARY));
        txtFaculty = new JTextField(); UITheme.styleField(txtFaculty); formPanel.add(txtFaculty);

        formPanel.add(UITheme.createLabel("Year of Study:", UITheme.FONT_BOLD, UITheme.TEXT_PRIMARY));
        cmbYear = new JComboBox<>(new String[]{"1st Year", "2nd Year", "3rd Year", "4th Year", "Postgraduate"});
        styleCombo(cmbYear);
        formPanel.add(cmbYear);

        formPanel.add(UITheme.createLabel("Interests (comma separated):", UITheme.FONT_BOLD, UITheme.TEXT_PRIMARY));
        txtInterests = new JTextField("Music, Gaming, Travel"); UITheme.styleField(txtInterests); formPanel.add(txtInterests);

        // Profile Photo (Optional)
        formPanel.add(UITheme.createLabel("Profile Picture (Optional):", UITheme.FONT_BOLD, UITheme.TEXT_PRIMARY));
        JPanel photoPickerPanel = new JPanel(new BorderLayout(6, 0));
        photoPickerPanel.setBackground(UITheme.CARD_BG);
        JButton btnBrowsePhoto = new JButton("Choose Photo");
        UITheme.styleButton(btnBrowsePhoto, UITheme.SECONDARY);
        btnBrowsePhoto.setBorder(new EmptyBorder(6, 10, 6, 10));
        lblPhotoName = UITheme.createLabel("No file chosen", UITheme.FONT_BODY, UITheme.TEXT_MUTED);
        photoPickerPanel.add(btnBrowsePhoto, BorderLayout.WEST);
        photoPickerPanel.add(lblPhotoName, BorderLayout.CENTER);
        formPanel.add(photoPickerPanel);

        // University ID Photo (Compulsory)
        formPanel.add(UITheme.createLabel("University ID Photo (Required *):", UITheme.FONT_BOLD, UITheme.ACCENT));
        JPanel idPickerPanel = new JPanel(new BorderLayout(6, 0));
        idPickerPanel.setBackground(UITheme.CARD_BG);
        JButton btnBrowseId = new JButton("Upload Uni ID");
        UITheme.styleButton(btnBrowseId, UITheme.ACCENT);
        btnBrowseId.setBorder(new EmptyBorder(6, 10, 6, 10));
        lblUniIdName = UITheme.createLabel("Required *", UITheme.FONT_BODY, UITheme.DANGER);
        idPickerPanel.add(btnBrowseId, BorderLayout.WEST);
        idPickerPanel.add(lblUniIdName, BorderLayout.CENTER);
        formPanel.add(idPickerPanel);

        btnBrowsePhoto.addActionListener(e -> chooseImage(true));
        btnBrowseId.addActionListener(e -> chooseImage(false));

        JScrollPane scrollPane = new JScrollPane(formPanel);
        scrollPane.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));
        scrollPane.getViewport().setBackground(UITheme.CARD_BG);
        add(scrollPane, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        btnPanel.setBackground(UITheme.BG_DARK);
        JButton btnBack = new JButton("Back to Login");
        JButton btnRegister = new JButton("Create Account");
        UITheme.styleButton(btnBack, UITheme.SECONDARY);
        UITheme.styleButton(btnRegister, UITheme.ACCENT);
        btnPanel.add(btnBack);
        btnPanel.add(btnRegister);
        add(btnPanel, BorderLayout.SOUTH);

        btnBack.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });

        btnRegister.addActionListener(e -> handleRegister());
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setBackground(UITheme.INPUT_BG);
        combo.setForeground(UITheme.TEXT_PRIMARY);
        combo.setFont(UITheme.FONT_BODY);
    }

    private void chooseImage(boolean isProfilePhoto) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(isProfilePhoto ? "Select Profile Picture" : "Select University ID Card Picture");
        chooser.setFileFilter(new FileNameExtensionFilter("Image Files (JPG, PNG)", "jpg", "jpeg", "png"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            if (isProfilePhoto) {
                selectedPhotoFile = chooser.getSelectedFile();
                lblPhotoName.setText(selectedPhotoFile.getName());
                lblPhotoName.setForeground(UITheme.SUCCESS);
            } else {
                selectedUniIdFile = chooser.getSelectedFile();
                lblUniIdName.setText(selectedUniIdFile.getName());
                lblUniIdName.setForeground(UITheme.SUCCESS);
            }
        }
    }

    private String copyFileToFolder(File sourceFile, String folderName, String prefix) throws Exception {
        if (sourceFile == null || !sourceFile.exists()) return null;
        File dir = new File(folderName);
        if (!dir.exists()) dir.mkdirs();

        String origName = sourceFile.getName();
        String ext = origName.contains(".") ? origName.substring(origName.lastIndexOf(".")) : ".jpg";
        File destFile = new File(dir, prefix + "_" + System.currentTimeMillis() + ext);
        Files.copy(sourceFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        return folderName + "/" + destFile.getName();
    }

    private void handleRegister() {
        try {
            if (selectedUniIdFile == null || !selectedUniIdFile.exists()) {
                throw new InvalidInputException("Please upload a picture of your University ID before registering.");
            }

            LocalDate dob = LocalDate.parse(txtDob.getText().trim());
            String[] rawInterests = txtInterests.getText().split(",");
            ArrayList<String> interests = new ArrayList<>(Arrays.asList(rawInterests));

            String savedPhotoPath = copyFileToFolder(selectedPhotoFile, "avatars", "avatar");
            String savedUniIdPath = copyFileToFolder(selectedUniIdFile, "uni_ids", "id");

            UserDAO dao = new UserDAO();
            dao.registerMember(
                txtName.getText(),
                txtEmail.getText(),
                new String(txtPassword.getPassword()),
                cmbGender.getSelectedItem().toString(),
                cmbPreference.getSelectedItem().toString(),
                txtCity.getText(),
                dob,
                txtContact.getText(),
                txtUniversity.getText(),
                txtFaculty.getText(),
                cmbYear.getSelectedItem().toString(),
                savedPhotoPath,
                savedUniIdPath,
                interests
            );

            JOptionPane.showMessageDialog(this, "Account created! Your University ID has been submitted for Admin verification.");
            new LoginFrame().setVisible(true);
            dispose();
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid Date format! Use YYYY-MM-DD (e.g., 2003-08-15).", "Input Error", JOptionPane.WARNING_MESSAGE);
        } catch (InvalidInputException | DuplicateRecordException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}