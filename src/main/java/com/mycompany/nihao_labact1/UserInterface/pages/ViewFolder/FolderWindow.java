/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.pages.ViewFolder;
import com.mycompany.nihao_labact1.Utilities.Loaders.FontLoader;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemeManager;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemePanel;
import com.mycompany.nihao_labact1.UserInterface.pages.CompletedTasks;
import com.mycompany.nihao_labact1.UserInterface.pages.MissedTasks;
import javax.swing.*;
import java.awt.*;
/**
 *
 * @author User
 */
public class FolderWindow extends JFrame {

    private int userId;
    private String folderName;
    private int folderId;
    private CompletedTasks completedTasksPanel;
    private MissedTasks missedTasksPanel;

    // Original constructor (backward compatibility)
    public FolderWindow(int userId, int folderId, String folderName, String dateCreated, String description) {
        this(userId, folderId, folderName, dateCreated, description, null, null);
    }

    // New constructor with panel references
    public FolderWindow(int userId, int folderId, String folderName, String dateCreated, String description,
            CompletedTasks completedTasksPanel, MissedTasks missedTasksPanel) {
        this.userId = userId;
        this.folderId = folderId;
        this.folderName = folderName;
        this.completedTasksPanel = completedTasksPanel;
        this.missedTasksPanel = missedTasksPanel;

        setTitle("Folder: " + folderName);
        setSize(400, 350);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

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
        mainPanel.setLayout(new BorderLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));

        // Main content panel
        JPanel contentPanel = new JPanel();
        contentPanel.setOpaque(false);
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));

        // Folder info
        JLabel nameLabel = new JLabel("📁 " + folderName);
        nameLabel.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 24f));
        nameLabel.setForeground(ThemeManager.getInstance().getForegroundColor());
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel dateLabel = new JLabel("Created on: " + dateCreated);
        dateLabel.setFont(FontLoader.getInstance().getFont(14f));
        dateLabel.setForeground(ThemeManager.DARK_GRAY);
        dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        contentPanel.add(nameLabel);
        contentPanel.add(Box.createVerticalStrut(8));
        contentPanel.add(dateLabel);
        contentPanel.add(Box.createVerticalStrut(20));

        // Description section
        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(FontLoader.getInstance().getFont(16f));
        descLabel.setForeground(ThemeManager.getInstance().getForegroundColor());
        descLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Description text area with proper styling
        JTextArea descArea = new JTextArea();
        descArea.setText(description.isEmpty() ? "No description" : description);
        descArea.setFont(FontLoader.getInstance().getFont(14f));
        descArea.setForeground(description.isEmpty() ? ThemeManager.GRAY : ThemeManager.getInstance().getForegroundColor());
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setEditable(false);
        descArea.setBackground(ThemeManager.getInstance().getComponentColor());
        descArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.LIGHT_GRAY, 1),
                BorderFactory.createEmptyBorder(8, 8, 8, 8)
        ));
        descArea.setFocusable(false);

        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setPreferredSize(new Dimension(340, 80));
        descScroll.setMaximumSize(new Dimension(340, 80));
        descScroll.setBorder(BorderFactory.createEmptyBorder());
        descScroll.setAlignmentX(Component.LEFT_ALIGNMENT);

        contentPanel.add(descLabel);
        contentPanel.add(Box.createVerticalStrut(5));
        contentPanel.add(descScroll);
        contentPanel.add(Box.createVerticalStrut(25));

        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // Button section
        JButton openBtn = new JButton("Open Folder");
        openBtn.setFont(FontLoader.getInstance().getFont(16f));
        openBtn.setForeground(ThemeManager.getInstance().getForegroundColor());
        openBtn.setBackground(ThemeManager.getInstance().getCream());
        openBtn.setFocusPainted(false);
        openBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        openBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeManager.BLACK, 2, true),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        openBtn.addActionListener(e -> {
            // Open FolderContentDisplay and close this window
            dispose();
            SwingUtilities.invokeLater(() -> {
                // Pass the panels to FolderContentDisplay
                new FolderContentDisplay(userId, folderId, folderName,
                        completedTasksPanel, missedTasksPanel).setVisible(true);
            });
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setOpaque(false);
        buttonPanel.add(openBtn);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }
}
