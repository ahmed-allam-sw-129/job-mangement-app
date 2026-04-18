package com.example.project_pl2.controllers;

import com.example.project_pl2.models.Task;
// يجب التأكد من أن TaskStatus موجودة ومستوردة بشكل صحيح
import com.example.project_pl2.models.TaskStatus;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class TaskService {


    private static final String TASKS_FILE = "tasks.txt";


    public List<Task> loadAllTasks() {
        List<Task> tasks = new ArrayList<>();
        Path path = Paths.get(TASKS_FILE);

        try (BufferedReader br = new BufferedReader(new FileReader(path.toFile()))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;


                String[] data = line.split("\\|");


                if (data.length < 8) continue;


                Task task = new Task(
                        data[0],
                        data[1],
                        data[2],
                        data[3],
                        data[4],
                        data[5],
                        data[6],
                        data[7]
                );
                tasks.add(task);
            }
        } catch (Exception e) {
            System.err.println("Error reading tasks file: " + e.getMessage());
        }
        return tasks;
    }



    public List<Task> loadTasksForMember(String memberId) {
        List<Task> allTasks = loadAllTasks();

        return allTasks.stream()
                .filter(task -> task.getAssignedTo().equalsIgnoreCase(memberId))
                .collect(Collectors.toList());
    }



    public void updateTask(Task updatedTask) {
        Path path = Paths.get(TASKS_FILE);


        String newLine = String.join("|",
                updatedTask.getId(),
                updatedTask.getTitle(),
                updatedTask.getDescription().replace("|", "/"),
                updatedTask.getProjectId(),
                updatedTask.getAssignedTo(),
                updatedTask.getStatus().name(),
                updatedTask.getPriority(),
                updatedTask.getDeadline().toString()
        );

        try {
            List<String> lines = Files.readAllLines(path);
            List<String> updatedLines = new ArrayList<>();

            for (String line : lines) {

                if (line.startsWith(updatedTask.getId() + "|")) {
                    updatedLines.add(newLine);
                } else {
                    updatedLines.add(line);
                }
            }


            Files.write(path, updatedLines);

        } catch (IOException e) {
            System.err.println("Error updating task file: " + e.getMessage());
        }
    }


    public void deleteTask(String taskId) {
        Path path = Paths.get(TASKS_FILE);
        try {
            List<String> lines = Files.readAllLines(path);


            List<String> updatedLines = lines.stream()
                    .filter(line -> !line.startsWith(taskId + "|"))
                    .collect(Collectors.toList());


            Files.write(path, updatedLines);

        } catch (IOException e) {
            System.err.println("Error deleting task from file: " + e.getMessage());
   }
  }
}
