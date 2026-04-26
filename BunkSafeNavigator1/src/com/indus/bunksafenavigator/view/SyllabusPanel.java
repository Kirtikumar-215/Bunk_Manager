package com.indus.bunksafenavigator.view;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTree;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.tree.DefaultTreeModel;

import com.indus.bunksafenavigator.controller.AppController;
import com.indus.bunksafenavigator.model.SyllabusTopic;
import com.indus.bunksafenavigator.util.ThemeUtil;

public class SyllabusPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JTextField searchField;
    private final JTextField subjectField;
    private final JTextField unitField;
    private final JTextField topicField;
    private final JComboBox<String> fromSubjectCombo;
    private final JComboBox<String> toSubjectCombo;
    private final JTree syllabusTree;
    private final DependencyGraphPanel graphPanel;
    private final JTextArea searchResultsArea;
    private final JButton addTopicButton;
    private final JButton addDependencyButton;

    public SyllabusPanel() {
        setLayout(new BorderLayout(16, 16));
        setOpaque(false);

        JPanel topPanel = new JPanel(new GridLayout(1, 2, 14, 14));
        topPanel.setOpaque(false);

        JPanel searchPanel = UiFactory.createSurfacePanel(new BorderLayout(8, 8));
        searchPanel.add(UiFactory.createSectionLabel("Search Subject or Topic"), BorderLayout.NORTH);
        searchField = UiFactory.createTextField(24);
        searchPanel.add(searchField, BorderLayout.CENTER);

        JPanel topicForm = UiFactory.createSurfacePanel(new GridLayout(2, 4, 10, 10));
        subjectField = UiFactory.createTextField(12);
        unitField = UiFactory.createTextField(10);
        topicField = UiFactory.createTextField(12);
        addTopicButton = new JButton("Add Topic");
        UiFactory.stylePrimaryButton(addTopicButton);
        topicForm.add(new JLabel("Subject"));
        topicForm.add(subjectField);
        topicForm.add(new JLabel("Unit"));
        topicForm.add(unitField);
        topicForm.add(new JLabel("Topic"));
        topicForm.add(topicField);
        topicForm.add(new JLabel(""));
        topicForm.add(addTopicButton);

        topPanel.add(searchPanel);
        topPanel.add(topicForm);

        syllabusTree = new JTree(new DefaultTreeModel(null));
        JScrollPane treeScroll = UiFactory.createScrollPane(syllabusTree);

        graphPanel = new DependencyGraphPanel();
        JPanel graphWrapper = UiFactory.createSurfacePanel(new BorderLayout(8, 8));
        graphWrapper.add(UiFactory.createSectionLabel("Subject Dependency Graph"), BorderLayout.NORTH);
        graphWrapper.add(graphPanel, BorderLayout.CENTER);

        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 14, 14));
        centerPanel.setOpaque(false);
        JPanel treePanel = UiFactory.createSurfacePanel(new BorderLayout());
        treePanel.add(UiFactory.createSectionLabel("Syllabus Tree"), BorderLayout.NORTH);
        treePanel.add(treeScroll, BorderLayout.CENTER);
        centerPanel.add(treePanel);
        centerPanel.add(graphWrapper);

        fromSubjectCombo = new JComboBox<String>();
        toSubjectCombo = new JComboBox<String>();
        addDependencyButton = new JButton("Add Dependency");
        UiFactory.styleSecondaryButton(addDependencyButton);

        JPanel dependencyPanel = UiFactory.createSurfacePanel(new GridLayout(2, 3, 10, 10));
        dependencyPanel.add(new JLabel("From Subject"));
        dependencyPanel.add(new JLabel("Depends On"));
        dependencyPanel.add(new JLabel(""));
        dependencyPanel.add(fromSubjectCombo);
        dependencyPanel.add(toSubjectCombo);
        dependencyPanel.add(addDependencyButton);

        searchResultsArea = new JTextArea();
        searchResultsArea.setEditable(false);
        searchResultsArea.setLineWrap(true);
        searchResultsArea.setWrapStyleWord(true);
        searchResultsArea.setBackground(ThemeUtil.PANEL);
        searchResultsArea.setForeground(ThemeUtil.TEXT);

        JPanel resultsPanel = UiFactory.createSurfacePanel(new BorderLayout(8, 8));
        resultsPanel.add(UiFactory.createSectionLabel("Search Results"), BorderLayout.NORTH);
        resultsPanel.add(UiFactory.createScrollPane(searchResultsArea), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(1, 2, 14, 14));
        bottom.setOpaque(false);
        bottom.add(dependencyPanel);
        bottom.add(resultsPanel);

        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    public void bindController(final AppController controller) {
        addTopicButton.addActionListener(e -> controller.onAddTopic(
                subjectField.getText(),
                unitField.getText(),
                topicField.getText()));
        addDependencyButton.addActionListener(e -> controller.onAddDependency(
                (String) fromSubjectCombo.getSelectedItem(),
                (String) toSubjectCombo.getSelectedItem()));

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                controller.onSyllabusSearchChanged(searchField.getText());
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                controller.onSyllabusSearchChanged(searchField.getText());
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                controller.onSyllabusSearchChanged(searchField.getText());
            }
        });
    }

    public void refresh(DefaultTreeModel treeModel, Map<String, List<String>> graph,
            List<SyllabusTopic> searchResults, List<String> subjectNames) {
        syllabusTree.setModel(treeModel);
        for (int row = 0; row < syllabusTree.getRowCount(); row++) {
            syllabusTree.expandRow(row);
        }
        graphPanel.setGraph(graph);

        Object selectedFrom = fromSubjectCombo.getSelectedItem();
        Object selectedTo = toSubjectCombo.getSelectedItem();
        fromSubjectCombo.removeAllItems();
        toSubjectCombo.removeAllItems();
        for (String subjectName : subjectNames) {
            fromSubjectCombo.addItem(subjectName);
            toSubjectCombo.addItem(subjectName);
        }
        if (selectedFrom != null) {
            fromSubjectCombo.setSelectedItem(selectedFrom);
        }
        if (selectedTo != null) {
            toSubjectCombo.setSelectedItem(selectedTo);
        }

        StringBuilder builder = new StringBuilder();
        if (searchResults.isEmpty()) {
            builder.append("No topics matched the current search.");
        } else {
            for (SyllabusTopic topic : searchResults) {
                builder.append(topic.getSubjectName())
                        .append("  |  ")
                        .append(topic.getUnitName())
                        .append("  |  ")
                        .append(topic.getTopicName())
                        .append('\n');
            }
        }
        searchResultsArea.setText(builder.toString());
    }
}
