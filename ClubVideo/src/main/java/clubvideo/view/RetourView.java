package clubvideo.view;

import clubvideo.dao.LocationDAO;
import clubvideo.model.Location;
import clubvideo.model.Retour;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class RetourView extends BaseView {

    private final LocationDAO locDAO = new LocationDAO();
    private TableView<Location> tableEnCours;
    private TableView<Retour> tableRetours;
    private ObservableList<Location> dataEnCours = FXCollections.observableArrayList();
    private ObservableList<Retour> dataRetours   = FXCollections.observableArrayList();

    @SuppressWarnings("unchecked")
    public Node build() {
        BorderPane root = new BorderPane();
        root.setStyle(STYLE_DARK_BG);
        root.setPadding(new Insets(25));

        VBox header = new VBox(4);
        header.getChildren().addAll(
            pageTitle("↩️", "Enregistrement des Retours"),
            subtitle("Sélectionnez une location en cours et enregistrez le retour")
        );

        // ---- Section: Locations en cours ----
        Label titreEnCours = sectionTitle("📋 Locations en cours");

        tableEnCours = new TableView<>(dataEnCours);
        tableEnCours.setStyle("-fx-background-color: rgba(255,255,255,0.04); -fx-background-radius: 10;");
        tableEnCours.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tableEnCours.setPrefHeight(230);

        TableColumn<Location,String> colAbonne   = col("Abonné", 160);
        TableColumn<Location,String> colCassette = col("N° Cassette", 110);
        TableColumn<Location,String> colTitre    = col("Titre", 180);
        TableColumn<Location,String> colDateLoc  = col("Date Location", 110);
        TableColumn<Location,String> colDatePrev = col("Retour Prévu", 110);
        TableColumn<Location,String> colRetard   = col("Retard", 100);

        colAbonne.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomAbonne()));
        colCassette.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNumeroCassette()));
        colTitre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomTitre()));
        colDateLoc.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDateLocation() != null ? c.getValue().getDateLocation().toString() : ""));
        colDatePrev.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDateRetourPrevue() != null ? c.getValue().getDateRetourPrevue().toString() : ""));
        colRetard.setCellValueFactory(c -> {
            Location loc = c.getValue();
            if (loc.getDateRetourPrevue() != null) {
                long j = ChronoUnit.DAYS.between(loc.getDateRetourPrevue(), LocalDate.now());
                return new SimpleStringProperty(j > 0 ? "⚠️ +" + j + " jours" : "✅ À temps");
            }
            return new SimpleStringProperty("-");
        });
        colRetard.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); return; }
                setText(item);
                setStyle(item.startsWith("⚠️") ? "-fx-text-fill: #e94560; -fx-font-weight:bold;" : "-fx-text-fill: #00c896; -fx-font-weight:bold;");
            }
        });

        tableEnCours.getColumns().addAll(colAbonne, colCassette, colTitre, colDateLoc, colDatePrev, colRetard);

        Button btnRetour = btn("✅ Enregistrer le Retour", STYLE_BTN_SUCCESS);
        Button btnRefresh = btn("🔄 Actualiser", STYLE_BTN_NEUTRAL);
        btnRetour.setOnAction(e -> enregistrerRetour());
        btnRefresh.setOnAction(e -> loadData());
        HBox bar1 = actionBar(btnRetour, btnRefresh);

        // ---- Section: Historique des retours ----
        Label titreRetours = sectionTitle("📜 Historique des Retours");

        tableRetours = new TableView<>(dataRetours);
        tableRetours.setStyle("-fx-background-color: rgba(255,255,255,0.04); -fx-background-radius: 10;");
        tableRetours.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tableRetours.setPrefHeight(200);

        TableColumn<Retour,String> rColAbonne   = col("Abonné", 160);
        TableColumn<Retour,String> rColCassette = col("N° Cassette", 110);
        TableColumn<Retour,String> rColTitre    = col("Titre", 180);
        TableColumn<Retour,String> rColDate     = col("Date Retour", 110);
        TableColumn<Retour,String> rColPenalite = col("Pénalité (FCFA)", 120);

        rColAbonne.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomAbonne()));
        rColCassette.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNumeroCassette()));
        rColTitre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomTitre()));
        rColDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDateRetour() != null ? c.getValue().getDateRetour().toString() : ""));
        rColPenalite.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPenalite() > 0 ? String.format("%,.0f", c.getValue().getPenalite()) : "—"));

        tableRetours.getColumns().addAll(rColAbonne, rColCassette, rColTitre, rColDate, rColPenalite);

        VBox content = new VBox(14, header, titreEnCours, tableEnCours, bar1, titreRetours, tableRetours);
        content.setStyle(STYLE_DARK_BG);
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: #12121f; -fx-background-color: #12121f;");

        root.setCenter(scroll);
        loadData();
        return root;
    }

    private void loadData() {
        try {
            dataEnCours.setAll(locDAO.findEnCours());
            dataRetours.setAll(locDAO.findAllRetours());
        } catch (SQLException e) { alert(Alert.AlertType.ERROR, "Erreur", e.getMessage()); }
    }

    private void enregistrerRetour() {
        Location loc = tableEnCours.getSelectionModel().getSelectedItem();
        if (loc == null) { alert(Alert.AlertType.WARNING, "Sélection", "Veuillez sélectionner une location en cours."); return; }

        // Calculer pénalité automatique (100 FCFA / jour de retard)
        long retardJours = 0;
        if (loc.getDateRetourPrevue() != null) {
            retardJours = Math.max(0, ChronoUnit.DAYS.between(loc.getDateRetourPrevue(), LocalDate.now()));
        }
        double penalite = retardJours * 100.0;

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Enregistrer le Retour");
        dialog.getDialogPane().setStyle("-fx-background-color: #1a1a2e;");
        dialog.getDialogPane().setMinWidth(450);

        GridPane form = new GridPane();
        form.setHgap(15); form.setVgap(12);
        form.setPadding(new Insets(20));

        Label lblAbonne   = infoLabel(loc.getNomAbonne());
        Label lblCassette = infoLabel(loc.getNumeroCassette() + " — " + loc.getNomTitre());
        DatePicker dpRetour = datePicker();
        dpRetour.setValue(LocalDate.now());
        TextField tfPenalite = field("0");
        tfPenalite.setText(String.valueOf((int) penalite));
        TextArea taObs = textArea("Observations (état de la cassette, remarques...)");

        if (retardJours > 0) {
            Label lblRetard = new Label("⚠️  Retard de " + retardJours + " jour(s) — pénalité suggérée : " + (int)penalite + " FCFA");
            lblRetard.setTextFill(Color.rgb(255, 150, 50));
            form.add(lblRetard, 0, 0, 2, 1);
        }

        int r = retardJours > 0 ? 1 : 0;
        form.add(label("Abonné"), 0, r);          form.add(lblAbonne, 1, r++);
        form.add(label("Cassette"), 0, r);         form.add(lblCassette, 1, r++);
        form.add(label("Date de retour *"), 0, r); form.add(dpRetour, 1, r++);
        form.add(label("Pénalité (FCFA)"), 0, r);  form.add(tfPenalite, 1, r++);
        form.add(label("Observations"), 0, r);     form.add(taObs, 1, r);
        GridPane.setHgrow(taObs, Priority.ALWAYS);

        dialog.getDialogPane().setContent(form);

        ButtonType btnSave = new ButtonType("Confirmer le retour", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSave, ButtonType.CANCEL);

        dialog.setResultConverter(bt -> {
            if (bt == btnSave) {
                try {
                    Retour ret = new Retour();
                    ret.setIdLocation(loc.getId());
                    ret.setIdAbonne(loc.getIdAbonne());
                    ret.setIdCassette(loc.getIdCassette());
                    ret.setDateRetour(dpRetour.getValue());
                    ret.setPenalite(Double.parseDouble(tfPenalite.getText().trim().isEmpty() ? "0" : tfPenalite.getText().trim()));
                    ret.setObservations(taObs.getText());
                    locDAO.enregistrerRetour(ret);
                    locDAO.marquerRetournee(loc.getId(), dpRetour.getValue());
                    loadData();
                    alert(Alert.AlertType.INFORMATION, "Retour enregistré", "La cassette a été retournée avec succès !");
                } catch (Exception e) {
                    alert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    private Label sectionTitle(String t) {
        Label l = new Label(t);
        l.setFont(Font.font("Arial", javafx.scene.text.FontWeight.BOLD, 15));
        l.setTextFill(Color.WHITE);
        l.setPadding(new Insets(10, 0, 4, 0));
        return l;
    }

    private Label infoLabel(String t) {
        Label l = new Label(t);
        l.setTextFill(Color.rgb(200, 200, 240));
        l.setFont(Font.font("Arial", 13));
        return l;
    }

    private Label subtitle(String t) {
        Label l = new Label(t);
        l.setTextFill(Color.rgb(150, 150, 180));
        l.setFont(Font.font("Arial", 13));
        return l;
    }
}
