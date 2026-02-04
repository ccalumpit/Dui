/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.ThemedComponents;

import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageKey;
import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageManager;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

/**
 *
 * @author debij
 */
public class ThemeImage extends JLabel implements ThemeManager.ThemeChangeListener {

    private final ImageKey key;
    private final int width;
    private final int height;

    public ThemeImage(ImageKey key, int w, int h) {
        this.key = key;
        this.width = w;
        this.height = h;
        setupTheme();
        ThemeManager.getInstance().addThemeChangeListener(this);
    }

    private void setupTheme() {
        setIcon(ImageManager.getIcon(key, width, height));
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
