package com.indus.bunksafenavigator.view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.LayoutManager;

import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import com.formdev.flatlaf.FlatClientProperties;
import com.indus.bunksafenavigator.util.ThemeUtil;

public final class UiFactory {

    private UiFactory() {
    }

    public static JPanel createSurfacePanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setBackground(ThemeUtil.PANEL);
        panel.setBorder(new CompoundBorder(
                new LineBorder(ThemeUtil.BORDER, 1, true),
                new EmptyBorder(16, 16, 16, 16)));
        return panel;
    }

    public static JPanel createPagePanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(18, 18, 18, 18));
        return panel;
    }

    public static JScrollPane createScrollPane(Component component) {
        JScrollPane scrollPane = new JScrollPane(component);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(ThemeUtil.PANEL);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        return scrollPane;
    }

    public static JLabel createTitleLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(ThemeUtil.TEXT);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 24f));
        return label;
    }

    public static JLabel createSubtitleLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(ThemeUtil.MUTED);
        label.setFont(label.getFont().deriveFont(14f));
        return label;
    }

    public static JLabel createSectionLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(ThemeUtil.TEXT);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 16f));
        return label;
    }

    public static JTextField createTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.putClientProperty(FlatClientProperties.STYLE, "arc:14;focusWidth:1;innerFocusWidth:0");
        return field;
    }

    public static void stylePrimaryButton(AbstractButton button) {
        button.putClientProperty(FlatClientProperties.STYLE,
                "arc:18;focusWidth:0;innerFocusWidth:0;font:bold +1;minimumHeight:40");
        button.setBackground(ThemeUtil.ACCENT);
        button.setForeground(Color.WHITE);
    }

    public static void styleSecondaryButton(AbstractButton button) {
        button.putClientProperty(FlatClientProperties.STYLE,
                "arc:18;focusWidth:0;innerFocusWidth:0;font:bold;minimumHeight:38");
        button.setBackground(ThemeUtil.PANEL_ALT);
        button.setForeground(ThemeUtil.TEXT);
    }

    public static void styleSidebarButton(JToggleButton button) {
        button.putClientProperty(FlatClientProperties.STYLE,
                "arc:16;focusWidth:0;innerFocusWidth:0;font:bold +1;minimumHeight:42");
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setIconTextGap(12);
        button.setForeground(ThemeUtil.TEXT);
        button.setBackground(ThemeUtil.PANEL_ALT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
    }

    public static JLabel createStatValueLabel() {
        JLabel label = new JLabel("--");
        label.setForeground(ThemeUtil.TEXT);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 28f));
        return label;
    }

    public static JLabel createMutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(ThemeUtil.MUTED);
        return label;
    }
}
