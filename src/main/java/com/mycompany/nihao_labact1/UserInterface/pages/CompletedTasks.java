/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.pages;

import com.mycompany.nihao_labact1.Data.DAOImp.TaskDAOImp;
import com.mycompany.nihao_labact1.Data.DAOs.TaskDAO;
import com.mycompany.nihao_labact1.Data.FactoryMethod.RecurringTask;
import com.mycompany.nihao_labact1.Data.Objects.Task;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemeManager;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemePanel;
import com.mycompany.nihao_labact1.UserInterface.pages.Home.HomePages.MyTasks.CustomCheckbox;
import com.mycompany.nihao_labact1.Utilities.Loaders.FontLoader;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.time.LocalDateTime;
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
import javax.swing.border.EmptyBorder;

/**
 *
 * @author debij
 */
public class CompletedTasks extends JPanel {

    private int userId;
    private JPanel tasksPanel;
    private MissedTasks missedTasksPanel;

    public CompletedTasks(int userId) {
        this.userId = userId;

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
        JLabel title = new JLabel("Completed");
        title.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 30f));
        title.setForeground(ThemeManager.getInstance().getForegroundColor());
        title.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 0));

        // Tasks container
        tasksPanel = new JPanel();
        tasksPanel.setLayout(new BoxLayout(tasksPanel, BoxLayout.Y_AXIS));
        tasksPanel.setOpaque(false);

        JScrollPane scrollPane = new JScrollPane(tasksPanel);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        mainPanel.add(title, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel, gbc);
        loadCompletedTasks(userId);
    }

    public void addTaskToList(String taskId, String title, String note, boolean isRecurring) {
        JPanel taskPanel = createTaskPanel(taskId, title, note, isRecurring);
        taskPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        tasksPanel.add(taskPanel);
        tasksPanel.add(Box.createVerticalStrut(10));

        tasksPanel.revalidate();
        tasksPanel.repaint();
    }


    private void restoreTask(String taskId, JPanel panel, String title, String note) {
        TaskDAO dao = new TaskDAOImp();

        // First, get the actual task to check its type
        Task taskToRestore = null;
        List<Task> completedTasks = dao.getCompletedTasksByUser(userId);
        for (Task task : completedTasks) {
            if (String.valueOf(task.getId()).equals(taskId)) {
                taskToRestore = task;
                break;
            }
        }

        if (taskToRestore == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Task not found.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        // Confirm restoration
        int choice = JOptionPane.showConfirmDialog(
                this,
                "Restore task: \"" + title + "\"?",
                "Restore Task",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            boolean success = false;

            if (taskToRestore instanceof RecurringTask) {
                // Special handling for recurring tasks
                RecurringTask recurringTask = (RecurringTask) taskToRestore;

                // For recurring tasks, we need to reset the next_occurrence to make it appear immediately
                recurringTask.setNextOccurrence(LocalDateTime.now());
                recurringTask.setLastCompleted(null);

                // Use updateRecurringTask instead of markTaskIncomplete
                success = dao.updateRecurringTask(recurringTask);
                System.out.println("✅ Recurring task restored: " + taskId);
            } else {
                // Regular task - use markTaskIncomplete
                success = dao.markTaskIncomplete(Integer.parseInt(taskId));
                System.out.println("✅ Regular task restored: " + taskId);
            }

            if (success) {
                // Remove from CompletedTasks panel
                tasksPanel.remove(panel);

                Component[] components = tasksPanel.getComponents();
                for (int i = 0; i < components.length; i++) {
                    if (components[i] == panel && i + 1 < components.length) {
                        if (components[i + 1] instanceof Box.Filler) {
                            tasksPanel.remove(components[i + 1]);
                        }
                        break;
                    }
                }

                tasksPanel.revalidate();
                tasksPanel.repaint();

                // Check if no tasks left
                if (tasksPanel.getComponentCount() == 0) {
                    JLabel noTasksLabel = new JLabel("No completed tasks yet.");
                    noTasksLabel.setFont(FontLoader.getInstance().getQuicksandFont(Font.ITALIC, 16));
                    noTasksLabel.setForeground(ThemeManager.GRAY);
                    noTasksLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
                    noTasksLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
                    tasksPanel.add(noTasksLabel);
                    tasksPanel.revalidate();
                    tasksPanel.repaint();
                }

                if (missedTasksPanel != null) {
                    System.out.println("✅ Refreshing MissedTasks from CompletedTasks...");
                    SwingUtilities.invokeLater(() -> {
                        missedTasksPanel.loadMissedTasks();
                    });
                } else {
                    System.out.println("❌ missedTasksPanel is null - cannot refresh missed tasks!");
                }

                JOptionPane.showMessageDialog(
                        this,
                        "Task \"" + title + "\" has been restored.",
                        "Task Restored",
                        JOptionPane.INFORMATION_MESSAGE
                );
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Failed to restore task. Please try again.",
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    // ---- Helper method for creating task panels ----
    private JPanel createTaskPanel(String taskId, String title, String note, boolean isRecurring) {
        JPanel taskPanel = new ThemePanel(true) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(ThemeManager.getInstance().getComponentColor());
                g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 20, 20);

                g2.setColor(ThemeManager.getInstance().getForegroundColor());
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

        // Left: text
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        // Add recurring indicator if needed
        String displayTitle = title;
        if (isRecurring) {
            displayTitle = title;
        }

        JLabel titleLabel = new JLabel("<html><strike>" + displayTitle + "</strike></html>");
        titleLabel.setFont(FontLoader.getInstance().getQuicksandFont(Font.PLAIN, 17));
        titleLabel.setForeground(ThemeManager.DARK_GRAY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        String noteText = (note == null || note.trim().isEmpty()) ? "*No Notes*" : note;
        JLabel noteLabel = new JLabel("<html><i style='font-size:11px; color:gray;'>" + noteText + "</i></html>");
        noteLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        textPanel.add(titleLabel);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(noteLabel);

        // Right: checkbox (restore functionality)
        CustomCheckbox check = new CustomCheckbox(true);
        check.addActionListener(e -> {
            if (!check.isSelected()) {
                check.setSelected(true);
                restoreTask(taskId, taskPanel, title, note);
            }
        });

        taskPanel.add(textPanel, BorderLayout.CENTER);
        taskPanel.add(check, BorderLayout.EAST);

        return taskPanel;
    }

    public void loadCompletedTasks(int userId) {
        TaskDAO dao = new TaskDAOImp();
        tasksPanel.removeAll();
        List<Task> completedTasks = dao.getCompletedTasksByUser(userId);

        if (completedTasks.isEmpty()) {
            JLabel noTasksLabel = new JLabel("No completed tasks yet.");
            noTasksLabel.setFont(FontLoader.getInstance().getQuicksandFont(Font.ITALIC, 16));
            noTasksLabel.setForeground(ThemeManager.GRAY);
            noTasksLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            tasksPanel.add(noTasksLabel);
        } else {
            for (Task t : completedTasks) {
                String notes = t.getNotes();
                if (notes == null || notes.trim().isEmpty()) {
                    notes = "";
                }

                boolean isRecurring = t instanceof RecurringTask;
                String displayTitle = t.getTitle();

                // Add recurrence info for recurring tasks
                if (isRecurring) {
                    RecurringTask rt = (RecurringTask) t;
                    if (rt.getNextOccurrence() != null) {
                        displayTitle = displayTitle + " (Recurs: "
                                + rt.getNextOccurrence().format(DateTimeFormatter.ofPattern("MMM dd")) + ")";
                    } else {
                        displayTitle = displayTitle;
                    }
                }

                addTaskToList(
                        String.valueOf(t.getId()),
                        displayTitle,
                        notes,
                        isRecurring
                );
            }
        }

        tasksPanel.revalidate();
        tasksPanel.repaint();
    }

    public void setMissedTasksPanel(MissedTasks missedTasksPanel) {
        this.missedTasksPanel = missedTasksPanel;
    }
}
