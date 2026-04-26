package clubvideo.view;

import clubvideo.dao.CategorieDAO;
import clubvideo.dao.TitreDAO;
import clubvideo.model.Categorie;
import clubvideo.model.Titre;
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
import java.util.List;

public class TitreView extends BaseView {

    private final TitreDAO dao = new TitreDAO();
    private final CategorieDAO catDAO = new CategorieDAO();
    private TableView<Titre> table;
    private ObservableList<Titre> data = FXCollections.observableArrayList();

    @SuppressWarnings("unchecked")
    public Node build() {
        BorderPane root = new BorderPane();
        root.setStyle(STYLE_DARK_BG);
        root.setPadding(new Insets(25));

        VBox header = new VBox(4);
        header.getChildren().addAll(
            pageTitle("🎞️", "Gestion des Titres"),
            subtitle("Catalogue des films disponibles")
        );

        TextField tfSearch = searchField();
        tfSearch.textProperty().addListener((obs, o, n) -> filterTable(n));
        Button btnAdd    = btn("➕ Ajouter",    STYLE_BTN_SUCCESS);
        Button btnEdit   = btn("✏️ Modifier",   STYLE_BTN_WARNING);
        Button btnDel    = btn("🗑️ Supprimer",  STYLE_BTN_DANGER);
        Button btnRefresh= btn("🔄 Actualiser", STYLE_BTN_NEUTRAL);

        btnAdd.setOnAction(e -> openForm(null));
        btnEdit.setOnAction(e -> { Titre t = table.getSelectionModel().getSelectedItem(); if (t != null) openForm(t); });
        btnDel.setOnAction(e -> deleteSelected());
        btnRefresh.setOnAction(e -> loadData());

        HBox actionBar = actionBar(tfSearch, btnAdd, btnEdit, btnDel, btnRefresh);

        table = new TableView<>(data);
        table.setStyle("-fx-background-color: rgba(255,255,255,0.04); -fx-background-radius: 10;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Titre,String> colTitre  = col("Titre", 200);
        TableColumn<Titre,String> colAuteur = col("Auteur / Réalisateur", 160);
        TableColumn<Titre,String> colCat    = col("Catégorie", 120);
        TableColumn<Titre,String> colAnnee  = col("Année", 70);
        TableColumn<Titre,String> colDuree  = col("Durée", 80);
        TableColumn<Titre,String> colSynop  = col("Synopsis", 250);

        colTitre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomTitre()));
        colAuteur.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAuteur()));
        colCat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLibelleCategorie()));
        colAnnee.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getAnnee())));
        colDuree.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDuree() + " min"));
        colSynop.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSynopsis() != null ? c.getValue().getSynopsis() : ""));

        table.getColumns().addAll(colTitre, colAuteur, colCat, colAnnee, colDuree, colSynop);
        table.setRowFactory(tv -> {
            TableRow<Titre> row = new TableRow<>();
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
        try { data.setAll(dao.findAll()); }
        catch (SQLException e) { alert(Alert.AlertType.ERROR, "Erreur", e.getMessage()); }
    }

    private void filterTable(String kw) {
        try {
            if (kw == null || kw.isEmpty()) data.setAll(dao.findAll());
            else data.setAll(dao.search(kw));
        } catch (SQLException ignored) {}
    }

    private void openForm(Titre existing) {
        List<Categorie> cats;
        try { cats = catDAO.findAll(); }
        catch (SQLException e) { alert(Alert.AlertType.ERROR, "Erreur", e.getMessage()); return; }

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Ajouter un titre" : "Modifier le titre");
        dialog.getDialogPane().setStyle("-fx-background-color: #1a1a2e;");
        dialog.getDialogPane().setMinWidth(480);

        GridPane form = new GridPane();
        form.setHgap(15); form.setVgap(12);
        form.setPadding(new Insets(20));

        TextField tfNom    = field("Nom du film");
        TextField tfAuteur = field("Réalisateur");
        TextField tfDuree  = field("Durée en minutes");
        TextField tfAnnee  = field("Année de sortie");
        ComboBox<Categorie> cbCat = combo();
        TextArea taSynop = textArea("Résumé du film...");

        cbCat.getItems().addAll(cats);

        if (existing != null) {
            tfNom.setText(existing.getNomTitre());
            tfAuteur.setText(existing.getAuteur());
            tfDuree.setText(String.valueOf(existing.getDuree()));
            tfAnnee.setText(String.valueOf(existing.getAnnee()));
            taSynop.setText(existing.getSynopsis());
            cats.stream().filter(c -> c.getId() == existing.getIdCategorie()).findFirst().ifPresent(cbCat::setValue);
        }

        int r = 0;
        form.add(label("Titre *"), 0, r);      form.add(tfNom, 1, r++);
        form.add(label("Auteur *"), 0, r);     form.add(tfAuteur, 1, r++);
        form.add(label("Catégorie *"), 0, r);  form.add(cbCat, 1, r++);
        form.add(label("Durée (min) *"), 0, r); form.add(tfDuree, 1, r++);
        form.add(label("Année"), 0, r);         form.add(tfAnnee, 1, r++);
        form.add(label("Synopsis"), 0, r);      form.add(taSynop, 1, r);
        GridPane.setHgrow(tfNom, Priority.ALWAYS);

        dialog.getDialogPane().setContent(form);
        ButtonType btnSave = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSave, ButtonType.CANCEL);

        dialog.setResultConverter(bt -> {
            if (bt == btnSave) {
                try {
                    Titre t = existing != null ? existing : new Titre();
                    t.setNomTitre(tfNom.getText().trim());
                    t.setAuteur(tfAuteur.getText().trim());
                    t.setDuree(Integer.parseInt(tfDuree.getText().trim()));
                    t.setAnnee(tfAnnee.getText().trim().isEmpty() ? 0 : Integer.parseInt(tfAnnee.getText().trim()));
                    t.setIdCategorie(cbCat.getValue().getId());
                    t.setSynopsis(taSynop.getText().trim());
                    if (existing == null) dao.insert(t);
                    else dao.update(t);
                    loadData();
                    alert(Alert.AlertType.INFORMATION, "Succès", "Titre enregistré !");
                } catch (Exception e) {
                    alert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void deleteSelected() {
        Titre t = table.getSelectionModel().getSelectedItem();
        if (t == null) { alert(Alert.AlertType.WARNING, "Sélection", "Veuillez sélectionner un titre."); return; }
        if (!confirm("Supprimer le titre \"" + t.getNomTitre() + "\" ?")) return;
        try { dao.delete(t.getId()); loadData(); }
        catch (SQLException e) { alert(Alert.AlertType.ERROR, "Erreur", e.getMessage()); }
    }

    private Label subtitle(String t) { Label l = new Label(t); l.setTextFill(Color.rgb(150,150,180)); l.setFont(Font.font("Arial",13)); return l; }
}
