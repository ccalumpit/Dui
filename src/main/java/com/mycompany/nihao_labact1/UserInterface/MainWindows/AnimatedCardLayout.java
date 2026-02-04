/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.nihao_labact1.UserInterface.MainWindows;

import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Map;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 *
 * @author debij
 */
public class AnimatedCardLayout extends CardLayout {

    private static final int ANIMATION_DURATION = 300;
    private static final int FRAME_COUNT = 20;

    private JPanel parentPanel;
    private Component currentCard;
    private Component nextCard;
    private Timer animationTimer;
    private int currentFrame;
    private boolean animating = false;
    private boolean slideDown = true;

    public AnimatedCardLayout() {
        super();
    }

    public AnimatedCardLayout(int hgap, int vgap) {
        super(hgap, vgap);
    }

    public void setParentPanel(JPanel parent) {
        this.parentPanel = parent;
    }

    @Override
    public void show(Container parent, String name) {
        show(parent, name, null);
    }

    public void show(Container parent, String name, Map<String, Integer> cardOrder) {
        if (parentPanel == null) {
            setParentPanel((JPanel) parent);
        }

        // If already animating, ignore the request
        if (animating) {
            return;
        }

        // If no parent set, use default behavior
        if (parentPanel == null) {
            super.show(parent, name);
            return;
        }

        // Find the current and next cards
        nextCard = null;
        String currentCardName = null;

        for (Component comp : parent.getComponents()) {
            if (comp.isVisible()) {
                currentCard = comp;
                currentCardName = comp.getName();
            }
            if (comp.getName() != null && comp.getName().equals(name)) {
                nextCard = comp;
            }
        }

        // If next card is not found or same as current, use default behavior
        if (nextCard == null || currentCard == nextCard) {
            super.show(parent, name);
            return;
        }

        // Determine animation direction based on card order
        if (cardOrder != null && currentCardName != null && cardOrder.containsKey(currentCardName) && cardOrder.containsKey(name)) {
            int currentOrder = cardOrder.get(currentCardName);
            int nextOrder = cardOrder.get(name);
            slideDown = nextOrder > currentOrder;
        } else {
            slideDown = true;
        }

        startSlideAnimation();
    }

    private void startSlideAnimation() {
        animating = true;
        currentFrame = 0;

        // Make sure both cards are properly sized
        currentCard.setSize(parentPanel.getSize());
        nextCard.setSize(parentPanel.getSize());

        // Set up initial state based on direction
        if (slideDown) {
            // For slide down: next card starts below, current card is at top
            nextCard.setLocation(0, parentPanel.getHeight());
            currentCard.setLocation(0, 0);
        } else {
            // For slide up: next card starts above, current card is at bottom
            nextCard.setLocation(0, -parentPanel.getHeight());
            currentCard.setLocation(0, 0);
        }

        nextCard.setVisible(true);

        // Ensure proper z-ordering
        parentPanel.setComponentZOrder(nextCard, 0);
        parentPanel.setComponentZOrder(currentCard, 1);

        animationTimer = new Timer(ANIMATION_DURATION / FRAME_COUNT, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (currentFrame >= FRAME_COUNT) {
                    finishAnimation();
                    return;
                }

                float progress = (float) currentFrame / FRAME_COUNT;

                // Use linear progression for more predictable movement
                float animationProgress = progress;

                if (slideDown) {
                    // Slide Down: next card slides up from bottom, current card slides up off top
                    int nextCardY = (int) ((1 - animationProgress) * parentPanel.getHeight());
                    int currentCardY = (int) (-animationProgress * parentPanel.getHeight());

                    nextCard.setLocation(0, nextCardY);
                    currentCard.setLocation(0, currentCardY);
                } else {
                    // Slide Up: next card slides down from top, current card slides down off bottom
                    int nextCardY = (int) ((-1 + animationProgress) * parentPanel.getHeight());
                    int currentCardY = (int) (animationProgress * parentPanel.getHeight());

                    nextCard.setLocation(0, nextCardY);
                    currentCard.setLocation(0, currentCardY);
                }

                parentPanel.repaint();
                currentFrame++;
            }
        });

        animationTimer.setRepeats(true);
        animationTimer.start();
    }

    private void finishAnimation() {
        if (animationTimer != null) {
            animationTimer.stop();
        }

        // Final positions
        nextCard.setLocation(0, 0);
        currentCard.setLocation(0, 0);
        currentCard.setVisible(false);

        // Ensure the next card takes the full space
        nextCard.setSize(parentPanel.getSize());
        nextCard.validate();

        animating = false;

        // Clean up
        parentPanel.revalidate();
        parentPanel.repaint();
    }

    // Override other methods to handle animation state
    @Override
    public void first(Container parent) {
        if (!animating) {
            super.first(parent);
        }
    }

    @Override
    public void next(Container parent) {
        if (!animating) {
            super.next(parent);
        }
    }

    @Override
    public void previous(Container parent) {
        if (!animating) {
            super.previous(parent);
        }
    }

    @Override
    public void last(Container parent) {
        if (!animating) {
            super.last(parent);
        }
    }
}
