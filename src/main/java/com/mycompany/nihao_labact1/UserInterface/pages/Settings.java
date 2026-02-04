/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.pages;

import com.mycompany.nihao_labact1.Data.ObjectManagers.UserManager;
import com.mycompany.nihao_labact1.Data.Objects.User;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.DarkModeToggle;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemeManager;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemePanel;
import com.mycompany.nihao_labact1.UserInterface.pages.Home.HomePages.MyTasks.CustomCheckbox;
import com.mycompany.nihao_labact1.Utilities.Loaders.FontLoader;
import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageKey;
import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

/**
 *
 * @author debij
 */
public class Settings extends JPanel {

    private int userId;
    private JTextField fullNameField, ageField, genderField, emailField, usernameField;
    private JPasswordField passwordField;
    private CustomCheckbox enableNotifCheck;
    private JButton saveButton, changePicButton;
    private JLabel profilePicLabel;
    private ImageIcon profileImage;

    public Settings(int userId) {
        this.userId = userId;

        setBackground(ThemeManager.BEIGE);
        setLayout(new GridBagLayout());

        fullNameField = new JTextField(20);
        ageField = new JTextField(20);
        genderField = new JTextField(20);
        emailField = new JTextField(20);
        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);

        enableNotifCheck = new CustomCheckbox();
        enableNotifCheck.setText("Enable Notifications");
        enableNotifCheck.setForeground(ThemeManager.getInstance().getForegroundColor());
        enableNotifCheck.setEnabled(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(20, 20, 20, 20);

        JPanel mainCardPanel = new ThemePanel(true) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeManager.getInstance().getComponentColor());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 40, 40);
                g2.dispose();
                super.paintChildren(g);
            }
        };
        mainCardPanel.setOpaque(false);
        mainCardPanel.setPreferredSize(new Dimension(900, 630));
        mainCardPanel.setLayout(new BorderLayout());
        mainCardPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        add(mainCardPanel, gbc);

        JLabel header = new JLabel("Settings", JLabel.CENTER);
        header.setFont(FontLoader.getInstance().getFont(32f));
        header.setForeground(ThemeManager.getInstance().getForegroundColor());
        mainCardPanel.add(header, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        mainCardPanel.add(scrollPane, BorderLayout.CENTER);

        GridBagConstraints inner = new GridBagConstraints();
        inner.insets = new Insets(15, 15, 15, 15);
        inner.fill = GridBagConstraints.HORIZONTAL;
        inner.anchor = GridBagConstraints.NORTHWEST;
        inner.weightx = 1.0;

        // Profile
        inner.gridx = 0;
        inner.gridy = 0;
        contentPanel.add(createSectionTitle("Profile & Account"), inner);
        inner.gridy = 1;
        contentPanel.add(profileSection(), inner);

        // Notifications
        inner.gridy = 2;
        contentPanel.add(createSectionTitle("Notifications"), inner);
        inner.gridy = 3;
        contentPanel.add(notificationSection(), inner);

        // Buttons
        inner.gridy = 4;
        inner.fill = GridBagConstraints.NONE;
        inner.anchor = GridBagConstraints.CENTER;
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonsPanel.setOpaque(false);

        saveButton = new JButton("Save Settings");
        saveButton.setFont(FontLoader.getInstance().getFont(16f));
        saveButton.setForeground(ThemeManager.getInstance().getForegroundColor());
        saveButton.setBackground(ThemeManager.getInstance().getBackgroundColor());
        saveButton.setOpaque(true);
        saveButton.setBorderPainted(false);
        saveButton.setFocusPainted(false);
        saveButton.setContentAreaFilled(true);
        saveButton.addActionListener(e -> saveSettings());
        buttonsPanel.add(saveButton);

        JButton editButton = new JButton("Edit Settings");
        editButton.setFont(FontLoader.getInstance().getFont(16f));
        editButton.setForeground(ThemeManager.getInstance().getForegroundColor());
        editButton.setBackground(ThemeManager.getInstance().getBackgroundColor());
        editButton.setOpaque(true);
        editButton.setBorderPainted(false);
        editButton.setFocusPainted(false);
        editButton.setContentAreaFilled(true);
        editButton.addActionListener(e -> setFieldsEditable(true));
        buttonsPanel.add(editButton);

        contentPanel.add(buttonsPanel, inner);

        loadUserData();
        setFieldsEditable(false);
    }

    private void loadUserData() {
        User currentUser = UserManager.getUserById(userId);
        if (currentUser != null) {
            fullNameField.setText(currentUser.getName());
            ageField.setText(String.valueOf(currentUser.getAge()));
            genderField.setText(currentUser.getGender());
            emailField.setText(currentUser.getEmail());
            usernameField.setText(currentUser.getUsername());
            passwordField.setText(currentUser.getPassword());
            enableNotifCheck.setSelected(true); // default
        }
    }

    private void saveSettings() {
        try {
            String name = fullNameField.getText();
            int age = Integer.parseInt(ageField.getText());
            String gender = genderField.getText();
            String email = emailField.getText();
            String username = usernameField.getText();
            String password = new String(passwordField.getPassword());

            User updatedUser = new User(userId, name, age, gender, email, username, password);
            boolean success = UserManager.updateUser(updatedUser);

            if (success) {
                JOptionPane.showMessageDialog(null, "Settings saved!", "Saved", JOptionPane.INFORMATION_MESSAGE);
                setFieldsEditable(false);
            } else {
                JOptionPane.showMessageDialog(null, "Failed to save settings.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Age must be a number.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JLabel createSectionTitle(String title) {
        JLabel sectionTitle = new JLabel(title);
        sectionTitle.setFont(FontLoader.getInstance().getFont(25f));
        sectionTitle.setForeground(ThemeManager.getInstance().getForegroundColor());
        sectionTitle.setBorder(BorderFactory.createEmptyBorder(10, 5, 5, 5));
        return sectionTitle;
    }

    private JPanel profileSection() {
        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 40, 0));
        mainPanel.setOpaque(false);

        JPanel leftPanel = new JPanel(new GridBagLayout());
        leftPanel.setOpaque(false);

        GridBagConstraints gbcLeft = new GridBagConstraints();
        gbcLeft.insets = new Insets(10, 10, 10, 10);
        gbcLeft.fill = GridBagConstraints.HORIZONTAL;
        gbcLeft.anchor = GridBagConstraints.WEST;
        gbcLeft.weightx = 1.0;

        gbcLeft.gridx = 0;
        gbcLeft.gridy = 0;
        leftPanel.add(createLabel("Full Name:"), gbcLeft);
        gbcLeft.gridx = 1;
        leftPanel.add(fullNameField, gbcLeft);

        gbcLeft.gridx = 0;
        gbcLeft.gridy = 1;
        leftPanel.add(createLabel("Age:"), gbcLeft);
        gbcLeft.gridx = 1;
        leftPanel.add(ageField, gbcLeft);

        gbcLeft.gridx = 0;
        gbcLeft.gridy = 2;
        leftPanel.add(createLabel("Gender:"), gbcLeft);
        gbcLeft.gridx = 1;
        leftPanel.add(genderField, gbcLeft);

        gbcLeft.gridx = 0;
        gbcLeft.gridy = 3;
        leftPanel.add(createLabel("Email:"), gbcLeft);
        gbcLeft.gridx = 1;
        leftPanel.add(emailField, gbcLeft);

        gbcLeft.gridx = 0;
        gbcLeft.gridy = 4;
        leftPanel.add(createLabel("Username:"), gbcLeft);
        gbcLeft.gridx = 1;
        leftPanel.add(usernameField, gbcLeft);

        gbcLeft.gridx = 0;
        gbcLeft.gridy = 5;
        leftPanel.add(createLabel("Password:"), gbcLeft);
        gbcLeft.gridx = 1;
        leftPanel.add(passwordField, gbcLeft);

        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setOpaque(false);

        GridBagConstraints gbcRight = new GridBagConstraints();
        gbcRight.insets = new Insets(10, 10, 10, 10);
        gbcRight.fill = GridBagConstraints.NONE;
        gbcRight.anchor = GridBagConstraints.CENTER;

        try {
            profileImage = ImageManager.getIcon(ImageKey.PROFILE, 120, 120);
        } catch (Exception e) {
            profileImage = new ImageIcon();
        }

        profilePicLabel = new JLabel(profileImage);
        profilePicLabel.setPreferredSize(new Dimension(120, 120));
        profilePicLabel.setBorder(BorderFactory.createLineBorder(ThemeManager.getInstance().getForegroundColor(), 2, true));
        gbcRight.gridx = 0;
        gbcRight.gridy = 0;
        rightPanel.add(profilePicLabel, gbcRight);

        gbcRight.gridy = 1;
        changePicButton = new JButton("Change Picture");
        changePicButton.setFont(FontLoader.getInstance().getFont(16f));
        changePicButton.setForeground(ThemeManager.getInstance().getForegroundColor());
        changePicButton.setBackground(ThemeManager.getInstance().getBackgroundColor());
        changePicButton.setFocusPainted(false);
        changePicButton.setBorderPainted(false);
        changePicButton.addActionListener(e -> chooseProfilePicture());
        rightPanel.add(changePicButton, gbcRight);

        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);
        return mainPanel;
    }

    private JPanel notificationSection() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.WEST;

        // Label
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel notifLabel = new JLabel("Enable Notifications:");
        notifLabel.setForeground(ThemeManager.getInstance().getForegroundColor());
        notifLabel.setFont(FontLoader.getInstance().getFont(20f));
        panel.add(notifLabel, gbc);

        // Checkbox to the right
        gbc.gridx = 1;
        enableNotifCheck.setEnabled(false); // start disabled
        panel.add(enableNotifCheck, gbc);

        return panel;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(ThemeManager.getInstance().getForegroundColor());
        label.setFont(FontLoader.getInstance().getFont(20f));
        return label;
    }

    private void chooseProfilePicture() {
        JOptionPane.showMessageDialog(null, "Choose an image!", "Change Profile Picture", JOptionPane.INFORMATION_MESSAGE);
    }

    private void setFieldsEditable(boolean editable) {
        fullNameField.setEditable(editable);
        ageField.setEditable(editable);
        genderField.setEditable(editable);
        emailField.setEditable(editable);
        usernameField.setEditable(editable);
        passwordField.setEditable(editable);
        enableNotifCheck.setEnabled(editable);
    }
}
