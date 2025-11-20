/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.memorycard;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import javax.swing.*;

public class MemoryCard extends JFrame {

    private ArrayList<Card> cards;
    private Card selectedCard1 = null;
    private Card selectedCard2 = null;
    private Timer flipBackTimer;
    private JButton startButton;
    private JLabel movesLabel;
    private JLabel messageLabel;
    private int moves = 0;

    public MemoryCard() {
        setTitle("Memory Color Game");
        setSize(700, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(255, 218, 218));

        // --- Menu bar is always present ---
        JMenuBar menuBar = new JMenuBar();
        JMenu menu = new JMenu("Settings");
        JMenuItem startItem = new JMenuItem("Start New Game");
        JMenuItem exitItem = new JMenuItem("Exit");
        startItem.addActionListener(e -> startNewGame());
        exitItem.addActionListener(e -> System.exit(0));
        menu.add(startItem);
        menu.add(exitItem);
        menuBar.add(menu);
        setJMenuBar(menuBar);

        startButton = new JButton("START GAME");
        startButton.setFont(new Font("Courier New", Font.BOLD, 40));
        startButton.setBackground(new Color(255, 139, 148));
        startButton.setForeground(Color.WHITE);
        startButton.setFocusPainted(false);
        startButton.setPreferredSize(new Dimension(300, 150));
        startButton.setBorder(BorderFactory.createLineBorder(Color.WHITE, 5, true));

        Timer glowTimer = new Timer(60, e -> {
            int alpha = startButton.getBorder() instanceof javax.swing.border.LineBorder ?
                        ((javax.swing.border.LineBorder) startButton.getBorder()).getLineColor().getAlpha() : 0;
            boolean increasing = alpha < 120;
            alpha = increasing ? Math.min(alpha + 5, 120) : Math.max(alpha - 5, 20);
            startButton.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, alpha), 10, true));
        });
        glowTimer.start();

        startButton.addActionListener(e -> {
            startButton.setVisible(false);
            getContentPane().remove(startButton);
            glowTimer.stop();
            startGame();
        });

        setLayout(new GridBagLayout());
        add(startButton);
        setVisible(true);
    }

    private void startGame() {
        getContentPane().removeAll();
        moves = 0;

        movesLabel = new JLabel("Moves: 0", SwingConstants.CENTER);
        movesLabel.setForeground(Color.WHITE);
        movesLabel.setFont(new Font("Courier New", Font.BOLD, 20));

        messageLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel.setBackground(new Color(255, 139, 148));
        messageLabel.setFont(new Font("Courier New", Font.BOLD, 25));

        JPanel cardPanel = new JPanel(new GridLayout(4, 4, 5, 5));
        initCards();
        for (Card card : cards) {
            cardPanel.add(card);
            card.hideColor();       
            card.setEnabled(false); 
        }

        setLayout(new BorderLayout());
        add(movesLabel, BorderLayout.NORTH);
        add(cardPanel, BorderLayout.CENTER);
        add(messageLabel, BorderLayout.SOUTH);

        revalidate();
        repaint();

        // Preview: show colors for 4 seconds
        for (Card card : cards) card.showColor();
        Timer previewTimer = new Timer(4000, e -> {
            for (Card card : cards) card.hideColor();
            showMessage("Ready? Start!", 2000);
            for (Card card : cards) card.setEnabled(true); // Enable cards after preview
        });
        previewTimer.setRepeats(false);
        previewTimer.start();

        flipBackTimer = new Timer(1000, e -> {
            if (selectedCard1 != null && selectedCard2 != null) {
                selectedCard1.hideColor();
                selectedCard2.hideColor();
                selectedCard1 = null;
                selectedCard2 = null;
            }
        });
        flipBackTimer.setRepeats(false);
    }

    private void initCards() {
        cards = new ArrayList<>();
        ArrayList<Color> colors = new ArrayList<>();

        colors.add(new Color(255, 179, 186));
        colors.add(new Color(255, 184, 111));
        colors.add(new Color(255, 255, 186));
        colors.add(new Color(186, 255, 201));
        colors.add(new Color(186, 225, 255));
        colors.add(new Color(229, 202, 255));
        colors.add(new Color(104, 196, 175));
        colors.add(new Color(255, 139, 148));

        ArrayList<Color> pairColors = new ArrayList<>(colors);
        colors.addAll(pairColors);
        Collections.shuffle(colors);

        for (Color color : colors) {
            Card card = new Card(color);
            card.addActionListener(e -> cardClicked(card));
            cards.add(card);
        }
    }

    private void cardClicked(Card card) {
        if (flipBackTimer.isRunning() || card.isMatched()) return;

        if (selectedCard1 == null) {
            selectedCard1 = card;
            card.showColor();
        } else if (selectedCard2 == null && card != selectedCard1) {
            selectedCard2 = card;
            card.showColor();
            moves++;
            movesLabel.setText("Moves: " + moves);

            if (selectedCard1.getColor().equals(selectedCard2.getColor())) {
                selectedCard1.setMatched(true);
                selectedCard2.setMatched(true);
                selectedCard1 = null;
                selectedCard2 = null;
                showMessage("Match Found!", 1500);

                if (isGameWon()) {
                    showMessage("Congratulations! You Won in " + moves + " moves!", 3000);
                }
            } else {
                showMessage("Try again!", 1500);
                flipBackTimer.start();
            }
        }
    }

    private void showMessage(String text, int durationMs) {
        messageLabel.setText(text);
        Timer t = new Timer(durationMs, e -> messageLabel.setText(""));
        t.setRepeats(false);
        t.start();
    }

    private boolean isGameWon() {
        for (Card c : cards) {
            if (!c.isMatched()) return false;
        }
        return true;
    }

    private void startNewGame() {
        Collections.shuffle(cards);
        for (Card c : cards) c.reset();
        selectedCard1 = null;
        selectedCard2 = null;
        moves = 0;
        movesLabel.setText("Moves: 0");
        messageLabel.setText("");

        getContentPane().removeAll();
        JPanel cardPanel = new JPanel(new GridLayout(4, 4, 5, 5));
        for (Card c : cards) {
            cardPanel.add(c);
            c.hideColor();
            c.setEnabled(false);
        }

        setLayout(new BorderLayout());
        add(movesLabel, BorderLayout.NORTH);
        add(cardPanel, BorderLayout.CENTER);
        add(messageLabel, BorderLayout.SOUTH);

        revalidate();
        repaint();

        // Preview
        for (Card card : cards) card.showColor();
        Timer previewTimer = new Timer(4000, e -> {
            for (Card card : cards) card.hideColor();
            showMessage("Ready? Start!", 2000);
            for (Card card : cards) card.setEnabled(true);
        });
        previewTimer.setRepeats(false);
        previewTimer.start();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MemoryCard::new);
    }
}
