/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.pages.Home.HomePages.MyTasks;
import javax.swing.JCheckBox;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class CustomCheckbox extends JCheckBox {

    private final int SIZE = 25;
    private final int ARC = 8;

    // ✅ Add an optional parameter for default state
    public CustomCheckbox(boolean selected) {
        setOpaque(false);
        setFocusPainted(false);
        setPreferredSize(new Dimension(SIZE, SIZE));
        setSelected(selected); // Default state
    }

    // Keep a no-arg constructor too, default unchecked
    public CustomCheckbox() {
        this(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int y = (getHeight() - SIZE) / 2;

        if (isSelected()) {
            g2.setColor(Color.BLACK);
            g2.fill(new RoundRectangle2D.Double(0, y, SIZE, SIZE, ARC, ARC));
            g2.setColor(Color.WHITE);
            g2.setStroke(new BasicStroke(2.5f));
            g2.drawLine(5, y + 10, SIZE / 2, y + 15);
            g2.drawLine(SIZE / 2, y + 15, SIZE - 5, y + 5);
        } else {
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Double(0, y, SIZE, SIZE, ARC, ARC));
            g2.setColor(Color.BLACK);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Double(0, y, SIZE, SIZE, ARC, ARC));
        }
        g2.dispose();
    }
}
