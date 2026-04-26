package com.indus.bunksafenavigator.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class SubjectRecord {

    private String id;
    private String name;
    private int attendedClasses;
    private int totalClasses;
    private PriorityLevel priority;
    private List<AttendanceHistoryPoint> history;

    public SubjectRecord(String name, int attendedClasses, int totalClasses, PriorityLevel priority) {
        this(UUID.randomUUID().toString(), name, attendedClasses, totalClasses, priority, new ArrayList<AttendanceHistoryPoint>());
        syncSnapshot(LocalDate.now());
    }

    public SubjectRecord(String id, String name, int attendedClasses, int totalClasses,
            PriorityLevel priority, List<AttendanceHistoryPoint> history) {
        this.id = id;
        this.name = name;
        this.attendedClasses = attendedClasses;
        this.totalClasses = totalClasses;
        this.priority = priority == null ? PriorityLevel.MEDIUM : priority;
        this.history = history == null ? new ArrayList<AttendanceHistoryPoint>() : history;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAttendedClasses() {
        return attendedClasses;
    }

    public void setAttendedClasses(int attendedClasses) {
        this.attendedClasses = attendedClasses;
    }

    public int getTotalClasses() {
        return totalClasses;
    }

    public void setTotalClasses(int totalClasses) {
        this.totalClasses = totalClasses;
    }

    public PriorityLevel getPriority() {
        return priority;
    }

    public void setPriority(PriorityLevel priority) {
        this.priority = priority == null ? PriorityLevel.MEDIUM : priority;
    }

    public List<AttendanceHistoryPoint> getHistory() {
        return history;
    }

    public void setHistory(List<AttendanceHistoryPoint> history) {
        this.history = history == null ? new ArrayList<AttendanceHistoryPoint>() : history;
    }

    public void syncSnapshot(LocalDate date) {
        AttendanceHistoryPoint point = new AttendanceHistoryPoint(date, attendedClasses, totalClasses);
        if (!history.isEmpty()) {
            AttendanceHistoryPoint last = history.get(history.size() - 1);
            if (date.equals(last.getDate())) {
                last.setAttendedClasses(attendedClasses);
                last.setTotalClasses(totalClasses);
                return;
            }
        }
        history.add(point);
    }

    public SubjectRecord copy() {
        List<AttendanceHistoryPoint> historyCopy = new ArrayList<AttendanceHistoryPoint>();
        for (AttendanceHistoryPoint point : history) {
            historyCopy.add(point.copy());
        }
        return new SubjectRecord(id, name, attendedClasses, totalClasses, priority, historyCopy);
    }
}
