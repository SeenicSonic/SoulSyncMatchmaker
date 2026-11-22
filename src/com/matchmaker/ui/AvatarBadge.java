package com.matchmaker.ui;

import com.matchmaker.util.UITheme;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;

public class AvatarBadge extends JPanel {
    private String initials = "SS";
    private boolean verified = false;
    private BufferedImage profileImage = null;

    public AvatarBadge() {
        setPreferredSize(new Dimension(130, 130));
        setOpaque(false);
    }

    public void setProfile(String fullName, boolean verified, String photoPath) {
        this.verified = verified;
        this.profileImage = null;

        // Extract initials as fallback
        String[] parts = fullName.trim().split("\\s+");
        if (parts.length >= 2) {
            this.initials = ("" + parts[0].charAt(0) + parts[1].charAt(0)).toUpperCase();
        } else if (!fullName.isEmpty()) {
            this.initials = fullName.substring(0, Math.min(2, fullName.length())).toUpperCase();
        }

        // Load profile picture if available
        if (photoPath != null && !photoPath.trim().isEmpty()) {
            try {
                File imgFile = new File(photoPath);
                if (imgFile.exists()) {
                    this.profileImage = ImageIO.read(imgFile);
                }
            } catch (Exception e) {
                System.err.println("Could not load avatar image: " + e.getMessage());
            }
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        int size = 112;
        int x = (getWidth() - size) / 2;
        int y = (getHeight() - size) / 2;

        if (profileImage != null) {
            Shape oldClip = g2.getClip();
            g2.setClip(new Ellipse2D.Double(x, y, size, size));

            // Center-crop image so portrait/landscape photos don't stretch
            int imgW = profileImage.getWidth();
            int imgH = profileImage.getHeight();
            int cropSize = Math.min(imgW, imgH);
            int cropX = (imgW - cropSize) / 2;
            int cropY = (imgH - cropSize) / 2;

            g2.drawImage(profileImage, x, y, x + size, y + size,
                         cropX, cropY, cropX + cropSize, cropY + cropSize, null);
            g2.setClip(oldClip);
        } else {
            // Initials fallback circle
            g2.setColor(UITheme.ACCENT);
            g2.fillOval(x, y, size, size);

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 34));
            FontMetrics fm = g2.getFontMetrics();
            int tx = x + (size - fm.stringWidth(initials)) / 2;
            int ty = y + ((size - fm.getHeight()) / 2) + fm.getAscent();
            g2.drawString(initials, tx, ty);
        }

        // Verified outer ring
        if (verified) {
            g2.setColor(UITheme.SUCCESS);
            g2.setStroke(new BasicStroke(3.5f));
            g2.drawOval(x - 4, y - 4, size + 8, size + 8);
        }

        g2.dispose();
    }
}