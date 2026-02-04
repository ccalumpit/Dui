/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.pages.Home.HomePages.CreateFolder;
import com.mycompany.nihao_labact1.Data.ObjectManagers.FoldersManager;
import com.mycompany.nihao_labact1.Data.Objects.Folder;
import com.mycompany.nihao_labact1.UserInterface.pages.ViewFolder.ViewFolders;
import com.mycompany.nihao_labact1.Utilities.Loaders.FontLoader;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemeManager;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemePanel;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDateTime;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;

/**
 *
 * @author debij
 */
public class CreateFolder extends JDialog {

    private int userId;
    private Runnable refreshFoldersCallback;
    private FoldersManager foldersManager;
    private JTextField nameField;
    private JTextArea descriptionArea;
    private JButton parentFolderBtn, createBtn;
    private int selectedParentFolderId = -1;
    private String selectedParentFolderName = "";

    public CreateFolder(int userId, Runnable onFolderCreated) {
        this.userId = userId;
        this.refreshFoldersCallback = onFolderCreated;
        this.foldersManager = new FoldersManager();

        setTitle("Create New Folder");
        setModal(true);
        setUndecorated(true);
        setSize(1450, 850);
        setLocationRelativeTo(null);
        setBackground(new Color(0, 0, 0, 150));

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
                g2.setColor(Color.BLACK);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 40, 40);
                g2.dispose();
                super.paintChildren(g);
            }
        };
        dialogPanel.setOpaque(false);
        dialogPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        dialogPanel.setPreferredSize(new Dimension(500, 550)); // Increased height for description
        dialogPanel.setLayout(new BorderLayout(0, 15));

        // Title Label
        JLabel titleLabel = new JLabel("Create New Folder", SwingConstants.CENTER);
        titleLabel.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 28f));
        titleLabel.setForeground(ThemeManager.getInstance().getForegroundColor());
        dialogPanel.add(titleLabel, BorderLayout.NORTH);

        // Form Panel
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

        // 1. Folder Name Input
        JPanel namePanel = inputPanel("Folder Name", "Enter folder name");
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, spacing, 0);
        formPanel.add(namePanel, gbc);

        // 2. Description Input
        JPanel descPanel = descriptionPanel("Description (optional)", "Enter folder description");
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 20, 0); // Changed spacing from 25 to 20
        formPanel.add(descPanel, gbc);

        // 3. Parent Folder Selection
        JPanel parentFolderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        parentFolderPanel.setOpaque(false);

        JLabel parentLabel = new JLabel("Parent Folder:");
        parentLabel.setFont(FontLoader.getInstance().getFont(20f));
        parentLabel.setForeground(Color.BLACK);

        parentFolderBtn = createRoundedButton("None",
                ThemeManager.getInstance().getCream(),
                ThemeManager.getInstance().getForegroundColor(),
                FontLoader.getInstance().getFont(14f),
                this::selectParentFolder);

        parentFolderPanel.add(parentLabel);
        parentFolderPanel.add(Box.createHorizontalStrut(10));
        parentFolderPanel.add(parentFolderBtn);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, spacing, 0);
        formPanel.add(parentFolderPanel, gbc);

        // Buttons
        Runnable cancelAction = () -> {
            dispose();
        };

        createBtn = createRoundedButton("Create", ThemeManager.getInstance().getMint(),
                ThemeManager.getInstance().getForegroundColor(),
                FontLoader.getInstance().getFont(16f), this::createFolder);

        JButton cancelBtn = createRoundedButton("Cancel", ThemeManager.getInstance().getComponentColor(),
                ThemeManager.getInstance().getForegroundColor(),
                FontLoader.getInstance().getFont(16f), cancelAction);

        gbc.gridy = 3;
        gbc.weighty = 1.0;
        formPanel.add(Box.createVerticalGlue(), gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(createBtn);
        buttonPanel.add(cancelBtn);

        gbc.gridy = 4;
        gbc.weighty = 0.0;
        gbc.insets = new Insets(10, 0, 0, 0);
        formPanel.add(buttonPanel, gbc);

        dialogPanel.add(formPanel, BorderLayout.CENTER);
        overlay.add(dialogPanel);

        // Click outside to close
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

    private JPanel inputPanel(String label, String placeholder) {
        JPanel inputPanel = new ThemePanel(true);
        inputPanel.setOpaque(false);
        inputPanel.setLayout(new BorderLayout(0, 5));

        JLabel titleLabel = new JLabel(label);
        titleLabel.setFont(FontLoader.getInstance().getFont(20f));
        titleLabel.setForeground(Color.BLACK);

        nameField = new JTextField(placeholder);
        nameField.setPreferredSize(new Dimension(300, 40));
        nameField.setForeground(Color.GRAY);
        nameField.setFont(FontLoader.getInstance().getFont(18f));
        nameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)
        ));
        nameField.addFocusListener(new PlaceholderFocusListener(placeholder, nameField));

        inputPanel.add(titleLabel, BorderLayout.NORTH);
        inputPanel.add(nameField, BorderLayout.CENTER);

        return inputPanel;
    }

    private JPanel descriptionPanel(String label, String placeholder) {
        JPanel descPanel = new ThemePanel(true);
        descPanel.setOpaque(false);
        descPanel.setLayout(new BorderLayout(0, 5));

        JLabel titleLabel = new JLabel(label);
        titleLabel.setFont(FontLoader.getInstance().getFont(20f)); // Changed from 16f to 20f
        titleLabel.setForeground(Color.BLACK);

        descriptionArea = new JTextArea(placeholder, 3, 30);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setForeground(Color.GRAY);
        descriptionArea.setFont(FontLoader.getInstance().getFont(18f)); // Changed from 16f to 18f
        descriptionArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10) // Increased padding to match name field
        ));
        descriptionArea.addFocusListener(new PlaceholderAreaFocusListener(placeholder, descriptionArea));

        JScrollPane scrollPane = new JScrollPane(descriptionArea);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setPreferredSize(new Dimension(300, 80)); // Added fixed size

        descPanel.add(titleLabel, BorderLayout.NORTH);
        descPanel.add(scrollPane, BorderLayout.CENTER);

        return descPanel;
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

                int arc = 20;
                int inset = 1;
                int width = getWidth() - inset * 2;
                int height = getHeight() - inset * 2;

                g2.setColor(fillColor);
                g2.fillRoundRect(inset, inset, width - 1, height - 1, arc, arc);

                g2.setColor(ThemeManager.getInstance().getForegroundColor());
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(inset, inset, width - 1, height - 1, arc, arc);

                FontMetrics fm = g2.getFontMetrics();
                Rectangle stringBounds = fm.getStringBounds(this.getText(), g2).getBounds();
                int textX = (getWidth() - stringBounds.width) / 2;
                int textY = (getHeight() - stringBounds.height) / 2 + fm.getAscent();
                g2.setColor(getForeground());
                g2.setFont(getFont());
                g2.drawString(this.getText(), textX, textY);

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

    private void selectParentFolder() {
        // Create dialog
        JDialog folderDialog = new JDialog(this, "Select Parent Folder", true);
        folderDialog.setUndecorated(true);
        folderDialog.setSize(400, 300);
        folderDialog.setLocationRelativeTo(this);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        content.setBackground(ThemeManager.getInstance().getComponentColor());
        folderDialog.setContentPane(content);

        // Model and list - using Folder objects directly
        DefaultListModel<Folder> model = new DefaultListModel<>();
        JList<Folder> folderList = new JList<>(model);
        folderList.setFont(FontLoader.getInstance().getFont(18f));

        // Custom cell renderer to display folder hierarchy
        folderList.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Folder) {
                    Folder folder = (Folder) value;
                    if (folder.getId() == -1) { // "None" option
                        label.setText("🏠 " + folder.getName());
                        label.setFont(label.getFont().deriveFont(Font.BOLD));
                    } else if (folder.isRootLevel()) {
                        label.setText("📁 " + folder.getName());
                        label.setFont(label.getFont().deriveFont(Font.BOLD));
                    } else {
                        label.setText("   📄 " + folder.getName()); // Indent for subfolders
                    }
                }
                return label;
            }
        });

        // Add "None" option for root level folder
        Folder noneFolder = new Folder(-1, userId, null, "None", LocalDateTime.now(), null);
        model.addElement(noneFolder);

        // Load all folders
        try {
            List<Folder> allFolders = foldersManager.getFolders(userId);

            // First add root folders
            for (Folder folder : allFolders) {
                if (folder.isRootLevel()) {
                    model.addElement(folder);
                }
            }

            // Then add subfolders (indented)
            for (Folder folder : allFolders) {
                if (!folder.isRootLevel()) {
                    model.addElement(folder);
                }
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
                    Folder selected = folderList.getSelectedValue();
                    if (selected != null) {
                        if (selected.getId() == -1) { // "None" option
                            parentFolderBtn.setText("None (Root Level)");
                            selectedParentFolderId = -1;
                            selectedParentFolderName = "";
                        } else {
                            parentFolderBtn.setText(selected.getName());
                            selectedParentFolderName = selected.getName();
                            selectedParentFolderId = selected.getId();
                        }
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

    private void createFolder() {
        String folderName = nameField.getText().trim();
        String description = descriptionArea.getText().trim();

        if (folderName.isEmpty() || folderName.equals("Enter folder name")) {
            JOptionPane.showMessageDialog(this, "Please enter a folder name.");
            return;
        }

        // Handle description placeholder
        if (description.equals("Enter folder description")) {
            description = "";
        }

        try {
            // Convert -1 to null for root level
            Integer parentId = (selectedParentFolderId == -1) ? null : selectedParentFolderId;

            boolean success = foldersManager.addFolder(userId, folderName, parentId, description);

            if (success) {
                String location = (parentId == null) ? "at root level" : "under parent folder";
                JOptionPane.showMessageDialog(this, "✅ Folder \"" + folderName + "\" created successfully " + location + "!");
                if (refreshFoldersCallback != null) {
                    refreshFoldersCallback.run();
                }
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "⚠️ Folder name already exists in this location.",
                        "Error", JOptionPane.WARNING_MESSAGE);
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "❌ Error creating folder: " + ex.getMessage());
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

    private static class PlaceholderAreaFocusListener implements FocusListener {

        private final String placeholder;
        private final JTextArea area;

        public PlaceholderAreaFocusListener(String placeholder, JTextArea area) {
            this.placeholder = placeholder;
            this.area = area;
        }

        @Override
        public void focusGained(FocusEvent e) {
            if (area.getText().equals(placeholder)) {
                area.setText("");
                area.setForeground(Color.BLACK);
            }
        }

        @Override
        public void focusLost(FocusEvent e) {
            if (area.getText().isEmpty()) {
                area.setText(placeholder);
                area.setForeground(Color.GRAY);
            }
        }
    }
}
