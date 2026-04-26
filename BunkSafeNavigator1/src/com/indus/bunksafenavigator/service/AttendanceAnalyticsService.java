package com.indus.bunksafenavigator.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.indus.bunksafenavigator.model.BunkStatus;
import com.indus.bunksafenavigator.model.SubjectRecord;

public class AttendanceAnalyticsService {

    public static final double REQUIRED_ATTENDANCE = 75.0;

    public double calculateAttendancePercentage(SubjectRecord subject) {
        if (subject == null || subject.getTotalClasses() <= 0) {
            return 0.0;
        }
        return (subject.getAttendedClasses() * 100.0) / subject.getTotalClasses();
    }

    public double calculateOverallAttendance(List<SubjectRecord> subjects) {
        int totalAttended = 0;
        int totalClasses = 0;
        for (SubjectRecord subject : subjects) {
            totalAttended += subject.getAttendedClasses();
            totalClasses += subject.getTotalClasses();
        }
        if (totalClasses == 0) {
            return 0.0;
        }
        return (totalAttended * 100.0) / totalClasses;
    }

    public int calculateSafeBunkLimit(SubjectRecord subject) {
        if (subject == null || subject.getTotalClasses() <= 0) {
            return 0;
        }
        double maxClasses = subject.getAttendedClasses() / (REQUIRED_ATTENDANCE / 100.0);
        int safeBunks = (int) Math.floor(maxClasses - subject.getTotalClasses());
        return Math.max(0, safeBunks);
    }

    public int calculateOverallSafeBuffer(List<SubjectRecord> subjects) {
        if (subjects.isEmpty()) {
            return 0;
        }
        int minimum = Integer.MAX_VALUE;
        for (SubjectRecord subject : subjects) {
            minimum = Math.min(minimum, calculateSafeBunkLimit(subject));
        }
        return minimum == Integer.MAX_VALUE ? 0 : minimum;
    }

    public double predictAttendance(SubjectRecord subject, int futureAttendedClasses, int futureTotalClasses) {
        if (subject == null) {
            return 0.0;
        }
        int projectedTotal = subject.getTotalClasses() + futureTotalClasses;
        if (projectedTotal <= 0) {
            return 0.0;
        }
        int projectedAttended = subject.getAttendedClasses() + futureAttendedClasses;
        return (projectedAttended * 100.0) / projectedTotal;
    }

    public BunkStatus determineStatus(double percentage) {
        if (percentage >= REQUIRED_ATTENDANCE) {
            return BunkStatus.SAFE;
        }
        if (percentage >= 65.0) {
            return BunkStatus.WARNING;
        }
        return BunkStatus.DANGER;
    }

    public List<SubjectRecord> sortByLowestAttendance(List<SubjectRecord> subjects) {
        List<SubjectRecord> sorted = new ArrayList<SubjectRecord>(subjects);
        Collections.sort(sorted, new Comparator<SubjectRecord>() {
            @Override
            public int compare(SubjectRecord left, SubjectRecord right) {
                return Double.compare(calculateAttendancePercentage(left), calculateAttendancePercentage(right));
            }
        });
        return sorted;
    }

    public List<SubjectRecord> sortByPriority(List<SubjectRecord> subjects) {
        List<SubjectRecord> sorted = new ArrayList<SubjectRecord>(subjects);
        Collections.sort(sorted, new Comparator<SubjectRecord>() {
            @Override
            public int compare(SubjectRecord left, SubjectRecord right) {
                int priorityCompare = Integer.compare(right.getPriority().getRank(), left.getPriority().getRank());
                if (priorityCompare != 0) {
                    return priorityCompare;
                }
                return Double.compare(calculateAttendancePercentage(left), calculateAttendancePercentage(right));
            }
        });
        return sorted;
    }

    public List<SubjectRecord> searchSubjects(List<SubjectRecord> subjects, String query) {
        if (query == null || query.trim().isEmpty()) {
            return new ArrayList<SubjectRecord>(subjects);
        }
        List<SubjectRecord> filtered = new ArrayList<SubjectRecord>();
        String normalized = query.trim().toLowerCase();
        for (SubjectRecord subject : subjects) {
            if (subject.getName().toLowerCase().contains(normalized)) {
                filtered.add(subject);
            }
        }
        return filtered;
    }

    public void touchHistory(SubjectRecord subject) {
        if (subject != null) {
            subject.syncSnapshot(LocalDate.now());
        }
    }
}
