package com.indus.bunksafenavigator.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;

import com.indus.bunksafenavigator.model.AppData;
import com.indus.bunksafenavigator.model.SubjectDependency;
import com.indus.bunksafenavigator.model.SubjectRecord;
import com.indus.bunksafenavigator.model.SyllabusTopic;

public class SyllabusService {

    public DefaultTreeModel buildTreeModel(List<SyllabusTopic> topics) {
        DefaultMutableTreeNode root = new DefaultMutableTreeNode("Subjects");
        Map<String, DefaultMutableTreeNode> subjectNodes = new LinkedHashMap<String, DefaultMutableTreeNode>();
        Map<String, DefaultMutableTreeNode> unitNodes = new LinkedHashMap<String, DefaultMutableTreeNode>();

        for (SyllabusTopic topic : topics) {
            DefaultMutableTreeNode subjectNode = subjectNodes.get(topic.getSubjectName());
            if (subjectNode == null) {
                subjectNode = new DefaultMutableTreeNode(topic.getSubjectName());
                subjectNodes.put(topic.getSubjectName(), subjectNode);
                root.add(subjectNode);
            }

            String unitKey = topic.getSubjectName() + "::" + topic.getUnitName();
            DefaultMutableTreeNode unitNode = unitNodes.get(unitKey);
            if (unitNode == null) {
                unitNode = new DefaultMutableTreeNode(topic.getUnitName());
                unitNodes.put(unitKey, unitNode);
                subjectNode.add(unitNode);
            }

            unitNode.add(new DefaultMutableTreeNode(topic.getTopicName()));
        }
        return new DefaultTreeModel(root);
    }

    public Map<String, List<String>> buildDependencyGraph(List<SubjectDependency> dependencies, List<SubjectRecord> subjects) {
        Map<String, List<String>> graph = new LinkedHashMap<String, List<String>>();
        for (SubjectRecord subject : subjects) {
            graph.put(subject.getName(), new ArrayList<String>());
        }
        for (SubjectDependency dependency : dependencies) {
            if (!graph.containsKey(dependency.getFromSubject())) {
                graph.put(dependency.getFromSubject(), new ArrayList<String>());
            }
            graph.get(dependency.getFromSubject()).add(dependency.getToSubject());
            if (!graph.containsKey(dependency.getToSubject())) {
                graph.put(dependency.getToSubject(), new ArrayList<String>());
            }
        }
        return graph;
    }

    public List<SyllabusTopic> searchTopics(List<SyllabusTopic> topics, String query) {
        if (query == null || query.trim().isEmpty()) {
            return new ArrayList<SyllabusTopic>(topics);
        }

        List<SyllabusTopic> results = new ArrayList<SyllabusTopic>();
        String normalized = query.trim().toLowerCase();
        for (SyllabusTopic topic : topics) {
            if (topic.getSubjectName().toLowerCase().contains(normalized)
                    || topic.getUnitName().toLowerCase().contains(normalized)
                    || topic.getTopicName().toLowerCase().contains(normalized)) {
                results.add(topic);
            }
        }
        return results;
    }

    public Set<String> collectSubjectNames(AppData data) {
        Set<String> names = new LinkedHashSet<String>();
        for (SubjectRecord subject : data.getSubjects()) {
            names.add(subject.getName());
        }
        for (SyllabusTopic topic : data.getSyllabusTopics()) {
            names.add(topic.getSubjectName());
        }
        return names;
    }
}
