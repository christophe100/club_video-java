package clubvideo.view;

import clubvideo.model.Utilisateur;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Vue principale avec sidebar de navigation
 */
public class MainView {

    private final Utilisateur currentUser;
    private BorderPane root;
    private StackPane contentArea;
    private Button activeBtn = null;

    public MainView(Utilisateur user) {
        this.currentUser = user;
    }

    public void show(Stage stage) {
        root = new BorderPane();
        root.setStyle("-fx-background-color: #0f0f1a;");

        // Sidebar gauche
        VBox sidebar = buildSidebar(stage);
        root.setLeft(sidebar);

        // Zone de contenu
        contentArea = new StackPane();
        contentArea.setStyle("-fx-background-color: #12121f;");
        root.setCenter(contentArea);

        // Top bar
        HBox topBar = buildTopBar(stage);
        root.setTop(topBar);

        // Afficher l'accueil par défaut
        showPage(new AccueilView(currentUser).build());

        Scene scene = new Scene(root, 1200, 750);
        stage.setScene(scene);
        stage.setTitle("🎬 Club Vidéo — " + currentUser.getNomComplet());
        stage.centerOnScreen();
        stage.show();
    }

    private HBox buildTopBar(Stage stage) {
        HBox bar = new HBox();
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(10, 20, 10, 20));
        bar.setSpacing(10);
        bar.setStyle("-fx-background-color: #1a1a2e; -fx-border-color: #e94560; -fx-border-width: 0 0 2 0;");

        Text title = new Text("🎬 Club Vidéo");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        title.setFill(Color.WHITE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Label lblUser = new Label("👤 " + currentUser.getNomComplet() + "  [" + currentUser.getRole() + "]");
        lblUser.setTextFill(Color.rgb(200, 200, 220));
        lblUser.setFont(Font.font("Arial", 13));

        Button btnLogout = new Button("Déconnexion");
        btnLogout.setStyle("""
            -fx-background-color: #e94560;
            -fx-text-fill: white;
            -fx-background-radius: 6;
            -fx-font-size: 12;
            -fx-cursor: hand;
            """);
        btnLogout.setOnAction(e -> {
            stage.setScene(null);
            new LoginView().show(stage);
        });

        bar.getChildren().addAll(title, spacer, lblUser, btnLogout);
        return bar;
    }

    private VBox buildSidebar(Stage stage) {
        VBox sidebar = new VBox(4);
        sidebar.setPrefWidth(220);
        sidebar.setPadding(new Insets(20, 10, 20, 10));
        sidebar.setStyle("-fx-background-color: #1a1a2e;");

        // Menu items: icône, label, fournisseur de Node
        Map<String, String[]> menus = new LinkedHashMap<>();
        menus.put("accueil",    new String[]{"🏠", "Accueil"});
        menus.put("cassettes",  new String[]{"📼", "Cassettes"});
        menus.put("titres",     new String[]{"🎞️", "Titres"});
        menus.put("categories", new String[]{"🏷️", "Catégories"});
        menus.put("abonnes",    new String[]{"👥", "Abonnés"});
        menus.put("locations",  new String[]{"📋", "Locations"});
        menus.put("retours",    new String[]{"↩️", "Retours"});
        menus.put("historique", new String[]{"📊", "Historique"});
        menus.put("contact",    new String[]{"📞", "Contact"});

        Label sectionLabel = new Label("NAVIGATION");
        sectionLabel.setFont(Font.font("Arial", 10));
        sectionLabel.setTextFill(Color.rgb(120, 120, 150));
        sectionLabel.setPadding(new Insets(0, 0, 8, 8));
        sidebar.getChildren().add(sectionLabel);

        for (Map.Entry<String, String[]> entry : menus.entrySet()) {
            String key = entry.getKey();
            String icon = entry.getValue()[0];
            String label = entry.getValue()[1];

            Button btn = createNavButton(icon + "  " + label);
            btn.setOnAction(e -> {
                setActiveButton(btn);
                showPage(buildPageFor(key));
            });
            sidebar.getChildren().add(btn);

            // Activer Accueil par défaut
            if (key.equals("accueil")) {
                setActiveButton(btn);
            }
        }

        return sidebar;
    }

    private Button createNavButton(String text) {
        Button btn = new Button(text);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(10, 14, 10, 14));
        btn.setFont(Font.font("Arial", 13));
        styleNavBtn(btn, false);
        return btn;
    }

    private void setActiveButton(Button btn) {
        if (activeBtn != null) styleNavBtn(activeBtn, false);
        activeBtn = btn;
        styleNavBtn(btn, true);
    }

    private void styleNavBtn(Button btn, boolean active) {
        if (active) {
            btn.setStyle("""
                -fx-background-color: #e94560;
                -fx-text-fill: white;
                -fx-background-radius: 8;
                -fx-cursor: hand;
                -fx-font-size: 13;
                """);
        } else {
            btn.setStyle("""
                -fx-background-color: transparent;
                -fx-text-fill: rgba(200,200,220,0.8);
                -fx-background-radius: 8;
                -fx-cursor: hand;
                -fx-font-size: 13;
                """);
            btn.setOnMouseEntered(e -> {
                if (btn != activeBtn) btn.setStyle("""
                    -fx-background-color: rgba(255,255,255,0.08);
                    -fx-text-fill: white;
                    -fx-background-radius: 8;
                    -fx-cursor: hand;
                    -fx-font-size: 13;
                    """);
            });
            btn.setOnMouseExited(e -> {
                if (btn != activeBtn) styleNavBtn(btn, false);
            });
        }
    }

    private Node buildPageFor(String key) {
        return switch (key) {
            case "accueil"    -> new AccueilView(currentUser).build();
            case "cassettes"  -> new CassetteView().build();
            case "titres"     -> new TitreView().build();
            case "categories" -> new CategorieView().build();
            case "abonnes"    -> new AbonneView().build();
            case "locations"  -> new LocationView().build();
            case "retours"    -> new RetourView().build();
            case "historique" -> new HistoriqueView().build();
            case "contact"    -> new ContactView().build();
            default           -> new AccueilView(currentUser).build();
        };
    }

    private void showPage(Node node) {
        contentArea.getChildren().setAll(node);
    }
}
