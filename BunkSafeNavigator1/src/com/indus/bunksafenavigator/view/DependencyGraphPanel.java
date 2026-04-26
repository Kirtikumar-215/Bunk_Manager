package com.indus.bunksafenavigator.view;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.JPanel;

import com.indus.bunksafenavigator.util.ThemeUtil;

public class DependencyGraphPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private Map<String, List<String>> graph;

    public DependencyGraphPanel() {
        this.graph = new LinkedHashMap<String, List<String>>();
        setBackground(ThemeUtil.PANEL);
        setPreferredSize(new Dimension(520, 320));
    }

    public void setGraph(Map<String, List<String>> graph) {
        this.graph = graph == null ? new LinkedHashMap<String, List<String>>() : graph;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g2 = (Graphics2D) graphics.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(ThemeUtil.PANEL);
        g2.fillRect(0, 0, getWidth(), getHeight());

        if (graph.isEmpty()) {
            g2.setColor(ThemeUtil.MUTED);
            g2.drawString("Add subject dependencies to visualize the graph.", 18, 28);
            g2.dispose();
            return;
        }

        List<String> subjects = new ArrayList<String>(graph.keySet());
        Map<String, Point> points = new LinkedHashMap<String, Point>();
        int columns = Math.max(2, (int) Math.ceil(Math.sqrt(subjects.size())));
        int rows = (int) Math.ceil(subjects.size() / (double) columns);
        int cellWidth = Math.max(160, getWidth() / columns);
        int cellHeight = Math.max(90, getHeight() / Math.max(1, rows));

        for (int i = 0; i < subjects.size(); i++) {
            int row = i / columns;
            int column = i % columns;
            int x = (column * cellWidth) + (cellWidth / 2);
            int y = (row * cellHeight) + (cellHeight / 2);
            points.put(subjects.get(i), new Point(x, y));
        }

        g2.setStroke(new BasicStroke(2f));
        g2.setColor(ThemeUtil.ACCENT);
        for (Map.Entry<String, List<String>> entry : graph.entrySet()) {
            Point fromPoint = points.get(entry.getKey());
            if (fromPoint == null) {
                continue;
            }
            for (String target : entry.getValue()) {
                Point toPoint = points.get(target);
                if (toPoint != null) {
                    drawArrow(g2, fromPoint, toPoint);
                }
            }
        }

        FontMetrics metrics = g2.getFontMetrics();
        for (String subject : subjects) {
            Point point = points.get(subject);
            int width = 124;
            int height = 42;
            int left = point.x - (width / 2);
            int top = point.y - (height / 2);

            g2.setColor(ThemeUtil.PANEL_ALT);
            g2.fillRoundRect(left, top, width, height, 18, 18);
            g2.setColor(ThemeUtil.BORDER);
            g2.drawRoundRect(left, top, width, height, 18, 18);
            g2.setColor(Color.WHITE);
            int textWidth = metrics.stringWidth(subject);
            g2.drawString(subject, point.x - (textWidth / 2), point.y + 5);
        }

        g2.dispose();
    }

    private void drawArrow(Graphics2D g2, Point from, Point to) {
        int startX = from.x;
        int startY = from.y;
        int endX = to.x;
        int endY = to.y;
        g2.drawLine(startX, startY, endX, endY);

        double angle = Math.atan2(endY - startY, endX - startX);
        int arrowLength = 10;
        int arrowWidth = 5;

        int x1 = (int) (endX - arrowLength * Math.cos(angle - Math.PI / 8));
        int y1 = (int) (endY - arrowLength * Math.sin(angle - Math.PI / 8));
        int x2 = (int) (endX - arrowLength * Math.cos(angle + Math.PI / 8));
        int y2 = (int) (endY - arrowLength * Math.sin(angle + Math.PI / 8));

        g2.drawLine(endX, endY, x1, y1);
        g2.drawLine(endX, endY, x2, y2);
    }
}
