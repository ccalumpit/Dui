/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.pages.ViewFolder;

import com.mycompany.nihao_labact1.Data.DAOImp.TaskDAOImp;
import com.mycompany.nihao_labact1.Data.DAOs.TaskDAO;
import com.mycompany.nihao_labact1.Data.ObjectManagers.FoldersManager;
import com.mycompany.nihao_labact1.Data.ObjectManagers.TaskManager;
import com.mycompany.nihao_labact1.Data.Objects.Folder;
import com.mycompany.nihao_labact1.Data.Objects.Task;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemeManager;
import com.mycompany.nihao_labact1.UserInterface.pages.CompletedTasks;
import com.mycompany.nihao_labact1.UserInterface.pages.Home.HomePages.MyTasks.CustomCheckbox;
import com.mycompany.nihao_labact1.UserInterface.pages.MissedTasks;
import com.mycompany.nihao_labact1.Utilities.Loaders.FontLoader;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.*;

/**
 *
 * @author debij
 */
public class FolderContentDisplay extends JFrame {

    private int userId;
    private int folderId;
    private String folderName;
    private FoldersManager foldersManager;
    private TaskManager taskManager;
    private TaskDAO taskDAO;
    private JPanel scrollContentPanel;
    private CompletedTasks completedTasksPanel;
    private MissedTasks missedTasksPanel;

    public FolderContentDisplay(int userId, int folderId, String folderName) {
        this(userId, folderId, folderName, null, null);
    }

