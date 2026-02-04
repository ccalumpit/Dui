/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.components;

import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageKey;
import com.mycompany.nihao_labact1.Utilities.Loaders.FontLoader;
import com.mycompany.nihao_labact1.Utilities.Loaders.ImageLoader;
import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageManager;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemeManager;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemeMenuLabel;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemePanel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 *
 * @author User
 */
public class SidebarComponent {

    public static JPanel createNavigationSidebar(int width, int height, Consumer<String> onItemClicked) {
        JPanel sidebar = new ThemePanel(true) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(ThemeManager.getInstance().getComponentColor());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);

                g2.dispose();
            }
        };

        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(width, height));
        sidebar.setOpaque(false);
        sidebar.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 0));

        addMenuItem(sidebar, "Nihao", ImageKey.NIHAOTRANS.getKey(), ImageKey.NIHAOTRANS, 40, onItemClicked);
        sidebar.add(createDivider(295));

        addMenuItem(sidebar, "Home", ImageKey.HOME.getKey(), ImageKey.HOME, 35, onItemClicked);
        sidebar.add(createDivider(295));

        addMenuItem(sidebar, "Completed Tasks", ImageKey.COMPLETED.getKey(), ImageKey.COMPLETED, 35, onItemClicked);
        sidebar.add(createDivider(295));

        addMenuItem(sidebar, "View Folders", ImageKey.FOLDERS.getKey(), ImageKey.FOLDERS, 35, onItemClicked);
        sidebar.add(createDivider(295));

        addMenuItem(sidebar, "Missed Tasks", ImageKey.MISSED.getKey(), ImageKey.MISSED, 35, onItemClicked);
        sidebar.add(createDivider(295));

        addMenuItem(sidebar, "Calendar", ImageKey.CALENDAR.getKey(), ImageKey.CALENDAR, 35, onItemClicked);
        sidebar.add(createDivider(295));

        addMenuItem(sidebar, "Today's Tasks", ImageKey.TODAY.getKey(), ImageKey.TODAY, 35, onItemClicked);
        sidebar.add(Box.createRigidArea(new Dimension(0, 250)));

        addMenuItem(sidebar, "Settings", ImageKey.SETTINGS.getKey(), ImageKey.SETTINGS, 35, onItemClicked);
        sidebar.add(createDivider(295));

        addMenuItem(sidebar, "Logout", ImageKey.LOGOUT.getKey(), ImageKey.LOGOUT, 35, onItemClicked);

        ThemeManager.getInstance().addThemeChangeListener(isDark -> {
            sidebar.repaint();
        });

        return sidebar;
    }

    private static void addMenuItem(JPanel parent, String text, String cardKey, ImageKey iconPath, int iconSize, Consumer<String> onItemClicked) {
        JButton button = new JButton();
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMinimumSize(new Dimension(295, 40));
        button.setMaximumSize(new Dimension(295, 50));
        button.setHorizontalAlignment(JButton.LEFT);
        button.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        button.setFocusable(false);
        button.setContentAreaFilled(false);

        JLabel label = new ThemeMenuLabel(text, iconPath, iconSize);
        label.setFont(FontLoader.getInstance().getFont(18f));
        label.setIconTextGap(10);
        label.setForeground(ThemeManager.getInstance().getForegroundColor());

        button.add(label);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(ThemeManager.getInstance().getBeige());
                button.setOpaque(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(null);
                button.setOpaque(false);
            }
        });

        button.addActionListener(e -> {
            if (onItemClicked != null) {
                onItemClicked.accept(cardKey);
            }
        });

        parent.add(Box.createRigidArea(new Dimension(0, 5)));
        parent.add(button);
        parent.add(Box.createRigidArea(new Dimension(0, 5)));
    }

    private static JPanel createDivider(int width) {
        JPanel divider = new JPanel();
        divider.setPreferredSize(new Dimension(width, 2));
        divider.setMinimumSize(new Dimension(width, 2));
        divider.setMaximumSize(new Dimension(width, 2));
        divider.setAlignmentX(Component.LEFT_ALIGNMENT);
        divider.setBackground(ThemeManager.getInstance().getForegroundColor());

        ThemeManager.getInstance().addThemeChangeListener(isDark -> {
            divider.setBackground(ThemeManager.getInstance().getForegroundColor());
            divider.repaint();
        });

        return divider;
    }
}

