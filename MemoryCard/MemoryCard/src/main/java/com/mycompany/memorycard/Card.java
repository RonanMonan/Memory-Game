/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.memorycard;

/**
 *
 * @author Shanghai
 */
import java.awt.Color;
import javax.swing.JButton;

public class Card extends JButton {
    private Color color;
    private boolean matched = false;

    public Card(Color color) {
        this.color = color;
        hideColor();
    }

    public Color getColor() {
        return color;
    }

    public boolean isMatched() {
        return matched;
    }

    public void setMatched(boolean value) {
        matched = value;
    }

    public void showColor() {
        setBackground(color);
    }

    public void hideColor() {
        if (!matched) {
            setBackground(Color.LIGHT_GRAY);
        }
    }

    public void reset() {
        matched = false;
        hideColor();
    }
}
