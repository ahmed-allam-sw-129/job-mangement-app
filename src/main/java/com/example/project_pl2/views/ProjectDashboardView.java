package com.example.project_pl2.views;


import com.example.project_pl2.controllers.ProjectDashboardController;
import com.example.project_pl2.models.Project;
import com.example.project_pl2.models.Task;
import com.example.project_pl2.models.TaskStatus;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.scene.paint.Color; // لا تستخدم
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map; // لا تستخدم


public class ProjectDashboardView {

    private final VBox layout;


    private final Label progressPercentLabel = new Label();
    private final ProgressBar progressBar = new ProgressBar();
    private final Label todoCountLabel = new Label("0");
    private final Label inProgressCountLabel = new Label("0");
    private final Label doneCountLabel = new Label("0");
    private final VBox tasksListContainer = new VBox(10);


    private final ToggleButton allFilterButton = new ToggleButton("All");
    private final ToggleButton todoFilterButton = new ToggleButton("To Do");
    private final ToggleButton inProgressFilterButton = new ToggleButton("In Progress");
    private final ToggleButton doneFilterButton = new ToggleButton("Done");

    private final Button backButton = new Button("← Back to Projects");

    public ProjectDashboardView(Project project) {


        layout = new VBox(25);
        layout.setAlignment(Pos.TOP_CENTER);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: #f7f7f7;");


        VBox summaryCard = createSummaryCard(project);
        summaryCard.setMaxWidth(900);


        HBox filterSection = createFilterSection();


        VBox tasksCard = createTasksCard();
        tasksCard.setMaxWidth(900);


        layout.getChildren().addAll(summaryCard, filterSection, tasksCard);



        new ProjectDashboardController(this, project);
    }




    private VBox createSummaryCard(Project project) {
        VBox card = createWhiteCard();
        card.setPadding(new Insets(30));


        HBox header = createHeader(project);


        Label title = new Label(project.getName());
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #333;");

        Label code = new Label(project.getId());
        code.setStyle("-fx-background-color: #e0eaff; -fx-padding: 2px 8px; -fx-background-radius: 4px; -fx-font-weight: bold; -fx-text-fill: #007bff;");

        HBox titleAndCode = new HBox(10, title, code);
        titleAndCode.setAlignment(Pos.CENTER_LEFT);


        Label description = new Label(project.getDescription());
        description.setStyle("-fx-font-size: 14px; -fx-text-fill: #6c757d;");


        Label deadline = new Label("Deadline: " + project.getDeadline().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        deadline.setStyle("-fx-font-size: 14px; -fx-font-weight: 500; -fx-text-fill: #333;");


        HBox progressBox = createProgressBarSection();


        HBox statusCards = createStatusSummaryCards();

        card.getChildren().addAll(header, titleAndCode, description, deadline, new Separator(), progressBox, statusCards);
        return card;
    }


    private HBox createHeader(Project project) {
        backButton.getStyleClass().add("link-button");
        backButton.setStyle("-fx-text-fill: #007bff; -fx-font-size: 14px; -fx-background-color: transparent; -fx-border-width: 0;");

        HBox header = new HBox(backButton);
        header.setAlignment(Pos.CENTER_LEFT);

        return new HBox(backButton);
    }


    private HBox createProgressBarSection() {
        progressBar.setPrefWidth(Double.MAX_VALUE);
        progressBar.setPrefHeight(15);
        progressBar.setStyle("-fx-accent: #007bff; -fx-control-inner-background: #e9ecef;");

        progressPercentLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #333;");

        HBox box = new HBox(10, progressBar, progressPercentLabel);
        box.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(progressBar, Priority.ALWAYS);

        return box;
    }


    private HBox createStatusSummaryCards() {
        HBox cards = new HBox(15);

        VBox todoCard = createStatusCard(todoCountLabel, "To Do", "#f8d7da"); // اللون الأحمر الفاتح
        VBox inProgressCard = createStatusCard(inProgressCountLabel, "In Progress", "#cfe2ff"); // اللون الأزرق الفاتح
        VBox doneCard = createStatusCard(doneCountLabel, "Done", "#d4edda"); // اللون الأخضر الفاتح

        HBox.setHgrow(todoCard, Priority.ALWAYS);
        HBox.setHgrow(inProgressCard, Priority.ALWAYS);
        HBox.setHgrow(doneCard, Priority.ALWAYS);

        cards.getChildren().addAll(todoCard, inProgressCard, doneCard);
        return cards;
    }


    private VBox createStatusCard(Label countLabel, String title, String bgColor) {
        VBox card = new VBox(5);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: " + bgColor + "; -fx-background-radius: 8px; -fx-border-color: #dee2e6; -fx-border-width: 1px;");

        Label titleLabel = new Label(title);
        titleLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: 500; -fx-text-fill: #333;");

        countLabel.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #333;");

        card.getChildren().addAll(countLabel, titleLabel);
        return card;
    }


    private HBox createFilterSection() {
        ToggleGroup group = new ToggleGroup();
        allFilterButton.setToggleGroup(group);
        todoFilterButton.setToggleGroup(group);
        inProgressFilterButton.setToggleGroup(group);
        doneFilterButton.setToggleGroup(group);


        allFilterButton.setSelected(true);


        String buttonStyle = "-fx-background-radius: 5px; -fx-padding: 8px 15px; -fx-cursor: hand;";

        allFilterButton.setStyle(buttonStyle + "-fx-background-color: #007bff; -fx-text-fill: white;");
        todoFilterButton.setStyle(buttonStyle);
        inProgressFilterButton.setStyle(buttonStyle);
        doneFilterButton.setStyle(buttonStyle);



        Label filterLabel = new Label("Filter by status:");
        filterLabel.setStyle("-fx-font-weight: 500; -fx-text-fill: #333;");

        HBox filterBox = new HBox(15);
        filterBox.setAlignment(Pos.CENTER_LEFT);
        filterBox.getChildren().addAll(filterLabel, allFilterButton, todoFilterButton, inProgressFilterButton, doneFilterButton);



        VBox combined = new VBox(10);
        combined.getChildren().addAll(filterBox);

        return filterBox;
    }


    private VBox createTasksCard() {
        VBox card = createWhiteCard();
        card.getChildren().add(tasksListContainer);
        return card;
    }


    private VBox createWhiteCard() {
        VBox card = new VBox(15);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 8px; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 10, 0.0, 0, 4);");
        card.setPadding(new Insets(20));
        return card;
    }



