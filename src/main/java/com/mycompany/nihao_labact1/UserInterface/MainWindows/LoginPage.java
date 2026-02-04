/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.MainWindows;

import com.mycompany.nihao_labact1.Data.ObjectManagers.TaskManager;
import com.mycompany.nihao_labact1.Data.ObjectManagers.UserManager;
import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageKey;
import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageManager;
import java.io.*;
import java.awt.*;
import java.util.*;
import javax.swing.*;
import java.awt.event.*;
import javax.swing.border.Border;
import java.awt.geom.RoundRectangle2D;

import com.mycompany.nihao_labact1.Utilities.Loaders.FontLoader;
import com.mycompany.nihao_labact1.Utilities.Loaders.ImageLoader;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemeManager;

/**
 *
 * @author debij
 */
public class LoginPage extends JFrame{
    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginPage() {
        setupFrame();
        add(setupTitleBar(), BorderLayout.NORTH);
        add(setupOuterPanel(), BorderLayout.CENTER);

        setVisible(true);
    }
    
    private void setupFrame() {
        setSize(500, 350);
        setUndecorated(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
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

        JLabel title = new JLabel("  WELCOME TO DUI!", SwingConstants.LEFT);
        title.setForeground(ThemeManager.WHITE);
        title.setFont(FontLoader.getInstance().getFont(24f));

        JButton minimizeBtn = createTitleBarButton(ImageKey.MINIMIZE, 35, () -> setState(JFrame.ICONIFIED));
        JButton closeBtn = createTitleBarButton(ImageKey.EXIT, 35, () -> System.exit(0));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));
        buttonPanel.setOpaque(false);
        buttonPanel.add(minimizeBtn);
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

        JLabel titleLabel = new JLabel("LOGIN TO YOUR ACCOUNT", SwingConstants.CENTER);
        titleLabel.setFont(FontLoader.getInstance().getFont(28f));
        titleLabel.setForeground(ThemeManager.CORAL);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(setupUsernamePanel());
        mainPanel.add(Box.createVerticalStrut(10));
        mainPanel.add(setupPasswordPanel());
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(setupButtonPanel());

        return mainPanel;
    }

    private JPanel setupUsernamePanel() {
        JPanel usernamePanel = new JPanel();
        usernamePanel.setBackground(ThemeManager.BEIGE);
        usernamePanel.setLayout(new BoxLayout(usernamePanel, BoxLayout.X_AXIS));

        JLabel usernameLabel = new JLabel("Username:");
        usernameLabel.setFont(FontLoader.getInstance().getFont(16f));

        usernameField = new JTextField(15);
        usernameField.setMaximumSize(new Dimension(200, 25));
        usernameField.setBorder(BorderFactory.createLineBorder(ThemeManager.MINT, 1));

        usernamePanel.add(usernameLabel);
        usernamePanel.add(Box.createHorizontalStrut(10));
        usernamePanel.add(usernameField);

        return usernamePanel;
    }

    private JPanel setupPasswordPanel() {
        JPanel passwordPanel = new JPanel();
        passwordPanel.setBackground(ThemeManager.BEIGE);
        passwordPanel.setLayout(new BoxLayout(passwordPanel, BoxLayout.X_AXIS));

        JLabel passwordLabel = new JLabel("Password:");
        passwordLabel.setFont(FontLoader.getInstance().getFont(16f));

        passwordField = new JPasswordField(15);
        passwordField.setMaximumSize(new Dimension(200, 25));
        passwordField.setBorder(BorderFactory.createLineBorder(ThemeManager.MINT, 1));

        passwordPanel.add(passwordLabel);
        passwordPanel.add(Box.createHorizontalStrut(10));
        passwordPanel.add(passwordField);

        return passwordPanel;
    }

    private JPanel setupButtonPanel() {
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(ThemeManager.BEIGE);
        buttonPanel.setLayout(new BoxLayout(buttonPanel, BoxLayout.X_AXIS));

        JButton signupButton = createRoundedButton("Sign-up", ThemeManager.CREAM, Color.BLACK,
                FontLoader.getInstance().getFont(16f), this::handleSignUp);

        JButton loginButton = createRoundedButton("Login", ThemeManager.MINT, Color.WHITE,
                FontLoader.getInstance().getFont(16f), this::handleLogin);

        buttonPanel.add(Box.createHorizontalGlue());
        buttonPanel.add(signupButton);
        buttonPanel.add(Box.createHorizontalStrut(20));
        buttonPanel.add(loginButton);
        buttonPanel.add(Box.createHorizontalGlue());

        return buttonPanel;
    }

    private void handleSignUp() {
        Register registerPage = new Register();
        registerPage.setVisible(true);
    }

    private void handleLogin() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword()).trim();

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Please enter username and password!");
            return;
        }

        int userId = UserManager.login(user, pass);

        if (userId != -1) {
            JOptionPane.showMessageDialog(null, "✅ Login successful!");



            // 🔔 Check and send reminders for this user immediately after login
            TaskManager.checkAndSendReminders();

            // 🏠 Open main page
            new LandingPage(userId).setVisible(true);
            this.dispose(); // close login window

        } else {
            JOptionPane.showMessageDialog(null, "❌ Invalid credentials!");
        }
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

}
