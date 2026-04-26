package clubvideo.view;

import clubvideo.dao.CategorieDAO;
import clubvideo.model.Categorie;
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

public class CategorieView extends BaseView {

    private final CategorieDAO dao = new CategorieDAO();
    private TableView<Categorie> table;
    private ObservableList<Categorie> data = FXCollections.observableArrayList();

    @SuppressWarnings("unchecked")
    public Node build() {
        BorderPane root = new BorderPane();
        root.setStyle(STYLE_DARK_BG);
        root.setPadding(new Insets(25));

        VBox header = new VBox(4);
        Label sub = new Label("Gérez les catégories de films");
        sub.setTextFill(Color.rgb(150, 150, 180)); sub.setFont(Font.font("Arial", 13));
        header.getChildren().addAll(pageTitle("🏷️", "Gestion des Catégories"), sub);

        Button btnAdd    = btn("➕ Ajouter",    STYLE_BTN_SUCCESS);
        Button btnEdit   = btn("✏️ Modifier",   STYLE_BTN_WARNING);
        Button btnDel    = btn("🗑️ Supprimer",  STYLE_BTN_DANGER);
        Button btnRefresh= btn("🔄 Actualiser", STYLE_BTN_NEUTRAL);

        btnAdd.setOnAction(e -> openForm(null));
        btnEdit.setOnAction(e -> { Categorie c = table.getSelectionModel().getSelectedItem(); if (c != null) openForm(c); });
        btnDel.setOnAction(e -> deleteSelected());
        btnRefresh.setOnAction(e -> loadData());

        HBox actionBar = actionBar(btnAdd, btnEdit, btnDel, btnRefresh);

        table = new TableView<>(data);
        table.setStyle("-fx-background-color: rgba(255,255,255,0.04); -fx-background-radius: 10;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setMaxHeight(400);

        TableColumn<Categorie,String> colCode    = col("Code", 80);
        TableColumn<Categorie,String> colLibelle = col("Libellé", 150);
        TableColumn<Categorie,String> colDesc    = col("Description", 400);

        colCode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCode()));
        colLibelle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLibelle()));
        colDesc.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescription() != null ? c.getValue().getDescription() : ""));

        table.getColumns().addAll(colCode, colLibelle, colDesc);
        table.setRowFactory(tv -> {
            TableRow<Categorie> row = new TableRow<>();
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

    private void openForm(Categorie existing) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Ajouter une catégorie" : "Modifier la catégorie");
        dialog.getDialogPane().setStyle("-fx-background-color: #1a1a2e;");

        GridPane form = new GridPane();
        form.setHgap(15); form.setVgap(12);
        form.setPadding(new Insets(20));

        TextField tfCode    = field("Ex: ACT");
        TextField tfLibelle = field("Nom de la catégorie");
        TextArea  taDesc    = textArea("Description...");

        if (existing != null) {
            tfCode.setText(existing.getCode());
            tfLibelle.setText(existing.getLibelle());
            taDesc.setText(existing.getDescription());
        }

        form.add(label("Code *"), 0, 0);       form.add(tfCode, 1, 0);
        form.add(label("Libellé *"), 0, 1);    form.add(tfLibelle, 1, 1);
        form.add(label("Description"), 0, 2);  form.add(taDesc, 1, 2);
        GridPane.setHgrow(tfLibelle, Priority.ALWAYS);

        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().setMinWidth(420);

        ButtonType btnSave = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSave, ButtonType.CANCEL);

        dialog.setResultConverter(bt -> {
            if (bt == btnSave) {
                try {
                    Categorie c = existing != null ? existing : new Categorie();
                    c.setCode(tfCode.getText().trim().toUpperCase());
                    c.setLibelle(tfLibelle.getText().trim());
                    c.setDescription(taDesc.getText().trim());
                    if (existing == null) dao.insert(c);
                    else dao.update(c);
                    loadData();
                    alert(Alert.AlertType.INFORMATION, "Succès", "Catégorie enregistrée !");
                } catch (Exception e) {
                    alert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void deleteSelected() {
        Categorie c = table.getSelectionModel().getSelectedItem();
        if (c == null) { alert(Alert.AlertType.WARNING, "Sélection", "Veuillez sélectionner une catégorie."); return; }
        if (!confirm("Supprimer la catégorie \"" + c.getLibelle() + "\" ?")) return;
        try { dao.delete(c.getId()); loadData(); }
        catch (SQLException e) { alert(Alert.AlertType.ERROR, "Erreur", e.getMessage()); }
    }
}