    public VBox createTaskCard(Task task, ProjectDashboardController controller) {
        VBox card = new VBox(5);
        card.setPadding(new Insets(15, 20, 15, 20));
        card.setStyle("-fx-background-color: white; -fx-border-color: #f0f0f0; -fx-border-width: 0 0 1px 0;");


        Label titleLabel = new Label(task.getTitle());
        titleLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: 600; -fx-text-fill: #333;");


        Button editButton = new Button("👤");
        Button deleteButton = new Button("🗑");

        editButton.setStyle("-fx-background-color: transparent; -fx-font-size: 14px; -fx-cursor: hand;");
        deleteButton.setStyle("-fx-background-color: transparent; -fx-font-size: 14px; -fx-text-fill: red; -fx-cursor: hand;");


        editButton.setOnAction(e -> controller.handleEditAssignedTo(task));
        deleteButton.setOnAction(e -> controller.handleDeleteTask(task));

        HBox buttons = new HBox(10, editButton, deleteButton);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        HBox titleRow = new HBox(10, titleLabel);
        HBox.setHgrow(titleRow, Priority.ALWAYS);

        HBox topRow = new HBox(10, titleRow, buttons);
        HBox.setHgrow(titleRow, Priority.ALWAYS);
        topRow.setAlignment(Pos.CENTER_LEFT);


        Label descriptionLabel = new Label(task.getDescription());
        descriptionLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #6c757d;");


        HBox statusRow = new HBox(15);


        Label statusBadge = new Label(task.getStatus().name().replace("_"," "));
        String statusColor = getStatusColor(task.getStatus());
        statusBadge.setStyle("-fx-background-color: " + statusColor + "; -fx-text-fill: white; -fx-padding: 3px 8px; -fx-background-radius: 4px; -fx-font-size: 12px; -fx-font-weight: bold;");


        Label priorityLabel = new Label(task.getPriority() + " Priority");
        priorityLabel.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: " + getPriorityColor(task.getPriority()) + ";");


        Label dueDateLabel = new Label("Due: " + task.getDeadline().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        dueDateLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #6c757d;");

        statusRow.getChildren().addAll(statusBadge, priorityLabel, dueDateLabel);


        Label assignedToLabel = new Label("Assigned to: " + task.getAssignedTo());
        assignedToLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #333;");

        card.getChildren().addAll(topRow, descriptionLabel, statusRow, assignedToLabel);
        return card;
    }


    private String getStatusColor(TaskStatus status) {
        return switch (status) {
            case COMPLETED -> "#28a745";
            case IN_PROGRESS -> "#007bff";
            case TODO -> "#6c757d";
        };
    }


    private String getPriorityColor(String priority) {
        return switch (priority.toUpperCase()) {
            case "HIGH" -> "#dc3545";
            case "MEDIUM" -> "#ffc107";
            case "LOW" -> "#17a2b8";
            default -> "#333";
        };
    }



    public VBox getLayout() { return layout; }
    public VBox getTasksListContainer() { return tasksListContainer; }
    public ProgressBar getProgressBar() { return progressBar; }
    public Label getProgressPercentLabel() { return progressPercentLabel; }
    public Label getTodoCountLabel() { return todoCountLabel; }
    public Label getInProgressCountLabel() { return inProgressCountLabel; }
    public Label getDoneCountLabel() { return doneCountLabel; }
    public Button getBackButton() { return backButton; }


    public ToggleButton getAllFilterButton() { return allFilterButton; }
    public ToggleButton getTodoFilterButton() { return todoFilterButton; }
    public ToggleButton getInProgressFilterButton() { return inProgressFilterButton; }
    public ToggleButton getDoneFilterButton() { return doneFilterButton;}
}