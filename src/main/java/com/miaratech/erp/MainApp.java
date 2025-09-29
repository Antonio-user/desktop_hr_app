package com.miaratech.erp;

import com.miaratech.erp.config.Config;
import com.miaratech.erp.db.Database;
import com.miaratech.erp.ui.LoginController;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.flywaydb.core.Flyway;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.URL;
import java.io.InputStream;

public class MainApp extends Application {
    private static final Logger log = LoggerFactory.getLogger(MainApp.class);

    @Override
    public void start(Stage stage) throws IOException {
        // Load configuration & init DB
        Config config = Config.load();
        Database.init(config);

        // Run Flyway migrations
        Flyway flyway = Flyway.configure()
                .dataSource(Database.getDataSource())
                .locations("classpath:db/migration")
                .baselineOnMigrate(true)
                .load();
        flyway.migrate();

        // Ikonli will automatically resolve FontAwesome 5 icons

        // Load login UI first
        URL loginFxml = getClass().getResource("/ui/login.fxml");
        if (loginFxml == null) {
            throw new IllegalStateException("login.fxml not found");
        }
        FXMLLoader loader = new FXMLLoader(loginFxml);
        Parent loginRoot = loader.load();
        Scene loginScene = new Scene(loginRoot, 480, 360);
        loginScene.getStylesheets().add(getClass().getResource("/ui/styles/theme.css").toExternalForm());

        stage.setTitle("MiaraTech ERP – Connexion");
        try (InputStream iconStream = getClass().getResourceAsStream("/ui/icons/app.png")) {
            if (iconStream != null) {
                Image icon = new Image(iconStream);
                if (!icon.isError()) {
                    stage.getIcons().add(icon);
                }
            }
        } catch (Exception ex) {
            log.warn("Unable to load app icon: {}", ex.getMessage());
        }
        stage.setScene(loginScene);

        // Provide stage to controller for navigation
        LoginController controller = loader.getController();
        controller.setPrimaryStage(stage);

        stage.show();
        log.info("Login screen shown");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
