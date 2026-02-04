/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.pages;

import com.mycompany.nihao_labact1.Data.DAOImp.TaskDAOImp;
import com.mycompany.nihao_labact1.Data.DAOs.TaskDAO;
import com.mycompany.nihao_labact1.Data.Objects.Task;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemeManager;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemePanel;
import com.mycompany.nihao_labact1.UserInterface.pages.Home.HomePages.MyTasks.CustomCheckbox;
import com.mycompany.nihao_labact1.Utilities.Loaders.FontLoader;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;

/**
 *
 * @author debij
 */
public class MissedTasks extends JPanel {

    private int userId;
    private JPanel tasksPanel;
    private CompletedTasks completedTasksPanel;
    private final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy h:mm a");
    private Timer missedTasksTimer;

    public MissedTasks(int userId, CompletedTasks completedTasksPanel) {
        this.userId = userId;
        this.completedTasksPanel = completedTasksPanel;

        if (completedTasksPanel != null) {
            completedTasksPanel.setMissedTasksPanel(this);
        }

        setLayout(new GridBagLayout());
        setBackground(ThemeManager.BEIGE);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(20, -10, 20, 80);

        // Main rounded panel
        JPanel mainPanel = new ThemePanel(true) {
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
        mainPanel.setOpaque(false);
        mainPanel.setPreferredSize(new Dimension(900, 630));
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // Title
        JLabel title = new JLabel("Missed Tasks");
        title.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 30f));
        title.setForeground(ThemeManager.getInstance().getForegroundColor());
        title.setBorder(BorderFactory.createEmptyBorder(0, 10, 20, 0));

        // Tasks container wrapper
        JPanel tasksWrapper = new JPanel(new BorderLayout());
        tasksWrapper.setOpaque(false);

        tasksPanel = new JPanel();
        tasksPanel.setLayout(new BoxLayout(tasksPanel, BoxLayout.Y_AXIS));
        tasksPanel.setOpaque(false);

