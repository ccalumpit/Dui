/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.pages.Calendar;

import com.mycompany.nihao_labact1.Data.ObjectManagers.TaskManager;
import com.mycompany.nihao_labact1.Data.Objects.Task;
import com.mycompany.nihao_labact1.UserInterface.MainWindows.LoginPage;
import com.mycompany.nihao_labact1.Utilities.Loaders.ImageLoader;
import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageKey;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemeManager;
import com.mycompany.nihao_labact1.Utilities.Loaders.FontLoader;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;

/**
 *
 * @author debij
 */
public class Calendar extends JFrame {

    private JLayeredPane layeredPane;
    private JPanel centerPanel;
    private JPanel daysPanel;
    private JLabel monthLabel;
    private JButton exitButton;
    private LocalDate currentDate;
    private int userId;
    private List<Task> tasks;

    public Calendar(int userId) {
        this.userId = userId;
        this.tasks = TaskManager.loadTasks(userId); // Load all tasks for the user
        setupFrame();
        setupLayeredPane();
        setupCenterPanel();
        addCenterContent();
        addExitButton();
        setVisible(true);
    }

    // ---------------- FRAME SETUP ----------------
    private void setupFrame() {
        setTitle("Calendar");
        setSize(1500, 850);
        setLocationRelativeTo(null);
        setUndecorated(true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setBackground(new Color(0, 0, 0, 180));
    }

    // ---------------- LAYERED PANE ----------------
    private void setupLayeredPane() {
        layeredPane = new JLayeredPane();
        layeredPane.setLayout(new GridBagLayout());
        layeredPane.setOpaque(false);
        setContentPane(layeredPane);
    }

    // ---------------- CENTER PANEL ----------------
    private void setupCenterPanel() {
        centerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeManager.getInstance().getComponentColor());
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 40, 40));
                g2.setStroke(new BasicStroke(3f));
                g2.setColor(new Color(255, 255, 255, 80));
                g2.draw(new RoundRectangle2D.Double(1.5, 1.5, getWidth() - 3, getHeight() - 3, 40, 40));
                g2.dispose();
            }
        };
        centerPanel.setPreferredSize(new Dimension(1000, 700));
        centerPanel.setOpaque(false);
        centerPanel.setLayout(new BorderLayout());
        centerPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        layeredPane.add(centerPanel, gbc);
    }

    // ---------------- CENTER CONTENT ----------------
    private void addCenterContent() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false);

        // Header (month/year navigation)
        JPanel headerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(255, 255, 255, 60));
                g2.fillRect(0, getHeight() - 2, getWidth(), 2);
                g2.dispose();
            }
        };
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton prevButton = new JButton("←");
        JButton nextButton = new JButton("→");
        styleNavButton(prevButton);
        styleNavButton(nextButton);

        prevButton.addActionListener(e -> changeMonth(-1));
        nextButton.addActionListener(e -> changeMonth(1));

        monthLabel = new JLabel("", JLabel.CENTER);
        monthLabel.setFont(new Font("Arial", Font.BOLD, 28));
        monthLabel.setForeground(ThemeManager.getInstance().getForegroundColor());

        headerPanel.add(prevButton, BorderLayout.WEST);
        headerPanel.add(monthLabel, BorderLayout.CENTER);
        headerPanel.add(nextButton, BorderLayout.EAST);

        // Days grid
        daysPanel = new JPanel(new GridLayout(0, 7, 5, 5)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(255, 255, 255, 40));
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 20, 20);
                g2.dispose();
            }
        };
        daysPanel.setOpaque(false);
        daysPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(daysPanel, BorderLayout.CENTER);
        centerPanel.add(mainPanel, BorderLayout.CENTER);

        // Initialize with current month
        currentDate = LocalDate.now();
        updateCalendar(currentDate);
    }

    // ---------------- EXIT BUTTON ----------------
    private void addExitButton() {
        exitButton = createExitButton();

        // Top panel for exit button
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(true); // make it visible
        topBar.setBackground(ThemeManager.getInstance().getCoral()); // or any color you want
        topBar.add(exitButton, BorderLayout.EAST);
        topBar.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10)); // padding

        centerPanel.add(topBar, BorderLayout.NORTH);
    }

    private JButton createExitButton() {
        JButton button = new JButton("×") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(Color.RED);
                } else {
                    g2.setColor(new Color(255, 255, 255, 180));
                }
                g2.fill(new Ellipse2D.Double(0, 0, getWidth(), getHeight()));
                g2.setColor(Color.BLACK);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent()) / 2 - 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFont(new Font("Arial", Font.BOLD, 20));
        button.setPreferredSize(new Dimension(35, 35));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setToolTipText("Close");
        button.addActionListener(e -> dispose());
        return button;
    }

    // ---------------- UPDATE CALENDAR ----------------
    private void updateCalendar(LocalDate date) {
        daysPanel.removeAll();

        String monthYear = date.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + date.getYear();
        monthLabel.setText(monthYear);

        String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (String d : days) {
            JLabel lbl = new JLabel(d, JLabel.CENTER);
            lbl.setFont(new Font("Arial", Font.BOLD, 14));
            lbl.setForeground(ThemeManager.getInstance().getForegroundColor());
            daysPanel.add(lbl);
        }

        LocalDate firstOfMonth = date.withDayOfMonth(1);
        int startDay = firstOfMonth.getDayOfWeek().getValue() % 7;
        int daysInMonth = date.lengthOfMonth();

        for (int i = 0; i < startDay; i++) {
            daysPanel.add(new JLabel(""));
        }

        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate dayDate = date.withDayOfMonth(day);
            DayPanel dayPanel = new DayPanel(dayDate);
            daysPanel.add(dayPanel);
        }

        daysPanel.revalidate();
        daysPanel.repaint();
    }

    // ---------------- CHANGE MONTH ----------------
    private void changeMonth(int offset) {
        currentDate = currentDate.plusMonths(offset);
        updateCalendar(currentDate);
    }

    // ---------------- STYLE NAV BUTTONS ----------------
    private void styleNavButton(JButton button) {
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFont(new Font("Arial", Font.BOLD, 22));
        button.setForeground(ThemeManager.getInstance().getForegroundColor());
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // ---------------- INNER CLASS: DAY PANEL ----------------
    private class DayPanel extends JPanel {

        private LocalDate date;

        public DayPanel(LocalDate date) {
            this.date = date;
            setLayout(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 60), 1, true));

            // Day number
            JLabel dayLabel = new JLabel(String.valueOf(date.getDayOfMonth()), JLabel.CENTER);
            dayLabel.setFont(FontLoader.getInstance().getFont(16f).deriveFont(Font.BOLD));
            dayLabel.setForeground(ThemeManager.getInstance().getForegroundColor());
            add(dayLabel, BorderLayout.NORTH);

            // Task container
            JPanel taskContainer = new JPanel();
            taskContainer.setLayout(new GridLayout(0, 1, 2, 2)); // variable rows
            taskContainer.setOpaque(false);

            // Filter tasks due on this day
            List<Task> dayTasks = new ArrayList<>();
            for (Task t : tasks) {
                if (t.getDeadline() != null && t.getDeadline().toLocalDate().equals(date)) {
                    dayTasks.add(t);
                }
            }

            // Add tasks
            for (Task t : dayTasks) {
                JLabel taskLabel = new JLabel(t.getTitle() + " DL: ("
                        + t.getDeadline().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")) + ")");
                taskLabel.setOpaque(true);
                taskLabel.setBackground(Color.YELLOW);
                taskLabel.setForeground(Color.BLACK);
                taskLabel.setFont(FontLoader.getInstance().getFont(12f).deriveFont(Font.BOLD));
                taskLabel.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
                taskContainer.add(taskLabel);
            }

            // Wrap in scroll pane if tasks > 3
            JScrollPane scrollPane = new JScrollPane(taskContainer);
            scrollPane.setOpaque(false);
            scrollPane.getViewport().setOpaque(false);
            scrollPane.setBorder(null);
            scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

            if (dayTasks.size() > 3) {
                scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
            } else {
                scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
            }

            // Limit height for the day panel
            scrollPane.setPreferredSize(new Dimension(50, 60)); // adjust as needed
            add(scrollPane, BorderLayout.CENTER);
        }
    }
}
