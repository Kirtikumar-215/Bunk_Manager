package com.indus.bunksafenavigator.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;

import com.indus.bunksafenavigator.controller.AppController;
import com.indus.bunksafenavigator.model.BunkStatus;
import com.indus.bunksafenavigator.model.PriorityLevel;
import com.indus.bunksafenavigator.model.SubjectRecord;
import com.indus.bunksafenavigator.service.AttendanceAnalyticsService;
import com.indus.bunksafenavigator.util.ThemeUtil;

public class AttendancePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final DefaultTableModel tableModel;
    private final JTable subjectTable;
    private final JTextField searchField;
    private final JTextField subjectNameField;
    private final JSpinner attendedSpinner;
    private final JSpinner totalSpinner;
    private final JComboBox<PriorityLevel> priorityCombo;
    private final JSpinner futureAttendedSpinner;
    private final JSpinner futureTotalSpinner;
    private final JLabel selectedSubjectLabel;
    private final JLabel safeBunkLabel;
    private final JLabel statusLabel;
    private final JLabel predictionLabel;
    private final JProgressBar attendanceProgressBar;
    private final ChartPanel barChartPanel;
    private final ChartPanel trendChartPanel;
    private final JButton sortAttendanceButton;
    private final JButton sortPriorityButton;
    private final JButton clearFiltersButton;
    private final JButton saveSubjectButton;
    private final JButton deleteSubjectButton;

    private String currentSubjectId;

    public AttendancePanel() {
        setLayout(new BorderLayout(16, 16));
        setOpaque(false);
        this.currentSubjectId = null;

        JPanel toolbar = new JPanel(new BorderLayout(12, 12));
        toolbar.setOpaque(false);
        JPanel searchPanel = UiFactory.createSurfacePanel(new BorderLayout(8, 8));
        searchPanel.add(UiFactory.createSectionLabel("Search Subjects"), BorderLayout.NORTH);
        searchField = UiFactory.createTextField(22);
        searchPanel.add(searchField, BorderLayout.CENTER);

        JPanel sortPanel = UiFactory.createSurfacePanel(new GridLayout(1, 3, 10, 10));
        sortAttendanceButton = new JButton("Sort by Lowest Attendance");
        sortPriorityButton = new JButton("Sort by Priority");
        clearFiltersButton = new JButton("Reset Filters");
        UiFactory.styleSecondaryButton(sortAttendanceButton);
        UiFactory.styleSecondaryButton(sortPriorityButton);
        UiFactory.styleSecondaryButton(clearFiltersButton);
        sortPanel.add(sortAttendanceButton);
        sortPanel.add(sortPriorityButton);
        sortPanel.add(clearFiltersButton);
        toolbar.add(searchPanel, BorderLayout.CENTER);
        toolbar.add(sortPanel, BorderLayout.EAST);

        tableModel = new DefaultTableModel(
                new Object[] { "Id", "Subject", "Attended", "Total", "Attendance %", "Priority", "Safe Bunks", "Status" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        subjectTable = new JTable(tableModel);
        subjectTable.removeColumn(subjectTable.getColumnModel().getColumn(0));
        subjectTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane tableScroll = UiFactory.createScrollPane(subjectTable);

        JPanel detailsPanel = UiFactory.createSurfacePanel(new BorderLayout(12, 12));
        selectedSubjectLabel = UiFactory.createSectionLabel("Select a subject");
        safeBunkLabel = UiFactory.createMutedLabel("Safe bunk limit: --");
        statusLabel = UiFactory.createMutedLabel("Status: --");
        predictionLabel = UiFactory.createMutedLabel("Prediction: --");
        attendanceProgressBar = new JProgressBar(0, 100);
        attendanceProgressBar.setStringPainted(true);
        attendanceProgressBar.setBackground(ThemeUtil.PANEL_ALT);

        JPanel summary = new JPanel(new GridLayout(4, 1, 6, 6));
        summary.setOpaque(false);
        summary.add(selectedSubjectLabel);
        summary.add(safeBunkLabel);
        summary.add(statusLabel);
        summary.add(predictionLabel);

        JPanel predictionPanel = UiFactory.createSurfacePanel(new GridLayout(2, 2, 10, 10));
        predictionPanel.add(new JLabel("Future attended classes"));
        futureAttendedSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 500, 1));
        predictionPanel.add(futureAttendedSpinner);
        predictionPanel.add(new JLabel("Future total classes"));
        futureTotalSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 500, 1));
        predictionPanel.add(futureTotalSpinner);

        JPanel formPanel = UiFactory.createSurfacePanel(new GridLayout(0, 2, 10, 10));
        subjectNameField = UiFactory.createTextField(16);
        attendedSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 500, 1));
        totalSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 500, 1));
        priorityCombo = new JComboBox<PriorityLevel>(PriorityLevel.values());
        saveSubjectButton = new JButton("Save Subject");
        deleteSubjectButton = new JButton("Delete Selected");
        UiFactory.stylePrimaryButton(saveSubjectButton);
        UiFactory.styleSecondaryButton(deleteSubjectButton);

        formPanel.add(new JLabel("Subject Name"));
        formPanel.add(subjectNameField);
        formPanel.add(new JLabel("Attended Classes"));
        formPanel.add(attendedSpinner);
        formPanel.add(new JLabel("Total Classes"));
        formPanel.add(totalSpinner);
        formPanel.add(new JLabel("Priority"));
        formPanel.add(priorityCombo);
        formPanel.add(saveSubjectButton);
        formPanel.add(deleteSubjectButton);

        detailsPanel.add(summary, BorderLayout.NORTH);
        detailsPanel.add(attendanceProgressBar, BorderLayout.CENTER);
        detailsPanel.add(predictionPanel, BorderLayout.SOUTH);

        JPanel rightPanel = new JPanel(new BorderLayout(14, 14));
        rightPanel.setOpaque(false);
        rightPanel.add(detailsPanel, BorderLayout.NORTH);
        rightPanel.add(formPanel, BorderLayout.CENTER);

        ChartPanel barPanel = new ChartPanel(null);
        barPanel.setMouseWheelEnabled(false);
        barPanel.setPopupMenu(null);
        barChartPanel = barPanel;
        ChartPanel linePanel = new ChartPanel(null);
        linePanel.setMouseWheelEnabled(false);
        linePanel.setPopupMenu(null);
        trendChartPanel = linePanel;

        JPanel chartsPanel = new JPanel(new GridLayout(1, 2, 14, 14));
        chartsPanel.setOpaque(false);
        chartsPanel.add(wrapChart("Attendance Percentages", barChartPanel));
        chartsPanel.add(wrapChart("Trend Timeline", trendChartPanel));

        JPanel centerSplit = new JPanel(new GridLayout(1, 2, 14, 14));
        centerSplit.setOpaque(false);
        JPanel tablePanel = UiFactory.createSurfacePanel(new BorderLayout());
        tablePanel.add(UiFactory.createSectionLabel("Subject Register"), BorderLayout.NORTH);
        tablePanel.add(tableScroll, BorderLayout.CENTER);
        centerSplit.add(tablePanel);
        centerSplit.add(rightPanel);

        add(toolbar, BorderLayout.NORTH);
        add(centerSplit, BorderLayout.CENTER);
        add(chartsPanel, BorderLayout.SOUTH);
    }

    public void bindController(final AppController controller) {
        sortAttendanceButton.addActionListener(e -> controller.onSortByAttendance());
        sortPriorityButton.addActionListener(e -> controller.onSortByPriority());
        clearFiltersButton.addActionListener(e -> controller.onClearSubjectFilters());
        saveSubjectButton.addActionListener(e -> controller.onSaveSubject(
                currentSubjectId,
                subjectNameField.getText(),
                ((Number) attendedSpinner.getValue()).intValue(),
                ((Number) totalSpinner.getValue()).intValue(),
                (PriorityLevel) priorityCombo.getSelectedItem()));
        deleteSubjectButton.addActionListener(e -> controller.onDeleteSelectedSubject());

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                controller.onSubjectSearchChanged(searchField.getText());
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                controller.onSubjectSearchChanged(searchField.getText());
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                controller.onSubjectSearchChanged(searchField.getText());
            }
        });

        subjectTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = subjectTable.getSelectedRow();
                if (selectedRow >= 0) {
                    String subjectId = tableModel.getValueAt(selectedRow, 0).toString();
                    controller.onSubjectSelected(subjectId);
                }
            }
        });

        ChangeListener predictionListener = new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                controller.onPredictionChanged(
                        ((Number) futureAttendedSpinner.getValue()).intValue(),
                        ((Number) futureTotalSpinner.getValue()).intValue());
            }
        };
        futureAttendedSpinner.addChangeListener(predictionListener);
        futureTotalSpinner.addChangeListener(predictionListener);
    }

    public void refresh(List<SubjectRecord> subjects, SubjectRecord selectedSubject,
            AttendanceAnalyticsService analyticsService, JFreeChart attendanceChart, JFreeChart trendChart) {
        tableModel.setRowCount(0);
        int selectedRowIndex = -1;
        for (int i = 0; i < subjects.size(); i++) {
            SubjectRecord subject = subjects.get(i);
            double percentage = analyticsService.calculateAttendancePercentage(subject);
            BunkStatus status = analyticsService.determineStatus(percentage);
            tableModel.addRow(new Object[] {
                    subject.getId(),
                    subject.getName(),
                    Integer.valueOf(subject.getAttendedClasses()),
                    Integer.valueOf(subject.getTotalClasses()),
                    String.format("%.1f", percentage),
                    subject.getPriority().getDisplayName(),
                    Integer.valueOf(analyticsService.calculateSafeBunkLimit(subject)),
                    status.getLabel()
            });
            if (selectedSubject != null && subject.getId().equals(selectedSubject.getId())) {
                selectedRowIndex = i;
            }
        }

        barChartPanel.setChart(attendanceChart);
        trendChartPanel.setChart(trendChart);

        if (selectedSubject != null) {
            currentSubjectId = selectedSubject.getId();
            subjectNameField.setText(selectedSubject.getName());
            attendedSpinner.setValue(Integer.valueOf(selectedSubject.getAttendedClasses()));
            totalSpinner.setValue(Integer.valueOf(selectedSubject.getTotalClasses()));
            priorityCombo.setSelectedItem(selectedSubject.getPriority());

            double percentage = analyticsService.calculateAttendancePercentage(selectedSubject);
            BunkStatus status = analyticsService.determineStatus(percentage);
            selectedSubjectLabel.setText(selectedSubject.getName());
            safeBunkLabel.setText("Safe bunk limit: " + analyticsService.calculateSafeBunkLimit(selectedSubject));
            statusLabel.setText("Status: " + status.getLabel());
            statusLabel.setForeground(ThemeUtil.getStatusColor(status));
            attendanceProgressBar.setValue((int) Math.round(percentage));
            attendanceProgressBar.setString(String.format("%.1f%%", percentage));
            attendanceProgressBar.setForeground(ThemeUtil.getStatusColor(status));
        } else {
            currentSubjectId = null;
            subjectNameField.setText("");
            attendedSpinner.setValue(Integer.valueOf(0));
            totalSpinner.setValue(Integer.valueOf(1));
            priorityCombo.setSelectedItem(PriorityLevel.MEDIUM);
            selectedSubjectLabel.setText("Select a subject");
            safeBunkLabel.setText("Safe bunk limit: --");
            statusLabel.setText("Status: --");
            predictionLabel.setText("Prediction: --");
            attendanceProgressBar.setValue(0);
            attendanceProgressBar.setString("0%");
            statusLabel.setForeground(ThemeUtil.MUTED);
        }

        if (selectedRowIndex >= 0 && selectedRowIndex < subjectTable.getRowCount()
                && subjectTable.getSelectedRow() != selectedRowIndex) {
            subjectTable.setRowSelectionInterval(selectedRowIndex, selectedRowIndex);
        }
    }

    public void showPrediction(double percentage, BunkStatus status) {
        predictionLabel.setText(String.format("Prediction: %.1f%%", percentage));
        predictionLabel.setForeground(ThemeUtil.getStatusColor(status));
    }

    public void setSearchText(String text) {
        searchField.setText(text);
    }

    private JPanel wrapChart(String title, ChartPanel panel) {
        JPanel wrapper = UiFactory.createSurfacePanel(new BorderLayout(8, 8));
        wrapper.add(UiFactory.createSectionLabel(title), BorderLayout.NORTH);
        wrapper.add(panel, BorderLayout.CENTER);
        return wrapper;
    }
}
