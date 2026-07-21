package com.company.util;

import java.awt.Color;
import java.awt.Font;
import java.awt.Dimension; // Pastikan ini ada
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel; // Pastikan ini ada
import javax.swing.JTextField; // Pastikan ini ada
import javax.swing.border.Border; // Pastikan ini ada
import javax.swing.border.CompoundBorder; // Pastikan ini ada
import javax.swing.border.EmptyBorder; // Pastikan ini ada
import javax.swing.border.LineBorder; // Pastikan ini ada
import javax.swing.plaf.basic.BasicComboBoxUI; // Pastikan ini ada

public class StyleUtil {

    // --- Font Definitions ---
    public static final Font HEADING_FONT = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font SUBHEADING_FONT = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BOLD_FONT = new Font("Segoe UI", Font.BOLD, 14); // Anda ingin tetap menggunakan ini

    // --- Color Palette ---
    public static final Color PRIMARY_COLOR = new Color(0, 123, 255);
    public static final Color SECONDARY_COLOR = new Color(108, 117, 125);
    public static final Color SUCCESS_COLOR = new Color(40, 167, 69);
    public static final Color DANGER_COLOR = new Color(220, 53, 69);
    public static final Color WARNING_COLOR = new Color(255, 193, 7);
    public static final Color INFO_COLOR = new Color(23, 162, 184);

    public static final Color BACKGROUND_LIGHT = new Color(245, 245, 245); // Untuk latar belakang terang
    public static final Color DARK_COLOR = new Color(33, 37, 41);          // Anda ingin ini sebagai warna gelap utama
    public static final Color TEXT_DARK = new Color(50, 50, 50);            // Untuk teks gelap
    public static final Color TEXT_LIGHT = Color.WHITE;                     // Untuk teks terang
    public static final Color BORDER_DEFAULT_COLOR = new Color(180, 180, 180);

    // --- Borders ---
    public static final Border PADDING_BORDER = BorderFactory.createEmptyBorder(10, 10, 10, 10);

    public static Border createRoundedBorder(Color color) {
        LineBorder lineBorder = new LineBorder(color, 1, true);
        EmptyBorder padding = new EmptyBorder(8, 10, 8, 10);
        return new CompoundBorder(lineBorder, padding);
    }
    
    public static Border createDefaultRoundedBorder() {
        return createRoundedBorder(BORDER_DEFAULT_COLOR);
    }

    // --- Utility Methods for Styling Components ---

    public static void styleComponent(JComponent component) {
        component.setFont(BODY_FONT);
        component.setForeground(TEXT_DARK);
    }
    
    public static void styleTextField(JTextField field) {
        field.setFont(BODY_FONT);
        field.setPreferredSize(new Dimension(300, 35));
        field.setBorder(createDefaultRoundedBorder());
        field.setBackground(Color.WHITE);
        field.setForeground(TEXT_DARK);
    }

    public static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(BODY_FONT);
        combo.setPreferredSize(new Dimension(300, 35));
        combo.setBackground(Color.WHITE);
        combo.setForeground(TEXT_DARK);
        combo.setBorder(createDefaultRoundedBorder());

        combo.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton button = super.createArrowButton();
                button.setBackground(BACKGROUND_LIGHT); // Menggunakan BACKGROUND_LIGHT
                button.setBorder(new EmptyBorder(0, 0, 0, 0));
                return button;
            }
        });
    }

    public static void styleButton(JButton button, Color bgColor, Color textColor) {
        button.setBackground(bgColor);
        button.setForeground(textColor);
        button.setFont(BOLD_FONT); // Tetap menggunakan BOLD_FONT seperti yang Anda inginkan
        button.setPreferredSize(new Dimension(120, 38));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        Color hoverColor = new Color(
            Math.max(0, bgColor.getRed() - 20),
            Math.max(0, bgColor.getGreen() - 20),
            Math.max(0, bgColor.getBlue() - 20)
        );
        addHoverEffect(button, bgColor, hoverColor);
    }
    
    public static void stylePrimaryButton(JButton button) {
        styleButton(button, PRIMARY_COLOR, TEXT_LIGHT);
    }
    
    public static void styleSecondaryButton(JButton button) {
        styleButton(button, SECONDARY_COLOR, TEXT_LIGHT);
    }
    
    public static void styleSuccessButton(JButton button) {
        styleButton(button, SUCCESS_COLOR, TEXT_LIGHT);
    }
    
    public static void styleDangerButton(JButton button) {
        styleButton(button, DANGER_COLOR, TEXT_LIGHT);
    }
    
    private static void addHoverEffect(JButton button, Color normalColor, Color hoverColor) {
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(normalColor);
            }
        });
    }
}