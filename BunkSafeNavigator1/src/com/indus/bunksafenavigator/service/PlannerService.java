package com.indus.bunksafenavigator.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.indus.bunksafenavigator.model.PlannerTask;

public class PlannerService {

    public List<PlannerTask> sortTasks(List<PlannerTask> tasks) {
        List<PlannerTask> sorted = new ArrayList<PlannerTask>(tasks);
        Collections.sort(sorted, new Comparator<PlannerTask>() {
            @Override
            public int compare(PlannerTask left, PlannerTask right) {
                if (left.isCompleted() != right.isCompleted()) {
                    return left.isCompleted() ? 1 : -1;
                }
                int dateCompare = left.getDueDate().compareTo(right.getDueDate());
                if (dateCompare != 0) {
                    return dateCompare;
                }
                return Integer.compare(right.getPriority().getRank(), left.getPriority().getRank());
            }
        });
        return sorted;
    }

    public List<PlannerTask> getUpcomingTasks(List<PlannerTask> tasks, int limit) {
        List<PlannerTask> sorted = sortTasks(tasks);
        List<PlannerTask> upcoming = new ArrayList<PlannerTask>();
        for (PlannerTask task : sorted) {
            if (!task.isCompleted() && !task.getDueDate().isBefore(LocalDate.now())) {
                upcoming.add(task);
                if (upcoming.size() == limit) {
                    break;
                }
            }
        }
        return upcoming;
    }

    public long countOpenTasks(List<PlannerTask> tasks) {
        long count = 0;
        for (PlannerTask task : tasks) {
            if (!task.isCompleted()) {
                count++;
            }
        }
        return count;
    }
}
