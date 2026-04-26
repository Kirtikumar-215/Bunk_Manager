package com.indus.bunksafenavigator.model;

import java.time.LocalDate;
import java.util.UUID;

public class PlannerTask {

    private String id;
    private String title;
    private LocalDate dueDate;
    private PriorityLevel priority;
    private boolean completed;

    public PlannerTask(String title, LocalDate dueDate, PriorityLevel priority) {
        this(UUID.randomUUID().toString(), title, dueDate, priority, false);
    }

    public PlannerTask(String id, String title, LocalDate dueDate, PriorityLevel priority, boolean completed) {
        this.id = id;
        this.title = title;
        this.dueDate = dueDate;
        this.priority = priority == null ? PriorityLevel.MEDIUM : priority;
        this.completed = completed;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public PriorityLevel getPriority() {
        return priority;
    }

    public void setPriority(PriorityLevel priority) {
        this.priority = priority == null ? PriorityLevel.MEDIUM : priority;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public PlannerTask copy() {
        return new PlannerTask(id, title, dueDate, priority, completed);
    }
}
