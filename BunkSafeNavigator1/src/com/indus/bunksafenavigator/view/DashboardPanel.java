package com.indus.bunksafenavigator.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JProgressBar;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;

import com.indus.bunksafenavigator.model.BunkStatus;
import com.indus.bunksafenavigator.model.PlannerTask;
import com.indus.bunksafenavigator.util.ThemeUtil;

public class DashboardPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JLabel overallAttendanceValue;
    private final JLabel riskValue;
    private final JLabel safeBufferValue;
    private final JLabel openTasksValue;
    private final JProgressBar attendanceProgress;
    private final DefaultListModel<String> taskListModel;
    private final ChartPanel attendanceChartPanel;
    private final ChartPanel trendChartPanel;

    public DashboardPanel() {
        setLayout(new BorderLayout(16, 16));
        setOpaque(false);

        attendanceProgress = createAttendanceProgressBar();

        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 14, 14));
        statsGrid.setOpaque(false);

        overallAttendanceValue = UiFactory.createStatValueLabel();
        riskValue = UiFactory.createStatValueLabel();
        safeBufferValue = UiFactory.createStatValueLabel();
        openTasksValue = UiFactory.createStatValueLabel();

        statsGrid.add(createStatCard("Overall Attendance", overallAttendanceValue, attendanceProgress));
        statsGrid.add(createStatCard("Risk Indicator", riskValue));
        statsGrid.add(createStatCard("Safe Bunk Buffer", safeBufferValue));
        statsGrid.add(createStatCard("Open Tasks", openTasksValue));

        ChartPanel barPanel = new ChartPanel(null);
        barPanel.setMouseWheelEnabled(false);
        barPanel.setDomainZoomable(false);
        barPanel.setRangeZoomable(false);
        barPanel.setPopupMenu(null);
        attendanceChartPanel = barPanel;

        ChartPanel linePanel = new ChartPanel(null);
        linePanel.setMouseWheelEnabled(false);
        linePanel.setDomainZoomable(false);
        linePanel.setRangeZoomable(false);
        linePanel.setPopupMenu(null);
        trendChartPanel = linePanel;

        JPanel charts = new JPanel(new GridLayout(1, 2, 14, 14));
        charts.setOpaque(false);
        charts.add(wrapChart("Attendance Overview", attendanceChartPanel));
        charts.add(wrapChart("Trend Preview", trendChartPanel));

        taskListModel = new DefaultListModel<String>();
        JList<String> taskList = new JList<String>(taskListModel);
        taskList.setBackground(ThemeUtil.PANEL);
        taskList.setForeground(ThemeUtil.TEXT);

        JPanel bottom = UiFactory.createSurfacePanel(new BorderLayout(8, 8));
        bottom.add(UiFactory.createSectionLabel("Upcoming Tasks"), BorderLayout.NORTH);
        bottom.add(UiFactory.createScrollPane(taskList), BorderLayout.CENTER);

        add(statsGrid, BorderLayout.NORTH);
        add(charts, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    public void refresh(double overallAttendance, BunkStatus status, int safeBuffer, long openTasks,
            List<PlannerTask> upcomingTasks, JFreeChart attendanceChart, JFreeChart trendChart) {
        overallAttendanceValue.setText(String.format("%.1f%%", overallAttendance));
        riskValue.setText(status.getLabel());
        riskValue.setForeground(ThemeUtil.getStatusColor(status));
        safeBufferValue.setText(String.valueOf(safeBuffer));
        openTasksValue.setText(String.valueOf(openTasks));

        attendanceProgress.setValue((int) Math.round(overallAttendance));
        attendanceProgress.setString(String.format("%.1f%%", overallAttendance));
        attendanceProgress.setForeground(ThemeUtil.getStatusColor(status));

        attendanceChartPanel.setChart(attendanceChart);
        trendChartPanel.setChart(trendChart);

        taskListModel.clear();
        if (upcomingTasks.isEmpty()) {
            taskListModel.addElement("No upcoming tasks yet.");
        } else {
            for (PlannerTask task : upcomingTasks) {
                taskListModel.addElement(task.getDueDate() + "  |  " + task.getTitle()
                        + "  |  " + task.getPriority().getDisplayName());
            }
        }
    }

    private JPanel createStatCard(String title, JLabel valueLabel) {
        return createStatCard(title, valueLabel, null);
    }

    private JPanel createStatCard(String title, JLabel valueLabel, JProgressBar footerBar) {
        JPanel card = UiFactory.createSurfacePanel(new BorderLayout(6, 6));
        card.add(UiFactory.createMutedLabel(title), BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        if (footerBar != null) {
            card.add(footerBar, BorderLayout.SOUTH);
        }
        return card;
    }

    private JProgressBar createAttendanceProgressBar() {
        JProgressBar progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressBar.setValue(0);
        progressBar.setString("0%");
        progressBar.setBackground(ThemeUtil.PANEL_ALT);
        return progressBar;
    }

    private JPanel wrapChart(String title, ChartPanel chartPanel) {
        JPanel wrapper = UiFactory.createSurfacePanel(new BorderLayout(10, 10));
        JLabel titleLabel = UiFactory.createSectionLabel(title);
        titleLabel.setForeground(Color.WHITE);
        wrapper.add(titleLabel, BorderLayout.NORTH);
        wrapper.add(chartPanel, BorderLayout.CENTER);
        return wrapper;
    }
}
