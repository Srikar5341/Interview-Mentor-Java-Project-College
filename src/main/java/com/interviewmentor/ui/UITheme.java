package com.interviewmentor.ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

/**
 * Centralized Earthy Vintage styling utilities and color palette for Interview Mentor.
 *
 * Official Palette:
 * - Warm Ivory:    #F5EFE3
 * - Olive Green:   #4F5B2A
 * - Muted Mustard: #B8892D
 * - Sand Beige:    #D8C9A8
 */
public class UITheme {

    // --- Official Colour Palette ---
    public static final Color WARM_IVORY    = new Color(0xF5, 0xEF, 0xE3); // #F5EFE3
    public static final Color OLIVE_GREEN   = new Color(0x4F, 0x5B, 0x2A); // #4F5B2A
    public static final Color MUTED_MUSTARD = new Color(0xB8, 0x89, 0x2D); // #B8892D
    public static final Color SAND_BEIGE    = new Color(0xD8, 0xC9, 0xA8); // #D8C9A8

    // --- Semantic Color Mappings ---
    public static final Color BG_LIGHT        = WARM_IVORY;                  // Main warm ivory background
    public static final Color CARD_BG         = new Color(0xFD, 0xFB, 0xF7); // Soft ivory/white card surface
    public static final Color CARD_BEIGE_BG   = new Color(0xEB, 0xE2, 0xD0); // Sand beige panel surface
    public static final Color PRIMARY         = OLIVE_GREEN;                 // Olive green headers & primary actions
    public static final Color PRIMARY_HOVER   = new Color(0x3E, 0x48, 0x20); // Darker olive hover
    public static final Color PRIMARY_DARK    = OLIVE_GREEN;                 // #4F5B2A
    public static final Color ACCENT          = MUTED_MUSTARD;               // Muted mustard highlights
    public static final Color ACCENT_HOVER    = new Color(0x9E, 0x75, 0x25); // Darker mustard
    public static final Color ACCENT_BG       = new Color(0xF7, 0xF1, 0xE3); // Soft mustard tint
    public static final Color BORDER_COLOR    = SAND_BEIGE;                  // Sand beige borders
    public static final Color BORDER_SUBTLE   = new Color(0xE3, 0xD7, 0xBF); // Slightly lighter sand beige

    // Semantic States (Earthy & Restrained)
    public static final Color SUCCESS         = OLIVE_GREEN;                 // Olive green for correct/positive
    public static final Color SUCCESS_BG      = new Color(0xEA, 0xEF, 0xDC); // Soft sage/olive tint
    public static final Color DANGER          = new Color(0xA8, 0x43, 0x38); // Restrained terracotta red
    public static final Color DANGER_BG       = new Color(0xF8, 0xEA, 0xE8); // Soft terracotta tint
    public static final Color WARNING         = MUTED_MUSTARD;               // Muted mustard warning
    public static final Color WARNING_BG      = new Color(0xFA, 0xF3, 0xE5); // Soft mustard tint

    // Typography Colors (High contrast, readable earthy tones)
    public static final Color TEXT_PRIMARY    = new Color(0x27, 0x2B, 0x1E); // Deep earthy charcoal
    public static final Color TEXT_MUTED      = new Color(0x6E, 0x70, 0x60); // Earthy olive-gray
    public static final Color TEXT_LIGHT      = WARM_IVORY;                  // Warm ivory text on dark headers

    // Typography Fonts
    public static final Font FONT_TITLE       = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_HEADER      = new Font("Segoe UI", Font.BOLD, 17);
    public static final Font FONT_SUBHEADER   = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY        = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD   = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL       = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_STAT_NUMBER = new Font("Segoe UI", Font.BOLD, 26);

    /**
     * Creates a styled primary action button in Olive Green with Warm Ivory text.
     */
    public static JButton createPrimaryButton(String text) {
        JButton button = new JButton(text);
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        button.setFont(FONT_BODY_BOLD);
        button.setForeground(WARM_IVORY);
        button.setBackground(PRIMARY);
        button.setFocusPainted(false);
        button.setBorder(new CompoundBorder(
                new LineBorder(PRIMARY_HOVER, 1, true),
                new EmptyBorder(10, 20, 10, 20)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) button.setBackground(PRIMARY_HOVER);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) button.setBackground(PRIMARY);
            }
        });
        return button;
    }

    /**
     * Creates a secondary button with Sand Beige border on Warm Ivory / Card background.
     */
    public static JButton createSecondaryButton(String text) {
        JButton button = new JButton(text);
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        button.setFont(FONT_BODY_BOLD);
        button.setForeground(TEXT_PRIMARY);
        button.setBackground(CARD_BG);
        button.setFocusPainted(false);
        button.setBorder(new CompoundBorder(
                new LineBorder(SAND_BEIGE, 1, true),
                new EmptyBorder(8, 16, 8, 16)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(CARD_BEIGE_BG);
                    button.setBorder(new CompoundBorder(
                            new LineBorder(MUTED_MUSTARD, 1, true),
                            new EmptyBorder(8, 16, 8, 16)
                    ));
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) {
                    button.setBackground(CARD_BG);
                    button.setBorder(new CompoundBorder(
                            new LineBorder(SAND_BEIGE, 1, true),
                            new EmptyBorder(8, 16, 8, 16)
                    ));
                }
            }
        });
        return button;
    }

    /**
     * Creates an accent button in Muted Mustard with Warm Ivory text.
     */
    public static JButton createAccentButton(String text) {
        JButton button = new JButton(text);
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        button.setFont(FONT_BODY_BOLD);
        button.setForeground(WARM_IVORY);
        button.setBackground(MUTED_MUSTARD);
        button.setFocusPainted(false);
        button.setBorder(new CompoundBorder(
                new LineBorder(ACCENT_HOVER, 1, true),
                new EmptyBorder(10, 20, 10, 20)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) button.setBackground(ACCENT_HOVER);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (button.isEnabled()) button.setBackground(MUTED_MUSTARD);
            }
        });
        return button;
    }

    /**
     * Creates a card panel with standard padding and sand beige border.
     */
    public static JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BG);
        panel.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(18, 20, 18, 20)
        ));
        return panel;
    }

    /**
     * Creates a card panel with Sand Beige surface.
     */
    public static JPanel createBeigeCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(CARD_BEIGE_BG);
        panel.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(18, 20, 18, 20)
        ));
        return panel;
    }

    /**
     * Standard compound border with border color and padding.
     */
    public static Border createCardBorder(int top, int left, int bottom, int right) {
        return new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(top, left, bottom, right)
        );
    }
}
