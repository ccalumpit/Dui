/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.pages.Home;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemeManager;
import com.mycompany.nihao_labact1.Utilities.Loaders.FontLoader;
import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageKey;
import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.imageio.ImageIO;
/**
 *
 * @author debij
 */
public class ProfileWindow extends JDialog {

    private String userName;
    private ImageIcon profileImage;

    public ProfileWindow(Frame parent, String userName) {
        super(parent, true); // Modal dialog
        this.userName = userName;
        this.profileImage = ImageManager.getIcon(ImageKey.PROFILE);
        initializeUI();
    }

    private void initializeUI() {
        setUndecorated(true);
        setBackground(new Color(0, 0, 0, 0)); // Transparent window
        setSize(1500, 850);
        setLocationRelativeTo(getParent());

        // Main panel with semi-transparent overlay
        JPanel overlayPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();

                // Semi-transparent gray overlay
                g2.setColor(ThemeManager.semiTransparentBG);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        overlayPanel.setOpaque(false);
        overlayPanel.setLayout(new GridBagLayout());

        // Profile card panel
        JPanel cardPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // White rounded background
                g2.setColor(ThemeManager.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);

                // Black border
                g2.setColor(ThemeManager.CORAL.BLACK);
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 30, 30);
                g2.dispose();
            }
        };
        cardPanel.setOpaque(false);
        cardPanel.setPreferredSize(new Dimension(350, 400));
        cardPanel.setLayout(new BorderLayout());

        // Close button (X) in upper right
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 0, 15));

        JButton closeButton = new JButton("✕");
        closeButton.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 20));
        closeButton.setForeground(ThemeManager.BLACK);
        closeButton.setBackground(ThemeManager.WHITE);
        closeButton.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        closeButton.setFocusPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        closeButton.addActionListener(e -> dispose());

        JPanel closePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        closePanel.setOpaque(false);
        closePanel.add(closeButton);
        topPanel.add(closePanel, BorderLayout.EAST);

        cardPanel.add(topPanel, BorderLayout.NORTH);

        // Center content panel
        JPanel contentPanel = new JPanel();
        contentPanel.setOpaque(false);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 30, 30));

        // Title
        JLabel titleLabel = new JLabel("User Profile");
        titleLabel.setFont(FontLoader.getInstance().getFont(20f));
        titleLabel.setForeground(ThemeManager.BLACK);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(titleLabel);

        contentPanel.add(Box.createVerticalStrut(15));

        // Circular profile picture with pink border
        JPanel picPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

                int size = 180;
                int x = (getWidth() - size) / 2;
                int y = 10;

                // Draw image or placeholder
                if (profileImage != null && profileImage.getImage() != null) {
                    // Create circular clip
                    Ellipse2D.Double circle = new Ellipse2D.Double(x + 6, y + 6, size - 12, size - 12);
                    g2.setClip(circle);

                    // Draw image scaled to fit
                    g2.drawImage(profileImage.getImage(), x + 6, y + 6, size - 12, size - 12, null);
                    g2.setClip(null);
                } else {
                    // Fallback: draw placeholder circle with user icon
                    g2.setColor(new Color(220, 220, 220));
                    g2.fillOval(x + 6, y + 6, size - 12, size - 12);

                    // Draw simple user icon
                    g2.setColor(new Color(180, 180, 180));
                    // Head
                    g2.fillOval(x + size / 2 - 20, y + 40, 40, 40);
                    // Body
                    g2.fillOval(x + size / 2 - 35, y + 85, 70, 70);
                }

                // Pink border
                g2.setColor(new Color(255, 105, 180)); // Hot pink
                g2.setStroke(new BasicStroke(6));
                g2.drawOval(x, y, size, size);

                g2.dispose();
            }
        };
        picPanel.setOpaque(false);
        picPanel.setPreferredSize(new Dimension(200, 200));
        picPanel.setMaximumSize(new Dimension(200, 200));
        picPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(picPanel);

        contentPanel.add(Box.createVerticalStrut(20));

        // User name
        JLabel nameLabel = new JLabel(userName);
        nameLabel.setFont(FontLoader.getInstance().getFont(18f));
        nameLabel.setForeground(Color.BLACK);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        contentPanel.add(nameLabel);

        cardPanel.add(contentPanel, BorderLayout.CENTER);

        overlayPanel.add(cardPanel);
        add(overlayPanel);
    }

    // Helper method to show the profile window
    public static void showProfile(Frame parent, String userName) {
        SwingUtilities.invokeLater(() -> {
            ProfileWindow profileWindow = new ProfileWindow(parent, userName);
            profileWindow.setVisible(true);
        });
    }
}
