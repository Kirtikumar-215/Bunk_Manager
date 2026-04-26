package com.indus.bunksafenavigator.model;

import java.util.ArrayList;
import java.util.List;

public class AppData {

    private List<SubjectRecord> subjects;
    private List<PlannerTask> tasks;
    private List<SyllabusTopic> syllabusTopics;
    private List<SubjectDependency> dependencies;

    public AppData() {
        this.subjects = new ArrayList<SubjectRecord>();
        this.tasks = new ArrayList<PlannerTask>();
        this.syllabusTopics = new ArrayList<SyllabusTopic>();
        this.dependencies = new ArrayList<SubjectDependency>();
    }

    public List<SubjectRecord> getSubjects() {
        return subjects;
    }

    public void setSubjects(List<SubjectRecord> subjects) {
        this.subjects = subjects == null ? new ArrayList<SubjectRecord>() : subjects;
    }

    public List<PlannerTask> getTasks() {
        return tasks;
    }

    public void setTasks(List<PlannerTask> tasks) {
        this.tasks = tasks == null ? new ArrayList<PlannerTask>() : tasks;
    }

    public List<SyllabusTopic> getSyllabusTopics() {
        return syllabusTopics;
    }

    public void setSyllabusTopics(List<SyllabusTopic> syllabusTopics) {
        this.syllabusTopics = syllabusTopics == null ? new ArrayList<SyllabusTopic>() : syllabusTopics;
    }

    public List<SubjectDependency> getDependencies() {
        return dependencies;
    }

    public void setDependencies(List<SubjectDependency> dependencies) {
        this.dependencies = dependencies == null ? new ArrayList<SubjectDependency>() : dependencies;
    }

    public AppData copy() {
        AppData copy = new AppData();
        List<SubjectRecord> subjectCopies = new ArrayList<SubjectRecord>();
        for (SubjectRecord subject : subjects) {
            subjectCopies.add(subject.copy());
        }
        copy.setSubjects(subjectCopies);

        List<PlannerTask> taskCopies = new ArrayList<PlannerTask>();
        for (PlannerTask task : tasks) {
            taskCopies.add(task.copy());
        }
        copy.setTasks(taskCopies);

        List<SyllabusTopic> topicCopies = new ArrayList<SyllabusTopic>();
        for (SyllabusTopic topic : syllabusTopics) {
            topicCopies.add(topic.copy());
        }
        copy.setSyllabusTopics(topicCopies);

        List<SubjectDependency> dependencyCopies = new ArrayList<SubjectDependency>();
        for (SubjectDependency dependency : dependencies) {
            dependencyCopies.add(dependency.copy());
        }
        copy.setDependencies(dependencyCopies);
        return copy;
    }
}
