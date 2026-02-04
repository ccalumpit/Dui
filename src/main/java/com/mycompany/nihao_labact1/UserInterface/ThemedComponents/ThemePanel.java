/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.ThemedComponents;

import java.awt.Color;
import java.awt.LayoutManager;
import java.util.function.Supplier;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 *
 * @author debij
 */
public class ThemePanel extends JPanel implements ThemeManager.ThemeChangeListener {
private final boolean useComponentColor;
    private Supplier<Color> customColorSupplier;

    public ThemePanel() {
        this(false);
    }

    public ThemePanel(boolean useComponentColor) {
        super();
        this.useComponentColor = useComponentColor;
        setupTheme();
        ThemeManager.getInstance().addThemeChangeListener(this);
    }

    public void setCustomColorSupplier(Supplier<Color> colorSupplier) {
        this.customColorSupplier = colorSupplier;
        setupTheme();
    }

    private void setupTheme() {
        ThemeManager tm = ThemeManager.getInstance();
        Color bg = (customColorSupplier != null)
                ? customColorSupplier.get()
                : (useComponentColor ? tm.getComponentColor() : tm.getBackgroundColor());
        setBackground(bg);
        setForeground(tm.getForegroundColor());
    }

    @Override
    public void onThemeChanged(boolean isDarkMode) {
        SwingUtilities.invokeLater(this::setupTheme);
    }

    @Override
    public void removeNotify() {
        super.removeNotify();
        ThemeManager.getInstance().removeThemeChangeListener(this);
    }
}
