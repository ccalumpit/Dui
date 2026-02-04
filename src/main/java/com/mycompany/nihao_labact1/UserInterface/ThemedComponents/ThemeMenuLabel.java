/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.ThemedComponents;

import com.mycompany.nihao_labact1.Utilities.Loaders.FontLoader;
import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageKey;
import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageManager;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

/**
 *
 * @author debij
 */
public class ThemeMenuLabel extends JLabel implements ThemeManager.ThemeChangeListener {

    private final ImageKey key;
    private final int size;

    public ThemeMenuLabel(String text, ImageKey key, int size) {
        super(text, null, JLabel.LEFT);
        this.key = key;
        this.size = size;
        setFont(FontLoader.getInstance().getFont(18f));
        setIconTextGap(10);
        setupTheme();
        ThemeManager.getInstance().addThemeChangeListener(this);
    }

    private void setupTheme() {
        setIcon(ImageManager.getIcon(key, size, size));
        setForeground(ThemeManager.getInstance().getForegroundColor());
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
