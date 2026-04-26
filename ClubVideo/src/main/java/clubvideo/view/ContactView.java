package clubvideo.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

public class ContactView extends BaseView {

    public Node build() {
        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #12121f; -fx-background-color: #12121f;");

        VBox root = new VBox(30);
        root.setPadding(new Insets(40));
        root.setStyle("-fx-background-color: #12121f;");
        root.setAlignment(Pos.TOP_CENTER);

        // En-tête
        VBox header = new VBox(6);
        header.setAlignment(Pos.CENTER);
        header.getChildren().addAll(
            pageTitle("📞", "Contact & Support"),
            subtitle("Informations de contact pour assistance technique")
        );

        // Carte de contact
        VBox card = new VBox(16);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(40));
        card.setMaxWidth(600);
        card.setStyle("""
            -fx-background-color: rgba(255,255,255,0.06);
            -fx-background-radius: 16;
            -fx-border-color: rgba(233,69,96,0.4);
            -fx-border-radius: 16;
            -fx-border-width: 1;
            """);

        Text orgIcon = new Text("🏫");
        orgIcon.setFont(Font.font(50));

        Text orgName = new Text("HIT-T — Formation Facile");
        orgName.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        orgName.setFill(Color.WHITE);

        addContactRow(card, orgIcon, orgName);

        addInfo(card, "📱", "Téléphone", "97 31 77 52");
        addInfo(card, "📧", "Email", "formationfacile.hitt.tg@gmail.com");
        addInfo(card, "🌍", "Pays", "Togo — Lomé");
        addInfo(card, "📚", "Formation", "Informatique — Applications POO");
        addInfo(card, "💻", "Technologies", "Java FX · JDBC · MySQL · MERISE");

        // Séparateur
        HBox sep = new HBox();
        sep.setStyle("-fx-background-color: rgba(255,255,255,0.1);");
        sep.setPrefHeight(1);

        // Note sur le projet
        VBox noteBox = new VBox(10);
        noteBox.setMaxWidth(600);
        noteBox.setPadding(new Insets(24));
        noteBox.setStyle("""
            -fx-background-color: rgba(76,172,254,0.1);
            -fx-background-radius: 12;
            -fx-border-color: rgba(76,172,254,0.3);
            -fx-border-radius: 12;
            -fx-border-width: 1;
            """);

        Text noteTitle = new Text("📝 À propos du projet");
        noteTitle.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        noteTitle.setFill(Color.rgb(76, 172, 254));

        String[] notes = {
            "Ce projet est un devoir académique de gestion d'un club de location de cassettes vidéo.",
            "Il illustre les concepts de modélisation MERISE, de base de données relationnelle et de développement d'interfaces graphiques avec JavaFX.",
            "Architecture MVC : Modèles, DAOs JDBC, Vues JavaFX.",
            "Base de données MySQL avec triggers, vues et contraintes d'intégrité.",
            "Authentification sécurisée par hachage SHA-256."
        };

        noteBox.getChildren().add(noteTitle);
        for (String n : notes) {
            Label l = new Label("• " + n);
            l.setTextFill(Color.rgb(180, 210, 240));
            l.setFont(Font.font("Arial", 13));
            l.setWrapText(true);
            noteBox.getChildren().add(l);
        }

        root.getChildren().addAll(header, card, noteBox);
        scroll.setContent(root);
        return scroll;
    }

    private void addContactRow(VBox parent, Node... nodes) { /* skip inline cards */ }

    private void addInfo(VBox parent, String icon, String label, String value) {
        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setPadding(new Insets(10, 0, 10, 0));
        row.setStyle("-fx-border-color: rgba(255,255,255,0.06); -fx-border-width: 0 0 1 0;");

        Label lblIcon  = new Label(icon);
        lblIcon.setFont(Font.font(20));
        lblIcon.setMinWidth(30);

        Label lblLabel = new Label(label + " :");
        lblLabel.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        lblLabel.setTextFill(Color.rgb(150, 150, 200));
        lblLabel.setMinWidth(110);

        Label lblValue = new Label(value);
        lblValue.setFont(Font.font("Arial", 14));
        lblValue.setTextFill(Color.WHITE);

        row.getChildren().addAll(lblIcon, lblLabel, lblValue);
        parent.getChildren().add(row);
    }

    private Label subtitle(String t) { Label l = new Label(t); l.setTextFill(Color.rgb(150,150,180)); l.setFont(Font.font("Arial",13)); return l; }
}
