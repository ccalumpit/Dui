/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.ThemedComponents;

import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageKey;
import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageManager;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/**
 *
 * @author debij
 */
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ThemeManager {

    private static ThemeManager instance;
    private boolean darkMode = false;

    private final List<ThemeChangeListener> listeners = new ArrayList<>();

    //LIGHT MODE COLORS
    public static final Color CORAL = new Color(0xF69E99);
    public static final Color MINT = new Color(0x9EDACD);
    public static final Color CREAM = new Color(0xFCE9A7);
    public static final Color BEIGE = new Color(0xFAF4E8);

    private final Color lightBackground = BEIGE;  
    private final Color lightForeground = Color.BLACK;
    private final Color lightComponent = Color.WHITE; 

    //DARK MODE COLORS
    public static final Color CORAL_DARK = new Color(0xC96663);
    public static final Color MINT_DARK = new Color(0x75BAAB);
    public static final Color CREAM_DARK = new Color(0xF8C274);
    public static final Color BEIGE_DARK = new Color(0x4B463F);
    
    public static final Color WHITE = Color.WHITE;
    public static final Color BLACK = Color.BLACK;
    public static final Color GRAY = Color.GRAY;
    public static final Color LIGHT_GRAY = Color.LIGHT_GRAY;
    public static final Color DARK_GRAY = Color.DARK_GRAY;
    public static final Color semiTransparentBG = new Color(0, 0, 0, 150);
    public static final Color LIGHT_RED = new Color(255, 240, 240);
    public static final Color RED = new Color(220, 53, 69);

    private final Color darkBackground = BEIGE_DARK;
    private final Color darkForeground = Color.WHITE;
    private final Color darkComponent = new Color(60, 60, 60);

    private ThemeManager() {
    }

    public static ThemeManager getInstance() {
        if (instance == null) {
            instance = new ThemeManager();
        }
        return instance;
    }

    public boolean isDarkMode() {
        return darkMode;
    }

    public void toggleDarkMode() {
        darkMode = !darkMode;
        applyThemeToAllComponents();
        notifyListeners();
    }

    public void setDarkMode(boolean darkMode) {
        this.darkMode = darkMode;
        applyThemeToAllComponents();
        notifyListeners();
    }

    public void addThemeChangeListener(ThemeChangeListener listener) {
        listeners.add(listener);
    }

    public void removeThemeChangeListener(ThemeChangeListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (ThemeChangeListener listener : listeners) {
            listener.onThemeChanged(darkMode);
        }
    }

    public void applyThemeToAllComponents() {
        for (Window window : Window.getWindows()) {
            applyThemeToContainer(window);
        }
    }

    public void applyThemeToContainer(Container container) {
        applyThemeToComponent(container);
        for (Component comp : container.getComponents()) {
            if (comp instanceof Container) {
                applyThemeToContainer((Container) comp);
            } else {
                applyThemeToComponent(comp);
            }
        }
    }

    private void applyThemeToComponent(Component comp) {
        if (darkMode) {
            applyDarkTheme(comp);
        } else {
            applyLightTheme(comp);
        }
    }

    private void applyDarkTheme(Component comp) {
        comp.setForeground(darkForeground);

        if (comp instanceof JComponent jcomp) {
            if (jcomp instanceof JPanel || jcomp instanceof JScrollPane) {
                jcomp.setBackground(darkBackground);
            } else if (jcomp instanceof JButton || jcomp instanceof JTextField
                    || jcomp instanceof JComboBox || jcomp instanceof JList
                    || jcomp instanceof JTextArea || jcomp instanceof JTextPane) {
                jcomp.setBackground(darkComponent);
                jcomp.setForeground(darkForeground);
                // jcomp.setBorder(BorderFactory.createLineBorder(new Color(100, 100, 100)));
            }
        }
    }

    private void applyLightTheme(Component comp) {
        comp.setForeground(lightForeground);

        if (comp instanceof JComponent jcomp) {
            if (jcomp instanceof JPanel) {
                jcomp.setBackground(lightBackground);
            } else if (jcomp instanceof JLabel) {
                jcomp.setBackground(lightBackground);
            } else if (jcomp instanceof JButton || jcomp instanceof JTextField
                    || jcomp instanceof JComboBox || jcomp instanceof JList) {
                jcomp.setBackground(lightBackground);
                // jcomp.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            }

            if (jcomp instanceof JTextArea || jcomp instanceof JTextPane) {
                jcomp.setBackground(Color.WHITE);
                jcomp.setForeground(lightForeground);
            }

            if (jcomp instanceof JScrollPane) {
                jcomp.setBackground(lightBackground);
            }
        }
    }


    public Color getBackgroundColor() {
        return darkMode ? darkBackground : lightBackground;
    }

    public Color getForegroundColor() {
        return darkMode ? darkForeground : lightForeground;
    }

    public Color getComponentColor() {
        return darkMode ? darkComponent : lightComponent;
    }


    public Color getCoral() {
        return darkMode ? CORAL_DARK : CORAL;
    }

    public Color getMint() {
        return darkMode ? MINT_DARK : MINT;
    }

    public Color getCream() {
        return darkMode ? CREAM_DARK : CREAM;
    }

    public Color getBeige() {
        return darkMode ? BEIGE_DARK : BEIGE;
    }


    public ImageIcon getThemedIcon(ImageKey key) {
        return key.getThemedIcon();
    }

    public ImageIcon getThemedIcon(ImageKey key, int w, int h) {
        return ImageManager.getIcon(key, w, h);
    }

    public void applyThemedIcon(AbstractButton button, ImageKey key, int w, int h) {
        button.setIcon(getThemedIcon(key, w, h));
    }

    public interface ThemeChangeListener {

        void onThemeChanged(boolean isDarkMode);
    }
}
