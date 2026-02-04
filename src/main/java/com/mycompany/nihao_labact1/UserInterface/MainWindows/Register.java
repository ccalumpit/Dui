/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.MainWindows;

import com.mycompany.nihao_labact1.Data.ObjectManagers.UserManager;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemeManager;
import com.mycompany.nihao_labact1.Utilities.Loaders.FontLoader;
import com.mycompany.nihao_labact1.Utilities.Loaders.ImageLoader;
import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageKey;
import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageManager;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
/**
 *
 * @author debij
 */
public class Register extends JFrame {

    private JTextField nameField, ageField, emailField, usernameField;
    private JPasswordField passwordField;
    private JComboBox<String> genderBox;

    public Register() {
        setupFrame();
        add(setupTitleBar(), BorderLayout.NORTH);
        add(setupOuterPanel(), BorderLayout.CENTER);
        setVisible(true);
    }

    private void setupFrame() {
        setSize(550, 500);
        setUndecorated(true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 30, 30));

        ImageIcon icon = ImageLoader.getInstance().getImage(3);
        setIconImage(icon.getImage());

        setLayout(new BorderLayout());
    }

    private JPanel setupTitleBar() {
        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setBackground(ThemeManager.CORAL);
        titleBar.setPreferredSize(new Dimension(getWidth(), 35));

        JLabel title = new JLabel("  CREATE YOUR ACCOUNT", SwingConstants.LEFT);
        title.setForeground(ThemeManager.WHITE);
        title.setFont(FontLoader.getInstance().getFont(22f));

        JButton closeBtn = createTitleBarButton(ImageKey.EXIT, 35, () -> dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));
        buttonPanel.setOpaque(false);
        buttonPanel.add(closeBtn);

        titleBar.add(title, BorderLayout.WEST);
        titleBar.add(buttonPanel, BorderLayout.EAST);

        final Point clickPoint = new Point();
        titleBar.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                clickPoint.x = e.getX();
                clickPoint.y = e.getY();
            }
        });
        titleBar.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                Point p = getLocation();
                setLocation(p.x + e.getX() - clickPoint.x, p.y + e.getY() - clickPoint.y);
            }
        });

        return titleBar;
    }

    private JPanel setupOuterPanel() {
        JPanel outerPanel = new JPanel();
        outerPanel.setBackground(ThemeManager.BEIGE);
        outerPanel.setLayout(new BoxLayout(outerPanel, BoxLayout.Y_AXIS));
        outerPanel.add(Box.createVerticalGlue());
        outerPanel.add(setupMainPanel());
        outerPanel.add(Box.createVerticalGlue());
        return outerPanel;
    }

    private JPanel setupMainPanel() {
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(ThemeManager.BEIGE);
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("REGISTER ACCOUNT", SwingConstants.CENTER);
        titleLabel.setFont(FontLoader.getInstance().getFont(28f));
        titleLabel.setForeground(ThemeManager.CORAL);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(setupField("Full Name:", nameField = new JTextField(15)));
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(setupField("Age:", ageField = new JTextField(5)));
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(setupGenderPanel());
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(setupField("Email:", emailField = new JTextField(15)));
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(setupField("Username:", usernameField = new JTextField(15)));
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(setupField("Password:", passwordField = new JPasswordField(15)));
        mainPanel.add(Box.createVerticalStrut(20));
        mainPanel.add(setupButtonPanel());

        return mainPanel;
    }

    private JPanel setupField(String labelText, JTextField field) {
        JPanel panel = new JPanel();
        panel.setBackground(ThemeManager.BEIGE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));

        JLabel label = new JLabel(labelText);
        label.setFont(FontLoader.getInstance().getFont(16f));
        field.setMaximumSize(new Dimension(200, 25));
        field.setBorder(BorderFactory.createLineBorder(ThemeManager.MINT, 1));

        panel.add(label);
        panel.add(Box.createHorizontalStrut(10));
        panel.add(field);
        return panel;
    }

    private JPanel setupGenderPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(ThemeManager.BEIGE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));

        JLabel label = new JLabel("Gender:");
        label.setFont(FontLoader.getInstance().getFont(16f));

        String[] genders = {"Male", "Female", "Other"};
        genderBox = new JComboBox<>(genders);
        genderBox.setMaximumSize(new Dimension(200, 25));
        genderBox.setBorder(BorderFactory.createLineBorder(ThemeManager.MINT, 1));

        panel.add(label);
        panel.add(Box.createHorizontalStrut(10));
        panel.add(genderBox);
        return panel;
    }

    private JPanel setupButtonPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(ThemeManager.BEIGE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));

        JButton cancelBtn = createRoundedButton("Cancel", ThemeManager.CREAM, ThemeManager.BLACK,
                FontLoader.getInstance().getFont(16f), this::dispose);

        JButton registerBtn = createRoundedButton("Register", ThemeManager.MINT, ThemeManager.WHITE,
                FontLoader.getInstance().getFont(16f), this::handleRegister);

        panel.add(Box.createHorizontalGlue());
        panel.add(cancelBtn);
        panel.add(Box.createHorizontalStrut(20));
        panel.add(registerBtn);
        panel.add(Box.createHorizontalGlue());

        return panel;
    }

    private void handleRegister() {
        String name = nameField.getText().trim();
        String ageText = ageField.getText().trim();
        String gender = (String) genderBox.getSelectedItem();
        String email = emailField.getText().trim();
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword()).trim();

        if (name.isEmpty() || ageText.isEmpty() || email.isEmpty()
                || username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields!");
            return;
        }

        int age;
        try {
            age = Integer.parseInt(ageText);
            if (age <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid age!");
            return;
        }

        // Email validation
        if (!isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address!");
            return;
        }

        // Registration logic
        boolean success = UserManager.register(name, age, gender, email, username, password);

        if (success) {
            JOptionPane.showMessageDialog(this, "✅ Registration successful!");
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "⚠️ Registration failed. Try another username.");
        }
    }

