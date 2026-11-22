package com.matchmaker.ui;

import com.matchmaker.dao.MatchDAO;
import com.matchmaker.dao.UserDAO;
import com.matchmaker.exception.DailyLimitExceededException;
import com.matchmaker.model.User;
import com.matchmaker.service.CompatibilityCalculator;
import com.matchmaker.service.HobbyMatchStrategy;
import com.matchmaker.service.MatchService;
import com.matchmaker.util.UITheme;
import java.awt.*;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

public class MemberDashboardFrame extends JFrame {
    private User currentUser;
    private UserDAO userDAO = new UserDAO();
    private MatchDAO matchDAO = new MatchDAO();
    private MatchService matchService = new MatchService();
    private CompatibilityCalculator calculator = new HobbyMatchStrategy();

    private ArrayList<User> candidates = new ArrayList<>();
    private int currentIndex = 0;
    private JLabel lblCandidateInfo, lblMatchScore, lblUniIdStatus;
    private AvatarBadge avatarBadge;
    private AvatarBadge myAvatarBadge;

    private DefaultTableModel searchModel, matchesModel, proposalsModel, admirersModel;
    private ArrayList<Object[]> mutualMatchObjects = new ArrayList<>();

    public MemberDashboardFrame(User user) {
        this.currentUser = user;
        setTitle("SoulSync - " + user.getFullName() + " [" + user.getRoleName() + "]");
        setSize(900, 660);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_DARK);

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.CARD_BG);
        topBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_COLOR),
            new EmptyBorder(10, 16, 10, 16)
        ));

        JLabel lblBrand = UITheme.createLabel("SoulSync", UITheme.FONT_HEADING, UITheme.ACCENT);
        JLabel lblUserStatus = UITheme.createLabel(
            "   |   " + user.getFullName() + "  •  " + user.getRoleName() + "  •  Feed: " + user.getGenderPreference() + "  •  Daily Likes: " + user.getDailyLikeLimit(),
            UITheme.FONT_BODY, UITheme.TEXT_MUTED
        );
        JPanel leftHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 4));
        leftHeader.setBackground(UITheme.CARD_BG);
        leftHeader.add(lblBrand);
        leftHeader.add(lblUserStatus);

        JButton btnLogout = new JButton("Logout");
        UITheme.styleButton(btnLogout, UITheme.SECONDARY);
        btnLogout.addActionListener(e -> { new LoginFrame().setVisible(true); dispose(); });

        topBar.add(leftHeader, BorderLayout.WEST);
        topBar.add(btnLogout, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_BOLD);
        tabs.addTab("  Discover & Swipe  ", buildDiscoverTab());
        tabs.addTab("  Search & My Profile  ", buildSearchAndProfileTab());
        tabs.addTab("  Matches & Dates  ", buildMatchesTab());
        tabs.addTab("  VIP & Admirers  ", buildVipTab());
        add(tabs, BorderLayout.CENTER);

        loadCandidates();
        refreshMatchesAndProposals();
    }

    private JPanel buildDiscoverTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UITheme.BG_DARK);
        panel.setBorder(new EmptyBorder(18, 40, 18, 40));

        JPanel profileCard = new JPanel(new BorderLayout(8, 8));
        profileCard.setBackground(UITheme.CARD_BG);
        profileCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1),
            new EmptyBorder(18, 24, 18, 24)
        ));

        JPanel cardHeader = new JPanel(new BorderLayout());
        cardHeader.setBackground(UITheme.CARD_BG);

        lblMatchScore = new JLabel("Compatibility: --%", SwingConstants.CENTER);
        lblMatchScore.setFont(UITheme.FONT_HEADING);
        lblMatchScore.setForeground(UITheme.SUCCESS);

        avatarBadge = new AvatarBadge();
        JPanel badgeWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        badgeWrapper.setBackground(UITheme.CARD_BG);
        badgeWrapper.add(avatarBadge);

        cardHeader.add(lblMatchScore, BorderLayout.NORTH);
        cardHeader.add(badgeWrapper, BorderLayout.CENTER);

        lblCandidateInfo = new JLabel("Loading profiles...", SwingConstants.CENTER);
        lblCandidateInfo.setFont(UITheme.FONT_BODY);
        lblCandidateInfo.setForeground(UITheme.TEXT_PRIMARY);

        profileCard.add(cardHeader, BorderLayout.NORTH);
        profileCard.add(lblCandidateInfo, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 8));
        btnPanel.setBackground(UITheme.BG_DARK);

        JButton btnPass = new JButton("✕  PASS");
        JButton btnLike = new JButton("♥  LIKE");
        JButton btnReport = new JButton("Report");

        UITheme.styleButton(btnPass, UITheme.DANGER);
        UITheme.styleButton(btnLike, UITheme.SUCCESS);
        UITheme.styleButton(btnReport, UITheme.SECONDARY);

        btnPass.addActionListener(e -> handleSwipe("PASS"));
        btnLike.addActionListener(e -> handleSwipe("LIKE"));
        btnReport.addActionListener(e -> handleReport());

        btnPanel.add(btnPass);
        btnPanel.add(btnLike);
        btnPanel.add(btnReport);

        panel.add(profileCard, BorderLayout.CENTER);
        panel.add(btnPanel, BorderLayout.SOUTH);
        return panel;
    }

    private void loadCandidates() {
        try {
            candidates = userDAO.searchCandidates(currentUser, "");
            currentIndex = 0;
            showCurrentCandidate();
        } catch (Exception ex) {
            lblCandidateInfo.setText("Error loading candidates: " + ex.getMessage());
        }
    }

    private void showCurrentCandidate() {
        if (candidates.isEmpty() || currentIndex >= candidates.size()) {
            avatarBadge.setVisible(false);
            lblMatchScore.setText("All Caught Up!");
            lblMatchScore.setForeground(UITheme.ACCENT);
            lblCandidateInfo.setText("<html><center><font color='#A4B0BE'>No more profiles matching your preference (" +
                    currentUser.getGenderPreference() + ").<br>You can change your feed preference in Search & My Profile!</font></center></html>");
            return;
        }
        avatarBadge.setVisible(true);
        User c = candidates.get(currentIndex);
        avatarBadge.setProfile(c.getFullName(), c.isVerified(), c.getPhotoPath());

        int score = calculator.calculateMatchPercentage(currentUser, c);
        lblMatchScore.setForeground(UITheme.SUCCESS);
        lblMatchScore.setText(score + "% Compatibility Match");

        StringBuilder tagsHtml = new StringBuilder();
        for (String tag : c.getInterests()) {
            tagsHtml.append("<span style='background-color:#2C313F; color:#FF5A3C; padding:4px 10px;'>")
                    .append(tag).append("</span>&nbsp;&nbsp;");
        }

        String verifiedBadge = c.isVerified() ? " <font color='#27AE60'>[VERIFIED]</font>" : "";
        lblCandidateInfo.setText("<html><center>" +
                "<h2 style='color:#F5F6FA; margin-bottom:2px;'>" + c.getFullName() + ", " + c.getAge() + verifiedBadge + "</h2>" +
                "<p style='color:#FF5A3C; margin:2px 0px; font-weight:bold;'>" + c.getUniversity() + "</p>" +
                "<p style='color:#F5F6FA; margin:2px 0px;'>" + c.getFaculty() + "  •  " + c.getYearOfStudy() + "</p>" +
                "<p style='color:#A4B0BE; margin:4px 0px 10px 0px;'>" + c.getGender() + "  •  " + c.getCity() + "</p>" +
                "<div>" + tagsHtml + "</div>" +
                "</center></html>");
    }

    private void handleSwipe(String action) {
        if (candidates.isEmpty() || currentIndex >= candidates.size()) return;
        User target = candidates.get(currentIndex);
        try {
            boolean isMatch = matchService.swipeUser(currentUser, target.getUserId(), action);
            if (isMatch) {
                JOptionPane.showMessageDialog(this, "IT'S A MATCH with " + target.getFullName() + "!\nContact details unlocked in Matches & Dates.");
                refreshMatchesAndProposals();
            }
            currentIndex++;
            showCurrentCandidate();
        } catch (DailyLimitExceededException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Limit Reached", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void handleReport() {
        if (candidates.isEmpty() || currentIndex >= candidates.size()) return;
        User target = candidates.get(currentIndex);
        String reason = JOptionPane.showInputDialog(this, "Reason for reporting " + target.getFullName() + ":");
        if (reason != null && !reason.trim().isEmpty()) {
            try {
                matchDAO.reportUser(currentUser.getUserId(), target.getUserId(), reason.trim());
                JOptionPane.showMessageDialog(this, "Report submitted to Admin.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error reporting user: " + ex.getMessage());
            }
        }
    }

    private JPanel buildSearchAndProfileTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UITheme.BG_DARK);
        panel.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filterBar.setBackground(UITheme.CARD_BG);
        filterBar.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1));

        JTextField txtCityFilter = new JTextField(14);
        UITheme.styleField(txtCityFilter);
        JCheckBox chkVerified = new JCheckBox("Verified Only");
        chkVerified.setBackground(UITheme.CARD_BG);
        chkVerified.setForeground(UITheme.TEXT_PRIMARY);
        chkVerified.setFont(UITheme.FONT_BODY);

        JButton btnSearch = new JButton("Search Members");
        UITheme.styleButton(btnSearch, UITheme.ACCENT);

        filterBar.add(UITheme.createLabel("City:", UITheme.FONT_BOLD, UITheme.TEXT_PRIMARY));
        filterBar.add(txtCityFilter);
        filterBar.add(chkVerified);
        filterBar.add(btnSearch);

        searchModel = new DefaultTableModel(new String[]{"Name", "Age", "Gender", "University", "Year", "City", "Verified", "Match %"}, 0);
        JTable tblSearch = new JTable(searchModel);
        JScrollPane scrollSearch = new JScrollPane(tblSearch);
        UITheme.styleTable(tblSearch, scrollSearch);

        btnSearch.addActionListener(e -> {
            try {
                searchModel.setRowCount(0);
                ArrayList<User> results = chkVerified.isSelected()
                        ? userDAO.searchCandidates(currentUser, txtCityFilter.getText(), true)
                        : userDAO.searchCandidates(currentUser, txtCityFilter.getText());
                for (User u : results) {
                    searchModel.addRow(new Object[]{u.getFullName(), u.getAge(), u.getGender(), u.getUniversity(),
                        u.getYearOfStudy(), u.getCity(), u.isVerified() ? "Yes" : "No", calculator.calculateMatchPercentage(currentUser, u) + "%"});
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Search Error: " + ex.getMessage());
            }
        });

        // Bottom Profile, Feed Preference & Photo Update Section
        JPanel updatePanel = new JPanel(new BorderLayout(16, 8));
        updatePanel.setBackground(UITheme.CARD_BG);
        updatePanel.setBorder(UITheme.createTitledBorder("My Profile, Photos & Feed Preference"));

        // Left: Live Avatar Preview + Change Photo Button
        JPanel photoPanel = new JPanel(new BorderLayout(4, 6));
        photoPanel.setBackground(UITheme.CARD_BG);
        photoPanel.setBorder(new EmptyBorder(4, 12, 6, 8));

        myAvatarBadge = new AvatarBadge();
        myAvatarBadge.setProfile(currentUser.getFullName(), currentUser.isVerified(), currentUser.getPhotoPath());

        JButton btnChangePhoto = new JButton("Change Profile Photo");
        UITheme.styleButton(btnChangePhoto, UITheme.SECONDARY);
        btnChangePhoto.setBorder(new EmptyBorder(6, 12, 6, 12));
        btnChangePhoto.addActionListener(e -> handleUploadPhoto(true));

        photoPanel.add(myAvatarBadge, BorderLayout.CENTER);
        photoPanel.add(btnChangePhoto, BorderLayout.SOUTH);

        // Right: City, Contact, Feed Preference & Uni ID Upload
        JPanel fieldsPanel = new JPanel(new GridBagLayout());
        fieldsPanel.setBackground(UITheme.CARD_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 8);
        gbc.anchor = GridBagConstraints.WEST;

        JTextField txtMyCity = new JTextField(currentUser.getCity(), 14);
        UITheme.styleField(txtMyCity);

        JComboBox<String> cmbMyPref = new JComboBox<>(new String[]{"Boys", "Girls", "Both"});
        cmbMyPref.setSelectedItem(currentUser.getGenderPreference());
        cmbMyPref.setBackground(UITheme.INPUT_BG);
        cmbMyPref.setForeground(UITheme.TEXT_PRIMARY);
        cmbMyPref.setFont(UITheme.FONT_BODY);

        JTextField txtMyContact = new JTextField(currentUser.getContactInfo(), 22);
        UITheme.styleField(txtMyContact);

        boolean hasUniId = currentUser.getUniIdPath() != null && !currentUser.getUniIdPath().isEmpty();
        lblUniIdStatus = UITheme.createLabel(
            hasUniId ? "Uni ID Uploaded" : "Uni ID Missing (Required for Verification)",
            UITheme.FONT_BOLD,
            hasUniId ? UITheme.SUCCESS : UITheme.DANGER
        );

        JButton btnUploadId = new JButton("Upload / Update Uni ID");
        UITheme.styleButton(btnUploadId, UITheme.SECONDARY);
        btnUploadId.setBorder(new EmptyBorder(6, 12, 6, 12));
        btnUploadId.addActionListener(e -> handleUploadPhoto(false));

        JButton btnUpdate = new JButton("Save Profile Changes");
        UITheme.styleButton(btnUpdate, UITheme.SUCCESS);

        gbc.gridx = 0; gbc.gridy = 0;
        fieldsPanel.add(UITheme.createLabel("City:", UITheme.FONT_BOLD, UITheme.TEXT_PRIMARY), gbc);
        gbc.gridx = 1;
        fieldsPanel.add(txtMyCity, gbc);

        gbc.gridx = 2;
        fieldsPanel.add(UITheme.createLabel("Show Me:", UITheme.FONT_BOLD, UITheme.ACCENT), gbc);
        gbc.gridx = 3;
        fieldsPanel.add(cmbMyPref, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        fieldsPanel.add(UITheme.createLabel("Contact:", UITheme.FONT_BOLD, UITheme.TEXT_PRIMARY), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3;
        fieldsPanel.add(txtMyContact, gbc);

        gbc.gridwidth = 1; gbc.gridx = 0; gbc.gridy = 2;
        fieldsPanel.add(UITheme.createLabel("University ID:", UITheme.FONT_BOLD, UITheme.TEXT_PRIMARY), gbc);
        gbc.gridx = 1; gbc.gridwidth = 2;
        fieldsPanel.add(lblUniIdStatus, gbc);
        gbc.gridx = 3; gbc.gridwidth = 1;
        fieldsPanel.add(btnUploadId, gbc);

        gbc.gridx = 1; gbc.gridy = 3; gbc.gridwidth = 2;
        fieldsPanel.add(btnUpdate, gbc);

        btnUpdate.addActionListener(e -> {
            try {
                String newPref = cmbMyPref.getSelectedItem().toString();
                userDAO.updateProfile(currentUser.getUserId(), txtMyCity.getText(), txtMyContact.getText(), newPref);
                currentUser.setCity(txtMyCity.getText());
                currentUser.setContactInfo(txtMyContact.getText());
                currentUser.setGenderPreference(newPref);
                loadCandidates(); // Refresh discovery feed with new preference
                JOptionPane.showMessageDialog(this, "Profile updated! Discovery feed refreshed for: " + newPref);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Update Error: " + ex.getMessage());
            }
        });

        updatePanel.add(photoPanel, BorderLayout.WEST);
        updatePanel.add(fieldsPanel, BorderLayout.CENTER);

        panel.add(filterBar, BorderLayout.NORTH);
        panel.add(scrollSearch, BorderLayout.CENTER);
        panel.add(updatePanel, BorderLayout.SOUTH);
        return panel;
    }

    private void handleUploadPhoto(boolean isProfilePhoto) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(isProfilePhoto ? "Select New Profile Picture" : "Select University ID Picture");
        chooser.setFileFilter(new FileNameExtensionFilter("Image Files (JPG, PNG)", "jpg", "jpeg", "png"));

        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File selectedFile = chooser.getSelectedFile();
            try {
                String folder = isProfilePhoto ? "avatars" : "uni_ids";
                String prefix = isProfilePhoto ? "avatar" : "id";
                File dir = new File(folder);
                if (!dir.exists()) dir.mkdirs();

                String origName = selectedFile.getName();
                String ext = origName.contains(".") ? origName.substring(origName.lastIndexOf(".")) : ".jpg";
                File destFile = new File(dir, prefix + "_" + currentUser.getUserId() + "_" + System.currentTimeMillis() + ext);
                Files.copy(selectedFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

                String savedPath = folder + "/" + destFile.getName();
                if (isProfilePhoto) {
                    userDAO.updateProfilePhoto(currentUser.getUserId(), savedPath);
                    currentUser.setPhotoPath(savedPath);
                    myAvatarBadge.setProfile(currentUser.getFullName(), currentUser.isVerified(), savedPath);
                    JOptionPane.showMessageDialog(this, "Profile picture updated!");
                } else {
                    userDAO.updateUniIdPhoto(currentUser.getUserId(), savedPath);
                    currentUser.setUniIdPath(savedPath);
                    lblUniIdStatus.setText("Uni ID Uploaded");
                    lblUniIdStatus.setForeground(UITheme.SUCCESS);
                    JOptionPane.showMessageDialog(this, "University ID uploaded! An Admin can now review and verify your account.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error uploading image: " + ex.getMessage(), "Upload Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel buildMatchesTab() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 12, 12));
        panel.setBackground(UITheme.BG_DARK);
        panel.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        topPanel.setBackground(UITheme.CARD_BG);
        topPanel.setBorder(UITheme.createTitledBorder("Mutual Matches (Contact Details Unlocked)"));

        matchesModel = new DefaultTableModel(new String[]{"Match ID", "Name", "University", "City", "Contact Info"}, 0);
        JTable tblMatches = new JTable(matchesModel);
        JScrollPane scrollMatches = new JScrollPane(tblMatches);
        UITheme.styleTable(tblMatches, scrollMatches);

        JPanel matchBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        matchBtns.setBackground(UITheme.CARD_BG);
        JButton btnExport = new JButton("Export Contact Card (.txt)");
        JButton btnPropose = new JButton("Send Date Proposal");
        UITheme.styleButton(btnExport, UITheme.SECONDARY);
        UITheme.styleButton(btnPropose, UITheme.ACCENT);
        matchBtns.add(btnExport);
        matchBtns.add(btnPropose);

        btnExport.addActionListener(e -> {
            int row = tblMatches.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select a match first."); return; }
            try {
                User partner = (User) mutualMatchObjects.get(row)[1];
                String fileName = matchService.exportContactCard(currentUser, partner);
                JOptionPane.showMessageDialog(this, "Saved contact card to project folder:\n" + fileName);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "File Error: " + ex.getMessage());
            }
        });

        btnPropose.addActionListener(e -> {
            int row = tblMatches.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select a match first."); return; }
            int matchId = (Integer) mutualMatchObjects.get(row)[0];
            String activity = JOptionPane.showInputDialog(this, "Activity (e.g., Coffee, Lunch, Movie):");
            String venue = JOptionPane.showInputDialog(this, "Venue (e.g., Barista Colombo 07):");
            String dateStr = JOptionPane.showInputDialog(this, "Date & Time (YYYY-MM-DD HH:MM):", "2026-12-01 16:30");
            if (activity != null && venue != null && dateStr != null) {
                try {
                    LocalDateTime dt = LocalDateTime.parse(dateStr.trim(), DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
                    matchDAO.sendDateProposal(matchId, currentUser.getUserId(), activity, venue, dt);
                    refreshMatchesAndProposals();
                    JOptionPane.showMessageDialog(this, "Date proposal sent!");
                } catch (DateTimeParseException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid date/time format! Use YYYY-MM-DD HH:MM");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
                }
            }
        });

        topPanel.add(scrollMatches, BorderLayout.CENTER);
        topPanel.add(matchBtns, BorderLayout.SOUTH);

        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        bottomPanel.setBackground(UITheme.CARD_BG);
        bottomPanel.setBorder(UITheme.createTitledBorder("Date Proposals"));

        proposalsModel = new DefaultTableModel(new String[]{"ID", "Proposed By", "Activity", "Venue", "Date & Time", "Status"}, 0);
        JTable tblProposals = new JTable(proposalsModel);
        JScrollPane scrollProposals = new JScrollPane(tblProposals);
        UITheme.styleTable(tblProposals, scrollProposals);

        JPanel propBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 4));
        propBtns.setBackground(UITheme.CARD_BG);
        JButton btnAccept = new JButton("Accept Date");
        JButton btnDecline = new JButton("Decline Date");
        UITheme.styleButton(btnAccept, UITheme.SUCCESS);
        UITheme.styleButton(btnDecline, UITheme.DANGER);
        propBtns.add(btnAccept);
        propBtns.add(btnDecline);

        btnAccept.addActionListener(e -> respondProposal(tblProposals, "ACCEPTED"));
        btnDecline.addActionListener(e -> respondProposal(tblProposals, "DECLINED"));

        bottomPanel.add(scrollProposals, BorderLayout.CENTER);
        bottomPanel.add(propBtns, BorderLayout.SOUTH);

        panel.add(topPanel);
        panel.add(bottomPanel);
        return panel;
    }

    private void respondProposal(JTable table, String status) {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Select a proposal first."); return; }
        int proposalId = Integer.parseInt(proposalsModel.getValueAt(row, 0).toString());
        try {
            matchDAO.respondToProposal(proposalId, status);
            refreshMatchesAndProposals();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void refreshMatchesAndProposals() {
        try {
            matchesModel.setRowCount(0);
            mutualMatchObjects = matchDAO.getMutualMatches(currentUser.getUserId());
            for (Object[] obj : mutualMatchObjects) {
                User p = (User) obj[1];
                matchesModel.addRow(new Object[]{obj[0], p.getFullName(), p.getUniversity(), p.getCity(), p.getContactInfo()});
            }

            proposalsModel.setRowCount(0);
            for (String[] row : matchDAO.getDateProposals(currentUser.getUserId())) {
                proposalsModel.addRow(row);
            }
        } catch (Exception ex) {
            System.err.println("Refresh error: " + ex.getMessage());
        }
    }

    private JPanel buildVipTab() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(UITheme.BG_DARK);
        panel.setBorder(new EmptyBorder(18, 24, 18, 24));

        admirersModel = new DefaultTableModel(new String[]{"User ID", "Name", "Gender", "City"}, 0);
        JTable tblAdmirers = new JTable(admirersModel);
        JScrollPane scrollAdmirers = new JScrollPane(tblAdmirers);
        UITheme.styleTable(tblAdmirers, scrollAdmirers);

        if (currentUser.canSeeAdmirers()) {
            panel.add(UITheme.createLabel("VIP Perk Active: People Who Already Liked You", UITheme.FONT_HEADING, UITheme.ACCENT), BorderLayout.NORTH);
            panel.add(scrollAdmirers, BorderLayout.CENTER);
            try {
                for (String[] row : matchDAO.getAdmirers(currentUser.getUserId())) {
                    admirersModel.addRow(row);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error loading admirers: " + ex.getMessage());
            }
        } else {
            JPanel vipCard = new JPanel(new BorderLayout(10, 10));
            vipCard.setBackground(UITheme.CARD_BG);
            vipCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1),
                new EmptyBorder(30, 30, 30, 30)
            ));

            JLabel lblLocked = new JLabel("<html><center>" +
                    "<h2 style='color:#FF5A3C;'>Upgrade to SoulSync VIP</h2>" +
                    "<p style='color:#F5F6FA; font-size:12px;'>• Unlimited Daily Likes (No 5-like cap)<br><br>" +
                    "• See Everyone Who Already Liked You Before Swiping</p></center></html>", SwingConstants.CENTER);

            JButton btnUpgrade = new JButton("Upgrade to VIP Now (1 Month)");
            UITheme.styleButton(btnUpgrade, UITheme.ACCENT);
            btnUpgrade.addActionListener(e -> {
                try {
                    matchDAO.upgradeToVIP(currentUser.getUserId());
                    JOptionPane.showMessageDialog(this, "Upgraded to VIP! Please log in again to activate VIP perks.");
                    new LoginFrame().setVisible(true);
                    dispose();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, "Upgrade Error: " + ex.getMessage());
                }
            });

            vipCard.add(lblLocked, BorderLayout.CENTER);
            vipCard.add(btnUpgrade, BorderLayout.SOUTH);
            panel.add(vipCard, BorderLayout.CENTER);
        }
        return panel;
    }
}