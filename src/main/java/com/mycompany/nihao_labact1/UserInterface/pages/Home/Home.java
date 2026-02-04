/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.pages.Home;

import com.mycompany.nihao_labact1.Data.ObjectManagers.UserManager;
import com.mycompany.nihao_labact1.UserInterface.pages.Home.HomePages.AddTask.AddTask;
import com.mycompany.nihao_labact1.UserInterface.pages.Home.HomePages.CreateFolder.CreateFolder;
import com.mycompany.nihao_labact1.UserInterface.pages.Home.HomePages.MyTasks.MyTasksWindow;
import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageKey;
import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageManager;
import com.mycompany.nihao_labact1.Utilities.Loaders.FontLoader;
import com.mycompany.nihao_labact1.Utilities.Loaders.ImageLoader;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.DarkModeToggle;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemeImageLabel;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemeManager;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemePanel;
import com.mycompany.nihao_labact1.UserInterface.pages.CompletedTasks;
import com.mycompany.nihao_labact1.UserInterface.pages.MissedTasks;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;

/**
 *
 * @author debij
 */
public class Home extends JPanel{

    private int userId;
    private Runnable refreshFoldersCallback;
    private MyTasksWindow myTasksWindow;
    private JLabel accountNameLabel;
    private CompletedTasks completedTasksPanel;
    private MissedTasks missedTasksPanel;
    
    public Home(int userId, Runnable refreshFoldersCallback, CompletedTasks completedTasksPanel, MissedTasks missedTasksPanel) {
        this.userId = userId;
        this.refreshFoldersCallback = refreshFoldersCallback;
        this.completedTasksPanel = completedTasksPanel;
        this.missedTasksPanel = missedTasksPanel;
        
        setBackground(ThemeManager.WHITE);
        setLayout(new BorderLayout());

        add(createTopPanel(), BorderLayout.NORTH);
        add(createMiddlePanel(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);
    }

    private JPanel createTopPanel() {
        JPanel topPanel = createPanel(new Dimension(1125, 60), ThemeManager.BEIGE);
        topPanel.setLayout(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        topPanel.add(createNotifPanel(new Dimension(150, 30)));
        topPanel.add(createDivider(30));
        topPanel.add(createProfilePanel(new Dimension(140, 30)));
        topPanel.add(createDivider(30));
        topPanel.add(new DarkModeToggle());

        return topPanel;
    }

    private JPanel createMiddlePanel() {
        JPanel middlePanel = createPanel(new Dimension(1125, 300), ThemeManager.BEIGE);
        middlePanel.setLayout(new BorderLayout());

        ImageIcon scaledLogo = ImageManager.getIcon(ImageKey.DUITRANS, 500, 540);
        JLabel picLabel = new JLabel(scaledLogo);
        picLabel.setBorder(BorderFactory.createEmptyBorder(-110, 0, 0, 0));

        middlePanel.add(picLabel, BorderLayout.NORTH);
        return middlePanel;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = createPanel(new Dimension(1125, 490), ThemeManager.BEIGE);
        bottomPanel.setLayout(new GridLayout(3, 1, 0, 20));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 40, 150, 150));

        bottomPanel.add(createTaskPanel(
                "New Task",
                ImageKey.NEWTASK,
                70, 75,
                ThemeManager.CORAL,
                "Lets the user add tasks.",
                new Dimension(950, 60),
                () -> new AddTask(userId, () -> {
                    if (myTasksWindow != null) {
                        myTasksWindow.loadTasks();
                    }
                }).setVisible(true)
        ));


        bottomPanel.add(createTaskPanel(
                "Create Folder",
                ImageKey.CREATEFOLDER,
                70, 75,
                ThemeManager.CREAM,
                "Lets the user create folders.",
                new Dimension(950, 60),
                () -> new CreateFolder(userId, () -> {
                    if (refreshFoldersCallback != null) {
                        refreshFoldersCallback.run(); 
                    }
                }).setVisible(true)
        ));

        bottomPanel.add(createTaskPanel(
                "My Tasks",
                ImageKey.MYTASKS,
                70, 75,
                ThemeManager.MINT,
                "Lets the user view their tasks.",
                new Dimension(950, 60),
                () -> {
                    JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(bottomPanel);
                    if (myTasksWindow == null) {
                        myTasksWindow = new MyTasksWindow(parentFrame, userId, completedTasksPanel, missedTasksPanel);
                    }

                    myTasksWindow.loadTasks();
                    myTasksWindow.setVisible(true);
                }
        ));

        return bottomPanel;
    }

