package com.indus.bunksafenavigator.util;

import java.awt.Color;
import java.awt.Font;

import javax.swing.UIManager;

import com.formdev.flatlaf.FlatDarkLaf;
import com.indus.bunksafenavigator.model.BunkStatus;

public final class ThemeUtil {

    public static final Color BACKGROUND = new Color(20, 24, 31);
    public static final Color PANEL = new Color(31, 37, 48);
    public static final Color PANEL_ALT = new Color(40, 47, 61);
    public static final Color BORDER = new Color(68, 79, 97);
    public static final Color ACCENT = new Color(74, 144, 226);
    public static final Color TEXT = new Color(236, 239, 244);
    public static final Color MUTED = new Color(167, 176, 190);
    public static final Color SUCCESS = new Color(88, 204, 132);
    public static final Color WARNING = new Color(243, 181, 72);
    public static final Color DANGER = new Color(222, 92, 92);

    private ThemeUtil() {
    }

    public static void installLookAndFeel() {
        FlatDarkLaf.setup();
        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 14));
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("Button.arc", 18);
        UIManager.put("Component.arc", 16);
        UIManager.put("TextComponent.arc", 14);
        UIManager.put("ProgressBar.arc", 16);
        UIManager.put("Table.showHorizontalLines", Boolean.TRUE);
        UIManager.put("Table.showVerticalLines", Boolean.FALSE);
        UIManager.put("Table.intercellSpacing", new java.awt.Dimension(0, 1));
        UIManager.put("TabbedPane.tabInsets", new javax.swing.plaf.InsetsUIResource(10, 16, 10, 16));
    }

    public static Color getStatusColor(BunkStatus status) {
        if (status == BunkStatus.SAFE) {
            return SUCCESS;
        }
        if (status == BunkStatus.WARNING) {
            return WARNING;
        }
        return DANGER;
    }
}
