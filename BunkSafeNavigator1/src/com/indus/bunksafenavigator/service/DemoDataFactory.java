package com.indus.bunksafenavigator.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.indus.bunksafenavigator.model.AppData;
import com.indus.bunksafenavigator.model.AttendanceHistoryPoint;
import com.indus.bunksafenavigator.model.PlannerTask;
import com.indus.bunksafenavigator.model.PriorityLevel;
import com.indus.bunksafenavigator.model.SubjectDependency;
import com.indus.bunksafenavigator.model.SubjectRecord;
import com.indus.bunksafenavigator.model.SyllabusTopic;

public final class DemoDataFactory {

    private DemoDataFactory() {
    }

    public static AppData createDemoData() {
        AppData data = new AppData();

        List<SubjectRecord> subjects = new ArrayList<SubjectRecord>();
        subjects.add(createSubject("Advanced Java", PriorityLevel.HIGH,
                new int[][] { { 12, 15 }, { 18, 23 }, { 22, 28 }, { 25, 31 }, { 28, 34 } }));
        subjects.add(createSubject("Data Structures", PriorityLevel.HIGH,
                new int[][] { { 10, 13 }, { 14, 19 }, { 17, 24 }, { 19, 27 }, { 21, 30 } }));
        subjects.add(createSubject("DBMS", PriorityLevel.MEDIUM,
                new int[][] { { 11, 14 }, { 16, 20 }, { 19, 25 }, { 22, 29 }, { 25, 32 } }));
        subjects.add(createSubject("Operating Systems", PriorityLevel.HIGH,
                new int[][] { { 9, 14 }, { 12, 20 }, { 14, 24 }, { 16, 27 }, { 18, 29 } }));
        data.setSubjects(subjects);

        List<PlannerTask> tasks = new ArrayList<PlannerTask>();
        tasks.add(new PlannerTask("Prepare unit test plan for Advanced Java", LocalDate.now().plusDays(2), PriorityLevel.HIGH));
        tasks.add(new PlannerTask("Finish DBMS normalization worksheet", LocalDate.now().plusDays(4), PriorityLevel.MEDIUM));
        tasks.add(new PlannerTask("Revise graph traversal problems", LocalDate.now().plusDays(1), PriorityLevel.HIGH));
        tasks.add(new PlannerTask("Organize syllabus notes", LocalDate.now().plusDays(6), PriorityLevel.LOW));
        data.setTasks(tasks);

        data.setSyllabusTopics(createStarterTopics(subjects));
        data.setDependencies(createStarterDependencies(subjects));
        return data;
    }

    public static List<SyllabusTopic> createStarterTopics(List<SubjectRecord> subjects) {
        List<SyllabusTopic> topics = new ArrayList<SyllabusTopic>();
        for (SubjectRecord subject : subjects) {
            topics.add(new SyllabusTopic(subject.getName(), "Unit 1", subject.getName() + " fundamentals"));
            topics.add(new SyllabusTopic(subject.getName(), "Unit 2", subject.getName() + " problem solving"));
            topics.add(new SyllabusTopic(subject.getName(), "Unit 3", subject.getName() + " advanced applications"));
        }
        return topics;
    }

    public static List<SubjectDependency> createStarterDependencies(List<SubjectRecord> subjects) {
        List<SubjectDependency> dependencies = new ArrayList<SubjectDependency>();
        List<String> names = new ArrayList<String>();
        for (SubjectRecord subject : subjects) {
            names.add(subject.getName());
        }

        if (names.containsAll(Arrays.asList("Data Structures", "Advanced Java"))) {
            dependencies.add(new SubjectDependency("Advanced Java", "Data Structures"));
        }
        if (names.containsAll(Arrays.asList("Operating Systems", "Data Structures"))) {
            dependencies.add(new SubjectDependency("Operating Systems", "Data Structures"));
        }
        if (names.containsAll(Arrays.asList("DBMS", "Data Structures"))) {
            dependencies.add(new SubjectDependency("DBMS", "Data Structures"));
        }
        return dependencies;
    }

    private static SubjectRecord createSubject(String name, PriorityLevel priority, int[][] values) {
        SubjectRecord subject = new SubjectRecord(name, values[values.length - 1][0], values[values.length - 1][1], priority);
        List<AttendanceHistoryPoint> history = new ArrayList<AttendanceHistoryPoint>();
        LocalDate baseDate = LocalDate.now().minusDays(values.length * 7L);
        for (int i = 0; i < values.length; i++) {
            history.add(new AttendanceHistoryPoint(baseDate.plusDays(i * 7L), values[i][0], values[i][1]));
        }
        subject.setHistory(history);
        return subject;
    }
}
