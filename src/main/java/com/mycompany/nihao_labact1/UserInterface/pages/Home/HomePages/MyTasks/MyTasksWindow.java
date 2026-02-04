/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.pages.Home.HomePages.MyTasks;
import com.mycompany.nihao_labact1.Data.DAOImp.TaskDAOImp;
import com.mycompany.nihao_labact1.Data.DAOs.TaskDAO;
import com.mycompany.nihao_labact1.Data.FactoryMethod.FilterFactory.TaskFilterFactory;
import com.mycompany.nihao_labact1.Data.FactoryMethod.PriorityTask;
import com.mycompany.nihao_labact1.Data.FactoryMethod.RecurringTask;
import com.mycompany.nihao_labact1.Data.FactoryMethod.SimpleTask;
import com.mycompany.nihao_labact1.UserInterface.pages.Home.HomePages.MyTasks.CustomCheckbox;
import com.mycompany.nihao_labact1.Data.ObjectManagers.TaskManager;
import com.mycompany.nihao_labact1.Data.Objects.Task;
import com.mycompany.nihao_labact1.Data.Strategy.Filters.AllTaskFilter;
import com.mycompany.nihao_labact1.Data.Strategy.Filters.PriorityTaskFilter;
import com.mycompany.nihao_labact1.Data.Strategy.Filters.RecurringTaskFilter;
import com.mycompany.nihao_labact1.Data.Strategy.Filters.SimpleTaskFilter;
import com.mycompany.nihao_labact1.Data.Strategy.TaskFilterContext;
import com.mycompany.nihao_labact1.Data.Strategy.TaskFilterStrategy;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemeManager;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemePanel;
import com.mycompany.nihao_labact1.UserInterface.pages.CompletedTasks;
import com.mycompany.nihao_labact1.UserInterface.pages.MissedTasks;
import com.mycompany.nihao_labact1.Utilities.Loaders.FontLoader;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.swing.plaf.basic.ComboPopup;

public class MyTasksWindow extends JDialog {

    private int userId;
    private JPanel taskListPanel;
    private final DateTimeFormatter DB_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd, yyyy h:mm a");
    private CompletedTasks completedTasksPanel;
    private MissedTasks missedTasksPanel;

    private JComboBox<String> mainFilterCombo;
    private JComboBox<String> subFilterCombo;
    private JPanel filterContainerPanel;
    private TaskFilterContext filterContext;

