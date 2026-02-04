/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.MainWindows;

import com.mycompany.nihao_labact1.UserInterface.MainWindows.FirstPageInfo.FAQ;
import com.mycompany.nihao_labact1.UserInterface.MainWindows.FirstPageInfo.Feature;
import com.mycompany.nihao_labact1.UserInterface.MainWindows.FirstPageInfo.LearnWindow;
import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageKey;
import com.mycompany.nihao_labact1.Utilities.imageUtil.ImageManager;
import com.mycompany.nihao_labact1.Utilities.Loaders.FontLoader;
import com.mycompany.nihao_labact1.Utilities.Loaders.ImageLoader;
import com.mycompany.nihao_labact1.Utilities.Loaders.TextLoader;
import com.mycompany.nihao_labact1.UserInterface.ThemedComponents.ThemeManager;

import java.awt.*;
import javax.swing.*;
import java.awt.event.*;

/**
 *
 * @author debij
 */
public class FirstPage extends JFrame {

    private CardLayout cardSwitcher;
    private JPanel cardSwitcherPanel;

    public FirstPage() {
        setupFrame();

        JPanel backgroundPanel = setupBackgroundPanel();
        setContentPane(backgroundPanel);

        setVisible(true);
    }

    private void setupFrame() {
        setSize(1200, 750);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        ImageIcon icon = ImageKey.DUI.getIcon();
        setIconImage(icon.getImage());
    }

    private JPanel setupBackgroundPanel() {
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                GradientPaint gradient = new GradientPaint(
                        0, 0, ThemeManager.CREAM,
                        0, getHeight(), ThemeManager.BEIGE
                );

                g2.setPaint(gradient);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        backgroundPanel.setLayout(new BorderLayout());
        backgroundPanel.setBorder(BorderFactory.createEmptyBorder(25, 70, 0, 70));

        backgroundPanel.add(setupHeadPanel(), BorderLayout.NORTH);
        backgroundPanel.add(setupCardSwitcherPanel(), BorderLayout.CENTER);
        return backgroundPanel;
    }

    //Header
    private JPanel setupHeadPanel() {
        JPanel headPanel = new JPanel(new BorderLayout());
        headPanel.setPreferredSize(new Dimension(1200, 80));
        headPanel.setOpaque(false);

        headPanel.add(setupLeftContent(), BorderLayout.WEST);
        headPanel.add(setupCenterContent(), BorderLayout.CENTER);
        headPanel.add(setupRightContent(), BorderLayout.EAST);

        return headPanel;
    }

