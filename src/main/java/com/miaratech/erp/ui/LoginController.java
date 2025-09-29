package com.miaratech.erp.ui;

import com.miaratech.erp.auth.AuthService;
import com.miaratech.erp.auth.Session;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;

public class LoginController {
    private static final Logger log = LoggerFactory.getLogger(LoginController.class);

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Label messageLabel;

    private Stage primaryStage;
    private final AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        loginButton.setOnAction(e -> doLogin());
        Platform.runLater(() -> usernameField.requestFocus());
    }

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    private void doLogin() {
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText().trim();
        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Veuillez saisir identifiant et mot de passe.");
            return;
        }
        try {
            Session session = authService.authenticate(username, password);
            if (session == null) {
                messageLabel.setText("Identifiants invalides.");
                return;
            }
            Session.set(session);
            log.info("User '{}' logged in with roles {}", session.getUsername(), session.getRoles());
            openMain();
        } catch (Exception ex) {
            log.error("Login error", ex);
            messageLabel.setText("Erreur de connexion: " + (ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage()));
        }
    }

    private void openMain() throws Exception {
        URL fxml = getClass().getResource("/ui/main.fxml");
        if (fxml == null) throw new IllegalStateException("main.fxml not found");
        Parent root = FXMLLoader.load(fxml);
        Scene scene = new Scene(root, 1200, 800);
        // Charger les feuilles de style
        scene.getStylesheets().add(getClass().getResource("/ui/styles/theme.css").toExternalForm());
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
        primaryStage.setTitle("MiaraTech ERP");
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }
}
