package com.indus.bunksafenavigator.service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.indus.bunksafenavigator.model.AppData;
import com.indus.bunksafenavigator.model.AttendanceHistoryPoint;
import com.indus.bunksafenavigator.model.PlannerTask;
import com.indus.bunksafenavigator.model.PriorityLevel;
import com.indus.bunksafenavigator.model.SubjectDependency;
import com.indus.bunksafenavigator.model.SubjectRecord;
import com.indus.bunksafenavigator.model.SyllabusTopic;
import com.indus.bunksafenavigator.util.AppPaths;
import com.indus.bunksafenavigator.util.CsvUtils;

public class CsvStorageService implements StorageService {

    private final Path storageDirectory;
    private final Path subjectsFile;
    private final Path historyFile;
    private final Path tasksFile;
    private final Path topicsFile;
    private final Path dependenciesFile;

    public CsvStorageService() {
        this.storageDirectory = AppPaths.getStorageDirectory();
        this.subjectsFile = storageDirectory.resolve("subjects.csv");
        this.historyFile = storageDirectory.resolve("attendance_history.csv");
        this.tasksFile = storageDirectory.resolve("planner_tasks.csv");
        this.topicsFile = storageDirectory.resolve("syllabus_topics.csv");
        this.dependenciesFile = storageDirectory.resolve("subject_dependencies.csv");
    }

    @Override
    public AppData load() throws IOException {
        ensureDirectory();
        AppData data = new AppData();

        Map<String, SubjectRecord> subjectIndex = loadSubjects();
        loadHistory(subjectIndex);
        data.setSubjects(new ArrayList<SubjectRecord>(subjectIndex.values()));
        data.setTasks(loadTasks());
        data.setSyllabusTopics(loadTopics());
        data.setDependencies(loadDependencies());
        return data;
    }

    @Override
    public void save(AppData data) throws IOException {
        ensureDirectory();
        saveSubjects(data.getSubjects());
        saveHistory(data.getSubjects());
        saveTasks(data.getTasks());
        saveTopics(data.getSyllabusTopics());
        saveDependencies(data.getDependencies());
    }

    private void ensureDirectory() throws IOException {
        Files.createDirectories(storageDirectory);
    }

    private Map<String, SubjectRecord> loadSubjects() throws IOException {
        Map<String, SubjectRecord> subjects = new LinkedHashMap<String, SubjectRecord>();
        if (!Files.exists(subjectsFile)) {
            return subjects;
        }

        List<String> lines = Files.readAllLines(subjectsFile, StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) {
            List<String> values = CsvUtils.parseLine(lines.get(i));
            if (values.size() < 5) {
                continue;
            }
            SubjectRecord subject = new SubjectRecord(
                    values.get(0),
                    values.get(1),
                    Integer.parseInt(values.get(2)),
                    Integer.parseInt(values.get(3)),
                    PriorityLevel.fromString(values.get(4)),
                    new ArrayList<AttendanceHistoryPoint>());
            subjects.put(subject.getId(), subject);
        }
        return subjects;
    }

    private void loadHistory(Map<String, SubjectRecord> subjectIndex) throws IOException {
        if (!Files.exists(historyFile)) {
            return;
        }

        List<String> lines = Files.readAllLines(historyFile, StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) {
            List<String> values = CsvUtils.parseLine(lines.get(i));
            if (values.size() < 4) {
                continue;
            }
            SubjectRecord subject = subjectIndex.get(values.get(0));
            if (subject == null) {
                continue;
            }
            subject.getHistory().add(new AttendanceHistoryPoint(
                    LocalDate.parse(values.get(1)),
                    Integer.parseInt(values.get(2)),
                    Integer.parseInt(values.get(3))));
        }
        for (SubjectRecord subject : subjectIndex.values()) {
            if (subject.getHistory().isEmpty()) {
                subject.syncSnapshot(LocalDate.now());
            }
        }
    }

