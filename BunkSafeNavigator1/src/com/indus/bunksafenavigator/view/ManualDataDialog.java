package com.indus.bunksafenavigator.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import com.indus.bunksafenavigator.model.PriorityLevel;
import com.indus.bunksafenavigator.model.SubjectRecord;
import com.indus.bunksafenavigator.util.DialogUtils;
import com.indus.bunksafenavigator.util.ThemeUtil;

public class ManualDataDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final DefaultTableModel tableModel;
    private final JTable subjectTable;
    private final JTextField subjectNameField;
    private final JSpinner attendedSpinner;
    private final JSpinner totalSpinner;
    private final JComboBox<PriorityLevel> priorityCombo;
    private final JButton addOrUpdateButton;

    private final List<SubjectRecord> subjects;
    private boolean confirmed;
    private String editingSubjectId;

    public ManualDataDialog(java.awt.Window owner) {
        super(owner, "Manual Data Entry", ModalityType.APPLICATION_MODAL);
        this.subjects = new ArrayList<SubjectRecord>();
        this.confirmed = false;
        this.editingSubjectId = null;

        setSize(760, 520);
        setMinimumSize(new Dimension(720, 480));
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(16, 16));
        root.setBackground(ThemeUtil.BACKGROUND);
        root.setBorder(javax.swing.BorderFactory.createEmptyBorder(18, 18, 18, 18));

        JPanel header = UiFactory.createSurfacePanel(new BorderLayout(6, 6));
        header.add(UiFactory.createTitleLabel("Enter Subjects Manually"), BorderLayout.NORTH);
        header.add(UiFactory.createSubtitleLabel(
                "Create starting attendance records here. Tasks, topics, and dependencies can be refined inside the main application."),
                BorderLayout.CENTER);

        tableModel = new DefaultTableModel(new Object[] { "Id", "Subject", "Attended", "Total", "Priority" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        subjectTable = new JTable(tableModel);
        subjectTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        subjectTable.removeColumn(subjectTable.getColumnModel().getColumn(0));
        subjectTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelection();
            }
        });

        JScrollPane tableScroll = UiFactory.createScrollPane(subjectTable);
        tableScroll.setPreferredSize(new Dimension(420, 280));

        JPanel formPanel = UiFactory.createSurfacePanel(new GridLayout(0, 2, 10, 10));
        subjectNameField = UiFactory.createTextField(18);
        attendedSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 500, 1));
        totalSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 500, 1));
        priorityCombo = new JComboBox<PriorityLevel>(PriorityLevel.values());
        addOrUpdateButton = new JButton("Add Subject");
        JButton clearButton = new JButton("Clear Form");
        JButton removeButton = new JButton("Remove Selected");
        JButton continueButton = new JButton("Continue");
        JButton cancelButton = new JButton("Cancel");

        UiFactory.stylePrimaryButton(addOrUpdateButton);
        UiFactory.styleSecondaryButton(clearButton);
        UiFactory.styleSecondaryButton(removeButton);
        UiFactory.stylePrimaryButton(continueButton);
        UiFactory.styleSecondaryButton(cancelButton);

        formPanel.add(new JLabel("Subject Name"));
        formPanel.add(subjectNameField);
        formPanel.add(new JLabel("Attended Classes"));
        formPanel.add(attendedSpinner);
        formPanel.add(new JLabel("Total Classes"));
        formPanel.add(totalSpinner);
        formPanel.add(new JLabel("Priority"));
        formPanel.add(priorityCombo);

        JPanel formButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        formButtons.setOpaque(false);
        formButtons.add(addOrUpdateButton);
        formButtons.add(clearButton);
        formButtons.add(removeButton);

        JPanel rightPanel = new JPanel(new BorderLayout(12, 12));
        rightPanel.setOpaque(false);
        rightPanel.add(formPanel, BorderLayout.NORTH);
        rightPanel.add(formButtons, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        actions.add(cancelButton);
        actions.add(continueButton);

        root.add(header, BorderLayout.NORTH);
        root.add(tableScroll, BorderLayout.CENTER);
        root.add(rightPanel, BorderLayout.EAST);
        root.add(actions, BorderLayout.SOUTH);
        setContentPane(root);

        addOrUpdateButton.addActionListener(e -> saveSubjectFromForm());
        clearButton.addActionListener(e -> clearForm());
        removeButton.addActionListener(e -> removeSelectedSubject());
        continueButton.addActionListener(e -> {
            confirmed = true;
            setVisible(false);
        });
        cancelButton.addActionListener(e -> {
            confirmed = false;
            setVisible(false);
        });
    }

    public void setSubjects(List<SubjectRecord> initialSubjects) {
        subjects.clear();
        if (initialSubjects != null) {
            for (SubjectRecord subject : initialSubjects) {
                subjects.add(subject.copy());
            }
        }
        refreshTable();
        clearForm();
    }

    public List<SubjectRecord> getSubjects() {
        List<SubjectRecord> copies = new ArrayList<SubjectRecord>();
        for (SubjectRecord subject : subjects) {
            copies.add(subject.copy());
        }
        return copies;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    private void saveSubjectFromForm() {
        String name = subjectNameField.getText() == null ? "" : subjectNameField.getText().trim();
        int attended = ((Number) attendedSpinner.getValue()).intValue();
        int total = ((Number) totalSpinner.getValue()).intValue();

        if (name.isEmpty()) {
            DialogUtils.showError(this, "Subject name is required.");
            return;
        }
        if (attended < 0 || total <= 0 || attended > total) {
            DialogUtils.showError(this, "Attendance values must satisfy 0 <= attended <= total.");
            return;
        }
        if (isDuplicateSubjectName(name)) {
            DialogUtils.showError(this, "A subject with that name already exists.");
            return;
        }

        if (editingSubjectId == null) {
            subjects.add(new SubjectRecord(name, attended, total, (PriorityLevel) priorityCombo.getSelectedItem()));
        } else {
            for (SubjectRecord subject : subjects) {
                if (editingSubjectId.equals(subject.getId())) {
                    subject.setName(name);
                    subject.setAttendedClasses(attended);
                    subject.setTotalClasses(total);
                    subject.setPriority((PriorityLevel) priorityCombo.getSelectedItem());
                    subject.syncSnapshot(java.time.LocalDate.now());
                }
            }
        }

        refreshTable();
        clearForm();
    }

    private void populateFormFromSelection() {
        int selectedRow = subjectTable.getSelectedRow();
        if (selectedRow < 0) {
            return;
        }

        String subjectId = tableModel.getValueAt(selectedRow, 0).toString();
        for (SubjectRecord subject : subjects) {
            if (subject.getId().equals(subjectId)) {
                editingSubjectId = subject.getId();
                subjectNameField.setText(subject.getName());
                attendedSpinner.setValue(Integer.valueOf(subject.getAttendedClasses()));
                totalSpinner.setValue(Integer.valueOf(subject.getTotalClasses()));
                priorityCombo.setSelectedItem(subject.getPriority());
                addOrUpdateButton.setText("Update Subject");
                return;
            }
        }
    }

    private void removeSelectedSubject() {
        int selectedRow = subjectTable.getSelectedRow();
        if (selectedRow < 0) {
            DialogUtils.showError(this, "Select a subject before removing it.");
            return;
        }
        String subjectId = tableModel.getValueAt(selectedRow, 0).toString();
        for (int i = 0; i < subjects.size(); i++) {
            if (subjects.get(i).getId().equals(subjectId)) {
                subjects.remove(i);
                break;
            }
        }
        refreshTable();
        clearForm();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for (SubjectRecord subject : subjects) {
            tableModel.addRow(new Object[] {
                    subject.getId(),
                    subject.getName(),
                    Integer.valueOf(subject.getAttendedClasses()),
                    Integer.valueOf(subject.getTotalClasses()),
                    subject.getPriority().getDisplayName()
            });
        }
    }

    private void clearForm() {
        editingSubjectId = null;
        subjectNameField.setText("");
        attendedSpinner.setValue(Integer.valueOf(0));
        totalSpinner.setValue(Integer.valueOf(1));
        priorityCombo.setSelectedItem(PriorityLevel.MEDIUM);
        addOrUpdateButton.setText("Add Subject");
        subjectTable.clearSelection();
    }

    private boolean isDuplicateSubjectName(String candidateName) {
        for (SubjectRecord subject : subjects) {
            boolean isCurrentEdit = editingSubjectId != null && editingSubjectId.equals(subject.getId());
            if (!isCurrentEdit && subject.getName().equalsIgnoreCase(candidateName)) {
                return true;
            }
        }
        return false;
    }
}
