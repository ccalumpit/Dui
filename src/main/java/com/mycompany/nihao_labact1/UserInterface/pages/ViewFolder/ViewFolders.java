/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.pages.ViewFolder;

import com.mycompany.nihao_labact1.Data.ObjectManagers.FoldersManager;
import com.mycompany.nihao_labact1.Data.Objects.Folder;
import com.mycompany.nihao_labact1.UserInterface.pages.Home.HomePages.MyTasks.WrapLayout;
import com.mycompany.nihao_labact1.Utilities.Loaders.FontLoader;
import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageKey;
import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageManager;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemeManager;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemePanel;
import com.mycompany.nihao_labact1.UserInterface.pages.CompletedTasks;
import com.mycompany.nihao_labact1.UserInterface.pages.MissedTasks;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JLayeredPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

/**
 *
 * @author debij
 */
public class ViewFolders extends JPanel {

    private int userId;
    private JPanel folderPanel;
    private FoldersManager foldersManager;
    private CompletedTasks completedTasksPanel;
    private MissedTasks missedTasksPanel;

    // Original constructor (backward compatibility)
    public ViewFolders(int userId) {
        this(userId, null, null);
    }

    // New constructor with panel references
    public ViewFolders(int userId, CompletedTasks completedTasksPanel, MissedTasks missedTasksPanel) {
        this.userId = userId;
        this.foldersManager = new FoldersManager();
        this.completedTasksPanel = completedTasksPanel;
        this.missedTasksPanel = missedTasksPanel;

        setLayout(new GridBagLayout());
        setBackground(ThemeManager.getInstance().getBeige());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(20, -10, 20, 80);

        // Main Card Panel
        JPanel mainCardPanel = new ThemePanel(true) {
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
        mainCardPanel.setOpaque(false);
        mainCardPanel.setPreferredSize(new Dimension(900, 630));
        mainCardPanel.setLayout(new BorderLayout());
        mainCardPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        // Title
        JLabel title = new JLabel("Folders");
        title.setFont(FontLoader.getInstance().getQuicksandFont(Font.BOLD, 30f));
        title.setForeground(ThemeManager.getInstance().getForegroundColor());
        title.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 0));

        // Folder Container
        folderPanel = new ThemePanel(true);
        folderPanel.setLayout(new WrapLayout(FlowLayout.LEFT, 40, 40));
        folderPanel.setBackground(ThemeManager.getInstance().getComponentColor());
        folderPanel.setBorder(BorderFactory.createEmptyBorder(-10, 20, 0, 0));

        // Load folders from DB
        loadFolders();

        // Scroll wheel
        JScrollPane scrollPane = new JScrollPane(folderPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(ThemeManager.getInstance().getBackgroundColor());
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        // Add components
        mainCardPanel.add(title, BorderLayout.NORTH);
        mainCardPanel.add(scrollPane, BorderLayout.CENTER);

        add(mainCardPanel, gbc);
    }

    // Load folders dynamically
    private void loadFolders() {
        folderPanel.removeAll();

        List<Folder> folders = foldersManager.getFolders(userId);

        if (folders.isEmpty()) {
            JLabel emptyLabel = new JLabel("No folders yet. Create one!");
            emptyLabel.setFont(FontLoader.getInstance().getFont(18f));
            emptyLabel.setForeground(ThemeManager.GRAY);
            folderPanel.add(emptyLabel);
        } else {
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMMM dd, yyyy");

            for (Folder folder : folders) {
                if (folder.isRootLevel()) { // ✅ only show folders without a parent
                    folderPanel.add(createFolder(folder));
                }
            }
        }

        folderPanel.revalidate();
        folderPanel.repaint();
    }

    // Public refresh function
    public void refreshFolders() {
        loadFolders();
    }

    // Folder card (matches previous visual design)
    private JPanel createFolder(final Folder folder) {
        String name = folder.getName();
        String date = folder.getCreatedAt() != null
                ? folder.getCreatedAt().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy"))
                : "Unknown Date";

        JPanel topPanel = new ThemePanel(true) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeManager.getInstance().getCream());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                g2.setColor(ThemeManager.BLACK);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 30, 30);
                g2.dispose();
                super.paintChildren(g);
            }
        };
        topPanel.setOpaque(false);
        topPanel.setPreferredSize(new Dimension(210, 180));
        topPanel.setLayout(new BorderLayout());
        topPanel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        // Add hover highlight
        topPanel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                topPanel.setBorder(BorderFactory.createLineBorder(ThemeManager.BLACK, 3, true));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                topPanel.setBorder(null);
            }

            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                // 🔸 Open FolderWindow with panel references
                SwingUtilities.invokeLater(() -> {
                    String description = folder.getDescription() != null ? folder.getDescription() : "";

                    // ✅ Pass the completedTasksPanel and missedTasksPanel
                    new FolderWindow(
                            userId,
                            folder.getId(),
                            name,
                            date,
                            description,
                            completedTasksPanel, // ← Added
                            missedTasksPanel // ← Added
                    ).setVisible(true);
                });
            }
        });

        // Folder icon
        JLayeredPane layeredPane = new JLayeredPane();
        layeredPane.setPreferredSize(new Dimension(210, 80));
        layeredPane.setLayout(null);

        ImageIcon icon = ImageManager.getIcon(ImageKey.CREATEFOLDER, 45, 45);
        JLabel imageLabel = new JLabel(icon);
        imageLabel.setBounds(10, 25, 45, 45);
        layeredPane.add(imageLabel, JLayeredPane.PALETTE_LAYER);

        topPanel.add(layeredPane, BorderLayout.NORTH);

        // Bottom beige section for folder name and date
        JPanel bottomPanel = new ThemePanel(true) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeManager.getInstance().getBeige());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 25, 25);
                g2.setColor(ThemeManager.BLACK);
                g2.setStroke(new BasicStroke(2f));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 25, 25);
                g2.dispose();
                super.paintChildren(g);
            }
        };
        bottomPanel.setOpaque(false);
        bottomPanel.setPreferredSize(new Dimension(210, 135));
        bottomPanel.setLayout(new BoxLayout(bottomPanel, BoxLayout.Y_AXIS));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(20, 15, 10, 15));

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(FontLoader.getInstance().getFont(20f));
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel dateLabel = new JLabel(date);
        dateLabel.setFont(FontLoader.getInstance().getFont(14f));
        dateLabel.setForeground(ThemeManager.DARK_GRAY);
        dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        bottomPanel.add(nameLabel);
        bottomPanel.add(Box.createVerticalStrut(40));
        bottomPanel.add(dateLabel);

        topPanel.add(bottomPanel, BorderLayout.SOUTH);

        return topPanel;
    }
}
