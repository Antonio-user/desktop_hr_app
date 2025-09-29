package com.miaratech.erp.ui;

import javafx.fxml.FXML;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.AreaChart;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.chart.XYChart;
import java.time.LocalDate;
import javafx.scene.Parent;

public class DashboardController {
    @FXML private LineChart<String, Number> tasksLineChart;
    @FXML private BarChart<String, Number> tasksBarChart;
    @FXML private PieChart projectsPieChart;
    @FXML private AreaChart<String, Number> productivityAreaChart;
    
    @FXML
    public void initialize() {
        System.out.println("DashboardController initialisé");
        
        // Add a listener to the scene property to load the stylesheet when the scene is available
        if (tasksLineChart != null) {
            tasksLineChart.sceneProperty().addListener((obs, oldScene, newScene) -> {
                if (newScene != null) {
                    Parent root = newScene.getRoot();
                    if (root != null) {
                        String css = getClass().getResource("/css/style.css").toExternalForm();
                        if (!root.getStylesheets().contains(css)) {
                            root.getStylesheets().add(css);
                        }
                    }
                }
            });
        }
        // Initialisation des graphiques
        if (tasksLineChart != null) {
            initializeTasksLineChart();
        }
        if (tasksBarChart != null) {
            initializeTasksBarChart();
        }
        if (projectsPieChart != null) {
            initializeProjectsPieChart();
        }
        if (productivityAreaChart != null) {
            initializeProductivityAreaChart();
        }
    }
    
    private void initializeTasksLineChart() {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Tâches créées");
        
        // Données de démonstration
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            int randomCount = (int) (Math.random() * 5);
            series.getData().add(new XYChart.Data<>(date.toString(), randomCount));
        }
        
        tasksLineChart.getData().add(series);
    }
    
    private void initializeTasksBarChart() {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Répartition");
        
        // Add data points one by one to avoid type safety warning with varargs
        series.getData().add(new XYChart.Data<>("À faire", (int) (Math.random() * 10)));
        series.getData().add(new XYChart.Data<>("En cours", (int) (Math.random() * 8)));
        series.getData().add(new XYChart.Data<>("Terminé", (int) (Math.random() * 6)));
        
        tasksBarChart.getData().add(series);
    }
    
    private void initializeProjectsPieChart() {
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList(
            new PieChart.Data("Actifs", 5),
            new PieChart.Data("En attente", 2),
            new PieChart.Data("Terminés", 3)
        );
        
        projectsPieChart.setData(pieData);
    }
    
    private void initializeProductivityAreaChart() {
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Heures travaillées");
        
        // Données de démonstration
        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            double randomHours = Math.random() * 8;
            series.getData().add(new XYChart.Data<>(date.toString(), randomHours));
        }
        
        productivityAreaChart.getData().add(series);
    }
    
    @FXML
    private void refreshDashboard() {
        System.out.println("Rafraîchissement du tableau de bord");
        if (tasksLineChart != null) tasksLineChart.getData().clear();
        if (tasksBarChart != null) tasksBarChart.getData().clear();
        if (projectsPieChart != null) projectsPieChart.getData().clear();
        if (productivityAreaChart != null) productivityAreaChart.getData().clear();
        
        initialize();
    }
}
