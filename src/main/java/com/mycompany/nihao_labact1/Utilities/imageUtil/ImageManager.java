/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.Utilities.imageUtil;

import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemeManager;
import java.awt.Image;
import java.util.HashMap;
import java.util.Map;
import javax.swing.ImageIcon;

/**
 *
 * @author debij
 */
public class ImageManager {

    private static final Map<String, ImageIcon> cache = new HashMap<>();

    private ImageManager() {
    }

    public static ImageIcon getIcon(ImageKey key) {
        return key.getThemedIcon();
    }

    public static ImageIcon getIcon(ImageKey key, int w, int h) {
        boolean isDark = ThemeManager.getInstance().isDarkMode();
        String cacheKey = key.name() + "_" + (isDark ? "dark" : "light") + "_" + w + "x" + h;

        if (cache.containsKey(cacheKey)) {
            return cache.get(cacheKey);
        }

        ImageIcon base = key.getThemedIcon();
        if (base == null) {
            return null;
        }

        Image scaled = base.getImage().getScaledInstance(w, h, Image.SCALE_SMOOTH);
        ImageIcon resized = new ImageIcon(scaled);

        cache.put(cacheKey, resized);
        return resized;
    }
}
