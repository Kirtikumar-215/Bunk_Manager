package com.indus.bunksafenavigator.model;

import java.time.LocalDate;

public class AttendanceHistoryPoint {

    private LocalDate date;
    private int attendedClasses;
    private int totalClasses;

    public AttendanceHistoryPoint(LocalDate date, int attendedClasses, int totalClasses) {
        this.date = date;
        this.attendedClasses = attendedClasses;
        this.totalClasses = totalClasses;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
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

    public double getPercentage() {
        if (totalClasses <= 0) {
            return 0.0;
        }
        return (attendedClasses * 100.0) / totalClasses;
    }

    public AttendanceHistoryPoint copy() {
        return new AttendanceHistoryPoint(date, attendedClasses, totalClasses);
    }
}
