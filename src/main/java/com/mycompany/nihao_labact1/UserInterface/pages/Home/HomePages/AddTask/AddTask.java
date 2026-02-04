/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.pages.Home.HomePages.AddTask;
import com.mycompany.nihao_labact1.Data.FactoryMethod.TaskFactory;
import com.mycompany.nihao_labact1.Data.ObjectManagers.FoldersManager;
import com.mycompany.nihao_labact1.Data.ObjectManagers.TaskManager;
import com.mycompany.nihao_labact1.Data.Objects.Folder;
import com.mycompany.nihao_labact1.Data.Objects.Task;
import com.mycompany.nihao_labact1.Utilities.Loaders.FontLoader;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemeManager;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemePanel;
import com.toedter.calendar.JCalendar;
import com.toedter.calendar.JDayChooser;
import com.toedter.calendar.JMonthChooser;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Date;
import java.util.List;
import java.util.ArrayList;
import java.util.Locale;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.ComboPopup;

/**
 *
 * @author User
 */
public class AddTask extends JDialog {

    private JTextField titleField;
    private JTextField noteField;
    private JButton dateBtn, timeBtn, createBtn;
    private LocalDate selectedDate;
    private LocalTime selectedTime;
    private int userId;
    private Runnable onTaskSaved;
    private JPanel daysPanel;
    private JLabel monthLabel;
    private LocalDate currentDate;
    private static final int VISIBLE_ROWS = 1;
    private static final int CENTER_INDEX = 0;
    
    private FoldersManager foldersManager; 
    
    private JButton folderBtn;
    private int selectedFolderId = -1;
    private String selectedFolderName = "";
    private JComboBox<String> typeCombo;
    private String selectedExtraInfo = "";