// Email validation helper
    private boolean isValidEmail(String email) {
        String emailRegex = "^[\\w-.]+@[\\w-]+\\.[a-zA-Z]{2,}$";
        return email.matches(emailRegex);
    }

    private JButton createTitleBarButton(ImageKey key, int size, Runnable action) {
        ImageIcon scaledIcon = ImageManager.getIcon(key, size, size);
        JButton button = new JButton(scaledIcon);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setPreferredSize(new Dimension(30, 30));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setContentAreaFilled(true);
                button.setOpaque(true);
                button.setBackground(ThemeManager.MINT);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setContentAreaFilled(false);
                button.setOpaque(false);
            }
        });
        button.addActionListener(e -> action.run());
        return button;
    }

    private JButton createRoundedButton(String text, Color bgColor, Color fgColor, Font font, Runnable action) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color fillColor = getBackground();
                if (getModel().isPressed()) {
                    fillColor = fillColor.darker().darker();
                } else if (getModel().isRollover()) {
                    fillColor = fillColor.darker();
                }

                g2.setColor(fillColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                FontMetrics fm = g2.getFontMetrics();
                Rectangle stringBounds = fm.getStringBounds(getText(), g2).getBounds();
                int textX = (getWidth() - stringBounds.width) / 2;
                int textY = (getHeight() - stringBounds.height) / 2 + fm.getAscent();
                g2.setColor(getForeground());
                g2.setFont(getFont());
                g2.drawString(getText(), textX, textY);
                g2.dispose();
            }

            @Override
            public void setContentAreaFilled(boolean b) {
                super.setContentAreaFilled(false);
            }

            @Override
            public void setBorder(Border border) {
                super.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
            }
        };

        button.setFont(font);
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setRolloverEnabled(true);

        button.addActionListener(e -> action.run());
        return button;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Register::new);
    }
}
