/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.pages.Home;

import com.mycompany.nihao_labact1.Data.DAOImp.TaskDAOImp;
import com.mycompany.nihao_labact1.Data.DAOs.TaskDAO;
import com.mycompany.nihao_labact1.Data.ObjectManagers.UserManager;
import com.mycompany.nihao_labact1.Data.Objects.Task;
import com.mycompany.nihao_labact1.Data.Objects.User;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemeManager;
import com.mycompany.nihao_labact1.Utilities.Loaders.FontLoader;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.util.List;

/**
 *
 * @author debij
 */
public class NotificationPanel extends JPanel {
    
    private int userId;
    
    private JPanel notificationsContainer;
    private Timer notificationTimer;
    private final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("h:mm a");

    public NotificationPanel(int userId) {
        this.userId = userId;
        setLayout(new BorderLayout());
        setBackground(ThemeManager.semiTransparentBG); // semi-transparent dark background
        setPreferredSize(new Dimension(350, 450));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Main rounded panel
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw rounded background
                g2.setColor(new Color(45, 45, 45, 240));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);

                // Draw border
                g2.setColor(ThemeManager.GRAY);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 25, 25);

                g2.dispose();
            }
        };
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setOpaque(false);

        // Title
        JLabel title = new JLabel("📢 Notifications", JLabel.CENTER);
        title.setForeground(ThemeManager.WHITE);
        title.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 20f));
        title.setBorder(BorderFactory.createEmptyBorder(10, 0, 15, 0));
        mainPanel.add(title, BorderLayout.NORTH);

        // Container for notifications
        notificationsContainer = new JPanel();
        notificationsContainer.setLayout(new BoxLayout(notificationsContainer, BoxLayout.Y_AXIS));
        notificationsContainer.setOpaque(false);
        notificationsContainer.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));

        JScrollPane scrollPane = new JScrollPane(notificationsContainer);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        // Style the scrollbar
        JScrollBar verticalScrollBar = scrollPane.getVerticalScrollBar();
        verticalScrollBar.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                this.thumbColor = new Color(100, 100, 100);
                this.trackColor = new Color(60, 60, 60);
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return createZeroButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return createZeroButton();
            }

            private JButton createZeroButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                button.setMinimumSize(new Dimension(0, 0));
                button.setMaximumSize(new Dimension(0, 0));
                return button;
            }
        });

        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Footer with auto-update info
        JLabel footer = new JLabel("🔄 Auto-updates every 30 seconds", JLabel.CENTER);
        footer.setForeground(Color.LIGHT_GRAY);
        footer.setFont(FontLoader.getInstance().getFont(12f));
        footer.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        mainPanel.add(footer, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);

        // Load initial notifications
        loadNotifications();

        // Start auto-update timer
        startNotificationTimer();

        // Refresh when panel becomes visible
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                loadNotifications();
            }
        });
    }

    private void startNotificationTimer() {
        notificationTimer = new Timer(30000, e -> { // Update every 30 seconds
            loadNotifications();
        });
        notificationTimer.start();
    }

    public void stopMonitoring() {
        if (notificationTimer != null) {
            notificationTimer.stop();
        }
    }

    private void loadNotifications() {
        System.out.println("🔔 Loading notifications...");

        notificationsContainer.removeAll();

        // Get current user
        User currentUser = UserManager.getCurrentUser();
        if (currentUser == null) {
            showEmptyState("Please log in to see notifications");
            return;
        }

        // Get today's and upcoming tasks
        TaskDAO dao = new TaskDAOImp();
        List<Task> allTasks = dao.getTasksByUser(currentUser.getId());

        List<Task> urgentTasks = new ArrayList<>();
        List<Task> todayTasks = new ArrayList<>();
        List<Task> upcomingTasks = new ArrayList<>();

        LocalDateTime now = LocalDateTime.now();

        for (Task task : allTasks) {
            if (task.getDeadline() != null && !task.isCompleted()) {
                long hoursUntilDeadline = Duration.between(now, task.getDeadline()).toHours();

                if (hoursUntilDeadline <= 2 && hoursUntilDeadline >= 0) {
                    urgentTasks.add(task);
                } else if (hoursUntilDeadline <= 24 && hoursUntilDeadline > 2) {
                    todayTasks.add(task);
                } else if (hoursUntilDeadline <= 72 && hoursUntilDeadline > 24) {
                    upcomingTasks.add(task);
                }
            }
        }

        // Add notifications by priority
        if (!urgentTasks.isEmpty()) {
            addNotificationSection("🚨 URGENT - Due in 2 hours", urgentTasks, ThemeManager.CORAL);
        }

        if (!todayTasks.isEmpty()) {
            addNotificationSection("📅 Due Today", todayTasks, ThemeManager.CREAM);
        }

        if (!upcomingTasks.isEmpty()) {
            addNotificationSection("📋 Upcoming - Next 3 days", upcomingTasks, ThemeManager.MINT);
        }

        // Show empty state if no notifications
        if (notificationsContainer.getComponentCount() == 0) {
            showEmptyState("No upcoming assignments! 🎉");
        }

        notificationsContainer.revalidate();
        notificationsContainer.repaint();
    }

    private void addNotificationSection(String sectionTitle, List<Task> tasks, Color color) {
        // Section header
        JLabel sectionLabel = new JLabel(sectionTitle);
        sectionLabel.setForeground(color);
        sectionLabel.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 14f));
        sectionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sectionLabel.setBorder(BorderFactory.createEmptyBorder(10, 5, 5, 0));
        notificationsContainer.add(sectionLabel);

        // Add tasks for this section
        for (Task task : tasks) {
            JPanel notificationPanel = createNotificationPanel(task, color);
            notificationPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
            notificationsContainer.add(notificationPanel);
            notificationsContainer.add(Box.createVerticalStrut(8));
        }
    }

    private JPanel createNotificationPanel(Task task, Color color) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Draw rounded background
                g2.setColor(new Color(60, 60, 60, 200));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);

                // Draw left accent border
                g2.setColor(color);
                g2.fillRoundRect(0, 0, 5, getHeight(), 15, 15);

                g2.dispose();
            }
        };
        panel.setLayout(new BorderLayout(10, 5));
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(300, 80));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));

        // Task title
        JLabel titleLabel = new JLabel("<html><div style='width:220px;'>" + task.getTitle() + "</div></html>");
        titleLabel.setForeground(ThemeManager.WHITE);
        titleLabel.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 13f));

        // Time remaining
        String timeRemaining = getTimeRemaining(task.getDeadline());
        JLabel timeLabel = new JLabel("⏰ " + timeRemaining);
        timeLabel.setForeground(color);
        timeLabel.setFont(FontLoader.getInstance().getFont(12f));

        // Deadline
        String deadlineStr = task.getDeadline().format(TIME_FORMATTER);
        JLabel deadlineLabel = new JLabel("Due: " + deadlineStr);
        deadlineLabel.setForeground(ThemeManager.LIGHT_GRAY);
        deadlineLabel.setFont(FontLoader.getInstance().getFont(11f));

        // Text panel
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(2));
        textPanel.add(timeLabel);
        textPanel.add(deadlineLabel);

        panel.add(textPanel, BorderLayout.CENTER);

        return panel;
    }

    private String getTimeRemaining(LocalDateTime deadline) {
        if (deadline == null) {
            return "No deadline";
        }

        Duration duration = Duration.between(LocalDateTime.now(), deadline);
        long hours = duration.toHours();
        long minutes = duration.toMinutesPart();

        if (hours > 0) {
            return hours + "h " + minutes + "m remaining";
        } else if (minutes > 0) {
            return minutes + " minutes remaining!";
        } else {
            return "OVERDUE!";
        }
    }

    private void showEmptyState(String message) {
        JLabel emptyLabel = new JLabel("<html><div style='text-align: center;'>" + message + "<br><span style='font-size: 11px; color: #888;'>Notifications update automatically</span></div></html>", JLabel.CENTER);
        emptyLabel.setForeground(ThemeManager.LIGHT_GRAY);
        emptyLabel.setFont(FontLoader.getInstance().getFont(14f));
        emptyLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        emptyLabel.setBorder(BorderFactory.createEmptyBorder(40, 10, 40, 10));
        notificationsContainer.add(emptyLabel);
    }

    // Public method to manually refresh notifications
    public void refreshNotifications() {
        loadNotifications();
    }
}
