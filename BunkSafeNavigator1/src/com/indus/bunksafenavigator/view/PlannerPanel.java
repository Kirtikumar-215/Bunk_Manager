package com.indus.bunksafenavigator.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import com.indus.bunksafenavigator.controller.AppController;
import com.indus.bunksafenavigator.model.PlannerTask;
import com.indus.bunksafenavigator.model.PriorityLevel;
import com.indus.bunksafenavigator.model.SubjectRecord;
import com.indus.bunksafenavigator.util.ThemeUtil;

public class PlannerPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final DefaultTableModel taskTableModel;
    private final JTable taskTable;
    private final JTextField taskTitleField;
    private final JTextField dueDateField;
    private final JComboBox<PriorityLevel> priorityCombo;
    private final JTextArea riskArea;
    private final JLabel openTasksLabel;
    private final JButton addTaskButton;
    private final JButton completeButton;
    private final JButton deleteButton;

    public PlannerPanel() {
        setLayout(new BorderLayout(16, 16));
        setOpaque(false);

        JPanel taskForm = UiFactory.createSurfacePanel(new GridLayout(2, 4, 10, 10));
        taskTitleField = UiFactory.createTextField(18);
        dueDateField = UiFactory.createTextField(10);
        dueDateField.setText(java.time.LocalDate.now().plusDays(2).toString());
        priorityCombo = new JComboBox<PriorityLevel>(PriorityLevel.values());
        addTaskButton = new JButton("Add Task");
        UiFactory.stylePrimaryButton(addTaskButton);

        taskForm.add(new JLabel("Task Title"));
        taskForm.add(taskTitleField);
        taskForm.add(new JLabel("Due Date (yyyy-MM-dd)"));
        taskForm.add(dueDateField);
        taskForm.add(new JLabel("Priority"));
        taskForm.add(priorityCombo);
        taskForm.add(new JLabel(""));
        taskForm.add(addTaskButton);

        taskTableModel = new DefaultTableModel(new Object[] { "Id", "Task", "Due Date", "Priority", "Status" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        taskTable = new JTable(taskTableModel);
        taskTable.removeColumn(taskTable.getColumnModel().getColumn(0));
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        completeButton = new JButton("Mark Selected Complete");
        deleteButton = new JButton("Delete Selected Task");
        UiFactory.styleSecondaryButton(completeButton);
        UiFactory.styleSecondaryButton(deleteButton);

        JPanel tableActions = new JPanel(new GridLayout(1, 2, 10, 10));
        tableActions.setOpaque(false);
        tableActions.add(completeButton);
        tableActions.add(deleteButton);

        JPanel taskPanel = UiFactory.createSurfacePanel(new BorderLayout(10, 10));
        taskPanel.add(UiFactory.createSectionLabel("Planner Tasks"), BorderLayout.NORTH);
        taskPanel.add(UiFactory.createScrollPane(taskTable), BorderLayout.CENTER);
        taskPanel.add(tableActions, BorderLayout.SOUTH);

        riskArea = new JTextArea();
        riskArea.setEditable(false);
        riskArea.setLineWrap(true);
        riskArea.setWrapStyleWord(true);
        riskArea.setBackground(ThemeUtil.PANEL);
        riskArea.setForeground(ThemeUtil.TEXT);

        openTasksLabel = UiFactory.createStatValueLabel();
        JPanel summaryPanel = UiFactory.createSurfacePanel(new BorderLayout(10, 10));
        summaryPanel.add(UiFactory.createSectionLabel("Priority Snapshot"), BorderLayout.NORTH);
        summaryPanel.add(UiFactory.createScrollPane(riskArea), BorderLayout.CENTER);
        summaryPanel.add(openTasksLabel, BorderLayout.SOUTH);

        add(taskForm, BorderLayout.NORTH);
        add(taskPanel, BorderLayout.CENTER);
        add(summaryPanel, BorderLayout.EAST);
    }

    public void bindController(final AppController controller) {
        addTaskButton.addActionListener(e -> controller.onAddTask(
                taskTitleField.getText(),
                dueDateField.getText(),
                (PriorityLevel) priorityCombo.getSelectedItem()));
        completeButton.addActionListener(e -> controller.onMarkSelectedTaskComplete(getSelectedTaskId()));
        deleteButton.addActionListener(e -> controller.onDeleteSelectedTask(getSelectedTaskId()));
    }

    public void refresh(List<PlannerTask> tasks, List<SubjectRecord> prioritySubjects, long openTasks) {
        taskTableModel.setRowCount(0);
        for (PlannerTask task : tasks) {
            taskTableModel.addRow(new Object[] {
                    task.getId(),
                    task.getTitle(),
                    task.getDueDate().toString(),
                    task.getPriority().getDisplayName(),
                    task.isCompleted() ? "Completed" : "Pending"
            });
        }

        StringBuilder builder = new StringBuilder();
        if (prioritySubjects.isEmpty()) {
            builder.append("No subjects added yet.");
        } else {
            for (SubjectRecord subject : prioritySubjects) {
                double percentage = subject.getTotalClasses() == 0 ? 0.0
                        : (subject.getAttendedClasses() * 100.0) / subject.getTotalClasses();
                builder.append(subject.getPriority().getDisplayName())
                        .append("  |  ")
                        .append(subject.getName())
                        .append("  |  ")
                        .append(String.format("%.1f%%", percentage))
                        .append('\n');
            }
        }
        riskArea.setText(builder.toString());
        openTasksLabel.setText("Open tasks: " + openTasks);
    }

    private String getSelectedTaskId() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow < 0) {
            return null;
        }
        return taskTableModel.getValueAt(selectedRow, 0).toString();
    }
}
