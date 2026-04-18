




































package com.example.project_pl2.models;

import java.time.LocalDate;

public class Task {

    private String id;
    private String title;
    private String description;

    private String projectId;
    private String assignedTo;

    private TaskStatus status;
    private String priority;
    private LocalDate deadline;

    public Task(String id,
                String title,
                String description,
                String projectId,
                String assignedTo,
                LocalDate deadline) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.projectId = projectId;

        this.assignedTo = (assignedTo != null && !assignedTo.isBlank())
                ? assignedTo
                : "Unassigned";

        this.deadline = (deadline != null)
                ? deadline
                : LocalDate.now().plusDays(7);

        this.status = TaskStatus.TODO;
        this.priority = "Medium";
    }


    public Task(String id,
                String title,
                String description,
                String projectId,
                String assignedTo,
                String status,
                String priority,
                String deadline) {

        this.id = id;
        this.title = title;
        this.description = description;
        this.projectId = projectId;
        this.assignedTo = assignedTo;


        try {
            this.status = TaskStatus.valueOf(status.toUpperCase());
        } catch (Exception e) {
            this.status = TaskStatus.TODO;
        }

        this.priority = (priority != null) ? priority : "Medium";
        try {
            this.deadline = LocalDate.parse(deadline);
        } catch (Exception e) {
            this.deadline = LocalDate.now().plusDays(7);
        }
    }


    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getProjectId() {
        return projectId;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public String getPriority() {
        return priority;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    // ========= Setters =========
    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }


    public boolean isDone() {
        return status == TaskStatus.COMPLETED;
    }

    @Override
    public String toString() {
        return title + " [" + status + "] (" + priority + ")";
 }
}