package clubvideo.view;

import clubvideo.dao.AbonneDAO;
import clubvideo.dao.CassetteDAO;
import clubvideo.dao.LocationDAO;
import clubvideo.model.Abonne;
import clubvideo.model.Cassette;
import clubvideo.model.Location;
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
import java.util.List;

public class LocationView extends BaseView {

    private final LocationDAO locDAO  = new LocationDAO();
    private final AbonneDAO  abDAO   = new AbonneDAO();
    private final CassetteDAO casDAO = new CassetteDAO();

    private TableView<Location> table;
    private ObservableList<Location> data = FXCollections.observableArrayList();
    private ComboBox<String> cbFiltreStatut;

    @SuppressWarnings("unchecked")
    public Node build() {
        BorderPane root = new BorderPane();
        root.setStyle(STYLE_DARK_BG);
        root.setPadding(new Insets(25));

        VBox header = new VBox(4);
        header.getChildren().addAll(
            pageTitle("📋", "Gestion des Locations"),
            subtitle("Enregistrement et suivi des locations de cassettes")
        );

        // Filtres
        cbFiltreStatut = combo();
        cbFiltreStatut.getItems().addAll("TOUT", "EN_COURS", "RETOURNEE", "EN_RETARD");
        cbFiltreStatut.setValue("TOUT");
        cbFiltreStatut.setMaxWidth(160);
        cbFiltreStatut.setOnAction(e -> applyFilter());

        Button btnNew    = btn("➕ Nouvelle Location", STYLE_BTN_SUCCESS);
        Button btnRefresh= btn("🔄 Actualiser",        STYLE_BTN_NEUTRAL);
        Button btnDel    = btn("🗑️ Annuler",           STYLE_BTN_DANGER);

        btnNew.setOnAction(e -> openNewLocationForm());
        btnRefresh.setOnAction(e -> loadData());
        btnDel.setOnAction(e -> deleteSelected());

        HBox actionBar = actionBar(cbFiltreStatut, btnNew, btnDel, btnRefresh);

        // Alertes retard
        Label lblAlerte = new Label();
        lblAlerte.setFont(Font.font("Arial", 12));

        try {
            int nbRetard = locDAO.findEnRetard().size();
            if (nbRetard > 0) {
                lblAlerte.setText("⚠️  " + nbRetard + " cassette(s) en retard de retour !");
                lblAlerte.setTextFill(Color.rgb(255, 150, 50));
            }
        } catch (SQLException ignored) {}

        // Table
        table = new TableView<>(data);
        table.setStyle("-fx-background-color: rgba(255,255,255,0.04); -fx-background-radius: 10;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Location,String> colAbonne   = col("Abonné", 140);
        TableColumn<Location,String> colCassette = col("N° Cassette", 100);
        TableColumn<Location,String> colTitre    = col("Titre", 170);
        TableColumn<Location,String> colDateLoc  = col("Date Location", 110);
        TableColumn<Location,String> colDatePrev = col("Retour Prévu", 110);
        TableColumn<Location,String> colStatut   = col("Statut", 100);
        TableColumn<Location,String> colRetard   = col("Retard (j)", 90);
        TableColumn<Location,String> colMontant  = col("Montant", 90);

        colAbonne.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomAbonne()));
        colCassette.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNumeroCassette()));
        colTitre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomTitre()));
        colDateLoc.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDateLocation() != null ? c.getValue().getDateLocation().toString() : ""));
        colDatePrev.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDateRetourPrevue() != null ? c.getValue().getDateRetourPrevue().toString() : ""));
        colStatut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatut()));
        colMontant.setCellValueFactory(c -> new SimpleStringProperty(String.format("%,.0f FCFA", c.getValue().getMontant())));
        colRetard.setCellValueFactory(c -> {
            Location loc = c.getValue();
            if ("EN_COURS".equals(loc.getStatut()) && loc.getDateRetourPrevue() != null) {
                long j = java.time.temporal.ChronoUnit.DAYS.between(loc.getDateRetourPrevue(), LocalDate.now());
                return new SimpleStringProperty(j > 0 ? "+" + j + " j" : "-");
            }
            return new SimpleStringProperty("-");
        });

        // Colorisation statut
        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle(switch (item) {
                    case "EN_COURS"   -> "-fx-text-fill: #f7971e; -fx-font-weight: bold;";
                    case "RETOURNEE"  -> "-fx-text-fill: #00c896; -fx-font-weight: bold;";
                    case "EN_RETARD"  -> "-fx-text-fill: #e94560; -fx-font-weight: bold;";
                    default -> "-fx-text-fill: white;";
                });
            }
        });

        table.getColumns().addAll(colAbonne, colCassette, colTitre, colDateLoc, colDatePrev, colStatut, colRetard, colMontant);

        VBox content = new VBox(10, header, actionBar, lblAlerte, table);
        content.setStyle(STYLE_DARK_BG);
        root.setCenter(content);

        loadData();
        return root;
    }

    private void loadData() {
        try { data.setAll(locDAO.findAll()); }
        catch (SQLException e) { alert(Alert.AlertType.ERROR, "Erreur", e.getMessage()); }
    }

    private void applyFilter() {
        String f = cbFiltreStatut.getValue();
        try {
            List<Location> all = locDAO.findAll();
            if ("TOUT".equals(f)) data.setAll(all);
            else if ("EN_RETARD".equals(f)) data.setAll(locDAO.findEnRetard());
            else data.setAll(all.stream().filter(l -> f.equals(l.getStatut())).toList());
        } catch (SQLException ignored) {}
    }

    private void openNewLocationForm() {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Nouvelle Location");
        dialog.getDialogPane().setStyle("-fx-background-color: #1a1a2e;");
        dialog.getDialogPane().setMinWidth(500);

        List<Abonne> abonnes;
        List<Cassette> cassettes;
        try {
            abonnes   = abDAO.findAll();
            cassettes = casDAO.findDisponibles();
        } catch (SQLException e) { alert(Alert.AlertType.ERROR, "Erreur", e.getMessage()); return; }

        GridPane form = new GridPane();
        form.setHgap(15); form.setVgap(12);
        form.setPadding(new Insets(20));

        ComboBox<Abonne>   cbAbonne   = combo();
        ComboBox<Cassette> cbCassette = combo();
        DatePicker dpDate  = datePicker();
        DatePicker dpRetour= datePicker();
        TextField  tfMontant = field("Montant en FCFA");

        cbAbonne.getItems().addAll(abonnes);
        cbCassette.getItems().addAll(cassettes);
        dpDate.setValue(LocalDate.now());
        dpRetour.setValue(LocalDate.now().plusDays(7));
        tfMontant.setText("500");

        // Vérifier si abonné peut louer
        cbAbonne.setOnAction(e -> {
            Abonne a = cbAbonne.getValue();
            if (a != null && !a.peutLouer()) {
                alert(Alert.AlertType.WARNING, "Limite atteinte", a.getNomComplet() + " a déjà 3 cassettes louées !");
                cbAbonne.setValue(null);
            }
        });

        int r = 0;
        form.add(label("Abonné *"), 0, r);         form.add(cbAbonne, 1, r++);
        form.add(label("Cassette disponible *"), 0, r); form.add(cbCassette, 1, r++);
        form.add(label("Date location *"), 0, r);  form.add(dpDate, 1, r++);
        form.add(label("Date retour prévu *"), 0, r); form.add(dpRetour, 1, r++);
        form.add(label("Montant (FCFA)"), 0, r);   form.add(tfMontant, 1, r);
        GridPane.setHgrow(cbAbonne, Priority.ALWAYS);

        dialog.getDialogPane().setContent(form);

        ButtonType btnSave = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSave, ButtonType.CANCEL);

        dialog.setResultConverter(bt -> {
            if (bt == btnSave) {
                try {
                    if (cbAbonne.getValue() == null || cbCassette.getValue() == null) {
                        alert(Alert.AlertType.WARNING, "Champs requis", "Sélectionnez un abonné et une cassette.");
                        return null;
                    }
                    Location loc = new Location();
                    loc.setIdAbonne(cbAbonne.getValue().getId());
                    loc.setIdCassette(cbCassette.getValue().getId());
                    loc.setDateLocation(dpDate.getValue());
                    loc.setDateRetourPrevue(dpRetour.getValue());
                    loc.setMontant(Double.parseDouble(tfMontant.getText().trim().isEmpty() ? "0" : tfMontant.getText().trim()));
                    locDAO.insert(loc);
                    loadData();
                    alert(Alert.AlertType.INFORMATION, "Succès", "Location enregistrée avec succès !");
                } catch (Exception e) {
                    alert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void deleteSelected() {
        Location loc = table.getSelectionModel().getSelectedItem();
        if (loc == null) { alert(Alert.AlertType.WARNING, "Sélection", "Veuillez sélectionner une location."); return; }
        if (!confirm("Annuler la location de " + loc.getNomTitre() + " pour " + loc.getNomAbonne() + " ?")) return;
        try {
            locDAO.delete(loc.getId());
            loadData();
        } catch (SQLException e) {
            alert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
        }
    }

    private Label subtitle(String t) {
        Label l = new Label(t);
        l.setTextFill(Color.rgb(150, 150, 180));
        l.setFont(Font.font("Arial", 13));
        return l;
    }
}
