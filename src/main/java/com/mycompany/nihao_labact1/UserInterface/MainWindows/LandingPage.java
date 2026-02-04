/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.MainWindows;

import com.mycompany.nihao_labact1.UserInterface.components.SidebarComponent;
import com.mycompany.nihao_labact1.UserInterface.pages.Calendar.Calendar;
import com.mycompany.nihao_labact1.UserInterface.pages.CompletedTasks;
import com.mycompany.nihao_labact1.UserInterface.pages.Home.Home;
import com.mycompany.nihao_labact1.UserInterface.pages.MissedTasks;
import com.mycompany.nihao_labact1.UserInterface.pages.Settings;
import com.mycompany.nihao_labact1.UserInterface.pages.TodaysTasks;
import com.mycompany.nihao_labact1.UserInterface.pages.ViewFolder.ViewFolders;
import com.mycompany.nihao_labact1.Utilities.Loaders.FontLoader;
import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageKey;
import com.mycompany.nihao_labact1.Utilities.Loaders.ImageLoader;
import com.mycompany.nihao_labact1.Utilities.Loaders.DatabaseLoader;
import com.mycompany.nihao_labact1.Data.ObjectManagers.FoldersManager;
import com.mycompany.nihao_labact1.Data.Objects.Folder;
import com.mycompany.nihao_labact1.UserInterface.MainWindows.LoginPage;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.DarkModeToggle;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemeManager;
import java.awt.*;
import javax.swing.*;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 *
 * @author debij
 */
public class LandingPage extends JFrame {

    private JPanel westPanel;
    private JPanel contentPanel;
    private AnimatedCardLayout cardLayout;
    private ViewFolders viewFoldersInstance;
    private CompletedTasks CompletedTasksInstance;
    private MissedTasks MissedTasksInstance;
    private Settings settingsInstance;
    private TodaysTasks TodaysTasksInstance;
    private int userId;
    private FoldersManager foldersManager;

    // Define the order of cards for direction detection
    private Map<String, Integer> cardOrder = new HashMap<>();

    public LandingPage(int userId) {
        this.userId = userId;
        this.foldersManager = new FoldersManager();
        setupCardOrder(); // Initialize card order
        setupFrame();
        setupMainPanels();
        setupContentPanels();
        setupSidebar();

        List<Folder> folders = foldersManager.getFolders(userId);
        System.out.println("Loaded " + folders.size() + " folders for user " + userId);

        cardLayout.show(contentPanel, ImageKey.HOME.getKey());
        setVisible(true);
        System.out.println("Logged in as User ID: " + userId);
    }

    private void setupCardOrder() {
        // Define the visual order of your cards based on your specification:
        // home, completed, viewfolders, missedtasks, todays task, settings
        cardOrder.put(ImageKey.HOME.getKey(), 0);
        cardOrder.put(ImageKey.COMPLETED.getKey(), 1);
        cardOrder.put(ImageKey.FOLDERS.getKey(), 2);
        cardOrder.put(ImageKey.MISSED.getKey(), 3);
        cardOrder.put(ImageKey.TODAY.getKey(), 4);
        cardOrder.put(ImageKey.SETTINGS.getKey(), 5);
    }

    private void setupFrame() {
        setSize(1500, 850);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setTitle("Dui");
        setLocationRelativeTo(null);

        ImageIcon icon = ImageLoader.getInstance().getImage(3);
        setIconImage(icon.getImage());

        // Use your existing AnimatedCardLayout
        cardLayout = new AnimatedCardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(ThemeManager.getInstance().getBackgroundColor());

        // Set the parent panel for the animated card layout
        cardLayout.setParentPanel(contentPanel);

        // Sidebar (west panel)
        westPanel = createPanel(new Dimension(375, 850), ThemeManager.getInstance().getBackgroundColor());
    }

    private void setupMainPanels() {
        add(westPanel, BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);
    }

    private void setupContentPanels() {
        // ✅ Create CompletedTasks and MissedTasks FIRST
        CompletedTasksInstance = new CompletedTasks(userId);
        MissedTasksInstance = new MissedTasks(userId, CompletedTasksInstance);
        CompletedTasksInstance.setMissedTasksPanel(MissedTasksInstance);
        viewFoldersInstance = new ViewFolders(userId, CompletedTasksInstance, MissedTasksInstance);

        settingsInstance = new Settings(userId);

        TodaysTasksInstance = new TodaysTasks(userId, CompletedTasksInstance);

        // Create and name all panels for CardLayout reference
        JPanel homePanel = new Home(userId, () -> viewFoldersInstance.refreshFolders(), CompletedTasksInstance, MissedTasksInstance);
        homePanel.setName(ImageKey.HOME.getKey());

        CompletedTasksInstance.setName(ImageKey.COMPLETED.getKey());
        viewFoldersInstance.setName(ImageKey.FOLDERS.getKey());
        MissedTasksInstance.setName(ImageKey.MISSED.getKey());
        TodaysTasksInstance.setName(ImageKey.TODAY.getKey());
        settingsInstance.setName(ImageKey.SETTINGS.getKey());

        contentPanel.add(homePanel, ImageKey.HOME.getKey());
        contentPanel.add(CompletedTasksInstance, ImageKey.COMPLETED.getKey());
        contentPanel.add(viewFoldersInstance, ImageKey.FOLDERS.getKey());
        contentPanel.add(MissedTasksInstance, ImageKey.MISSED.getKey());
        contentPanel.add(TodaysTasksInstance, ImageKey.TODAY.getKey());
        contentPanel.add(settingsInstance, ImageKey.SETTINGS.getKey());
    }

    private void setupSidebar() {
        JPanel sidebar = SidebarComponent.createNavigationSidebar(295, 780, this::handleSidebarSelection);
        westPanel.setLayout(new BorderLayout());
        westPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        westPanel.add(sidebar);
    }

    private void handleSidebarSelection(String key) {
        if (key.equals(ImageKey.CALENDAR.getKey())) {
            SwingUtilities.invokeLater(() -> new Calendar(userId));
            return;
        }

        if (key.equals(ImageKey.LOGOUT.getKey())) {
            int choice = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to log out?",
                    "Confirm Logout", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                dispose();
                new LoginPage().setVisible(true);
            }
            return;
        }

        // This will now trigger the directional animation
        cardLayout.show(contentPanel, key, cardOrder);
    }

    private JPanel createPanel(Dimension dim, Color col) {
        JPanel panel = new JPanel();
        panel.setBackground(col);
        panel.setPreferredSize(dim);
        return panel;
    }
}