    private JPanel createProfilePanel(Dimension dim) {
        JPanel profilePanel = createPanel(dim, ThemeManager.BEIGE);
        profilePanel.setLayout(new FlowLayout(FlowLayout.RIGHT));

        ImageIcon profileIcon = ImageManager.getIcon(ImageKey.PROFILE, 20, 25);

        // Get the username from UserManager using userId
        String username = UserManager.getUserById(userId).getUsername();
        accountNameLabel = new JLabel(username); // <-- dynamic
        accountNameLabel.setFont(FontLoader.getInstance().getFont(16f));

        JLabel iconLabel = new JLabel(profileIcon);

        profilePanel.add(accountNameLabel);
        profilePanel.add(iconLabel);

        profilePanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                profilePanel.setBackground(profilePanel.getBackground().darker());
            }

            @Override
            public void mouseExited(MouseEvent e) {
                profilePanel.setBackground(ThemeManager.getInstance().getBackgroundColor());
            }

            @Override
            public void mousePressed(MouseEvent e) {
                Frame parentFrame = (Frame) SwingUtilities.getWindowAncestor(Home.this);
                ProfileWindow.showProfile(parentFrame, "Hi! I'm Debi Josh");
            }
        });

        return profilePanel;
    }

    private JPanel createNotifPanel(Dimension dim) {
        JPanel notifPanel = createPanel(dim, ThemeManager.BEIGE);
        notifPanel.setLayout(new FlowLayout(FlowLayout.RIGHT));

        ImageIcon notifIcon = ImageManager.getIcon(ImageKey.NOTIF, 20, 25);
        JLabel label = new JLabel("Notification");
        label.setFont(FontLoader.getInstance().getFont(16f));
        JLabel iconLabel = new JLabel(notifIcon);

        notifPanel.add(label);
        notifPanel.add(iconLabel);

        notifPanel.addMouseListener(new MouseAdapter() {
            private JDialog popup;

            @Override
            public void mousePressed(MouseEvent e) {
                if (popup == null || !popup.isVisible()) {
                    popup = new JDialog(SwingUtilities.getWindowAncestor(notifPanel));
                    popup.setUndecorated(true);
                    popup.setSize(300, 400);

                    // Position near the notification panel
                    Point loc = notifPanel.getLocationOnScreen();
                    popup.setLocation(loc.x - 250 + notifPanel.getWidth(), loc.y + notifPanel.getHeight());

                    popup.add(new NotificationPanel(userId));
                    popup.setVisible(true);
                } else {
                    popup.setVisible(false);
                }
            }
        });

        return notifPanel;
    }

    private JPanel createTaskPanel(String text, ImageKey key, int w, int h, Color hoverColor, String msg, Dimension dim, Runnable onClick) {
        JPanel panel = new ThemePanel(true) {
            {
                setBackground(ThemeManager.WHITE);
            }

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                g2.dispose();
            }
        };

        panel.setPreferredSize(dim);
        panel.setOpaque(false);
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 40, 10));

        JLabel label = new ThemeImageLabel(text, key, w, h);
        label.setFont(FontLoader.getInstance().getFont(26f));
        label.setIconTextGap(15);

        panel.add(label);

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                panel.setBackground(hoverColor);
                panel.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                panel.setBackground(ThemeManager.getInstance().getComponentColor());
                panel.repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (onClick != null) {
                    onClick.run();
                } else {
                    JOptionPane.showMessageDialog(null, msg);
                }
            }
        });

        return panel;
    }

    private JPanel createDivider(int height) {
        JPanel line = new JPanel();
        line.setPreferredSize(new Dimension(2, height));
        line.setMaximumSize(new Dimension(2, height));
        line.setBackground(ThemeManager.getInstance().getForegroundColor());
        
        ThemeManager.getInstance().addThemeChangeListener(isDark ->{
            line.setBackground(ThemeManager.getInstance().getForegroundColor());
            line.repaint();
        });
        
        return line;
    }

    private JPanel createPanel(Dimension dim, Color col) {
        JPanel panel = new JPanel();
        panel.setBackground(col);
        panel.setPreferredSize(dim);
        return panel;
    }
}
