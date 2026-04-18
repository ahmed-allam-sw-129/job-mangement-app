package com.example.project_pl2.controllers;
import com.example.project_pl2.models.Project;
import com.example.project_pl2.models.Task;
import com.example.project_pl2.models.User;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import javafx.event.ActionEvent;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class DashboardController {

    private BorderPane view;
    private PieChart taskStatusChart;
    private BarChart<String, Number> projectStatusChart;
    private BarChart<String, Number> teamWorkloadChart;
    private Label todoCountLabel;
    private Label inProgressCountLabel;
    private Label doneCountLabel;
    private Label lastUpdatedLabel;
    private Timer dataRefreshTimer;
    private DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

    public DashboardController() {
        System.out.println("🎛️ Creating Dashboard Controller...");
        createView();
        initialize();
    }

    public void createView() {
        System.out.println("🎨 Building dashboard view...");

        view = new BorderPane();
        view.setStyle("-fx-background-color: #f5f6fa;");


        view.setTop(createHeader());


        view.setCenter(createCenterContent());


        view.setBottom(createStatusBar());

        System.out.println("Dashboard view created successfully");
    }
    @FXML
    public void initialize() {
        System.out.println("Initializing dashboard data...");
        loadDashboardData();
        startDataRefreshTimer();
    }
    public void switcher1(ActionEvent e) throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/adding_gui.fxml"));
        Parent root = loader.load();
        Scene scene;
        Stage stagedel = (Stage) ((Node) e.getSource()).getScene().getWindow();
        scene = new Scene(root);
        stagedel.setScene(scene);
        stagedel.show();
    }
    public VBox createHeader() {
        VBox header = new VBox();
        header.setStyle("-fx-background-color: #2c3e50; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.2), 10, 0, 0, 0);");
        header.setPadding(new Insets(15));
        HBox headerContent = new HBox(20);
        headerContent.setAlignment(Pos.CENTER);
        Label title = new Label("Task Management Dashboard");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.setTextFill(Color.WHITE);
        Button refreshButton = new Button("🔄 Refresh Now");
        refreshButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-padding: 8 20; -fx-background-radius: 5;");
        Button userM = new Button("user mangement");
        userM.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-padding: 8 20; -fx-background-radius: 5;");
        userM.setOnAction(e -> {
            try {
                switcher1(e);
            } catch (IOException ex) {
                ex.printStackTrace();
            }

        });
        Button logout = new Button("logout");
        logout.setStyle("-fx-background-color: tomato; -fx-text-fill: white; " +
                "-fx-font-weight: bold; -fx-padding: 8 20; -fx-background-radius: 5;");
        refreshButton.setOnAction(e -> refreshData());
        headerContent.getChildren().addAll(title, refreshButton, userM,logout);
        header.getChildren().add(headerContent);
        return header;
    }public void startDashboard() {
        System.out.println("Starting dashboard after FXML load...");
        loadDashboardData();
        startDataRefreshTimer();
    }

    public ScrollPane createCenterContent() {
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background-color: transparent;");
        VBox centerContent = new VBox(25);
        centerContent.setPadding(new Insets(25));
        centerContent.setAlignment(Pos.TOP_CENTER);
        centerContent.getChildren().addAll(
                createTaskSummarySection(),
                createChartsSection()
        );
        scrollPane.setContent(centerContent);
        return scrollPane;
    }
    public VBox createTaskSummarySection() {
        VBox section = new VBox(10);
        Label sectionTitle = new Label("Overall Task Status");
        sectionTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        sectionTitle.setTextFill(Color.web("#2c3e50"));
        HBox cardsContainer = new HBox(40);
        cardsContainer.setAlignment(Pos.CENTER);
        VBox todoCard = createTaskCountCard("TODO", "0 tasks", Color.web("#e74c3c"));
        VBox inProgressCard = createTaskCountCard("IN PROGRESS", "0 tasks", Color.web("#3498db"));
        VBox doneCard = createTaskCountCard("DONE", "0 tasks", Color.web("#27ae60"));
        todoCountLabel = (Label) todoCard.getChildren().get(1);
        inProgressCountLabel = (Label) inProgressCard.getChildren().get(1);
        doneCountLabel = (Label) doneCard.getChildren().get(1);
        cardsContainer.getChildren().addAll(todoCard, inProgressCard, doneCard);
        section.getChildren().addAll(sectionTitle, cardsContainer);
        return section;
    }
    public VBox createTaskCountCard(String title, String count, Color color) {
        VBox card = new VBox(10);
        card.setAlignment(Pos.CENTER);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 15; " +
                "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 15, 0, 0, 0); " +
                "-fx-padding: 25; -fx-min-width: 200; -fx-min-height: 120;");
        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        titleLabel.setTextFill(color);
        Label countLabel = new Label(count);
        countLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        card.getChildren().addAll(titleLabel, countLabel);
        return card;
    }
    public VBox createChartsSection() {
        VBox chartsSection = new VBox(30);
        GridPane chartsGrid = new GridPane();
        chartsGrid.setHgap(30);
        chartsGrid.setVgap(30);
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(50);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(50);
        chartsGrid.getColumnConstraints().addAll(col1, col2);
        RowConstraints row1 = new RowConstraints();
        row1.setPercentHeight(50);
        RowConstraints row2 = new RowConstraints();
        row2.setPercentHeight(50);
        chartsGrid.getRowConstraints().addAll(row1, row2);
        VBox pieChartContainer = createChartContainer("Task Status Distribution", createPieChart());
        VBox projectChartContainer = createChartContainer("Tasks by Project and Status", createProjectBarChart());
        VBox workloadChartContainer = createChartContainer("Team Member Workload", createWorkloadBarChart());
        taskStatusChart = (PieChart) pieChartContainer.getChildren().get(1);
        projectStatusChart = (BarChart<String, Number>) projectChartContainer.getChildren().get(1);
        teamWorkloadChart = (BarChart<String, Number>) workloadChartContainer.getChildren().get(1);
        chartsGrid.add(pieChartContainer, 0, 0);
        chartsGrid.add(projectChartContainer, 1, 0);
        chartsGrid.add(workloadChartContainer, 0, 1, 2, 1);
        chartsSection.getChildren().add(chartsGrid);
        return chartsSection;
    }
    public VBox createChartContainer(String title, Chart chart) {
        VBox container = new VBox(15);
        Label chartTitle = new Label(title);
        chartTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        chartTitle.setTextFill(Color.web("#2c3e50"));
        chart.setMinHeight(350);
        container.getChildren().addAll(chartTitle, chart);
        return container;
    }
    public PieChart createPieChart() {
        PieChart chart = new PieChart();
        chart.setTitle("Overall Task Status Distribution");
        chart.setLegendVisible(false);
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList(
                new PieChart.Data("Loading...", 1));
        chart.setData(pieChartData);
        return chart;
    }
    public BarChart<String, Number> createProjectBarChart() {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Projects");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Number of Tasks");
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Tasks by Project and Status");
        chart.setLegendVisible(true);
        XYChart.Series<String, Number> todoSeries = new XYChart.Series<>();
        todoSeries.setName("TODO");
        todoSeries.getData().add(new XYChart.Data<>("Loading", 1));
        XYChart.Series<String, Number> inProgressSeries = new XYChart.Series<>();
        inProgressSeries.setName("IN PROGRESS");
        XYChart.Series<String, Number> completedSeries = new XYChart.Series<>();
        completedSeries.setName("COMPLETED");
        chart.getData().addAll(todoSeries, inProgressSeries, completedSeries);
        return chart;
    }
    public BarChart<String, Number> createWorkloadBarChart() {
        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Team Members");
        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Task Count");
        BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
        chart.setTitle("Team Member Workload");
        chart.setLegendVisible(false);
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Task Count");
        series.getData().add(new XYChart.Data<>("Loading", 1));
        chart.getData().add(series);
        return chart;
    }
    public HBox createStatusBar() {
        HBox statusBar = new HBox(10);
        statusBar.setAlignment(Pos.CENTER);
        statusBar.setStyle("-fx-background-color: #ecf0f1; -fx-padding: 12;");
        Label autoRefreshLabel = new Label("🕐 Auto-refresh: Every 30 seconds | Last updated: ");
        autoRefreshLabel.setFont(Font.font("Arial", 11));
        lastUpdatedLabel = new Label("Loading...");
        lastUpdatedLabel.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label versionLabel = new Label("📊 Real-time Dashboard v1.0");
        versionLabel.setFont(Font.font("Arial", 10));
        versionLabel.setTextFill(Color.web("#7f8c8d"));

        statusBar.getChildren().addAll(autoRefreshLabel, lastUpdatedLabel, spacer, versionLabel);
        return statusBar;
    }
    public void loadDashboardData() {
        try {
            System.out.println("\n🔄 Loading dashboard data at " + LocalDateTime.now().format(timeFormatter));
            List<Task> tasks = DashboardDataLoader.loadTasks();
            List<Project> projects = DashboardDataLoader.loadProjects();
            List<User> users = DashboardDataLoader.loadUsers();
            updateTaskStatusChart(tasks);
            updateTaskCounts(tasks);
            updateProjectStatusChart(projects);
            updateTeamWorkloadChart(tasks, users);
            updateLastUpdatedTime();
            System.out.println("✅ Dashboard data loaded successfully");
            System.out.println("   Tasks: " + tasks.size() + " | Projects: " + projects.size() + " | Users: " + users.size());
        } catch (IOException e) {
            System.err.println("❌ Error loading dashboard data: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    public void updateTaskStatusChart(List<Task> tasks) {
        Map<String, Integer> statusCounts = DashboardDataLoader.countTasksByStatus(tasks);
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList();

        int todoTasks = statusCounts.get("TODO");
        if (todoTasks > 0) {
            pieChartData.add(new PieChart.Data("TODO\n" + todoTasks + " tasks", todoTasks));
        }

        int inProgressTasks = statusCounts.get("IN_PROGRESS");
        if (inProgressTasks > 0) {
            pieChartData.add(new PieChart.Data("IN PROGRESS\n" + inProgressTasks + " tasks", inProgressTasks));
        }
        int completedTasks = statusCounts.get("COMPLETED") + statusCounts.get("DONE");
        if (completedTasks > 0) {
            pieChartData.add(new PieChart.Data("DONE\n" + completedTasks + " tasks", completedTasks));
        }
        if (pieChartData.isEmpty()) {
            pieChartData.add(new PieChart.Data("No tasks found", 1));
        }
        Platform.runLater(() -> {
            if (taskStatusChart != null) {
                taskStatusChart.setData(pieChartData);
                int colorIndex = 0;
                for (PieChart.Data data : pieChartData) {
                    String label = data.getName();
                    if (label.contains("TODO")) {
                        data.getNode().setStyle("-fx-pie-color: #ffc163;");
                    } else if (label.contains("IN PROGRESS")) {
                        data.getNode().setStyle("-fx-pie-color: #36A2EB;");
                    } else if (label.contains("DONE")) {
                        data.getNode().setStyle("-fx-pie-color: #4BC0C0;");
                    } else {
                        String[] colors = {"#FF6384", "#36A2EB", "#FFCE56", "#4BC0C0"};
                        data.getNode().setStyle("-fx-pie-color: " + colors[colorIndex % colors.length] + ";");
                    }
                    colorIndex++;
                }
            }
        });
    }
    public void updateTaskCounts(List<Task> tasks) {
        Map<String, Integer> statusCounts = DashboardDataLoader.countTasksByStatus(tasks);
        int todo = statusCounts.get("TODO");
        int inProgress = statusCounts.get("IN_PROGRESS");
        int done = statusCounts.get("COMPLETED") + statusCounts.get("DONE");
        Platform.runLater(() -> {
            if (todoCountLabel != null) todoCountLabel.setText(todo + " tasks");
            if (inProgressCountLabel != null) inProgressCountLabel.setText(inProgress + " tasks");
            if (doneCountLabel != null) doneCountLabel.setText(done + " tasks");
        });
    }
    public void updateProjectStatusChart(List<Project> projects) {
        XYChart.Series<String, Number> todoSeries = new XYChart.Series<>();
        todoSeries.setName("TODO");
        XYChart.Series<String, Number> inProgressSeries = new XYChart.Series<>();
        inProgressSeries.setName("IN PROGRESS");
        XYChart.Series<String, Number> completedSeries = new XYChart.Series<>();
        completedSeries.setName("COMPLETED");
        for (Project project : projects) {
            String projectName = project.getName();
            int todoCount = 0;
            int inProgressCount = 0;
            int completedCount = 0;
            for (Task task : project.getTasks()) {
                String status = TaskStatusHelper.getTaskStatusAsString(task);
                switch (status) {
                    case "TODO":
                        todoCount++;
                        break;
                    case "IN_PROGRESS":
                        inProgressCount++;
                        break;
                    case "COMPLETED":
                    case "DONE":
                        completedCount++;
                        break;
                }
            }
            todoSeries.getData().add(new XYChart.Data<>(projectName, todoCount));
            inProgressSeries.getData().add(new XYChart.Data<>(projectName, inProgressCount));
            completedSeries.getData().add(new XYChart.Data<>(projectName, completedCount));
        }
        Platform.runLater(() -> {
            if (projectStatusChart != null) {
                projectStatusChart.getData().clear();
                projectStatusChart.getData().addAll(todoSeries, inProgressSeries, completedSeries);
                for (XYChart.Series<String, Number> series : projectStatusChart.getData()) {
                    for (XYChart.Data<String, Number> data : series.getData()) {
                        if (data.getNode() != null) {
                            if (series.getName().equals("TODO")) {
                                data.getNode().setStyle("-fx-bar-fill: #ffb163;");
                            } else if (series.getName().equals("IN PROGRESS")) {
                                data.getNode().setStyle("-fx-bar-fill: #36A2EB;");
                            } else if (series.getName().equals("COMPLETED")) {
                                data.getNode().setStyle("-fx-bar-fill: #4BC0C0;");
                            }
                        }
                    }
                }
            }
        });
    }

    public void updateTeamWorkloadChart(List<Task> tasks, List<User> users) {
        Map<String, Integer> userTaskCounts = DashboardDataLoader.getUserTaskCounts(tasks, users);
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Task Count");


        List<Map.Entry<String, Integer>> sortedEntries = new ArrayList<>(userTaskCounts.entrySet());
        sortedEntries.sort((a, b) -> b.getValue().compareTo(a.getValue()));


        for (Map.Entry<String, Integer> entry : sortedEntries) {
            if (entry.getValue() > 0) {
                series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
            }
        }


        if (series.getData().isEmpty() && !users.isEmpty()) {
            for (User user : users) {
                series.getData().add(new XYChart.Data<>(user.getUsername(), 0));
            }
        }

        Platform.runLater(() -> {
            if (teamWorkloadChart != null) {
                teamWorkloadChart.getData().clear();
                if (!series.getData().isEmpty()) {
                    teamWorkloadChart.getData().add(series);
                }


                String[] colors = {"#FF6385", "#36A2EA", "#FFCE56", "#4BC0C0", "#9966FF", "#FF9F40"};
                int colorIndex = 0;

                for (XYChart.Data<String, Number> data : series.getData()) {
                    if (data.getNode() != null) {
                        data.getNode().setStyle("-fx-bar-fill: " + colors[colorIndex % colors.length] + ";");
                    }
                    colorIndex++;
                }
            }
        });
    }

    public void updateLastUpdatedTime() {
        Platform.runLater(() -> {
            if (lastUpdatedLabel != null) {
                lastUpdatedLabel.setText(LocalDateTime.now().format(timeFormatter));
            }
        });
    }

    public void startDataRefreshTimer() {
        if (dataRefreshTimer != null) {
            dataRefreshTimer.cancel();
        }

        dataRefreshTimer = new Timer(true);
        dataRefreshTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                System.out.print("\n⏰ Scheduled refresh... ");
                loadDashboardData();
            }
        }, 30000, 30000);

        System.out.println("Auto-refresh timer started (30 second intervals)");
    }

    public void refreshData() {
        System.out.println("\nManual refresh requested by user");
        loadDashboardData();
    }


    public void stop() {
        System.out.println("Stopping dashboard controller...");
        if (dataRefreshTimer != null) {
            dataRefreshTimer.cancel();
            dataRefreshTimer = null;
        }
    }
    public BorderPane getView() {
        return view;
    }
}