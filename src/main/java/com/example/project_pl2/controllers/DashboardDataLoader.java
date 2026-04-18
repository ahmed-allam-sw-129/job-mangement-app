package com.example.project_pl2.controllers;
import com.example.project_pl2.models.Project;
import com.example.project_pl2.models.Task;
import com.example.project_pl2.models.User;

import java.io.*;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public class DashboardDataLoader {
    private static final String TASKS_FILE = "C://java app//Project_PL2//src//main//resources//data//users.text";
    private static final String PROJECTS_FILE = "C://java app//Project_PL2//src//main//resources//data//users.text";
    private static final String USERS_FILE = "C://java app//Project_PL2//src//main//resources//data//users.text";

    public static List<Task> loadTasks() throws IOException {
        List<Task> tasks = new ArrayList<>();

        if (!Files.exists(Paths.get(TASKS_FILE))) {
            System.out.println("Tasks file not found. Using sample data...");
            tasks.add(createSampleTask("Create Project Plan", "COMPLETED", "project1"));
            tasks.add(createSampleTask("Design UI Mockups", "IN_PROGRESS", "project1"));
            tasks.add(createSampleTask("Write Documentation", "TODO", "project2"));
            tasks.add(createSampleTask("Fix Bugs", "TODO", "project2"));
            tasks.add(createSampleTask("Test Features", "IN_PROGRESS", "project3"));
            return tasks;
        }

        List<String> lines = Files.readAllLines(Paths.get(TASKS_FILE));

        for (String line : lines) {
            try {
                String[] parts = line.split("\\|");
                if (parts.length >= 6) {
                    String id = parts[0].trim();
                    String title = parts[1].trim();
                    String description = parts[2].trim();
                    String projectId = parts[3].trim();
                    String status = parts[4].trim();
                    String priority = parts[5].trim();


                    Task task = new Task(id, title, description, projectId,
                            "Unassigned", LocalDate.now().plusDays(7));


                    task.setPriority(priority);


                    try {

                        var setStatusMethod = Task.class.getMethod("setStatus", String.class);
                        setStatusMethod.invoke(task, status);
                    } catch (NoSuchMethodException e) {

                        var statusField = Task.class.getDeclaredField("status");
                        statusField.setAccessible(true);
                        statusField.set(task, status);
                    }

                    tasks.add(task);
                }
            } catch (Exception e) {
                System.err.println("Error parsing task line: " + line);
            }
        }
        return tasks;
    }

    public static List<Project> loadProjects() throws IOException {
        List<Project> projects = new ArrayList<>();

        if (!Files.exists(Paths.get(PROJECTS_FILE))) {
            System.out.println("Projects file not found. Using sample projects...");
            projects.add(new Project("project1", "WEBO01", "Website Development", LocalDate.now().plusDays(30)));
            projects.add(new Project("project2", "APP001", "Mobile Application", LocalDate.now().plusDays(45)));
            projects.add(new Project("project3", "TOP0", "Top Priority Project", LocalDate.now().plusDays(15)));
            return projects;
        }

        List<String> lines = Files.readAllLines(Paths.get(PROJECTS_FILE));

        for (String line : lines) {
            try {
                String[] parts = line.split("\\|");
                if (parts.length >= 4) {
                    String id = parts[0].trim();
                    String name = parts[1].trim();
                    String description = parts[2].trim();
                    LocalDate deadline = LocalDate.parse(parts[3].trim());

                    Project project = new Project(id, name, description, deadline);
                    projects.add(project);
                }
            } catch (Exception e) {
                System.err.println("Error parsing project line: " + line);
            }
        }


        try {
            List<Task> tasks = loadTasks();
            for (Project project : projects) {
                for (Task task : tasks) {
                    if (task.getProjectId().equals(project.getId())) {
                        project.addTask(task);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("⚠Error linking tasks to projects: " + e.getMessage());
        }

        return projects;
    }

    public static List<User> loadUsers() throws IOException {
        List<User> users = new ArrayList<>();

        if (!Files.exists(Paths.get(USERS_FILE))) {
            System.out.println("Users file not found. Using sample users...");
            users.add(new User(1, "Sarah", "sarah@example.com", "hash1", "Developer"));
            users.add(new User(2, "Mike", "mike@example.com", "hash2", "Designer"));
            users.add(new User(3, "John", "john@example.com", "hash3", "Manager"));
            users.add(new User(4, "Emma", "emma@example.com", "hash4", "Developer"));
            return users;
        }

        List<String> lines = Files.readAllLines(Paths.get(USERS_FILE));

        for (String line : lines) {
            try {
                String[] parts = line.split("\\|");
                if (parts.length >= 5) {
                    int userId = Integer.parseInt(parts[0].trim());
                    String username = parts[1].trim();
                    String email = parts[2].trim();
                    String passwordHash = parts[3].trim();
                    String role = parts[4].trim();

                    users.add(new User(userId, username, email, passwordHash, role));
                }
            } catch (Exception e) {
                System.err.println("Error parsing user line: " + line);
            }
        }
        return users;
    }

    private static Task createSampleTask(String title, String status, String projectId) {
        Task task = new Task(
                UUID.randomUUID().toString(),
                title,
                "Sample description for " + title,
                projectId,
                "Sample User",
                LocalDate.now().plusDays(14)
        );
        task.setPriority("Medium");

        try {

            var setStatusMethod = Task.class.getMethod("setStatus", String.class);
            setStatusMethod.invoke(task, status);
        } catch (Exception e) {
            try {
                var statusField = Task.class.getDeclaredField("status");
                statusField.setAccessible(true);
                statusField.set(task, status);
            } catch (Exception ex) {
                System.err.println("Could not set sample task status: " + ex.getMessage());
            }
        }

        return task;
    }

    public static Map<String, Integer> countTasksByStatus(List<Task> tasks) {
        Map<String, Integer> statusCounts = new HashMap<>();
        statusCounts.put("TODO", 0);
        statusCounts.put("IN_PROGRESS", 0);
        statusCounts.put("COMPLETED", 0);
        statusCounts.put("DONE", 0);

        for (Task task : tasks) {
            try {

                var statusField = Task.class.getDeclaredField("status");
                statusField.setAccessible(true);
                Object status = statusField.get(task);

                if (status != null) {
                    String statusStr = status.toString();
                    statusCounts.put(statusStr, statusCounts.getOrDefault(statusStr, 0) + 1);
                }
            } catch (Exception e) {

                String taskStr = task.toString();
                if (taskStr.contains("[TODO]")) {
                    statusCounts.put("TODO", statusCounts.get("TODO") + 1);
                } else if (taskStr.contains("[IN_PROGRESS]")) {
                    statusCounts.put("IN_PROGRESS", statusCounts.get("IN_PROGRESS") + 1);
                } else if (taskStr.contains("[COMPLETED]")) {
                    statusCounts.put("COMPLETED", statusCounts.get("COMPLETED") + 1);
                } else if (taskStr.contains("[DONE]")) {
                    statusCounts.put("DONE", statusCounts.get("DONE") + 1);
                } else {
                    statusCounts.put("TODO", statusCounts.get("TODO") + 1);
                }
            }
        }

        return statusCounts;
    }

    public static Map<String, Integer> getUserTaskCounts(List<Task> tasks, List<User> users) {
        Map<String, Integer> userTaskCounts = new HashMap<>();


        for (User user : users) {
            userTaskCounts.put(user.getUsername(), 0);
        }


        for (Task task : tasks) {
            String assignedTo = task.getAssignedTo();
            if (assignedTo != null && !assignedTo.equals("Unassigned")) {
                userTaskCounts.put(assignedTo, userTaskCounts.getOrDefault(assignedTo, 0) + 1);
            }
        }

        return userTaskCounts;
    }
}