    public AddTask(int userId, Runnable onTaskSaved) {
        this.userId = userId;
        this.onTaskSaved = onTaskSaved;
        this.foldersManager = new FoldersManager();

        setTitle("New Task");
        setModal(true);
        setUndecorated(true); 
        setSize(1450, 850);
        setLocationRelativeTo(null);

        setBackground(ThemeManager.semiTransparentBG);

        JPanel overlay = new JPanel(new GridBagLayout());
        overlay.setOpaque(false);
        add(overlay);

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
        dialogPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        dialogPanel.setPreferredSize(new Dimension(500, 550));
        dialogPanel.setLayout(new BorderLayout(0, 15)); 

        JLabel titleLabel = new JLabel("New Task", SwingConstants.CENTER);
        titleLabel.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 28f)); 
        titleLabel.setForeground(ThemeManager.getInstance().getForegroundColor());
        dialogPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel formPanel = new ThemePanel(true) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeManager.getInstance().getCoral());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 40, 40);
                g2.dispose();
                super.paintChildren(g);
            }
        };
        formPanel.setOpaque(false);
        formPanel.setBorder(new EmptyBorder(30, 30, 30, 30));
        GridBagLayout gbl = new GridBagLayout();
        formPanel.setLayout(gbl);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.anchor = GridBagConstraints.NORTHWEST;

        int spacing = 25;

        // 1. To-do
        JPanel todoPanel = inputPanel("To-do", "Enter to-do", true);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, spacing, 0); 
        formPanel.add(todoPanel, gbc);

        // 2. Description
        JPanel descPanel = inputPanel("Description", "Enter a description", false);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, spacing, 0);
        formPanel.add(descPanel, gbc);

        // 🟦 3. Type and Folder (side-by-side)
        JPanel typeFolderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        typeFolderPanel.setOpaque(false);

        // --- Task Type ---
        JLabel typeLabel = new JLabel("Task Type:");
        typeLabel.setFont(FontLoader.getInstance().getFont(20f));
        typeLabel.setForeground(ThemeManager.getInstance().getForegroundColor());

        typeCombo = new JComboBox<>(new String[]{"Simple", "Recurring", "Priority"});
        typeCombo.setFont(FontLoader.getInstance().getFont(18));
        typeCombo.setBackground(ThemeManager.WHITE);
        typeCombo.setPreferredSize(new Dimension(100, 30));
        
        typeCombo.addActionListener(e -> {
            String selectedType = (String) typeCombo.getSelectedItem();
            if (selectedType.equals("Recurring")) {
                String[] recurrenceOptions = {"Daily", "Weekly", "Monthly"};
                String recurrence = showStyledOptionDialog(
                        "Select recurrence:",
                        "Recurrence",
                        recurrenceOptions,
                        recurrenceOptions[0]
                );
                // Store the selection
                if (recurrence != null) {
                    selectedExtraInfo = recurrence;
                } else {
                    // User cancelled, revert to Simple
                    typeCombo.setSelectedItem("Simple");
                    selectedExtraInfo = "";
                }
            } else if (selectedType.equals("Priority")) {
                String[] priorityOptions = {"High", "Medium", "Low"};
                String priority = showStyledOptionDialog(
                        "Select priority level:",
                        "Priority Level",
                        priorityOptions,
                        priorityOptions[1]
                );
                // Store the selection
                if (priority != null) {
                    selectedExtraInfo = priority;
                } else {
                    // User cancelled, revert to Simple
                    typeCombo.setSelectedItem("Simple");
                    selectedExtraInfo = "";
                }
            } else {
                selectedExtraInfo = "";
            }
        });

        // --- Folder ---
        JLabel folderLabel = new JLabel("Folder:");
        folderLabel.setFont(FontLoader.getInstance().getFont(20f));
        folderLabel.setForeground(ThemeManager.getInstance().getForegroundColor());

        folderBtn = createRoundedButton("Select Folder",
                ThemeManager.getInstance().getCream(),
                ThemeManager.getInstance().getForegroundColor(),
                FontLoader.getInstance().getFont(14f),
                this::selectFolder);


        typeFolderPanel.add(typeLabel);
        typeFolderPanel.add(Box.createHorizontalStrut(5)); 
        typeFolderPanel.add(typeCombo);
        typeFolderPanel.add(Box.createHorizontalStrut(5)); 
        typeFolderPanel.add(folderLabel);
        typeFolderPanel.add(Box.createHorizontalStrut(5)); 
        typeFolderPanel.add(folderBtn);


        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, spacing, 0);
        formPanel.add(typeFolderPanel, gbc);
        
        // 3. Deadline Label
        JLabel deadlineLabel = new JLabel("Deadline");
        deadlineLabel.setFont(FontLoader.getInstance().getFont(20f));
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 5, 0); 
        formPanel.add(deadlineLabel, gbc);

        // 4. Date/Time Buttons
        JPanel dateTimePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0)); 
        dateTimePanel.setOpaque(false);

        // Date Button
        dateBtn = createRoundedButton("Date", ThemeManager.getInstance().getCream(), ThemeManager.getInstance().getForegroundColor(),
                FontLoader.getInstance().getFont(16f), this::pickDate);

        // Time Button
        timeBtn = createRoundedButton("Time", ThemeManager.getInstance().getComponentColor(), ThemeManager.getInstance().getForegroundColor(),
                FontLoader.getInstance().getFont(16f), this::pickTime);

        dateTimePanel.add(dateBtn);
        dateTimePanel.add(timeBtn);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, spacing, 0); 
        formPanel.add(dateTimePanel, gbc);
        
        Runnable cancelAction = () -> {
            dispose();
        };

        createBtn = createRoundedButton("Create", ThemeManager.getInstance().getMint(), ThemeManager.getInstance().getForegroundColor(),
                FontLoader.getInstance().getFont(16f), this::saveTask);
        JButton cancelBtn = createRoundedButton("Cancel", ThemeManager.getInstance().getComponentColor(), ThemeManager.getInstance().getForegroundColor(),
                FontLoader.getInstance().getFont(16f), cancelAction);

        gbc.gridy = 5;
        gbc.weighty = 1.0; 
        formPanel.add(Box.createVerticalGlue(), gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(createBtn);
        buttonPanel.add(cancelBtn);

        gbc.gridy = 6; 
        gbc.weighty = 0.0;
        gbc.insets = new Insets(10, 0, 0, 0); 
        formPanel.add(buttonPanel, gbc);

        dialogPanel.add(formPanel, BorderLayout.CENTER);
        overlay.add(dialogPanel);

        overlay.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                Point click = e.getPoint();
                if (!dialogPanel.getBounds().contains(click)) {
                    dispose();
                }
            }
        });
    }

    private String showStyledOptionDialog(String message, String title, String[] options, String defaultOption) {
        JDialog dialog = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), title, true);
        dialog.setUndecorated(true);
        dialog.setLayout(new BorderLayout());

        // Main panel with white background and rounded black border
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                // White background
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);

                // Black border
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(1, 1, getWidth() - 2, getHeight() - 2, 20, 20);
                g2.dispose();
            }
        };
        mainPanel.setOpaque(false);
        mainPanel.setLayout(new BorderLayout(15, 15));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // Title label
        JLabel titleLabel = new JLabel(message, SwingConstants.CENTER);
        titleLabel.setFont(FontLoader.getInstance().getFont(16f));
        titleLabel.setForeground(Color.BLACK);
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Styled ComboBox
        JComboBox<String> styledCombo = new JComboBox<>(options);
        styledCombo.setSelectedItem(defaultOption);
        styledCombo.setFont(FontLoader.getInstance().getFont(14f));
        styledCombo.setPreferredSize(new Dimension(250, 40));
        styledCombo.setBackground(ThemeManager.getInstance().getCream());
        styledCombo.setForeground(Color.BLACK);
        styledCombo.setFocusable(false);

        styledCombo.setBorder(new javax.swing.border.AbstractBorder() {
            @Override
            public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(x + 1, y + 1, width - 3, height - 3, 15, 15);
                g2.dispose();
            }

            @Override
            public Insets getBorderInsets(Component c) {
                return new Insets(8, 12, 8, 12);
            }
        });

        styledCombo.setUI(new javax.swing.plaf.basic.BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton arrowButton = new JButton("▼");
                arrowButton.setBorder(BorderFactory.createEmptyBorder());
                arrowButton.setBackground(ThemeManager.getInstance().getCream());
                arrowButton.setForeground(Color.BLACK);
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
                        setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
                    }

                    @Override
                    protected void configureList() {
                        super.configureList();
                        list.setBackground(Color.WHITE);
                        list.setSelectionBackground(ThemeManager.getInstance().getCream());
                        list.setSelectionForeground(Color.BLACK);
                    }

                    @Override
                    protected JScrollPane createScroller() {
                        JScrollPane scroller = super.createScroller();
                        scroller.setBorder(null);
                        scroller.setBackground(Color.WHITE);
                        scroller.getViewport().setBackground(Color.WHITE);
                        return scroller;
                    }
                };
            }
        });

        styledCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                label.setFont(FontLoader.getInstance().getFont(14f));
                label.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

                if (index == -1) {
                    label.setOpaque(false);
                    label.setForeground(Color.BLACK);
                } else {
                    label.setOpaque(true);
                    if (isSelected) {
                        label.setBackground(ThemeManager.getInstance().getCream());
                        label.setForeground(Color.BLACK);
                    } else {
                        label.setBackground(Color.WHITE);
                        label.setForeground(Color.BLACK);
                    }
                }

                return label;
            }
        });

        JPanel comboPanel = new JPanel();
        comboPanel.setOpaque(false);
        comboPanel.add(styledCombo);
        mainPanel.add(comboPanel, BorderLayout.CENTER);

        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        buttonPanel.setOpaque(false);

        String[] result = {null};

        Runnable okAction = () -> {
            result[0] = (String) styledCombo.getSelectedItem();
            dialog.dispose();
        };

       Runnable cancelAction = () -> {
            result[0] = null;
           dialog.dispose();
        };
       
        JButton okButton = createRoundedButton("Select", 
                ThemeManager.getInstance().getMint(), 
                ThemeManager.getInstance().getForegroundColor(),
                FontLoader.getInstance().getFont(14f),
                okAction);

        JButton cancelButton = createRoundedButton("Cancel",
                ThemeManager.getInstance().getComponentColor(),
                ThemeManager.getInstance().getForegroundColor(),
                FontLoader.getInstance().getFont(14f),
                cancelAction);


        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.add(mainPanel);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);

        return result[0];
    }

    
    private JPanel inputPanel(String label, String field, boolean isTitleField) {
        JPanel inputPanel = new ThemePanel(true);
        inputPanel.setOpaque(false);
        inputPanel.setLayout(new BorderLayout(0, 5)); 

        JLabel titleLabel = new JLabel(label);
        titleLabel.setFont(FontLoader.getInstance().getFont(20f));
        titleLabel.setForeground(Color.BLACK);

        JTextField inputField = new JTextField(field);
        inputField.setPreferredSize(new Dimension(300, 40));
        inputField.setForeground(Color.GRAY);
        inputField.setFont(FontLoader.getInstance().getFont(18f));

        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
                BorderFactory.createEmptyBorder(0, 10, 0, 10) 
        ));
        inputField.addFocusListener(new PlaceholderFocusListener(field, inputField));

        if (isTitleField) {
            this.titleField = inputField;
        } else {
            this.noteField = inputField;
        }

        inputPanel.add(titleLabel, BorderLayout.NORTH);
        inputPanel.add(inputField, BorderLayout.CENTER);

        return inputPanel;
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

                // --- Offset by 1px to prevent clipping ---
                int arc = 20;
                int inset = 1;
                int width = getWidth() - inset * 2;
                int height = getHeight() - inset * 2;

                g2.setColor(fillColor);
                g2.fillRoundRect(inset, inset, width - 1, height - 1, arc, arc);

                // --- Draw border clearly ---
                g2.setColor(ThemeManager.getInstance().getForegroundColor());
                g2.setStroke(new BasicStroke(1.5f)); // slightly thicker border for visibility
                g2.drawRoundRect(inset, inset, width - 1, height - 1, arc, arc);

                // --- Draw centered text ---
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
        button.setPreferredSize(new Dimension(90, 40));
        button.addActionListener(e -> action.run());

        return button;
    }

    // === DATE PICKER ===
    private void pickDate() {
        this.currentDate = LocalDate.now();
        this.selectedDate = currentDate;

        JDialog dateDialog = new JDialog(this, "Select Date", true);
        dateDialog.setUndecorated(true);
        dateDialog.setSize(350, 350); 
        dateDialog.setLocationRelativeTo(this);

        JPanel contentPanel = new ThemePanel(true) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(ThemeManager.getInstance().getComponentColor());
                g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 25, 25);

                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 25, 25);

                g2.dispose();
                super.paintChildren(g);
            }
        };
        contentPanel.setLayout(new BorderLayout());
        contentPanel.setOpaque(false);
        dateDialog.setContentPane(contentPanel);

        addCenterContent(contentPanel); 

        JButton exitButton = createExitButton();
        exitButton.addActionListener(e -> dateDialog.dispose());

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.add(exitButton, BorderLayout.EAST);
        topBar.setBorder(BorderFactory.createEmptyBorder(5, 5, 0, 5));
        contentPanel.add(topBar, BorderLayout.NORTH);

        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        southPanel.setOpaque(false);
        southPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));

        Runnable selectAction = () -> {
            dateBtn.setText(selectedDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy")));
            dateDialog.dispose();
        };

        JButton selectBtn = createRoundedButton(
                "Select Date",
                ThemeManager.getInstance().getMint(), // Background Color (Mint)
                ThemeManager.getInstance().getForegroundColor(), // Foreground Color (Text color)
                FontLoader.getInstance().getFont(18f),
                selectAction
        );
        selectBtn.setPreferredSize(new Dimension(100,40));

        southPanel.add(selectBtn);
        contentPanel.add(southPanel, BorderLayout.SOUTH);

        updateCalendar(currentDate);
        dateDialog.setVisible(true);
    }
    
    private void addCenterContent(JPanel parentPanel) {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setOpaque(false);

        // Header with month/year and navigation
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JButton prevButton = new JButton("←");
        JButton nextButton = new JButton("→");
        styleNavButton(prevButton);
        styleNavButton(nextButton);

        prevButton.addActionListener(e -> changeMonth(-1));
        nextButton.addActionListener(e -> changeMonth(1));

        monthLabel = new JLabel("", JLabel.CENTER);
        monthLabel.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 24f));
        monthLabel.setForeground(ThemeManager.getInstance().getForegroundColor());

        headerPanel.add(prevButton, BorderLayout.WEST);
        headerPanel.add(monthLabel, BorderLayout.CENTER);
        headerPanel.add(nextButton, BorderLayout.EAST);

        // Days panel (calendar grid)
        daysPanel = new JPanel(new GridLayout(0, 7, 5, 5));
        daysPanel.setOpaque(false);
        daysPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(daysPanel, BorderLayout.CENTER);

        parentPanel.add(mainPanel, BorderLayout.CENTER);

        currentDate = LocalDate.now();
        updateCalendar(currentDate);
    }
    
    private JButton createExitButton() {
        JButton button = new JButton("×") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover()) {
                    g2.setColor(ThemeManager.getInstance().getCoral());
                } else {
                    g2.setColor(ThemeManager.getInstance().getComponentColor());
                }
                g2.fill(new Ellipse2D.Double(0, 0, getWidth(), getHeight()));
                g2.setColor(ThemeManager.getInstance().getForegroundColor());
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
        button.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 20));
        button.setPreferredSize(new Dimension(35, 35));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setToolTipText("Close");
        return button;
    }
    
    private void updateCalendar(LocalDate date) {
        daysPanel.removeAll();

        String monthYear = date.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH) + " " + date.getYear();
        monthLabel.setText(monthYear);

        String[] days = {"Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"};
        for (String d : days) {
            JLabel lbl = new JLabel(d, JLabel.CENTER);
            lbl.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 14f));
            lbl.setForeground(ThemeManager.getInstance().getForegroundColor());
            daysPanel.add(lbl);
        }

        LocalDate firstOfMonth = date.withDayOfMonth(1);
        int firstDayOfWeekValue = firstOfMonth.getDayOfWeek().getValue();
        int daysToPad = firstDayOfWeekValue % 7;
        if (daysToPad == 0) {
            daysToPad = 7; 
        }
        for (int i = 0; i < daysToPad; i++) {
            daysPanel.add(new JPanel());
        }

        int daysInMonth = date.lengthOfMonth();

        for (int day = 1; day <= daysInMonth; day++) {
            LocalDate dayDate = date.withDayOfMonth(day);

            boolean isToday = dayDate.isEqual(LocalDate.now());
            boolean isSelected = dayDate.isEqual(selectedDate);
            daysPanel.add(createDayCell(dayDate, isToday, isSelected));
        }

        daysPanel.revalidate();
        daysPanel.repaint();
    }
    
    private JPanel createDayCell(LocalDate dayDate, boolean isToday, boolean isSelected) {
        String text = String.valueOf(dayDate.getDayOfMonth());

        JPanel cellWrapper = new JPanel(new BorderLayout());
        cellWrapper.setOpaque(false);
        cellWrapper.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel dayLabel = new JLabel(text, JLabel.CENTER);
        dayLabel.setFont(FontLoader.getInstance().getFont(16f));
        dayLabel.setForeground(ThemeManager.getInstance().getForegroundColor());

        JPanel cellPanel = new JPanel(new BorderLayout());
        cellPanel.setOpaque(false);
        cellPanel.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        cellPanel.add(dayLabel, BorderLayout.NORTH);

        if (isSelected) {
            cellPanel.setBorder(BorderFactory.createLineBorder(ThemeManager.getInstance().getCream(), 2));
        } else if (isToday) {
            cellPanel.setBorder(BorderFactory.createLineBorder(ThemeManager.getInstance().getForegroundColor(), 1));
        }

        cellWrapper.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selectedDate = dayDate;
                updateCalendar(currentDate);
            }
        });

        cellWrapper.add(cellPanel, BorderLayout.CENTER);
        return cellWrapper;
    }
    
    private void changeMonth(int offset) {
        currentDate = currentDate.plusMonths(offset);
        updateCalendar(currentDate);
    }
    
    private void styleNavButton(JButton button) {
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setContentAreaFilled(false);
        button.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 20f));
        button.setForeground(ThemeManager.getInstance().getForegroundColor());
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // === TIME PICKER ===
    private void pickTime() {
        final Color DIALOG_BG = ThemeManager.getInstance().getComponentColor();
        final Color SELECTION_BG = new Color(220, 220, 220);
        final Color FOREGROUND = ThemeManager.getInstance().getForegroundColor();

        JDialog timeDialog = new JDialog(this, "Select Time", true);
        timeDialog.setUndecorated(true);
        timeDialog.setSize(240, 160);
        timeDialog.setLocationRelativeTo(this);

        JPanel contentPanel = new ThemePanel(true) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeManager.getInstance().getComponentColor());
                g2.fillRoundRect(2, 2, getWidth() - 4, getHeight() - 4, 20, 20);
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 20, 20);
                g2.dispose();
                super.paintChildren(g);
            }
        };
        contentPanel.setOpaque(false);
        contentPanel.setLayout(new BorderLayout());
        contentPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        timeDialog.setContentPane(contentPanel);

        LocalTime initialTime = selectedTime != null ? selectedTime : LocalTime.now();

        JLabel colon1 = createSeparatorLabel(":", FOREGROUND);
        JLabel colon2 = createSeparatorLabel(":", FOREGROUND);

        // Data Models
        String[] hours = {"12", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11"};
        String[] minutes = new String[60];
        for (int i = 0; i < 60; i++) {
            minutes[i] = String.format("%02d", i);
        }
        String[] ampm = {"AM", "PM"};

        // Create Lists
        JList<String> hourList = createTimeList(hours, true, DIALOG_BG, FOREGROUND, SELECTION_BG);
        JList<String> minuteList = createTimeList(minutes, true, DIALOG_BG, FOREGROUND, SELECTION_BG);
        JList<String> ampmList = createTimeList(ampm, true, DIALOG_BG, FOREGROUND, SELECTION_BG);

        hourList.setFixedCellWidth(60);
        minuteList.setFixedCellWidth(60);
        ampmList.setFixedCellWidth(60);

        InfiniteTimeList hourModel = (InfiniteTimeList) hourList.getModel();
        InfiniteTimeList minuteModel = (InfiniteTimeList) minuteList.getModel();
        InfiniteTimeList ampmModel = (InfiniteTimeList) ampmList.getModel();

        int initialHour = initialTime.getHour() % 12;
        if (initialHour == 0) {
            initialHour = 12;
        }

        int initialHourIndex = hourModel.getInitialScrollIndex(String.valueOf(initialHour), CENTER_INDEX);
        int initialMinuteIndex = minuteModel.getInitialScrollIndex(String.format("%02d", initialTime.getMinute()), CENTER_INDEX);

        hourList.setSelectedIndex(initialHourIndex);
        minuteList.setSelectedIndex(initialMinuteIndex);
        ampmList.setSelectedIndex(initialTime.getHour() >= 12 ? 1 : 0);

        SwingUtilities.invokeLater(() -> {
            hourList.ensureIndexIsVisible(initialHourIndex);
            minuteList.ensureIndexIsVisible(initialMinuteIndex);
            ampmList.ensureIndexIsVisible(ampmList.getSelectedIndex());
        });

        JPanel timeScrollPanel = new JPanel(new GridBagLayout());
        timeScrollPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.VERTICAL;
        gbc.weighty = 0;

        gbc.gridy = 0;
        gbc.gridx = 0;
        gbc.weightx = 1.0;
        timeScrollPanel.add(createColumnPanel(hourList, FOREGROUND, true), gbc);

        gbc.gridx++;
        gbc.weightx = 0.1;
        timeScrollPanel.add(colon1, gbc);

        gbc.gridx++;
        gbc.weightx = 1.0;
        timeScrollPanel.add(createColumnPanel(minuteList, FOREGROUND, true), gbc);

        gbc.gridx++;
        gbc.weightx = 0.1;
        timeScrollPanel.add(colon2, gbc);

        gbc.gridx++;
        gbc.weightx = 0.7;
        timeScrollPanel.add(createColumnPanel(ampmList, FOREGROUND, false), gbc);

        contentPanel.add(timeScrollPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        JButton okBtn = createRoundedButton(
                "Save",
                ThemeManager.getInstance().getCream(),
                FOREGROUND,
                FontLoader.getInstance().getFont(16f),
                () -> {
                    try {
                        String hourStr = hourList.getSelectedValue();
                        String minuteStr = minuteList.getSelectedValue();
                        String ampmStr = ampmList.getSelectedValue();

                        if (hourStr == null) {
                            hourStr = hourModel.getCenterValue(hourList, CENTER_INDEX);
                        }
                        if (minuteStr == null) {
                            minuteStr = minuteModel.getCenterValue(minuteList, CENTER_INDEX);
                        }
                        if (ampmStr == null) {
                            ampmStr = ampmModel.getCenterValue(ampmList, CENTER_INDEX);
                        }

                        int hour12 = Integer.parseInt(hourStr);
                        int minute = Integer.parseInt(minuteStr);
                        int hour24 = hour12;

                        if (ampmStr.equals("PM") && hour12 != 12) {
                            hour24 += 12;
                        }
                        if (ampmStr.equals("AM") && hour12 == 12) {
                            hour24 = 0;
                        }

                        ZoneId manilaZone = ZoneId.of("Asia/Manila");
                        LocalTime manilaTime = LocalTime.of(hour24, minute);
                        selectedTime = manilaTime;

                        timeBtn.setText(selectedTime.format(DateTimeFormatter.ofPattern("h:mm a")));
                        timeDialog.dispose();
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(timeDialog, "Error selecting time: " + ex.getMessage());
                    }
                }
        );

        JButton cancelBtn = createRoundedButton(
                "Cancel",
                ThemeManager.getInstance().getComponentColor(),
                FOREGROUND,
                FontLoader.getInstance().getFont(16f),
                timeDialog::dispose
        );

        Dimension btnSize = new Dimension(80, 35);
        okBtn.setPreferredSize(btnSize);
        cancelBtn.setPreferredSize(btnSize);

        buttonPanel.add(okBtn);
        buttonPanel.add(cancelBtn);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        SwingUtilities.invokeLater(() -> {
            hourList.ensureIndexIsVisible(initialHourIndex + CENTER_INDEX);
            minuteList.ensureIndexIsVisible(initialMinuteIndex + CENTER_INDEX);
            ampmList.ensureIndexIsVisible(ampmList.getSelectedIndex() + CENTER_INDEX);
        });

        timeDialog.setVisible(true);
    }
    
    private JLabel createSeparatorLabel(String text, Color fgColor) {
        JLabel label = new JLabel(text);
        label.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 22f));
        label.setForeground(fgColor);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }
    
    private JList<String> createTimeList(String[] data, boolean infinite, Color bgColor, Color fgColor, Color selectionBg) {
        JList<String> list;
        if (infinite) {
            list = new JList<>(new InfiniteTimeList(data));
        } else {
            list = new JList<>(data);
        }

        list.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 22f));
        list.setVisibleRowCount(VISIBLE_ROWS);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setFixedCellHeight(30);
        list.setBackground(bgColor);

        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, false, false);
                label.setHorizontalAlignment(CENTER);

                int firstVisible = list.getFirstVisibleIndex();
                int lastVisible = list.getLastVisibleIndex();
                int centerIndex = firstVisible + (lastVisible - firstVisible) / 2;

                boolean isCenter = index == centerIndex;
                if (isCenter) {
                    label.setBackground(new Color(220, 220, 220));
                    label.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 22f));
                    label.setOpaque(true);
                } else {
                    label.setBackground(Color.WHITE);
                    label.setOpaque(false);
                }

                return label;
            }
        });


        return list;
    }

    private JPanel createColumnPanel(JList<String> list, Color fgColor, boolean infiniteScroll) {
        JPanel columnPanel = new JPanel(new BorderLayout());
        columnPanel.setOpaque(false);

        JButton upButton = createScrollButton("∧", fgColor);
        upButton.addActionListener(e -> scrollList(list, -1, infiniteScroll));
        columnPanel.add(upButton, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(list);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(BorderFactory.createLineBorder(Color.GRAY, 1));
        int cellHeight = list.getFixedCellHeight();
        scrollPane.setPreferredSize(new Dimension(60, cellHeight + 6)); // fits one item
        scrollPane.setMaximumSize(new Dimension(60, cellHeight + 6));
        scrollPane.setMinimumSize(new Dimension(60, cellHeight + 6));
        columnPanel.add(scrollPane, BorderLayout.CENTER);

        JButton downButton = createScrollButton("∨", fgColor);
        downButton.addActionListener(e -> scrollList(list, 1, infiniteScroll));
        columnPanel.add(downButton, BorderLayout.SOUTH);

        return columnPanel;
    }

    private JButton createScrollButton(String text, Color fgColor) {
        JButton button = new JButton(text);
        button.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 14f));
        button.setForeground(fgColor);
        button.setBackground(ThemeManager.getInstance().getComponentColor());
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(60, 20));
        return button;
    }


    private void scrollList(JList<String> list, int direction, boolean infiniteScroll) {
        int currentSelectedIndex = list.getSelectedIndex();

        if (currentSelectedIndex == -1) {
            currentSelectedIndex = list.getModel().getSize() / 2; // start from middle
        }

        int nextSelectedIndex = currentSelectedIndex + direction;

        if (infiniteScroll) {
            if (nextSelectedIndex < 0) {
                nextSelectedIndex = list.getModel().getSize() - 1;
            }
            if (nextSelectedIndex >= list.getModel().getSize()) {
                nextSelectedIndex = 0;
            }
        } else {
            nextSelectedIndex = (nextSelectedIndex + list.getModel().getSize()) % list.getModel().getSize();
        }

        list.setSelectedIndex(nextSelectedIndex);
        list.ensureIndexIsVisible(nextSelectedIndex);
    }

    // === SAVE ===
    private void saveTask() {
        String title = titleField.getText().trim();
        String notes = noteField.getText().trim();
        if (title.isEmpty() || title.equals("Enter to-do")) {
            JOptionPane.showMessageDialog(this, "Please enter a task title.");
            return;
        }
        if (notes.equals("Enter a description")) {
            notes = "";
        }
        LocalDateTime deadline = null;
        if (selectedDate != null && selectedTime != null) {
            deadline = LocalDateTime.of(selectedDate, selectedTime);
        }
        try {
            String selectedType = (String) typeCombo.getSelectedItem();
            String extraInfo = selectedExtraInfo;

            //Create the proper subclass of Task using the factory
            Task newTask = TaskFactory.createTask(
                    selectedType,
                    userId,
                    title,
                    notes,
                    deadline,
                    selectedFolderId,
                    selectedFolderName,
                    extraInfo
            );

            boolean success = TaskManager.addTask(newTask);
            if (success) {
                JOptionPane.showMessageDialog(this, "✅ Task saved successfully!");
                if (onTaskSaved != null) {
                    onTaskSaved.run();
                }
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "⚠️ Failed to save task.");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "❌ Error saving task: " + ex.getMessage());
        }
    }

    private static class PlaceholderFocusListener implements FocusListener {

        private final String placeholder;
        private final JTextField field;

        public PlaceholderFocusListener(String placeholder, JTextField field) {
            this.placeholder = placeholder;
            this.field = field;
        }

        @Override
        public void focusGained(FocusEvent e) {
            if (field.getText().equals(placeholder)) {
                field.setText("");
                field.setForeground(Color.BLACK);
            }
        }

        @Override
        public void focusLost(FocusEvent e) {
            if (field.getText().isEmpty()) {
                field.setText(placeholder);
                field.setForeground(Color.GRAY);
            }
        }
    }
    
    private void selectFolder() {
        // Create dialog
        JDialog folderDialog = new JDialog(this, "Select Folder", true);
        folderDialog.setUndecorated(true);
        folderDialog.setSize(400, 300);
        folderDialog.setLocationRelativeTo(this);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        content.setBackground(ThemeManager.getInstance().getComponentColor());
        folderDialog.setContentPane(content);

        // Model and list
        DefaultListModel<String> model = new DefaultListModel<>();
        JList<String> folderList = new JList<>(model);
        folderList.setFont(FontLoader.getInstance().getFont(18f));

        // ✅ Use DAO to load Folder objects
        try {
            List<Folder> folders = foldersManager.getFolders(userId);

            for (Folder folder : folders) {
                model.addElement(folder.getName());
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading folders: " + ex.getMessage());
        }

        // Scrollable list
        JScrollPane scrollPane = new JScrollPane(folderList);
        content.add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);

        JButton selectBtn = createRoundedButton(
                "Select",
                ThemeManager.getInstance().getMint(),
                ThemeManager.getInstance().getForegroundColor(),
                FontLoader.getInstance().getFont(16f),
                () -> {
                    String selected = folderList.getSelectedValue();
                    if (selected != null) {
                        folderBtn.setText(selected);

                        // ✅ Use DAO method to get ID by name
                        selectedFolderName = selected;
                        selectedFolderId = foldersManager.getFolderIdByName(userId, selectedFolderName);

                        folderDialog.dispose();
                    }
                });

        JButton cancelBtn = createRoundedButton(
                "Cancel",
                ThemeManager.getInstance().getComponentColor(),
                ThemeManager.getInstance().getForegroundColor(),
                FontLoader.getInstance().getFont(16f),
                folderDialog::dispose);

        buttonPanel.add(selectBtn);
        buttonPanel.add(cancelBtn);
        content.add(buttonPanel, BorderLayout.SOUTH);

        folderDialog.setVisible(true);
    }
}
