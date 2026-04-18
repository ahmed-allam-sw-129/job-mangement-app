package com.example.project_pl2.Repositories;



import com.example.project_pl2.models.Project;

import java.util.ArrayList;
import java.util.List;

public class ProjectRepository {

    private static final List<Project> projects = new ArrayList<>();

    public static void addProject(Project project) {
        projects.add(project);
    }

    public static List<Project> getAllProjects() {
        return projects;
  }
}