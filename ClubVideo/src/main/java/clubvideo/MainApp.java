package clubvideo;

import clubvideo.util.DatabaseConnection;
import clubvideo.view.LoginView;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/**
 * Point d'entrée de l'application Club Vidéo
 * JavaFX + JDBC + MySQL
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("🎬 Club Vidéo - Système de Gestion");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);

        // Fermer la connexion DB proprement à la fermeture
        primaryStage.setOnCloseRequest(e -> {
            DatabaseConnection.closeConnection();
            Platform.exit();
        });

        // Afficher la page de connexion
        new LoginView().show(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