    public MyTasksWindow(JFrame parent, int userId, CompletedTasks completedTasksPanel, MissedTasks missedTasksPanel) {
        super(parent, "My Tasks", true);
        this.userId = userId;
        this.completedTasksPanel = completedTasksPanel;
        this.missedTasksPanel = missedTasksPanel;
        this.filterContext = new TaskFilterContext(new AllTaskFilter());

        setUndecorated(true);
        setSize(parent.getWidth(), parent.getHeight());
        setLocationRelativeTo(parent);
        setBackground(ThemeManager.semiTransparentBG);

        JPanel overlay = new JPanel(new GridBagLayout());
        overlay.setOpaque(false);
        setContentPane(overlay);

        JPanel dialogPanel = new ThemePanel(true) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeManager.getInstance().getComponentColor());
                g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 40, 40);
                g2.setColor(ThemeManager.BLACK);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 40, 40);

                g2.dispose();
                super.paintChildren(g);
            }
        };

        dialogPanel.setOpaque(false);
        dialogPanel.setPreferredSize(new Dimension(650, 600));
        dialogPanel.setBorder(new EmptyBorder(30, 40, 30, 40));
        dialogPanel.setLayout(new BorderLayout(0, 15));

        overlay.add(dialogPanel);

        JPanel titlePanel = new JPanel(new BorderLayout(15, 0));
        titlePanel.setOpaque(false);

        JLabel iconPlaceholder = new JLabel("📋");
        iconPlaceholder.setFont(FontLoader.getInstance().getQuicksandFont(Font.PLAIN, 30));
        titlePanel.add(iconPlaceholder, BorderLayout.WEST);

        JLabel titleLabel = new JLabel("My Tasks");
        titleLabel.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 30f));
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        // 🔽 DYNAMIC FILTER SYSTEM
        setupDynamicFilters();

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightPanel.setOpaque(false);
        rightPanel.add(filterContainerPanel);
        titlePanel.add(rightPanel, BorderLayout.EAST);

        dialogPanel.add(titlePanel, BorderLayout.NORTH);

        // === SCROLLABLE TASK LIST AREA ===
        taskListPanel = new JPanel();
        taskListPanel.setLayout(new BoxLayout(taskListPanel, BoxLayout.Y_AXIS));
        taskListPanel.setBackground(ThemeManager.getInstance().getComponentColor());

        JScrollPane scrollPane = new JScrollPane(taskListPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        dialogPanel.add(scrollPane, BorderLayout.CENTER);

        loadTasks();
        addCloseOnClickOutside(overlay, dialogPanel);
    }

    /**
     * Setup dynamic filter system with cascading comboboxes
     */
    private void setupDynamicFilters() {
        filterContainerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        filterContainerPanel.setOpaque(false);

        // Main filter combobox
        mainFilterCombo = new JComboBox<>(new String[]{"Filter", "Task Types", "Deadline", "Alphabetical"});
        mainFilterCombo.setFont(FontLoader.getInstance().getFont(14f));
        mainFilterCombo.setPreferredSize(new Dimension(140, 30));
        mainFilterCombo.setBackground(ThemeManager.getInstance().getCream());
        mainFilterCombo.setForeground(ThemeManager.getInstance().getForegroundColor());
        mainFilterCombo.setFocusable(false);

        mainFilterCombo.setBorder(new javax.swing.border.AbstractBorder() {
            @Override
            public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeManager.BLACK); // border color
                g2.drawRoundRect(x, y, width - 1, height - 1, 20, 20);
                g2.dispose();
            }
        });

        mainFilterCombo.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton arrowButton = new JButton("▼");
                arrowButton.setBorder(BorderFactory.createEmptyBorder());
                arrowButton.setBackground(ThemeManager.getInstance().getCream());
                arrowButton.setForeground(ThemeManager.getInstance().getForegroundColor());
                arrowButton.setFocusPainted(false);
                arrowButton.setContentAreaFilled(false);
                return arrowButton;
            }
            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                g.setColor(ThemeManager.getInstance().getCream());
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }
            @Override
            protected ComboPopup createPopup() {
                return new javax.swing.plaf.basic.BasicComboPopup(comboBox) {
                    @Override
                    protected void configurePopup() {
                        super.configurePopup();
                        setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(ThemeManager.BLACK, 1),
                                BorderFactory.createEmptyBorder(5, 5, 5, 5)
                        ));
                        setBackground(ThemeManager.getInstance().getCream());
                    }
                    @Override
                    protected void configureList() {
                        super.configureList();
                        // Set the list background to cream
                        list.setBackground(ThemeManager.getInstance().getCream());
                        list.setSelectionBackground(ThemeManager.CREAM_DARK);
                        list.setSelectionForeground(ThemeManager.WHITE);
                    }
                    @Override
                    protected JScrollPane createScroller() {
                        JScrollPane scroller = super.createScroller();
                        scroller.setBorder(null);
                        scroller.setBackground(ThemeManager.getInstance().getCream());
                        scroller.getViewport().setBackground(ThemeManager.getInstance().getCream());
                        return scroller;
                    }
                };
            }
        });

        mainFilterCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setFont(FontLoader.getInstance().getFont(14f));
                label.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

                if (index == -1) {
                    label.setOpaque(false);
                    label.setForeground(ThemeManager.getInstance().getForegroundColor());
                } else {
                    label.setOpaque(true);
                    if (isSelected) {
                        label.setBackground(ThemeManager.CREAM_DARK); // or any hover color
                        label.setForeground(ThemeManager.WHITE);
                    } else {
                        label.setBackground(ThemeManager.getInstance().getCream());
                        label.setForeground(ThemeManager.getInstance().getForegroundColor());
                    }
                }
                return label;
            }
        });

        // Sub filter combobox (initially hidden)
        subFilterCombo = new JComboBox<>();
        subFilterCombo.setFont(FontLoader.getInstance().getFont(14f));
        subFilterCombo.setPreferredSize(new Dimension(140, 30));
        subFilterCombo.setBackground(ThemeManager.getInstance().getCoral());
        subFilterCombo.setForeground(ThemeManager.getInstance().getForegroundColor());
        subFilterCombo.setFocusable(false);
        subFilterCombo.setVisible(false);

        subFilterCombo.setBorder(new javax.swing.border.AbstractBorder() {
            @Override
            public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeManager.BLACK); // border color
                g2.drawRoundRect(x, y, width - 1, height - 1, 20, 20);
                g2.dispose();
            }
        });

        subFilterCombo.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton arrowButton = new JButton("▼");
                arrowButton.setBorder(BorderFactory.createEmptyBorder());
                arrowButton.setBackground(ThemeManager.getInstance().getCoral());
                arrowButton.setForeground(ThemeManager.BLACK);
                arrowButton.setFocusPainted(false);
                arrowButton.setContentAreaFilled(false);
                return arrowButton;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                g.setColor(ThemeManager.getInstance().getCoral());
                g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
            }

            @Override
            protected ComboPopup createPopup() {
                return new javax.swing.plaf.basic.BasicComboPopup(comboBox) {
                    @Override
                    protected void configurePopup() {
                        super.configurePopup();
                        setBorder(BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(ThemeManager.BLACK, 1),
                                BorderFactory.createEmptyBorder(5, 5, 5, 5)
                        ));
                        setBackground(ThemeManager.getInstance().getCoral());
                    }

                    @Override
                    protected void configureList() {
                        super.configureList();
                        // Set the list background to cream
                        list.setBackground(ThemeManager.getInstance().getCoral());
                        list.setSelectionBackground(ThemeManager.CORAL_DARK);
                        list.setSelectionForeground(ThemeManager.WHITE);
                    }

                    @Override
                    protected JScrollPane createScroller() {
                        JScrollPane scroller = super.createScroller();
                        scroller.setBorder(null);
                        scroller.setBackground(ThemeManager.getInstance().getCoral());
                        scroller.getViewport().setBackground(ThemeManager.getInstance().getCoral());
                        return scroller;
                    }
                };
            }
        });

        subFilterCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setFont(FontLoader.getInstance().getFont(14f));
                label.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

                if (index == -1) {
                    label.setOpaque(false);
                    label.setForeground(ThemeManager.getInstance().getForegroundColor());
                } else {
                    label.setOpaque(true);
                    if (isSelected) {
                        label.setBackground(ThemeManager.CORAL_DARK); // or any hover color
                        label.setForeground(ThemeManager.WHITE);
                    } else {
                        label.setBackground(ThemeManager.getInstance().getCoral());
                        label.setForeground(ThemeManager.getInstance().getForegroundColor());
                    }
                }
                return label;
            }
        });

        // Add action listeners
        mainFilterCombo.addActionListener(e -> handleMainFilterChange());
        subFilterCombo.addActionListener(e -> applyDynamicFilter());

        filterContainerPanel.add(mainFilterCombo);
        filterContainerPanel.add(subFilterCombo);
    }

    /**
     * Handle main filter selection change
     */
    private void handleMainFilterChange() {
        String selectedFilter = (String) mainFilterCombo.getSelectedItem();

        if ("Filter".equals(selectedFilter)) {
            // Reset to default view
            subFilterCombo.setVisible(false);
            loadTasks(); // Load all tasks without filtering
            return;
        }

        // Update sub filter based on main filter selection
        updateSubFilterOptions(selectedFilter);
        subFilterCombo.setVisible(true);
    }

    /**
     * Update sub filter options based on main filter selection
     */
    private void updateSubFilterOptions(String mainFilter) {
        subFilterCombo.removeAllItems();

        switch (mainFilter) {
            case "Task Types":
                subFilterCombo.addItem("All Types");
                subFilterCombo.addItem("Simple");
                subFilterCombo.addItem("Recurring");
                subFilterCombo.addItem("Priority");
                break;

            case "Deadline":
                subFilterCombo.addItem("Ascending");
                subFilterCombo.addItem("Descending");
                subFilterCombo.addItem("Today");
                subFilterCombo.addItem("Tomorrow");
                subFilterCombo.addItem("This Week");
                subFilterCombo.addItem("Overdue");
                subFilterCombo.addItem("No Deadline");
                break;

            case "Alphabetical":
                subFilterCombo.addItem("A-Z");
                subFilterCombo.addItem("Z-A");
                break;
        }

        // Auto-apply filter if sub filter has options
        if (subFilterCombo.getItemCount() > 0) {
            applyDynamicFilter();
        }
    }

    /**
     * Apply the dynamic filter based on both combobox selections
     */
    private void applyDynamicFilter() {
        String mainFilter = (String) mainFilterCombo.getSelectedItem();
        String subFilter = (String) subFilterCombo.getSelectedItem();

        if (mainFilter == null || "Filter".equals(mainFilter) || subFilter == null) {
            loadTasks(); // Default view with priority sorting
            return;
        }

        List<Task> tasks = TaskManager.loadTasks(userId);

        // Use factory to create the appropriate strategy
        TaskFilterStrategy strategy = TaskFilterFactory.createStrategy(mainFilter, subFilter);
        filterContext.setStrategy(strategy);

        List<Task> filteredTasks = filterContext.execute(tasks);
        displayFilteredTasks(filteredTasks, mainFilter);
    }

    /**
     * Filter tasks by task type
     */
    private List<Task> filterByTaskType(List<Task> tasks, String typeFilter) {
        if ("All Types".equals(typeFilter)) {
            return tasks;
        }

        return tasks.stream()
                .filter(task -> {
                    switch (typeFilter) {
                        case "Simple":
                            return task instanceof SimpleTask;
                        case "Recurring":
                            return task instanceof RecurringTask;
                        case "Priority":
                            return task instanceof PriorityTask;
                        default:
                            return true;
                    }
                })
                .collect(Collectors.toList());
    }

    /**
     * Filter tasks by deadline criteria
     */
    private List<Task> filterByDeadline(List<Task> tasks, String deadlineFilter) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfToday = now.toLocalDate().atStartOfDay();
        LocalDateTime endOfToday = startOfToday.plusDays(1).minusSeconds(1);
        LocalDateTime startOfTomorrow = startOfToday.plusDays(1);
        LocalDateTime endOfTomorrow = startOfTomorrow.plusDays(1).minusSeconds(1);
        LocalDateTime endOfWeek = startOfToday.plusWeeks(1).minusSeconds(1);

        List<Task> filteredTasks = tasks.stream()
                .filter(task -> {
                    LocalDateTime deadline = task.getDeadline();

                    if (deadline == null) {
                        return "No Deadline".equals(deadlineFilter);
                    }

                    switch (deadlineFilter) {
                        case "Ascending":
                        case "Descending":
                            return true; // These are sorting, not filtering
                        case "Today":
                            return !deadline.isBefore(startOfToday) && !deadline.isAfter(endOfToday);
                        case "Tomorrow":
                            return !deadline.isBefore(startOfTomorrow) && !deadline.isAfter(endOfTomorrow);
                        case "This Week":
                            return !deadline.isBefore(startOfToday) && !deadline.isAfter(endOfWeek);
                        case "Overdue":
                            return deadline.isBefore(now);
                        case "No Deadline":
                            return false;
                        default:
                            return true;
                    }
                })
                .collect(Collectors.toList());

        // Apply sorting for ascending/descending
        if ("Ascending".equals(deadlineFilter)) {
            filteredTasks.sort((t1, t2) -> {
                LocalDateTime d1 = t1.getDeadline();
                LocalDateTime d2 = t2.getDeadline();

                // Handle null deadlines
                if (d1 == null && d2 == null) {
                    return 0;
                }
                if (d1 == null) {
                    return 1; // Nulls at the end
                }
                if (d2 == null) {
                    return -1; // Nulls at the end
                }
                return d1.compareTo(d2);
            });
        } else if ("Descending".equals(deadlineFilter)) {
            filteredTasks.sort((t1, t2) -> {
                LocalDateTime d1 = t1.getDeadline();
                LocalDateTime d2 = t2.getDeadline();

                // Handle null deadlines
                if (d1 == null && d2 == null) {
                    return 0;
                }
                if (d1 == null) {
                    return 1; // Nulls at the end
                }
                if (d2 == null) {
                    return -1; // Nulls at the end
                }
                return d2.compareTo(d1);
            });
        }

        return filteredTasks;
    }

     //Filter tasks alphabetically
     
    private List<Task> filterAlphabetically(List<Task> tasks, String alphabeticalFilter) {
        List<Task> sortedTasks = new ArrayList<>(tasks);

        if ("A-Z".equals(alphabeticalFilter)) {
            sortedTasks.sort((t1, t2) -> t1.getTitle().compareToIgnoreCase(t2.getTitle()));
        } else if ("Z-A".equals(alphabeticalFilter)) {
            sortedTasks.sort((t1, t2) -> t2.getTitle().compareToIgnoreCase(t1.getTitle()));
        }

        return sortedTasks;
    }

    //Display filtered tasks in the UI
    private void displayFilteredTasks(List<Task> tasks, String mainFilter) {
        taskListPanel.removeAll();

        if (tasks.isEmpty()) {
            JLabel noTaskLabel = new JLabel("No tasks match the filter.");
            noTaskLabel.setFont(FontLoader.getInstance().getQuicksandFont(Font.ITALIC, 16f));
            noTaskLabel.setForeground(ThemeManager.GRAY);
            noTaskLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
            noTaskLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            taskListPanel.add(noTaskLabel);
        } else {
            List<Task> sortedTasks;
            if ("Alphabetical".equals(mainFilter)) {
                sortedTasks = tasks;
            } else {
                sortedTasks = sortTasksByPriority(tasks);
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy hh:mm a");

            for (Task task : sortedTasks) {
                String deadlineText = (task.getDeadline() != null)
                        ? task.getDeadline().format(formatter)
                        : "No deadline";

                JPanel taskItem = createTaskItem(task, deadlineText);
                taskItem.setAlignmentX(Component.CENTER_ALIGNMENT);
                taskListPanel.add(taskItem);
                taskListPanel.add(Box.createVerticalStrut(15));
            }
        }

        taskListPanel.revalidate();
        taskListPanel.repaint();
    }

    private void addCloseOnClickOutside(JPanel overlay, JPanel dialogPanel) {
        overlay.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Point click = e.getPoint();
                if (!dialogPanel.getBounds().contains(SwingUtilities.convertPoint(overlay, click, dialogPanel))) {
                    dispose();
                }
            }
        });
    }

    public void loadTasks() {
        taskListPanel.removeAll();

        List<Task> tasks = TaskManager.loadTasks(userId);

        if (tasks.isEmpty()) {
            JLabel noTaskLabel = new JLabel("No tasks yet.");
            noTaskLabel.setFont(FontLoader.getInstance().getQuicksandFont(Font.ITALIC, 16f));
            noTaskLabel.setForeground(ThemeManager.GRAY);
            noTaskLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
            noTaskLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            taskListPanel.add(noTaskLabel);
        } else {
            // Sort tasks by priority
            List<Task> sortedTasks = sortTasksByPriority(tasks);

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy hh:mm a");

            for (Task task : sortedTasks) {
                String deadlineText = (task.getDeadline() != null)
                        ? task.getDeadline().format(formatter)
                        : "No deadline";

                JPanel taskItem = createTaskItem(task, deadlineText);
                taskItem.setAlignmentX(Component.CENTER_ALIGNMENT);
                taskListPanel.add(taskItem);
                taskListPanel.add(Box.createVerticalStrut(15)); // spacing
            }
        }

        taskListPanel.revalidate();
        taskListPanel.repaint();
    }

    //Sort tasks by priority level
    private List<Task> sortTasksByPriority(List<Task> tasks) {
        return tasks.stream()
                .sorted((task1, task2) -> {
                    // Get priority weights (higher number = higher priority)
                    int priority1 = getPriorityWeight(task1);
                    int priority2 = getPriorityWeight(task2);

                    // Sort in descending order (high priority first)
                    return Integer.compare(priority2, priority1);
                })
                .collect(Collectors.toList());
    }

   
    private int getPriorityWeight(Task task) {
        if (task instanceof PriorityTask) {
            PriorityTask priorityTask = (PriorityTask) task;
            switch (priorityTask.getPriorityLevel().toLowerCase()) {
                case "high":
                    return 3;
                case "medium":
                    return 2;
                case "low":
                    return 1;
                default:
                    return 0;
            }
        }
        // Simple and Recurring tasks get weight 0 (lowest)
        return 0;
    }
    private void loadTasksByType(String type) {
        taskListPanel.removeAll();

        List<Task> tasks = TaskManager.loadTasks(userId);
        if (!"All".equalsIgnoreCase(type)) {
            tasks = tasks.stream()
                    .filter(t -> {
                        if (type.equalsIgnoreCase("Simple")) {
                            return t instanceof SimpleTask;
                        }
                        if (type.equalsIgnoreCase("Recurring")) {
                            return t instanceof RecurringTask;
                        }
                        if (type.equalsIgnoreCase("Priority")) {
                            return t instanceof PriorityTask;
                        }
                        return false;
                    })
                    .toList();
        }

        if (tasks.isEmpty()) {
            JLabel noTaskLabel = new JLabel("No tasks for this type.");
            noTaskLabel.setFont(FontLoader.getInstance().getQuicksandFont(Font.ITALIC, 16f));
            noTaskLabel.setForeground(ThemeManager.GRAY);
            noTaskLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            taskListPanel.add(noTaskLabel);
        } else {
            // Sort by priority even when filtering by type
            List<Task> sortedTasks = sortTasksByPriority(tasks);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy hh:mm a");

            for (Task task : sortedTasks) {
                String deadlineText = (task.getDeadline() != null)
                        ? task.getDeadline().format(formatter)
                        : "No deadline";

                JPanel taskItem = createTaskItem(task, deadlineText);
                taskItem.setAlignmentX(Component.CENTER_ALIGNMENT);
                taskListPanel.add(taskItem);
                taskListPanel.add(Box.createVerticalStrut(15));
            }
        }

        taskListPanel.revalidate();
        taskListPanel.repaint();
    }

    // Handles task completion action
    private void completeTask(Task task, JPanel panel) {
        System.out.println("🔄 Completing task: " + task.getId());
        TaskDAO dao = new TaskDAOImp();

        boolean success = false;
        String message = "Task marked as completed.";

        if (task instanceof RecurringTask) {
            RecurringTask recurringTask = (RecurringTask) task;

            // Use the DAO to handle recurring task completion
            success = dao.markTaskCompleted(task.getId());

            if (success) {
                LocalDateTime nextOccurrence = recurringTask.calculateNextOccurrence(LocalDateTime.now());
                String nextDate = nextOccurrence.format(DATE_FORMATTER);
                message = "Task completed! It will reappear on: " + nextDate;
                System.out.println("Recurring task will reappear on: " + nextDate);
            }
        } else {
            // Regular task completion
            success = dao.markTaskCompleted(task.getId());
        }

        if (success) {
            System.out.println("✅ Task marked as completed in DB");

            // Remove from MyTasks
            taskListPanel.remove(panel);
            taskListPanel.revalidate();
            taskListPanel.repaint();

            // Refresh CompletedTasks
            if (completedTasksPanel != null) {
                completedTasksPanel.loadCompletedTasks(userId);
            }

            if (missedTasksPanel != null) {
                SwingUtilities.invokeLater(() -> {
                    missedTasksPanel.loadMissedTasks();
                });
            }

            JOptionPane.showMessageDialog(this,
                    message,
                    "Task Completed",
                    JOptionPane.INFORMATION_MESSAGE);
        } else {
            System.out.println("❌ Failed to mark task as completed");
            JOptionPane.showMessageDialog(this,
                    "Failed to complete task.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createTaskItem(Task task, String deadline) {
        JPanel panel = new ThemePanel(true) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeManager.getInstance().getMint());
                g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 20, 20);
                g2.setColor(ThemeManager.BLACK);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 20, 20);
                g2.dispose();
                super.paintChildren(g);
            }
        };

        panel.setName(String.valueOf(task.getId())); // store taskId in the panel
        panel.setOpaque(false);
        panel.setMaximumSize(new Dimension(570, 80));
        panel.setLayout(new BorderLayout(15, 0));
        panel.setBorder(new EmptyBorder(10, 20, 10, 10));
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); // ✅ Show hand cursor

        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setOpaque(false);

        // Text
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);

        JLabel titleLabel = new JLabel(task.getTitle());
        titleLabel.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 18f));
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        String notesText = task.getNotes() == null || task.getNotes().isEmpty() ? "*No notes*" : task.getNotes();
        JLabel noteLabel = new JLabel("<html><i style='font-size:11px; color:gray;'>" + notesText + "</i></html>");
        noteLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        noteLabel.setFont(FontLoader.getInstance().getFont(12f));

        textPanel.add(titleLabel);
        textPanel.add(noteLabel);

        contentWrapper.add(textPanel, BorderLayout.WEST);

        // Deadline
        JPanel deadlinePanel = new JPanel(new GridBagLayout());
        deadlinePanel.setOpaque(false);
        JLabel deadlineLabel = new JLabel(deadline != null && !deadline.isEmpty() ? deadline : "No deadline");
        deadlineLabel.setFont(FontLoader.getInstance().getFont(13f));
        deadlineLabel.setForeground(ThemeManager.getInstance().getForegroundColor());
        deadlinePanel.add(deadlineLabel);
        deadlinePanel.setPreferredSize(new Dimension(170, deadlinePanel.getPreferredSize().height));
        deadlinePanel.setMaximumSize(new Dimension(170, Integer.MAX_VALUE));

        contentWrapper.add(deadlinePanel, BorderLayout.EAST);
        contentWrapper.add(Box.createHorizontalGlue(), BorderLayout.CENTER);

        // Checkbox
        CustomCheckbox check = new CustomCheckbox();
        check.addActionListener(e -> {
            if (check.isSelected()) {
                completeTask(task, panel);
            }
        });

        panel.add(contentWrapper, BorderLayout.CENTER);
        panel.add(check, BorderLayout.EAST);

        // ✅ Add click listener to open TaskWindow (but NOT on checkbox)
        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // Check if click was NOT on the checkbox
                if (!SwingUtilities.isDescendingFrom(e.getComponent(), check)) {
                    openTaskEditWindow(task);
                }
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                // Add hover effect
                panel.setBorder(BorderFactory.createCompoundBorder(
                        new EmptyBorder(10, 20, 10, 10),
                        BorderFactory.createLineBorder(ThemeManager.BLACK, 2, true)
                ));
            }

            @Override
            public void mouseExited(MouseEvent e) {
                // Remove hover effect
                panel.setBorder(new EmptyBorder(10, 20, 10, 10));
            }
        });

        return panel;
    }

    /**
     * Opens TaskWindow for editing the selected task
     */
    private void openTaskEditWindow(Task task) {
        System.out.println("✏️ Opening edit window for task: " + task.getTitle());

        TaskWindow editWindow = new TaskWindow(
                userId,
                task,
                () -> {
                    // Refresh callback after update/delete
                    loadTasks();

                    // Also refresh CompletedTasks and MissedTasks
                    if (completedTasksPanel != null) {
                        completedTasksPanel.loadCompletedTasks(userId);
                    }
                    if (missedTasksPanel != null) {
                        missedTasksPanel.loadMissedTasks();
                    }
                }
        );

        editWindow.setVisible(true);
    }
}
