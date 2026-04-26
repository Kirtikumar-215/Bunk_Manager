package com.indus.bunksafenavigator;

import javax.swing.SwingUtilities;

import com.indus.bunksafenavigator.controller.AppController;
import com.indus.bunksafenavigator.util.ThemeUtil;

public final class BunkSafeNavigatorApp {

    private BunkSafeNavigatorApp() {
    }

    public static void main(String[] args) {
        ThemeUtil.installLookAndFeel();
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new AppController().start();
            }
        });
    }
}
