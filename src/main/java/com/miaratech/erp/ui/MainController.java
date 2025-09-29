package com.miaratech.erp.ui;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;
import java.io.IOException;

public class MainController {
    @FXML private BorderPane root;
    @FXML private Label titleLabel;
    @FXML private Button dashboardBtn;
    @FXML private Button hrBtn;
    @FXML private Button leavesBtn;
    @FXML private Button projectsBtn;
    @FXML private Button financeBtn;
    @FXML private Button productivityBtn;
    @FXML private TabPane mainTabPane;
    @FXML private Tab dashboardTab;
    @FXML private Tab hrTab;
    @FXML private Tab leavesTab;
    @FXML private Tab projectsTab;
    @FXML private Tab financeTab;
    @FXML private Tab productivityTab;

    @FXML
    public void initialize() {
        titleLabel.setText("Bienvenue 👋 – MiaraTech ERP");
        
        // Set icons for buttons using FontIcon
        dashboardBtn.setGraphic(createFontIcon("fas-tachometer-alt"));
        hrBtn.setGraphic(createFontIcon("fas-users"));
        leavesBtn.setGraphic(createFontIcon("fas-calendar-alt"));
        projectsBtn.setGraphic(createFontIcon("fas-project-diagram"));
        financeBtn.setGraphic(createFontIcon("fas-euro-sign"));
        productivityBtn.setGraphic(createFontIcon("fas-chart-line"));
        
        // Configurer les actions des boutons
        dashboardBtn.setOnAction(e -> showDashboard());
        hrBtn.setOnAction(e -> showView("RH – Employés"));
        leavesBtn.setOnAction(e -> showView("RH – Congés"));
        projectsBtn.setOnAction(e -> showView("Projets & Tâches"));
        financeBtn.setOnAction(e -> showView("Finance – Clients"));
        productivityBtn.setOnAction(e -> showView("Productivité – Logs"));
        
        // Sélectionner l'onglet du tableau de bord par défaut
        Platform.runLater(() -> {
            mainTabPane.getSelectionModel().select(dashboardTab);
        });
    }
    
    private FontIcon createFontIcon(String iconCode) {
        FontIcon icon = new FontIcon();
        icon.setIconLiteral(iconCode);
        icon.setIconSize(16);
        return icon;
    }

    private void showView(String viewName) {
        titleLabel.setText(viewName);
        
        // Désélectionner tous les boutons
        dashboardBtn.getStyleClass().remove("active");
        hrBtn.getStyleClass().remove("active");
        leavesBtn.getStyleClass().remove("active");
        projectsBtn.getStyleClass().remove("active");
        financeBtn.getStyleClass().remove("active");
        productivityBtn.getStyleClass().remove("active");
        
        try {
            // Mettre en surbrillance le bouton actif et gérer les onglets
            if ("Tableau de bord".equals(viewName)) {
                dashboardBtn.getStyleClass().add("active");
                mainTabPane.getSelectionModel().select(dashboardTab);
            } else if ("RH – Employés".equals(viewName)) {
                hrBtn.getStyleClass().add("active");
                if (hrTab == null) {
                    hrTab = createTabWithContent("RH – Employés", "/ui/hr/employees.fxml");
                    mainTabPane.getTabs().add(hrTab);
                }
                mainTabPane.getSelectionModel().select(hrTab);
            } else if ("RH – Congés".equals(viewName)) {
                leavesBtn.getStyleClass().add("active");
                if (leavesTab == null) {
                    leavesTab = createTabWithContent("RH – Congés", "/ui/hr/leaves.fxml");
                    mainTabPane.getTabs().add(leavesTab);
                }
                mainTabPane.getSelectionModel().select(leavesTab);
            } else if ("Projets & Tâches".equals(viewName)) {
                projectsBtn.getStyleClass().add("active");
                if (projectsTab == null) {
                    projectsTab = createTabWithContent("Projets & Tâches", "/ui/projects/kanban.fxml");
                    mainTabPane.getTabs().add(projectsTab);
                }
                mainTabPane.getSelectionModel().select(projectsTab);
            } else if ("Finance – Clients".equals(viewName)) {
                financeBtn.getStyleClass().add("active");
                if (financeTab == null) {
                    financeTab = createTabWithContent("Finance – Clients", "/ui/finance/clients.fxml");
                    mainTabPane.getTabs().add(financeTab);
                }
                mainTabPane.getSelectionModel().select(financeTab);
            } else if ("Productivité – Logs".equals(viewName)) {
                productivityBtn.getStyleClass().add("active");
                if (productivityTab == null) {
                    productivityTab = createTabWithContent("Productivité – Logs", "/ui/productivity/worklogs.fxml");
                    mainTabPane.getTabs().add(productivityTab);
                }
                mainTabPane.getSelectionModel().select(productivityTab);
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur lors du chargement de la vue: " + viewName, e);
        }
    }
    
    /**
     * Rafraîchit les données du tableau de bord
     */
    @FXML
    private void refreshDashboard() {
        // Mettre à jour les graphiques
        loadDashboardCharts();
        
        // Mettre à jour l'heure de dernière mise à jour
        updateLastUpdateTime();
    }
    
    /**
     * Met à jour l'heure de dernière mise à jour
     */
    private void updateLastUpdateTime() {
        try {
            // Mettre à jour l'heure de dernière mise à jour
            Node dashboardView = root.getCenter();
            if (dashboardView != null) {
                Label lastUpdateLabel = (Label) dashboardView.lookup("#lastUpdateLabel");
                if (lastUpdateLabel != null) {
                    lastUpdateLabel.setText(java.time.LocalDateTime.now().format(
                        java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
                }
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de la mise à jour de l'heure : " + e.getMessage());
        }
    }

    private Tab createTabWithContent(String title, String fxmlPath) throws IOException {
        System.out.println("Chargement de la vue: " + fxmlPath);
        try {
            // Charger le contenu FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            if (loader.getLocation() == null) {
                System.err.println("ERREUR: Impossible de trouver la ressource: " + fxmlPath);
                throw new IOException("Ressource non trouvée: " + fxmlPath);
            }
            Node content = loader.load();
            
            // Créer un nouveau tab avec le contenu chargé
            Tab tab = new Tab(title);
            tab.setContent(content);
            tab.setClosable(false);
            
            return tab;
        } catch (Exception e) {
            System.err.println("Erreur lors du chargement de la vue " + fxmlPath + ": " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
    
    private void showError(String message, Exception e) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText("Une erreur est survenue");
        alert.setContentText(message + "\n" + e.getMessage());
        alert.showAndWait();
    }

    private void showDashboard() {
        showView("Tableau de bord");
    }

    private void loadDashboardCharts() {
        // Cette méthode est maintenant gérée par le DashboardController
        // La logique des graphiques a été déplacée dans DashboardController
    }
}