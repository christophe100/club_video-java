package clubvideo.view;

import clubvideo.dao.UtilisateurDAO;
import clubvideo.model.Utilisateur;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class LoginView {

    private final UtilisateurDAO dao = new UtilisateurDAO();

    public void show(Stage stage) {
        // Fond principal avec dégradé
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: linear-gradient(to bottom right, #1a1a2e, #16213e, #0f3460);");

        // Panneau central
        VBox card = new VBox(20);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(50, 60, 50, 60));
        card.setMaxWidth(420);
        card.setStyle("""
            -fx-background-color: rgba(255,255,255,0.08);
            -fx-background-radius: 20;
            -fx-border-color: rgba(255,255,255,0.15);
            -fx-border-radius: 20;
            -fx-border-width: 1;
            """);
        card.setEffect(new DropShadow(40, Color.rgb(0, 0, 0, 0.5)));

        // Logo / Titre
        Text logo = new Text("🎬");
        logo.setFont(Font.font(60));

        Text title = new Text("Club Vidéo");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 32));
        title.setFill(Color.WHITE);

        Text subtitle = new Text("Système de Gestion");
        subtitle.setFont(Font.font("Arial", 14));
        subtitle.setFill(Color.rgb(180, 180, 200));

        // Séparateur
        Separator sep = new Separator();
        sep.setStyle("-fx-background-color: rgba(255,255,255,0.2);");

        // Champs
        Label lblLogin = new Label("Identifiant");
        lblLogin.setTextFill(Color.rgb(200, 200, 220));
        lblLogin.setFont(Font.font("Arial", 13));

        TextField tfLogin = new TextField();
        tfLogin.setPromptText("Entrez votre login");
        tfLogin.setText("admin");
        styleTextField(tfLogin);

        Label lblPwd = new Label("Mot de passe");
        lblPwd.setTextFill(Color.rgb(200, 200, 220));
        lblPwd.setFont(Font.font("Arial", 13));

        PasswordField pfPwd = new PasswordField();
        pfPwd.setPromptText("Entrez votre mot de passe");
        pfPwd.setText("admin123");
        styleTextField(pfPwd);

        // Message d'erreur
        Label lblError = new Label();
        lblError.setTextFill(Color.rgb(255, 100, 100));
        lblError.setFont(Font.font("Arial", 12));
        lblError.setVisible(false);

        // Bouton Connexion
        Button btnLogin = new Button("SE CONNECTER");
        btnLogin.setMaxWidth(Double.MAX_VALUE);
        btnLogin.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        btnLogin.setPadding(new Insets(12));
        btnLogin.setStyle("""
            -fx-background-color: #e94560;
            -fx-text-fill: white;
            -fx-background-radius: 8;
            -fx-cursor: hand;
            """);
        btnLogin.setOnMouseEntered(e -> btnLogin.setStyle("""
            -fx-background-color: #c73652;
            -fx-text-fill: white;
            -fx-background-radius: 8;
            -fx-cursor: hand;
            """));
        btnLogin.setOnMouseExited(e -> btnLogin.setStyle("""
            -fx-background-color: #e94560;
            -fx-text-fill: white;
            -fx-background-radius: 8;
            -fx-cursor: hand;
            """));

        // Note d'info
        Label lblInfo = new Label("💡 admin / admin123  |  gestionnaire / (vide)");
        lblInfo.setTextFill(Color.rgb(150, 150, 170));
        lblInfo.setFont(Font.font("Arial", 11));

        card.getChildren().addAll(logo, title, subtitle, sep, lblLogin, tfLogin, lblPwd, pfPwd, lblError, btnLogin, lblInfo);

        // Action connexion
        Runnable doLogin = () -> {
            String login = tfLogin.getText().trim();
            String pwd   = pfPwd.getText();
            if (login.isEmpty() || pwd.isEmpty()) {
                showError(lblError, "Veuillez remplir tous les champs.");
                return;
            }
            try {
                Utilisateur user = dao.authenticate(login, pwd);
                if (user != null) {
                    new MainView(user).show(stage);
                } else {
                    showError(lblError, "❌ Identifiant ou mot de passe incorrect.");
                    pfPwd.clear();
                }
            } catch (Exception ex) {
                showError(lblError, "⚠️ Erreur de connexion : " + ex.getMessage());
                ex.printStackTrace();
            }
        };

        btnLogin.setOnAction(e -> doLogin.run());
        pfPwd.setOnAction(e -> doLogin.run());
        tfLogin.setOnAction(e -> pfPwd.requestFocus());

        root.setCenter(card);

        // Version en bas
        Label lblVersion = new Label("v1.0 — HIT-T Club Vidéo © 2024");
        lblVersion.setTextFill(Color.rgb(100, 100, 120));
        lblVersion.setFont(Font.font("Arial", 11));
        BorderPane.setAlignment(lblVersion, Pos.CENTER);
        BorderPane.setMargin(lblVersion, new Insets(0, 0, 15, 0));
        root.setBottom(lblVersion);

        Scene scene = new Scene(root, 900, 650);
        stage.setScene(scene);
        stage.centerOnScreen();
        stage.show();
    }

    private void styleTextField(TextField tf) {
        tf.setStyle("""
            -fx-background-color: rgba(255,255,255,0.1);
            -fx-text-fill: white;
            -fx-prompt-text-fill: rgba(200,200,220,0.6);
            -fx-border-color: rgba(255,255,255,0.2);
            -fx-border-radius: 8;
            -fx-background-radius: 8;
            -fx-padding: 10 14;
            -fx-font-size: 14;
            """);
    }

    private void showError(Label lbl, String msg) {
        lbl.setText(msg);
        lbl.setVisible(true);
    }
}
