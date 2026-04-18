package com.example.project_pl2.controllers;

import com.example.project_pl2.models.Task;
import java.lang.reflect.Field;

public class TaskStatusHelper {

    public static String getTaskStatusAsString(Task task) {
        try {
            Field statusField = Task.class.getDeclaredField("status");
            statusField.setAccessible(true);
            Object status = statusField.get(task);

            if (status != null) {
                return status.toString();
            }
        } catch (Exception e) {
            System.err.println("Could not get status via reflection: " + e.getMessage());
        }

        String str = task.toString();
        if (str.contains("[TODO]")) return "TODO";
        if (str.contains("[IN_PROGRESS]")) return "IN_PROGRESS";
        if (str.contains("[COMPLETED]")) return "COMPLETED";
        if (str.contains("[DONE]")) return "DONE";
        return "TODO";
    }
}