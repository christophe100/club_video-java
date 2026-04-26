package clubvideo.view;

import clubvideo.dao.AbonneDAO;
import clubvideo.dao.CassetteDAO;
import clubvideo.dao.LocationDAO;
import clubvideo.model.Utilisateur;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.sql.SQLException;

public class AccueilView {

    private final Utilisateur user;

    public AccueilView(Utilisateur user) {
        this.user = user;
    }

    public Node build() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #12121f; -fx-background-color: #12121f;");

        VBox root = new VBox(30);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #12121f;");

        // En-tête
        VBox header = new VBox(6);
        Text welcome = new Text("Bienvenue, " + user.getNomComplet() + " 👋");
        welcome.setFont(Font.font("Arial", FontWeight.BOLD, 26));
        welcome.setFill(Color.WHITE);

        Text subtitle = new Text("Tableau de bord — Club Vidéo");
        subtitle.setFont(Font.font("Arial", 15));
        subtitle.setFill(Color.rgb(150, 150, 180));
        header.getChildren().addAll(welcome, subtitle);

        // Cartes statistiques
        HBox statsRow = new HBox(20);
        statsRow.setAlignment(Pos.CENTER_LEFT);

        try {
            int nbAbonnes   = new AbonneDAO().findAll().size();
            int nbCassettes = new CassetteDAO().findAll().size();
            int nbDispo     = new CassetteDAO().findDisponibles().size();
            int nbEnCours   = new LocationDAO().findEnCours().size();
            int nbRetard    = new LocationDAO().findEnRetard().size();

            statsRow.getChildren().addAll(
                statCard("👥", "Abonnés",         String.valueOf(nbAbonnes),  "#4facfe"),
                statCard("📼", "Cassettes",        String.valueOf(nbCassettes),"#6c63ff"),
                statCard("✅", "Disponibles",      String.valueOf(nbDispo),    "#00c896"),
                statCard("📋", "Locations actives",String.valueOf(nbEnCours),  "#f7971e"),
                statCard("⚠️", "En retard",        String.valueOf(nbRetard),   "#e94560")
            );
        } catch (SQLException e) {
            statsRow.getChildren().add(errLabel("Impossible de charger les statistiques: " + e.getMessage()));
        }

        // Description de l'application
        VBox descBox = new VBox(12);
        descBox.setPadding(new Insets(24));
        descBox.setStyle("-fx-background-color: rgba(255,255,255,0.05); -fx-background-radius: 12;");

        Text descTitle = new Text("🎬 À propos de cette application");
        descTitle.setFont(Font.font("Arial", FontWeight.BOLD, 17));
        descTitle.setFill(Color.WHITE);

        String[] features = {
            "📼  Gestion complète du catalogue de cassettes vidéo (ajout, modification, suppression)",
            "🎞️  Gestion des titres et des catégories de films",
            "👥  Gestion des abonnés avec carte d'abonné (max 3 cassettes simultanées)",
            "📋  Enregistrement des locations avec date de retour prévue",
            "↩️  Enregistrement des retours avec calcul automatique des pénalités",
            "📊  Historique complet des locations par abonné",
            "🔒  Authentification sécurisée (SHA-256) avec gestion des rôles",
            "⚠️  Alertes automatiques pour les cassettes en retard"
        };

        descBox.getChildren().add(descTitle);
        for (String f : features) {
            Label lbl = new Label(f);
            lbl.setTextFill(Color.rgb(200, 200, 220));
            lbl.setFont(Font.font("Arial", 13));
            descBox.getChildren().add(lbl);
        }

        // Règles métier
        VBox rulesBox = new VBox(10);
        rulesBox.setPadding(new Insets(20));
        rulesBox.setStyle("-fx-background-color: rgba(233,69,96,0.1); -fx-background-radius: 12; -fx-border-color: #e94560; -fx-border-radius: 12; -fx-border-width: 1;");

        Text rulesTitle = new Text("📌 Règles métier");
        rulesTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        rulesTitle.setFill(Color.rgb(233, 69, 96));

        String[] rules = {
            "• Un abonné ne peut pas avoir plus de 3 cassettes louées simultanément",
            "• Pour un même titre, il peut exister plusieurs cassettes (exemplaires physiques)",
            "• Chaque titre appartient à une seule catégorie",
            "• On ne garde que la dernière date de location pour un abonné et une cassette donnée",
            "• Un abonné peut louer plusieurs cassettes, et plusieurs fois la même cassette"
        };

        rulesBox.getChildren().add(rulesTitle);
        for (String r : rules) {
            Label lbl = new Label(r);
            lbl.setTextFill(Color.rgb(220, 180, 190));
            lbl.setFont(Font.font("Arial", 13));
            rulesBox.getChildren().add(lbl);
        }

        root.getChildren().addAll(header, statsRow, descBox, rulesBox);
        scroll.setContent(root);
        return scroll;
    }

    private VBox statCard(String icon, String label, String value, String color) {
        VBox card = new VBox(6);
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(170);
        card.setPrefHeight(110);
        card.setPadding(new Insets(16));
        card.setStyle(String.format("""
            -fx-background-color: rgba(255,255,255,0.06);
            -fx-background-radius: 12;
            -fx-border-color: %s;
            -fx-border-radius: 12;
            -fx-border-width: 1.5;
            """, color));

        Text iconText = new Text(icon);
        iconText.setFont(Font.font(26));

        Text valueText = new Text(value);
        valueText.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        valueText.setFill(Color.web(color));

        Label lblLabel = new Label(label);
        lblLabel.setTextFill(Color.rgb(180, 180, 200));
        lblLabel.setFont(Font.font("Arial", 12));

        card.getChildren().addAll(iconText, valueText, lblLabel);
        return card;
    }

    private Label errLabel(String msg) {
        Label l = new Label(msg);
        l.setTextFill(Color.rgb(255, 100, 100));
        return l;
    }
}
