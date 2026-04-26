package com.indus.bunksafenavigator.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;

import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.WindowConstants;

import com.indus.bunksafenavigator.controller.AppController;
import com.indus.bunksafenavigator.util.ThemeUtil;

public class WelcomeFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final JButton demoButton;
    private final JButton manualButton;

    public WelcomeFrame() {
        super("BunkSafeNavigator");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(780, 500);
        setMinimumSize(new Dimension(720, 460));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(24, 24));
        root.setBackground(ThemeUtil.BACKGROUND);
        root.setBorder(javax.swing.BorderFactory.createEmptyBorder(28, 28, 28, 28));

        JPanel heroPanel = UiFactory.createSurfacePanel(new BorderLayout(12, 12));
        JLabel titleLabel = UiFactory.createTitleLabel("BunkSafeNavigator");
        JLabel subtitleLabel = UiFactory.createSubtitleLabel(
                "A modern Java Swing attendance, planning, and syllabus tracker built with MVC.");
        heroPanel.add(titleLabel, BorderLayout.NORTH);
        heroPanel.add(subtitleLabel, BorderLayout.CENTER);

        JPanel highlights = new JPanel(new GridLayout(1, 3, 14, 14));
        highlights.setOpaque(false);
        highlights.add(createHighlightCard("Dashboard", "Overall attendance, risk summary, and chart previews."));
        highlights.add(createHighlightCard("Attendance", "Safe bunk calculation, prediction, and subject tracking."));
        highlights.add(createHighlightCard("Syllabus", "Tree structure, graph dependencies, and quick search."));

        JPanel actionPanel = UiFactory.createSurfacePanel(new GridLayout(2, 1, 12, 12));
        this.demoButton = new JButton("Use Demo Data");
        this.manualButton = new JButton("Enter Data Manually");
        UiFactory.stylePrimaryButton(demoButton);
        UiFactory.styleSecondaryButton(manualButton);
        actionPanel.add(demoButton);
        actionPanel.add(manualButton);

        JPanel centerPanel = new JPanel(new BorderLayout(18, 18));
        centerPanel.setOpaque(false);
        centerPanel.add(highlights, BorderLayout.CENTER);
        centerPanel.add(actionPanel, BorderLayout.EAST);

        root.add(heroPanel, BorderLayout.NORTH);
        root.add(centerPanel, BorderLayout.CENTER);
        root.add(Box.createVerticalStrut(4), BorderLayout.SOUTH);
        setContentPane(root);
    }

    public void bindController(final AppController controller) {
        demoButton.addActionListener(e -> controller.onUseDemoData());
        manualButton.addActionListener(e -> controller.onEnterManualData());
    }

    private JPanel createHighlightCard(String title, String body) {
        JPanel card = UiFactory.createSurfacePanel(new BorderLayout(8, 8));
        JLabel titleLabel = UiFactory.createSectionLabel(title);
        JTextArea bodyLabel = new JTextArea(body);
        bodyLabel.setEditable(false);
        bodyLabel.setLineWrap(true);
        bodyLabel.setWrapStyleWord(true);
        bodyLabel.setOpaque(false);
        bodyLabel.setForeground(ThemeUtil.MUTED);
        bodyLabel.setBorder(null);
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(bodyLabel, BorderLayout.CENTER);
        return card;
    }
}