    //Header Left Side
    private JPanel setupLeftContent() {
        JPanel leftContent = new JPanel(new BorderLayout());
        leftContent.setPreferredSize(new Dimension(300, 80));
        leftContent.setOpaque(false);

        ImageIcon logo = ImageManager.getIcon(ImageKey.NIHAOTRANS, 50, 50);
        JLabel imageLabel = new JLabel(logo);
        imageLabel.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));
        leftContent.add(imageLabel, BorderLayout.WEST);

        JLabel textLabel = new JLabel(" NI HAO");
        textLabel.setFont(FontLoader.getInstance().getFont(28f));
        textLabel.setForeground(Color.BLACK);
        textLabel.setHorizontalAlignment(SwingConstants.LEFT);
        textLabel.setVerticalAlignment(SwingConstants.CENTER);
        leftContent.add(textLabel, BorderLayout.CENTER);

        return leftContent;
    }

    //Header Center
    private JPanel setupCenterContent() {
        JPanel centerWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        centerWrapper.setOpaque(false);

        JPanel centerContent = new JPanel(new GridLayout(1, 3, 0, 0));
        centerContent.setPreferredSize(new Dimension(380, 80));
        centerContent.setOpaque(false);

        JPanel home = createPanel(new Dimension(150, 80), ThemeManager.MINT, "Home",
                () -> cardSwitcher.show(cardSwitcherPanel, "home"));
        JPanel feature = createPanel(new Dimension(150, 80), ThemeManager.MINT, "Feature",
                () -> cardSwitcher.show(cardSwitcherPanel, "feature"));
        JPanel faq = createPanel(new Dimension(150, 80), ThemeManager.MINT, "FAQs",
                () -> cardSwitcher.show(cardSwitcherPanel, "faq"));

        centerContent.add(home);
        centerContent.add(feature);
        centerContent.add(faq);

        centerWrapper.add(centerContent);

        return centerWrapper;
    }

    //Header Right Side
    private JPanel setupRightContent() {
        JPanel rightContent = new JPanel();
        rightContent.setPreferredSize(new Dimension(300, 80));
        rightContent.setOpaque(false);

        return rightContent;
    }

    private JPanel setupCardSwitcherPanel() {
        cardSwitcherPanel = new JPanel();
        cardSwitcher = new CardLayout();
        cardSwitcherPanel.setLayout(cardSwitcher);
        cardSwitcherPanel.setOpaque(false);

        cardSwitcherPanel.add(setupHomeCard(), "home");
        cardSwitcherPanel.add(setupFeatureCard(), "feature");
        cardSwitcherPanel.add(setupFaqCard(), "faq");

        cardSwitcher.show(cardSwitcherPanel, "home");
        return cardSwitcherPanel;
    }

    private JPanel setupHomeCard() {
        JPanel homePanel = new JPanel(new BorderLayout());
        homePanel.setOpaque(false);
        homePanel.add(setupWestPanel(), BorderLayout.WEST);
        homePanel.add(setupEastPanel(), BorderLayout.EAST);
        return homePanel;
    }

    private JPanel setupFeatureCard() {
        JPanel featurePanel = new JPanel(new BorderLayout());
        featurePanel.setOpaque(false);

        JLabel title = new JLabel("Key Features", SwingConstants.CENTER);
        title.setFont(FontLoader.getInstance().getFont(32f));
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));

        JPanel boxContainer = new JPanel();
        boxContainer.setLayout(new BoxLayout(boxContainer, BoxLayout.Y_AXIS));
        boxContainer.setOpaque(false);

        for (Feature f : TextLoader.getInstance().getFeatureList()) {
            boxContainer.add(createBox(f.title, f.description));
            boxContainer.add(Box.createVerticalStrut(10));
        }

        JScrollPane scrollPane = new JScrollPane(boxContainer);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        featurePanel.add(title, BorderLayout.NORTH);
        featurePanel.add(scrollPane, BorderLayout.CENTER);

        return featurePanel;
    }

    private JPanel setupFaqCard() {
        JPanel faqPanel = new JPanel(new BorderLayout());
        faqPanel.setOpaque(false);

        JLabel title = new JLabel("Frequently Asked Questions", SwingConstants.CENTER);
        title.setFont(FontLoader.getInstance().getFont(32f));
        title.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));

        JPanel boxContainer = new JPanel();
        boxContainer.setLayout(new BoxLayout(boxContainer, BoxLayout.Y_AXIS));
        boxContainer.setOpaque(false);

        for (FAQ f : TextLoader.getInstance().getFaqList()) {
            boxContainer.add(createBox(f.question, f.answer));
            boxContainer.add(Box.createVerticalStrut(10));
        }

        JScrollPane scrollPane = new JScrollPane(boxContainer);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);

        faqPanel.add(title, BorderLayout.NORTH);
        faqPanel.add(scrollPane, BorderLayout.CENTER);

        return faqPanel;
    }

    private JPanel setupWestPanel() {
        JPanel westPanel = new JPanel();
        westPanel.setPreferredSize(new Dimension(500, 0));
        westPanel.setOpaque(false);
        westPanel.setLayout(new BoxLayout(westPanel, BoxLayout.Y_AXIS));
        westPanel.setBorder(BorderFactory.createEmptyBorder(60, 0, 0, 0));

        westPanel.add(setupTopPanel());
        westPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        westPanel.add(setupMidPanel());
        westPanel.add(Box.createRigidArea(new Dimension(0, 60)));
        westPanel.add(setupBottomPanel());

        return westPanel;
    }

    private JPanel setupEastPanel() {
        JPanel eastPanel = new JPanel();
        eastPanel.setPreferredSize(new Dimension(500, 0));
        eastPanel.setOpaque(false);
        eastPanel.setLayout(new BorderLayout());
        eastPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 60, 0));

        ImageIcon scaledIcon = ImageManager.getIcon(ImageKey.FRONT, 550, 550);
        JLabel imageLabel = new JLabel(scaledIcon);
        imageLabel.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));

        eastPanel.add(imageLabel, BorderLayout.CENTER);

        return eastPanel;
    }

    private JPanel setupTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.setPreferredSize(new Dimension(500, 200));
        topPanel.setMinimumSize(new Dimension(500, 200));
        topPanel.setMaximumSize(new Dimension(500, 200));

        JTextArea titleText = new JTextArea(TextLoader.getInstance().getWelcomeMessage());// textLoader
        titleText.setFont(FontLoader.getInstance().getFont(42f));
        titleText.setLineWrap(true);
        titleText.setWrapStyleWord(true);
        titleText.setEditable(false);
        titleText.setOpaque(false);
        titleText.setBorder(null);

        topPanel.add(titleText);

        return topPanel;
    }

    private JPanel setupMidPanel() {
        JPanel midPanel = new JPanel(new BorderLayout());
        midPanel.setOpaque(false);
        midPanel.setPreferredSize(new Dimension(500, 105));
        midPanel.setMinimumSize(new Dimension(500, 105));
        midPanel.setMaximumSize(new Dimension(500, 105));
        midPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 50));

        JTextArea subText = new JTextArea(TextLoader.getInstance().getDescriptionText());
        subText.setFont(FontLoader.getInstance().getFont(16f));
        subText.setLineWrap(true);
        subText.setWrapStyleWord(true);
        subText.setEditable(false);
        subText.setOpaque(false);
        subText.setBorder(null);

        midPanel.add(subText);

        return midPanel;
    }

    private JPanel setupBottomPanel() {
        JPanel bottomPanel = new JPanel(new GridLayout(1, 2, 30, 0));
        bottomPanel.setOpaque(false);
        bottomPanel.setPreferredSize(new Dimension(500, 75));
        bottomPanel.setMinimumSize(new Dimension(500, 75));
        bottomPanel.setMaximumSize(new Dimension(500, 75));
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 100));

        JPanel panel1 = createRoundedPanel("Learn More", () -> {
            openLearnWindow();
        });
        JPanel panel2 = createRoundedPanel("Sign Up Now!", () -> {
            openLoginPage();
        });

        bottomPanel.add(panel1);
        bottomPanel.add(panel2);

        return bottomPanel;
    }

    //create methods
    private JPanel createRoundedPanel(String text, Runnable action) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                g2.dispose();
            }

            @Override
            public Dimension getPreferredSize() {
                return new Dimension(200, 60);
            }
        };

        panel.setOpaque(false);
        panel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        panel.setLayout(new BorderLayout());

        JLabel label = new JLabel(text);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setVerticalAlignment(SwingConstants.CENTER);
        label.setForeground(Color.BLACK);
        label.setFont(FontLoader.getInstance().getFont(20f));

        panel.add(label, BorderLayout.CENTER);
        panel.setBackground(ThemeManager.MINT);

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent evt) {
                panel.setBackground(panel.getBackground().darker());
            }

            @Override
            public void mouseExited(MouseEvent evt) {
                panel.setBackground(ThemeManager.MINT);
            }

            @Override
            public void mouseClicked(MouseEvent evt) {
                action.run();
            }
        });

        return panel;
    }

    private JPanel createPanel(Dimension dim, Color col, String text, Runnable action) {
        JPanel panel = new JPanel();
        panel.setPreferredSize(dim);
        panel.setOpaque(false);
        panel.setLayout(new BorderLayout());

        JLabel label = new JLabel(text);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setVerticalAlignment(SwingConstants.CENTER);
        label.setFont(new Font("Quicksand", Font.PLAIN, 28));

        panel.add(label, BorderLayout.CENTER);

        panel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                panel.setOpaque(true);
                panel.setBackground(ThemeManager.BEIGE);
                panel.repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                panel.setOpaque(false);
                panel.repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                action.run();
            }
        });

        return panel;
    }

    private JPanel createBox(String heading, String content) {
        JPanel box = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ThemeManager.BEIGE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                g2.dispose();
            }
        };
        box.setLayout(new BorderLayout());
        box.setOpaque(false);
        box.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        box.setMaximumSize(new Dimension(800, 100));

        JLabel headingLabel = new JLabel(heading);
        headingLabel.setFont(FontLoader.getInstance().getFont(18f));

        JTextArea contentArea = new JTextArea(content);
        contentArea.setFont(FontLoader.getInstance().getFont(14f));
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setEditable(false);
        contentArea.setOpaque(false);

        box.add(headingLabel, BorderLayout.NORTH);
        box.add(contentArea, BorderLayout.CENTER);

        return box;
    }

    //open pop-up windows
    private void openLearnWindow() {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            LearnWindow lw = new LearnWindow();
            lw.setVisible(true);
        });
    }

    private void openLoginPage() {
        dispose();
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                e.printStackTrace();
            }

            LoginPage lp = new LoginPage();
            lp.setVisible(true);
        });
    }
}
