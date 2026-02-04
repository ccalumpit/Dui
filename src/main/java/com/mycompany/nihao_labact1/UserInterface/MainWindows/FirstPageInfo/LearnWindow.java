/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.MainWindows.FirstPageInfo;

import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemeManager;
import com.mycompany.nihao_labact1.Utilities.Loaders.FontLoader;
import com.mycompany.nihao_labact1.Utilities.Loaders.ImageLoader;
import com.mycompany.nihao_labact1.Utilities.Loaders.TextLoader;
import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageKey;
import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.RoundRectangle2D;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

/**
 *
 * @author pc1
 */
public class LearnWindow extends JFrame {

    public LearnWindow() {
        setupFrame();
        add(setupTitleBar(), BorderLayout.NORTH);
        add(setupOuterPanel(), BorderLayout.CENTER);
        setVisible(true);
    }

    private void setupFrame() {
        setSize(500, 300);
        setUndecorated(true);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setShape(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 30, 30));

        ImageIcon icon = ImageLoader.getInstance().getImage(3); // reuse your app icon
        setIconImage(icon.getImage());
        setLayout(new BorderLayout());
    }

    private JPanel setupTitleBar() {
        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setBackground(ThemeManager.CORAL);
        titleBar.setPreferredSize(new Dimension(getWidth(), 35));

        JLabel title = new JLabel("  Learn More", SwingConstants.LEFT);
        title.setForeground(Color.WHITE);
        title.setFont(FontLoader.getInstance().getFont(24f));

        JButton closeBtn = createTitleBarButton(ImageKey.EXIT, 35, () -> dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));
        buttonPanel.setOpaque(false);
        buttonPanel.add(closeBtn);

        titleBar.add(title, BorderLayout.WEST);
        titleBar.add(buttonPanel, BorderLayout.EAST);

        final Point clickPoint = new Point();
        titleBar.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                clickPoint.x = e.getX();
                clickPoint.y = e.getY();
            }
        });
        titleBar.addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                Point p = getLocation();
                setLocation(p.x + e.getX() - clickPoint.x, p.y + e.getY() - clickPoint.y);
            }
        });
        return titleBar;
    }

    private JPanel setupOuterPanel() {
        JPanel outerPanel = new JPanel();
        outerPanel.setBackground(ThemeManager.BEIGE);
        outerPanel.setLayout(new BoxLayout(outerPanel, BoxLayout.Y_AXIS));
        outerPanel.add(Box.createVerticalGlue());
        outerPanel.add(setupMainPanel());
        outerPanel.add(Box.createVerticalGlue());
        return outerPanel;
    }

    private JPanel setupMainPanel() {
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(ThemeManager.BEIGE);
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("ABOUT DUI", SwingConstants.CENTER);
        titleLabel.setFont(FontLoader.getInstance().getFont(24f));
        titleLabel.setForeground(ThemeManager.CORAL);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextArea infoArea = new JTextArea(TextLoader.getInstance().getLearnMoreText());
        infoArea.setFont(FontLoader.getInstance().getFont(16f));
        infoArea.setLineWrap(true);
        infoArea.setWrapStyleWord(true);
        infoArea.setEditable(false);
        infoArea.setOpaque(false);
        infoArea.setAlignmentX(Component.CENTER_ALIGNMENT);
        infoArea.setMaximumSize(new Dimension(420, 150));

        mainPanel.add(titleLabel);
        mainPanel.add(Box.createVerticalStrut(15));
        mainPanel.add(infoArea);

        return mainPanel;
    }

    private JButton createTitleBarButton(ImageKey key, int size, Runnable action) {
        ImageIcon scaledIcon = ImageManager.getIcon(key, size, size);

        JButton button = new JButton(scaledIcon);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setContentAreaFilled(false);
        button.setOpaque(false);
        button.setPreferredSize(new Dimension(30, 30));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setContentAreaFilled(true);
                button.setOpaque(true);
                button.setBackground(ThemeManager.MINT);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setContentAreaFilled(false);
                button.setOpaque(false);
            }
        });
        button.addActionListener(e -> action.run());
        return button;
    }
}