        tasksWrapper.add(tasksPanel, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(tasksWrapper);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        mainPanel.add(title, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel, gbc);

        // Load missed tasks on initialization
        loadMissedTasks();
        startMissedTasksMonitor();
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                loadMissedTasks();
            }
        });
    }

    private void startMissedTasksMonitor() {
        missedTasksTimer = new Timer(30000, e -> { // Check every 30 seconds
            checkAndUpdateMissedTasks();
        });
        missedTasksTimer.start();
    }

    private void checkAndUpdateMissedTasks() {
        System.out.println("⏰ Checking for newly missed tasks...");
        int previousCount = tasksPanel.getComponentCount();
        loadMissedTasks();

        // If new missed tasks were detected, show notification
        int newCount = tasksPanel.getComponentCount();
        if (newCount > previousCount && previousCount > 0) {
            showMissedTaskNotification(newCount - previousCount);
        }
    }

    private void showMissedTaskNotification(int newMissedCount) {
        // You can show a subtle notification
        System.out.println("🔔 " + newMissedCount + " new task(s) missed deadline!");

    }

    public void stopMonitoring() {
        if (missedTasksTimer != null) {
            missedTasksTimer.stop();
        }
    }

    public void loadMissedTasks() {
        System.out.println("🔍 Loading missed tasks for user: " + userId);

        TaskDAO dao = new TaskDAOImp();
        tasksPanel.removeAll();

        List<Task> missedTasks = dao.getMissedTasksByUser(userId);

        System.out.println("Found " + missedTasks.size() + " missed tasks");

        if (missedTasks.isEmpty()) {
            JLabel noTasksLabel = new JLabel("No missed tasks. Great job!");
            noTasksLabel.setFont(FontLoader.getInstance().getQuicksandFont(Font.ITALIC, 16));
            noTasksLabel.setForeground(ThemeManager.GRAY);
            noTasksLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            noTasksLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
            tasksPanel.add(noTasksLabel);
        } else {
            for (Task t : missedTasks) {
                String notes = t.getNotes();
                if (notes == null || notes.trim().isEmpty()) {
                    notes = "";
                }

                String deadline = (t.getDeadline() != null)
                        ? t.getDeadline().format(DATE_FORMATTER)
                        : "No deadline";

                JPanel taskItem = createTaskPanel(
                        String.valueOf(t.getId()),
                        t.getTitle(),
                        notes,
                        deadline
                );

                taskItem.setAlignmentX(Component.CENTER_ALIGNMENT);
                tasksPanel.add(taskItem);

                tasksPanel.add(Box.createVerticalStrut(15));
            }
        }

        tasksPanel.revalidate();
        tasksPanel.repaint();

        SwingUtilities.invokeLater(() -> {
            Container parent = tasksPanel.getParent();
            if (parent != null) {
                parent.revalidate();
                parent.repaint();
            }
        });
    }

    private JPanel createTaskPanel(String taskId, String title, String note, String deadline) {
        JPanel taskPanel = new ThemePanel(true) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Light red background for missed tasks
                g2.setColor(ThemeManager.LIGHT_RED);
                g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 20, 20);

                // Red border
                g2.setColor(ThemeManager.RED);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 20, 20);
                g2.dispose();
                super.paintChildren(g);
            }
        };
        taskPanel.setOpaque(false);
        taskPanel.setPreferredSize(new Dimension(800, 70));
        taskPanel.setMaximumSize(new Dimension(800, 70));
        taskPanel.setMinimumSize(new Dimension(800, 70));
        taskPanel.setLayout(new BorderLayout(15, 0));
        taskPanel.setBorder(new EmptyBorder(10, 20, 10, 10));

        // Left: text content
        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setOpaque(false);

        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        // Title in RED
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 18));
        titleLabel.setForeground(ThemeManager.RED); // Red color
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Notes
        String noteText = (note == null || note.trim().isEmpty()) ? "*No notes*" : note;
        JLabel noteLabel = new JLabel("<html><i style='font-size:11px; color:gray;'>" + noteText + "</i></html>");
        noteLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(3));
        textPanel.add(noteLabel);

        contentWrapper.add(textPanel, BorderLayout.WEST);

        // Deadline panel on the right
        JPanel deadlinePanel = new JPanel(new GridBagLayout());
        deadlinePanel.setOpaque(false);

        JLabel deadlineLabel = new JLabel("⏰ " + deadline);
        deadlineLabel.setFont(FontLoader.getInstance().getFont(13f));
        deadlineLabel.setForeground(ThemeManager.RED); // Red color

        deadlinePanel.add(deadlineLabel);
        deadlinePanel.setPreferredSize(new Dimension(180, deadlinePanel.getPreferredSize().height));

        contentWrapper.add(deadlinePanel, BorderLayout.EAST);
        contentWrapper.add(Box.createHorizontalGlue(), BorderLayout.CENTER);

        // Checkbox for completing missed task
        CustomCheckbox check = new CustomCheckbox(false);
        check.addActionListener(e -> {
            if (check.isSelected()) {
                completeTask(taskId, taskPanel, title, note);
            }
        });

        taskPanel.add(contentWrapper, BorderLayout.CENTER);
        taskPanel.add(check, BorderLayout.EAST);

        return taskPanel;
    }

    private void completeTask(String taskId, JPanel panel, String title, String note) {
        TaskDAO dao = new TaskDAOImp();

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Mark \"" + title + "\" as completed?",
                "Complete Missed Task",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {
            if (dao.markTaskCompleted(Integer.parseInt(taskId))) {
                System.out.println("✅ Missed task completed: " + taskId);

                // Remove from MissedTasks panel
                tasksPanel.remove(panel);

                // Remove spacing
                Component[] components = tasksPanel.getComponents();
                for (int i = 0; i < components.length; i++) {
                    if (components[i] == panel && i + 1 < components.length) {
                        if (components[i + 1] instanceof Box.Filler) {
                            tasksPanel.remove(components[i + 1]);
                        }
                        break;
                    }
                }

                // ← ADD: Refresh CompletedTasks panel
                if (completedTasksPanel != null) {
                    System.out.println("✅ Refreshing CompletedTasks from MissedTasks...");
                    SwingUtilities.invokeLater(() -> {
                        completedTasksPanel.loadCompletedTasks(userId);
                    });
                }

                // Check if empty
                if (tasksPanel.getComponentCount() == 0) {
                    JLabel noTasksLabel = new JLabel("No missed tasks. Great job!");
                    noTasksLabel.setFont(FontLoader.getInstance().getQuicksandFont(Font.ITALIC, 16f));
                    noTasksLabel.setForeground(ThemeManager.GRAY);
                    noTasksLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                    noTasksLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
                    tasksPanel.add(noTasksLabel);
                }

                tasksPanel.revalidate();
                tasksPanel.repaint();

                JOptionPane.showMessageDialog(
                        this,
                        "Task marked as completed!",
                        "Success",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        }
    }
}