    public FolderContentDisplay(int userId, int folderId, String folderName,
            CompletedTasks completedTasksPanel, MissedTasks missedTasksPanel) {
        this.userId = userId;
        this.folderId = folderId;
        this.folderName = folderName;
        this.foldersManager = new FoldersManager();
        this.taskManager = new TaskManager();
        this.taskDAO = new TaskDAOImp();
        this.completedTasksPanel = completedTasksPanel;
        this.missedTasksPanel = missedTasksPanel;

        setTitle("Folder: " + folderName);
        setSize(900, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(ThemeManager.getInstance().getComponentColor());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Header with rounded styling
        JPanel headerPanel = createHeaderPanel();

        // Content area
        scrollContentPanel = new JPanel();
        scrollContentPanel.setLayout(new BoxLayout(scrollContentPanel, BoxLayout.Y_AXIS));
        scrollContentPanel.setBackground(ThemeManager.getInstance().getComponentColor());
        scrollContentPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setBackground(ThemeManager.getInstance().getComponentColor());
        contentWrapper.add(scrollContentPanel, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(contentWrapper);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBackground(ThemeManager.getInstance().getComponentColor());

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainPanel);

        // Load initial content
        loadFolderContent();
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout(15, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeManager.getInstance().getCoral());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                g2.dispose();
                super.paintChildren(g);
            }
        };
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        JLabel titleLabel = new JLabel("📁 " + folderName);
        titleLabel.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 28f));
        titleLabel.setForeground(ThemeManager.getInstance().getForegroundColor());

        // Right side button panel
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightPanel.setOpaque(false);

        JButton deleteButton = createRoundedButton("🗑️ Delete",
                ThemeManager.RED,
                ThemeManager.WHITE);
        deleteButton.addActionListener(e -> deleteFolder());

        JButton backButton = createRoundedButton("← Back",
                ThemeManager.getInstance().getComponentColor(),
                ThemeManager.getInstance().getForegroundColor());
        backButton.addActionListener(e -> dispose());

        rightPanel.add(deleteButton);
        rightPanel.add(backButton);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(rightPanel, BorderLayout.EAST);

        return headerPanel;
    }

    private void deleteFolder() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this folder?\nThis will also delete all subfolders and tasks inside.",
                "Delete Folder",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = foldersManager.deleteFolder(userId, folderName);

                if (success) {
                    JOptionPane.showMessageDialog(this,
                            "✅ Folder deleted successfully!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(this,
                            "⚠️ Failed to delete folder.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this,
                        "❌ Error deleting folder: " + ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JButton createRoundedButton(String text, Color bgColor, Color fgColor) {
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

                g2.setColor(ThemeManager.getInstance().getForegroundColor());
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);

                FontMetrics fm = g2.getFontMetrics();
                Rectangle stringBounds = fm.getStringBounds(getText(), g2).getBounds();
                int textX = (getWidth() - stringBounds.width) / 2;
                int textY = (getHeight() - stringBounds.height) / 2 + fm.getAscent();
                g2.setColor(getForeground());
                g2.setFont(getFont());
                g2.drawString(getText(), textX, textY);

                g2.dispose();
            }
        };

        button.setFont(FontLoader.getInstance().getFont(16f));
        button.setBackground(bgColor);
        button.setForeground(fgColor);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setRolloverEnabled(true);
        button.setPreferredSize(new Dimension(100, 40));

        return button;
    }

    private void loadFolderContent() {
        scrollContentPanel.removeAll();

        // Load subfolders
        List<Folder> subfolders = foldersManager.getSubfolders(userId, folderId);

        if (!subfolders.isEmpty()) {
            JLabel foldersLabel = new JLabel("📂 Subfolders");
            foldersLabel.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 20f));
            foldersLabel.setForeground(ThemeManager.getInstance().getForegroundColor());
            foldersLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            foldersLabel.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
            scrollContentPanel.add(foldersLabel);

            for (Folder subfolder : subfolders) {
                JPanel folderItem = createFolderItem(subfolder);
                folderItem.setAlignmentX(Component.LEFT_ALIGNMENT);
                scrollContentPanel.add(folderItem);
                scrollContentPanel.add(Box.createVerticalStrut(10));
            }
            scrollContentPanel.add(Box.createVerticalStrut(10));
        }

        // Load ALL tasks (including completed) in this folder hierarchy
        List<Task> allTasks = getAllTasksInFolderHierarchy(folderId);

        if (!allTasks.isEmpty()) {
            JLabel tasksLabel = new JLabel("📝 All Tasks");
            tasksLabel.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 20f));
            tasksLabel.setForeground(ThemeManager.getInstance().getForegroundColor());
            tasksLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            tasksLabel.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
            scrollContentPanel.add(tasksLabel);

            for (Task task : allTasks) {
                JPanel taskItem = createTaskItem(task);
                taskItem.setAlignmentX(Component.LEFT_ALIGNMENT);
                scrollContentPanel.add(taskItem);
                scrollContentPanel.add(Box.createVerticalStrut(10));
            }
        }

        // Show empty state if no content
        if (subfolders.isEmpty() && allTasks.isEmpty()) {
            JPanel emptyPanel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(ThemeManager.getInstance().getComponentColor());
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                    g2.setColor(ThemeManager.LIGHT_GRAY);
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 30, 30);
                    g2.dispose();
                    super.paintChildren(g);
                }
            };
            emptyPanel.setOpaque(false);
            emptyPanel.setLayout(new BorderLayout());
            emptyPanel.setBorder(BorderFactory.createEmptyBorder(40, 20, 40, 20));
            emptyPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
            emptyPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel emptyLabel = new JLabel("📭 This folder is empty", SwingConstants.CENTER);
            emptyLabel.setFont(FontLoader.getInstance().getFont(18f));
            emptyLabel.setForeground(ThemeManager.GRAY);
            emptyPanel.add(emptyLabel, BorderLayout.CENTER);

            scrollContentPanel.add(emptyPanel);
        }

        scrollContentPanel.revalidate();
        scrollContentPanel.repaint();
    }

    /**
     * Get ALL tasks (both completed and incomplete) in folder hierarchy
     */
    private List<Task> getAllTasksInFolderHierarchy(int folderId) {
        List<Task> allTasks = new ArrayList<>();

        // Get both completed and incomplete tasks
        List<Task> activeTasks = taskManager.getTasksByFolder(userId, folderId);
        List<Task> completedTasks = getCompletedTasksByFolder(folderId);

        allTasks.addAll(activeTasks);
        allTasks.addAll(completedTasks);

        // Recursively get tasks from subfolders
        List<Folder> subfolders = foldersManager.getSubfolders(userId, folderId);
        for (Folder subfolder : subfolders) {
            allTasks.addAll(getAllTasksInFolderHierarchy(subfolder.getId()));
        }

        return allTasks;
    }

    /**
     * Get completed tasks for a specific folder
     */
    private List<Task> getCompletedTasksByFolder(int folderId) {
        List<Task> completedTasks = taskManager.getCompletedTasks(userId);

        // Filter by folder
        return completedTasks.stream()
                .filter(task -> task.getFolderId() != null && task.getFolderId() == folderId)
                .collect(Collectors.toList());
    }

    private JPanel createFolderItem(Folder folder) {
        JPanel wrapper = new JPanel() {
            @Override
            public Dimension getMaximumSize() {
                Dimension d = super.getPreferredSize();
                d.width = Integer.MAX_VALUE;
                return d;
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeManager.getInstance().getComponentColor());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
                g2.setColor(ThemeManager.LIGHT_GRAY);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 25, 25);
                g2.dispose();
                super.paintChildren(g);
            }
        };
        wrapper.setLayout(new BoxLayout(wrapper, BoxLayout.Y_AXIS));
        wrapper.setOpaque(false);
        wrapper.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        wrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Main header panel
        JPanel mainContentPanel = new JPanel(new BorderLayout(10, 0)) {
            @Override
            public Dimension getMaximumSize() {
                Dimension d = super.getPreferredSize();
                d.width = Integer.MAX_VALUE;
                d.height = 40;
                return d;
            }
        };
        mainContentPanel.setOpaque(false);
        mainContentPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainContentPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel nameLabel = new JLabel("📁 " + folder.getName());
        nameLabel.setFont(FontLoader.getInstance().getFont(18f));
        nameLabel.setForeground(ThemeManager.getInstance().getForegroundColor());

        // Expand button with styled appearance
        JButton expandButton = new JButton("▶") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color fillColor = ThemeManager.getInstance().getCream();
                if (getModel().isPressed()) {
                    fillColor = fillColor.darker();
                } else if (getModel().isRollover()) {
                    fillColor = fillColor.brighter();
                }

                g2.setColor(fillColor);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 15, 15);
                g2.setColor(ThemeManager.getInstance().getForegroundColor());
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 15, 15);

                FontMetrics fm = g2.getFontMetrics();
                Rectangle stringBounds = fm.getStringBounds(getText(), g2).getBounds();
                int textX = (getWidth() - stringBounds.width) / 2;
                int textY = (getHeight() - stringBounds.height) / 2 + fm.getAscent();
                g2.setColor(ThemeManager.getInstance().getForegroundColor());
                g2.setFont(getFont());
                g2.drawString(getText(), textX, textY);

                g2.dispose();
            }
        };
        expandButton.setFont(FontLoader.getInstance().getFont(14f));
        expandButton.setPreferredSize(new Dimension(35, 35));
        expandButton.setFocusPainted(false);
        expandButton.setContentAreaFilled(false);
        expandButton.setBorderPainted(false);
        expandButton.setOpaque(false);
        expandButton.setRolloverEnabled(true);

        mainContentPanel.add(nameLabel, BorderLayout.WEST);
        mainContentPanel.add(expandButton, BorderLayout.EAST);

        // Subcontent panel
        JPanel subContentPanel = new JPanel() {
            @Override
            public Dimension getMaximumSize() {
                Dimension d = super.getPreferredSize();
                d.width = Integer.MAX_VALUE;
                return d;
            }
        };
        subContentPanel.setLayout(new BoxLayout(subContentPanel, BoxLayout.Y_AXIS));
        subContentPanel.setBackground(ThemeManager.getInstance().getComponentColor());
        subContentPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 5));
        subContentPanel.setVisible(false);
        subContentPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        wrapper.add(mainContentPanel);
        wrapper.add(subContentPanel);

        // Toggle functionality
        expandButton.addActionListener(e -> {
            boolean isVisible = subContentPanel.isVisible();

            if (!isVisible) {
                loadSubFolderContent(folder, subContentPanel);
            }

            subContentPanel.setVisible(!isVisible);
            expandButton.setText(isVisible ? "▶" : "▼");

            subContentPanel.revalidate();
            wrapper.revalidate();
            wrapper.repaint();

            SwingUtilities.invokeLater(() -> {
                Container parent = wrapper.getParent();
                while (parent != null) {
                    parent.revalidate();
                    parent.repaint();
                    if (parent instanceof JScrollPane) {
                        break;
                    }
                    parent = parent.getParent();
                }
            });
        });

        // Double-click to open
        mainContentPanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && e.getComponent() != expandButton) {
                    new FolderContentDisplay(userId, folder.getId(), folder.getName(),
                            completedTasksPanel, missedTasksPanel).setVisible(true);
                }
            }
        });

        return wrapper;
    }

    private void loadSubFolderContent(Folder parentFolder, JPanel subContentPanel) {
        subContentPanel.removeAll();

        List<Folder> nestedSubfolders = foldersManager.getSubfolders(userId, parentFolder.getId());

        for (Folder nestedFolder : nestedSubfolders) {
            JPanel nestedFolderItem = createFolderItem(nestedFolder);
            nestedFolderItem.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEmptyBorder(5, 10, 0, 0),
                    nestedFolderItem.getBorder()
            ));
            nestedFolderItem.setAlignmentX(Component.LEFT_ALIGNMENT);
            subContentPanel.add(nestedFolderItem);
            subContentPanel.add(Box.createVerticalStrut(8));
        }

        // Get ALL tasks (both completed and incomplete)
        List<Task> directTasks = taskManager.getTasksByFolder(userId, parentFolder.getId());
        List<Task> completedTasks = getCompletedTasksByFolder(parentFolder.getId());

        List<Task> allDirectTasks = new ArrayList<>();
        allDirectTasks.addAll(directTasks);
        allDirectTasks.addAll(completedTasks);

        if (!allDirectTasks.isEmpty()) {
            if (!nestedSubfolders.isEmpty()) {
                subContentPanel.add(Box.createVerticalStrut(5));
            }

            JLabel tasksLabel = new JLabel("📝 Tasks:");
            tasksLabel.setFont(FontLoader.getInstance().getFont(14f));
            tasksLabel.setForeground(ThemeManager.DARK_GRAY);
            tasksLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            tasksLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 0));
            subContentPanel.add(tasksLabel);

            for (Task task : allDirectTasks) {
                JPanel taskItem = createTaskItem(task);
                taskItem.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createEmptyBorder(5, 10, 0, 0),
                        taskItem.getBorder()
                ));
                taskItem.setAlignmentX(Component.LEFT_ALIGNMENT);
                subContentPanel.add(taskItem);
                subContentPanel.add(Box.createVerticalStrut(8));
            }
        }

        if (nestedSubfolders.isEmpty() && allDirectTasks.isEmpty()) {
            JLabel emptyLabel = new JLabel("No content");
            emptyLabel.setFont(FontLoader.getInstance().getFont(13f));
            emptyLabel.setForeground(ThemeManager.GRAY);
            emptyLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            emptyLabel.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 0));
            subContentPanel.add(emptyLabel);
        }

        subContentPanel.revalidate();
        subContentPanel.repaint();
    }

    private JPanel createTaskItem(Task task) {
        // Check if task is completed
        boolean isCompleted = isTaskCompleted(task.getId());

        JPanel taskItem = new JPanel(new BorderLayout(10, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // Slightly dimmed background for completed tasks
                if (isCompleted) {
                    g2.setColor(ThemeManager.getInstance().getComponentColor());
                } else {
                    g2.setColor(ThemeManager.getInstance().getComponentColor());
                }

                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.setColor(ThemeManager.LIGHT_GRAY);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
                g2.dispose();
                super.paintChildren(g);
            }
        };
        taskItem.setOpaque(false);
        taskItem.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        taskItem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        taskItem.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Title with strikethrough if completed
        String titleText = "📝 " + task.getTitle();
        JLabel titleLabel;

        if (isCompleted) {
            titleLabel = new JLabel("<html><strike>" + titleText + "</strike></html>");
            titleLabel.setForeground(ThemeManager.DARK_GRAY);
        } else {
            titleLabel = new JLabel(titleText);
            titleLabel.setForeground(ThemeManager.getInstance().getForegroundColor());
        }

        titleLabel.setFont(FontLoader.getInstance().getFont(16f));

        String details = "";
        if (task.getDeadline() != null) {
            details = "Due: " + task.getDeadline().format(DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a"));
        }
        JLabel detailsLabel = new JLabel(details);
        detailsLabel.setFont(FontLoader.getInstance().getFont(12f));
        detailsLabel.setForeground(isCompleted ? ThemeManager.getInstance().getForegroundColor() : ThemeManager.getInstance().getForegroundColor());

        // Custom checkbox with completion state
        CustomCheckbox completeCheck = new CustomCheckbox();
        completeCheck.setSelected(isCompleted);

        completeCheck.addActionListener(e -> {
            if (completeCheck.isSelected()) {
                // Mark as complete
                if (taskDAO.markTaskCompleted(task.getId())) {
                    System.out.println("✅ Task marked complete: " + task.getTitle());

                    // Update UI
                    titleLabel.setText("<html><strike>" + titleText + "</strike></html>");
                    titleLabel.setForeground(ThemeManager.GRAY);
                    detailsLabel.setForeground(ThemeManager.LIGHT_GRAY);

                    // Refresh to update panel background
                    taskItem.repaint();

                    // 🔄 Refresh CompletedTasks panel
                    if (completedTasksPanel != null) {
                        SwingUtilities.invokeLater(() -> {
                            completedTasksPanel.loadCompletedTasks(userId);
                            System.out.println("✅ CompletedTasks panel refreshed!");
                        });
                    }

                    // 🔄 Refresh MissedTasks panel
                    if (missedTasksPanel != null) {
                        SwingUtilities.invokeLater(() -> {
                            missedTasksPanel.loadMissedTasks();
                            System.out.println("✅ MissedTasks panel refreshed!");
                        });
                    }

                    JOptionPane.showMessageDialog(this,
                            "Task marked as completed!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    System.err.println("❌ Failed to mark task as complete");
                    completeCheck.setSelected(false);
                }
            } else {
                // Mark as incomplete
                if (taskDAO.markTaskIncomplete(task.getId())) {
                    System.out.println("🔄 Task marked incomplete: " + task.getTitle());

                    // Update UI
                    titleLabel.setText(titleText);
                    titleLabel.setForeground(ThemeManager.getInstance().getForegroundColor());
                    detailsLabel.setForeground(ThemeManager.DARK_GRAY);

                    // Refresh to update panel background
                    taskItem.repaint();

                    // 🔄 Refresh CompletedTasks panel
                    if (completedTasksPanel != null) {
                        SwingUtilities.invokeLater(() -> {
                            completedTasksPanel.loadCompletedTasks(userId);
                            System.out.println("✅ CompletedTasks panel refreshed!");
                        });
                    }

                    // 🔄 Refresh MissedTasks panel
                    if (missedTasksPanel != null) {
                        SwingUtilities.invokeLater(() -> {
                            missedTasksPanel.loadMissedTasks();
                            System.out.println("✅ MissedTasks panel refreshed!");
                        });
                    }

                    JOptionPane.showMessageDialog(this,
                            "Task marked as incomplete!",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    System.err.println("❌ Failed to mark task as incomplete");
                    completeCheck.setSelected(true);
                }
            }
        });

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setOpaque(false);
        rightPanel.add(detailsLabel, BorderLayout.CENTER);
        rightPanel.add(completeCheck, BorderLayout.EAST);

        taskItem.add(titleLabel, BorderLayout.WEST);
        taskItem.add(rightPanel, BorderLayout.EAST);

        return taskItem;
    }

    /**
     * Check if a task is completed by querying the database
     */
    private boolean isTaskCompleted(int taskId) {
        List<Task> completedTasks = taskManager.getCompletedTasks(userId);
        return completedTasks.stream().anyMatch(t -> t.getId() == taskId);
    }
}