    private List<PlannerTask> loadTasks() throws IOException {
        List<PlannerTask> tasks = new ArrayList<PlannerTask>();
        if (!Files.exists(tasksFile)) {
            return tasks;
        }

        List<String> lines = Files.readAllLines(tasksFile, StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) {
            List<String> values = CsvUtils.parseLine(lines.get(i));
            if (values.size() < 5) {
                continue;
            }
            tasks.add(new PlannerTask(
                    values.get(0),
                    values.get(1),
                    LocalDate.parse(values.get(2)),
                    PriorityLevel.fromString(values.get(3)),
                    Boolean.parseBoolean(values.get(4))));
        }
        return tasks;
    }

    private List<SyllabusTopic> loadTopics() throws IOException {
        List<SyllabusTopic> topics = new ArrayList<SyllabusTopic>();
        if (!Files.exists(topicsFile)) {
            return topics;
        }

        List<String> lines = Files.readAllLines(topicsFile, StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) {
            List<String> values = CsvUtils.parseLine(lines.get(i));
            if (values.size() < 4) {
                continue;
            }
            topics.add(new SyllabusTopic(values.get(0), values.get(1), values.get(2), values.get(3)));
        }
        return topics;
    }

    private List<SubjectDependency> loadDependencies() throws IOException {
        List<SubjectDependency> dependencies = new ArrayList<SubjectDependency>();
        if (!Files.exists(dependenciesFile)) {
            return dependencies;
        }

        List<String> lines = Files.readAllLines(dependenciesFile, StandardCharsets.UTF_8);
        for (int i = 1; i < lines.size(); i++) {
            List<String> values = CsvUtils.parseLine(lines.get(i));
            if (values.size() < 2) {
                continue;
            }
            dependencies.add(new SubjectDependency(values.get(0), values.get(1)));
        }
        return dependencies;
    }

    private void saveSubjects(List<SubjectRecord> subjects) throws IOException {
        List<String> lines = new ArrayList<String>();
        lines.add("id,name,attendedClasses,totalClasses,priority");
        for (SubjectRecord subject : subjects) {
            lines.add(CsvUtils.toCsvLine(
                    subject.getId(),
                    subject.getName(),
                    String.valueOf(subject.getAttendedClasses()),
                    String.valueOf(subject.getTotalClasses()),
                    subject.getPriority().name()));
        }
        Files.write(subjectsFile, lines, StandardCharsets.UTF_8);
    }

    private void saveHistory(List<SubjectRecord> subjects) throws IOException {
        List<String> lines = new ArrayList<String>();
        lines.add("subjectId,date,attendedClasses,totalClasses");
        for (SubjectRecord subject : subjects) {
            for (AttendanceHistoryPoint point : subject.getHistory()) {
                lines.add(CsvUtils.toCsvLine(
                        subject.getId(),
                        point.getDate().toString(),
                        String.valueOf(point.getAttendedClasses()),
                        String.valueOf(point.getTotalClasses())));
            }
        }
        Files.write(historyFile, lines, StandardCharsets.UTF_8);
    }

    private void saveTasks(List<PlannerTask> tasks) throws IOException {
        List<String> lines = new ArrayList<String>();
        lines.add("id,title,dueDate,priority,completed");
        for (PlannerTask task : tasks) {
            lines.add(CsvUtils.toCsvLine(
                    task.getId(),
                    task.getTitle(),
                    task.getDueDate().toString(),
                    task.getPriority().name(),
                    String.valueOf(task.isCompleted())));
        }
        Files.write(tasksFile, lines, StandardCharsets.UTF_8);
    }

    private void saveTopics(List<SyllabusTopic> topics) throws IOException {
        List<String> lines = new ArrayList<String>();
        lines.add("id,subjectName,unitName,topicName");
        for (SyllabusTopic topic : topics) {
            lines.add(CsvUtils.toCsvLine(
                    topic.getId(),
                    topic.getSubjectName(),
                    topic.getUnitName(),
                    topic.getTopicName()));
        }
        Files.write(topicsFile, lines, StandardCharsets.UTF_8);
    }

    private void saveDependencies(List<SubjectDependency> dependencies) throws IOException {
        List<String> lines = new ArrayList<String>();
        lines.add("fromSubject,toSubject");
        for (SubjectDependency dependency : dependencies) {
            lines.add(CsvUtils.toCsvLine(dependency.getFromSubject(), dependency.getToSubject()));
        }
        Files.write(dependenciesFile, lines, StandardCharsets.UTF_8);
    }
}
