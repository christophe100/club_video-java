package clubvideo.view;

import clubvideo.dao.CassetteDAO;
import clubvideo.dao.TitreDAO;
import clubvideo.model.Cassette;
import clubvideo.model.Titre;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class CassetteView extends BaseView {

    private final CassetteDAO dao = new CassetteDAO();
    private final TitreDAO titreDAO = new TitreDAO();
    private TableView<Cassette> table;
    private ObservableList<Cassette> data = FXCollections.observableArrayList();
    private TextField tfSearch;

    // Formulaire
    private TextField tfNumero, tfPrix;
    private DatePicker dpAchat;
    private ComboBox<Titre> cbTitre;
    private ComboBox<String> cbEtat;
    private Cassette selected = null;

    @SuppressWarnings("unchecked")
    public Node build() {
        BorderPane root = new BorderPane();
        root.setStyle(STYLE_DARK_BG);
        root.setPadding(new Insets(25));

        // Titre de page
        VBox header = new VBox(4);
        header.getChildren().addAll(
            pageTitle("📼", "Gestion des Cassettes"),
            buildSubtitle()
        );

        // Barre d'action
        tfSearch = searchField();
        tfSearch.textProperty().addListener((obs, o, n) -> filterTable(n));
        Button btnAdd    = btn("➕ Ajouter",    STYLE_BTN_SUCCESS);
        Button btnEdit   = btn("✏️ Modifier",   STYLE_BTN_WARNING);
        Button btnDel    = btn("🗑️ Supprimer",  STYLE_BTN_DANGER);
        Button btnRefresh= btn("🔄 Actualiser", STYLE_BTN_NEUTRAL);

        btnAdd.setOnAction(e -> openForm(null));
        btnEdit.setOnAction(e -> { if (table.getSelectionModel().getSelectedItem() != null) openForm(table.getSelectionModel().getSelectedItem()); });
        btnDel.setOnAction(e -> deleteSelected());
        btnRefresh.setOnAction(e -> loadData());

        HBox actionBar = actionBar(tfSearch, btnAdd, btnEdit, btnDel, btnRefresh);

        // Table
        table = new TableView<>(data);
        table.setStyle("""
            -fx-background-color: rgba(255,255,255,0.04);
            -fx-background-radius: 10;
            """);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Cassette, String> colNum   = new TableColumn<>("N° Cassette");
        TableColumn<Cassette, String> colTitre = new TableColumn<>("Titre");
        TableColumn<Cassette, String> colAuteur= new TableColumn<>("Auteur");
        TableColumn<Cassette, String> colCat   = new TableColumn<>("Catégorie");
        TableColumn<Cassette, String> colDuree = new TableColumn<>("Durée");
        TableColumn<Cassette, String> colPrix  = new TableColumn<>("Prix (FCFA)");
        TableColumn<Cassette, String> colAchat = new TableColumn<>("Date Achat");
        TableColumn<Cassette, String> colEtat  = new TableColumn<>("État");

        colNum.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNumeroCassette()));
        colTitre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomTitre()));
        colAuteur.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAuteur()));
        colCat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLibelleCategorie()));
        colDuree.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDuree() + " min"));
        colPrix.setCellValueFactory(c -> new SimpleStringProperty(String.format("%,.0f", c.getValue().getPrix())));
        colAchat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDateAchat() != null ? c.getValue().getDateAchat().toString() : ""));
        colEtat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEtat()));

        // Coloration selon état
        colEtat.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); setStyle(""); return; }
                setText(item);
                setStyle(switch (item) {
                    case "DISPONIBLE"   -> "-fx-text-fill: #00c896; -fx-font-weight: bold;";
                    case "LOUEE"        -> "-fx-text-fill: #f7971e; -fx-font-weight: bold;";
                    case "HORS_SERVICE" -> "-fx-text-fill: #e94560; -fx-font-weight: bold;";
                    default -> "-fx-text-fill: white;";
                });
            }
        });

        styleTableColumns(colNum, colTitre, colAuteur, colCat, colDuree, colPrix, colAchat, colEtat);
        table.getColumns().addAll(colNum, colTitre, colAuteur, colCat, colDuree, colPrix, colAchat, colEtat);

        // Double-click pour modifier
        table.setRowFactory(tv -> {
            TableRow<Cassette> row = new TableRow<>();
            row.setOnMouseClicked(e -> { if (e.getClickCount() == 2 && !row.isEmpty()) openForm(row.getItem()); });
            return row;
        });

        VBox content = new VBox(12, header, actionBar, table);
        content.setStyle(STYLE_DARK_BG);
        root.setCenter(content);

        loadData();
        return root;
    }

    private void loadData() {
        try {
            data.setAll(dao.findAll());
        } catch (SQLException e) {
            alert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
        }
    }

    private void filterTable(String keyword) {
        try {
            if (keyword == null || keyword.isEmpty()) data.setAll(dao.findAll());
            else data.setAll(dao.search(keyword));
        } catch (SQLException e) { /* silencieux */ }
    }

    private void openForm(Cassette existing) {
        selected = existing;
        Dialog<Cassette> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Ajouter une cassette" : "Modifier la cassette");
        dialog.getDialogPane().setStyle("-fx-background-color: #1a1a2e;");

        // Charger les titres
        List<Titre> titres;
        try { titres = titreDAO.findAll(); }
        catch (SQLException e) { alert(Alert.AlertType.ERROR, "Erreur", e.getMessage()); return; }

        GridPane form = new GridPane();
        form.setHgap(15); form.setVgap(12);
        form.setPadding(new Insets(20));

        tfNumero = field("Ex: CAS-011");
        tfPrix   = field("Prix en FCFA");
        dpAchat  = datePicker();
        cbTitre  = combo();
        cbEtat   = combo();

        cbTitre.getItems().addAll(titres);
        cbEtat.getItems().addAll("DISPONIBLE", "LOUEE", "HORS_SERVICE");
        cbEtat.setValue("DISPONIBLE");

        if (existing != null) {
            tfNumero.setText(existing.getNumeroCassette());
            tfPrix.setText(String.valueOf(existing.getPrix()));
            dpAchat.setValue(existing.getDateAchat());
            cbEtat.setValue(existing.getEtat());
            titres.stream().filter(t -> t.getId() == existing.getIdTitre()).findFirst().ifPresent(cbTitre::setValue);
        } else {
            dpAchat.setValue(LocalDate.now());
        }

        int r = 0;
        form.add(label("N° Cassette *"), 0, r); form.add(tfNumero, 1, r++);
        form.add(label("Titre *"), 0, r);       form.add(cbTitre, 1, r++);
        form.add(label("Prix (FCFA) *"), 0, r); form.add(tfPrix, 1, r++);
        form.add(label("Date d'achat *"), 0, r); form.add(dpAchat, 1, r++);
        form.add(label("État"), 0, r);           form.add(cbEtat, 1, r);

        GridPane.setHgrow(tfNumero, Priority.ALWAYS);
        GridPane.setHgrow(cbTitre, Priority.ALWAYS);

        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().setMinWidth(450);

        ButtonType btnSave = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSave, ButtonType.CANCEL);

        dialog.setResultConverter(bt -> {
            if (bt == btnSave) {
                try {
                    Cassette c = existing != null ? existing : new Cassette();
                    c.setNumeroCassette(tfNumero.getText().trim());
                    c.setPrix(Double.parseDouble(tfPrix.getText().trim()));
                    c.setDateAchat(dpAchat.getValue());
                    c.setEtat(cbEtat.getValue());
                    c.setIdTitre(cbTitre.getValue().getId());
                    if (existing == null) dao.insert(c);
                    else dao.update(c);
                    loadData();
                    alert(Alert.AlertType.INFORMATION, "Succès", "Cassette enregistrée avec succès !");
                } catch (Exception e) {
                    alert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void deleteSelected() {
        Cassette c = table.getSelectionModel().getSelectedItem();
        if (c == null) { alert(Alert.AlertType.WARNING, "Sélection", "Veuillez sélectionner une cassette."); return; }
        if (!confirm("Supprimer la cassette " + c.getNumeroCassette() + " ?")) return;
        try {
            dao.delete(c.getId());
            loadData();
            alert(Alert.AlertType.INFORMATION, "Supprimé", "Cassette supprimée.");
        } catch (SQLException e) {
            alert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
        }
    }

    private Label buildSubtitle() {
        Label l = new Label("Gérez le stock de cassettes vidéo — double-clic pour modifier");
        l.setTextFill(Color.rgb(150, 150, 180));
        l.setFont(Font.font("Arial", 13));
        return l;
    }

    @SafeVarargs
    private void styleTableColumns(TableColumn<Cassette, String>... cols) {
        for (TableColumn<Cassette, String> col : cols) {
            col.setStyle("-fx-text-fill: white;");
        }
    }
}
