/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.ThemedComponents;

import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageKey;
import com.mycompany.nihao_labact1.Utilities.Loaders.ImageLoader;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import javax.swing.*;
import javax.swing.plaf.basic.BasicToggleButtonUI;

/**
 *
 * @author debij
 */
public class DarkModeToggle extends JPanel {

    private final JToggleButton toggleButton;
    private float knobPosition = 0f;
    private Timer animationTimer;

    private final Image sunIcon;
    private final Image moonIcon;

    public DarkModeToggle() {
        setLayout(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        setOpaque(false);

        sunIcon = ImageKey.TODAY.getDarkIcon().getImage();
        moonIcon = ImageKey.MOON.getIcon().getImage();

        toggleButton = new JToggleButton();
        toggleButton.setPreferredSize(new Dimension(70, 35));
        toggleButton.setFocusPainted(false);
        toggleButton.setBorderPainted(false);
        toggleButton.setContentAreaFilled(false);
        toggleButton.setOpaque(false);

        toggleButton.setUI(new BasicToggleButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int width = c.getWidth();
                int height = c.getHeight();
                boolean selected = ((AbstractButton) c).isSelected();

                Color trackColor = selected ? new Color(90, 90, 90) : new Color(200, 200, 200);
                g2.setColor(trackColor);
                g2.fillRoundRect(0, 0, width, height, height, height);

                int knobSize = height - 6;
                int leftX = 3;
                int rightX = width - knobSize - 3;
                int knobX = (int) (leftX + (rightX - leftX) * knobPosition);

                g2.setColor(Color.WHITE);
                g2.fillOval(knobX, 3, knobSize, knobSize);

                Image iconImage = selected ? moonIcon : sunIcon;
                int iconSize = knobSize - 6;
                int iconX = knobX + (knobSize - iconSize) / 2;
                int iconY = 3 + (knobSize - iconSize) / 2;
                g2.drawImage(iconImage, iconX, iconY, iconSize, iconSize, null);

                g2.dispose();
            }
        });

        toggleButton.addActionListener(e -> startAnimation(toggleButton.isSelected()));

        add(toggleButton);
    }

    private void startAnimation(boolean toDarkMode) {
        if (animationTimer != null && animationTimer.isRunning()) {
            animationTimer.stop();
        }

        animationTimer = new Timer(10, e -> {
            if (toDarkMode) {
                knobPosition += 0.08f;
                if (knobPosition >= 1f) {
                    knobPosition = 1f;
                    ((Timer) e.getSource()).stop();
                    ThemeManager.getInstance().toggleDarkMode();
                }
            } else {
                knobPosition -= 0.08f;
                if (knobPosition <= 0f) {
                    knobPosition = 0f;
                    ((Timer) e.getSource()).stop();
                    ThemeManager.getInstance().toggleDarkMode();
                }
            }
            toggleButton.repaint();
        });
        animationTimer.start();
    }
}
