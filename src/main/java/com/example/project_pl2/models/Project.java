package com.example.project_pl2.models;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Project {

    private String id;
    private String name;
    private String description;
    private LocalDate deadline;
    private List<Task> tasks = new ArrayList<>();

    public Project(String id, String name, String description, LocalDate deadline) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.deadline = deadline;
    }


    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public LocalDate getDeadline() { return deadline; }
    public List<Task> getTasks() { return tasks; }


    public static Project fromFileString(String line) {
        try {
            String[] p = line.split("\\|");
            return new Project(
                    p[0],
                    p[1],
                    p[2],
                    LocalDate.parse(p[3])
            );
        } catch (Exception e) {
            return null;
        }
    }

    public String toFileString() {
        return id + "|" + name + "|" + description + "|" + deadline;
    }


    public void addTask(Task task) {
        if (task.getProjectId().equals(id)) {
            tasks.add(task);
        }
    }

    public int getTodoCount() {
        return (int) tasks.stream().filter(t -> t.getStatus() == TaskStatus.TODO).count();
    }

    public int getInProgressCount() {
        return (int) tasks.stream().filter(t -> t.getStatus() == TaskStatus.IN_PROGRESS).count();
    }

    public int getCompletedCount() {
        return (int) tasks.stream().filter(t -> t.getStatus() == TaskStatus.COMPLETED).count();
    }

    public double getProgress() {
        if (tasks.isEmpty()) return 0;
        return (double) getCompletedCount() / tasks.size();
    }

    public boolean isOverdue() {
        return deadline != null && LocalDate.now().isAfter(deadline);
    }

    @Override
    public String toString() {
        return name;
    }
}