package clubvideo.view;

import clubvideo.dao.AbonneDAO;
import clubvideo.model.Abonne;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.sql.SQLException;
import java.time.LocalDate;

public class AbonneView extends BaseView {

    private final AbonneDAO dao = new AbonneDAO();
    private TableView<Abonne> table;
    private ObservableList<Abonne> data = FXCollections.observableArrayList();

    @SuppressWarnings("unchecked")
    public Node build() {
        BorderPane root = new BorderPane();
        root.setStyle(STYLE_DARK_BG);
        root.setPadding(new Insets(25));

        VBox header = new VBox(4);
        header.getChildren().addAll(
            pageTitle("👥", "Gestion des Abonnés"),
            subtitle("Gérez les abonnés du club — limite de 3 cassettes simultanées")
        );

        TextField tfSearch = searchField();
        tfSearch.textProperty().addListener((obs, o, n) -> filterTable(n));
        Button btnAdd    = btn("➕ Ajouter",   STYLE_BTN_SUCCESS);
        Button btnEdit   = btn("✏️ Modifier",  STYLE_BTN_WARNING);
        Button btnDel    = btn("🗑️ Supprimer", STYLE_BTN_DANGER);
        Button btnRefresh= btn("🔄 Actualiser",STYLE_BTN_NEUTRAL);

        btnAdd.setOnAction(e -> openForm(null));
        btnEdit.setOnAction(e -> { Abonne a = table.getSelectionModel().getSelectedItem(); if (a != null) openForm(a); });
        btnDel.setOnAction(e -> deleteSelected());
        btnRefresh.setOnAction(e -> loadData());

        HBox actionBar = actionBar(tfSearch, btnAdd, btnEdit, btnDel, btnRefresh);

        table = new TableView<>(data);
        table.setStyle("-fx-background-color: rgba(255,255,255,0.04); -fx-background-radius: 10;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Abonne,String> colNum    = col("N° Abonné",      90);
        TableColumn<Abonne,String> colPrenom = col("Prénom",         100);
        TableColumn<Abonne,String> colNom    = col("Nom",            100);
        TableColumn<Abonne,String> colAdr    = col("Adresse",        180);
        TableColumn<Abonne,String> colTel    = col("Téléphone",       90);
        TableColumn<Abonne,String> colEmail  = col("Email",          150);
        TableColumn<Abonne,String> colDate   = col("Abonnement",      100);
        TableColumn<Abonne,String> colNbLoc  = col("Cassettes",       70);
        TableColumn<Abonne,String> colActif  = col("Actif",           60);

        colNum.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNumeroAbonne()));
        colPrenom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPrenomAbonne()));
        colNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomAbonne()));
        colAdr.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAdresseAbonne()));
        colTel.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelephone()));
        colEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDateAbonnement() != null ? c.getValue().getDateAbonnement().toString() : ""));
        colNbLoc.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreLocation() + "/3"));
        colActif.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().isActif() ? "✅" : "❌"));

        // Couleur nb location
        colNbLoc.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setText(null); return; }
                setText(item);
                setStyle(item.startsWith("3") ? "-fx-text-fill: #e94560; -fx-font-weight: bold;" : "-fx-text-fill: #00c896; -fx-font-weight: bold;");
            }
        });

        table.getColumns().addAll(colNum, colPrenom, colNom, colAdr, colTel, colEmail, colDate, colNbLoc, colActif);
        table.setRowFactory(tv -> {
            TableRow<Abonne> row = new TableRow<>();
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

    private void openForm(Abonne existing) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Ajouter un abonné" : "Modifier l'abonné");
        dialog.getDialogPane().setStyle("-fx-background-color: #1a1a2e;");
        dialog.getDialogPane().setMinWidth(480);

        GridPane form = new GridPane();
        form.setHgap(15); form.setVgap(12);
        form.setPadding(new Insets(20));

        TextField tfNum    = field("AB-XXX");
        TextField tfNom    = field("Nom de famille");
        TextField tfPrenom = field("Prénom");
        TextField tfAdr    = field("Adresse complète");
        TextField tfTel    = field("Numéro de téléphone");
        TextField tfEmail  = field("Adresse email");
        DatePicker dpAbonnement = datePicker();
        DatePicker dpExpiration = datePicker();
        CheckBox cbActif = new CheckBox("Abonné actif");
        cbActif.setTextFill(Color.WHITE);
        cbActif.setSelected(true);

        if (existing != null) {
            tfNum.setText(existing.getNumeroAbonne());
            tfNom.setText(existing.getNomAbonne());
            tfPrenom.setText(existing.getPrenomAbonne());
            tfAdr.setText(existing.getAdresseAbonne());
            tfTel.setText(existing.getTelephone());
            tfEmail.setText(existing.getEmail());
            dpAbonnement.setValue(existing.getDateAbonnement());
            dpExpiration.setValue(existing.getDateExpiration());
            cbActif.setSelected(existing.isActif());
            tfNum.setDisable(true); // Pas modifier le numéro
        } else {
            dpAbonnement.setValue(LocalDate.now());
            dpExpiration.setValue(LocalDate.now().plusYears(1));
            try { tfNum.setText(dao.generateNumero()); } catch (SQLException ignored) {}
        }

        int r = 0;
        form.add(label("N° Abonné *"), 0, r);   form.add(tfNum, 1, r++);
        form.add(label("Nom *"), 0, r);          form.add(tfNom, 1, r++);
        form.add(label("Prénom *"), 0, r);       form.add(tfPrenom, 1, r++);
        form.add(label("Adresse *"), 0, r);      form.add(tfAdr, 1, r++);
        form.add(label("Téléphone"), 0, r);      form.add(tfTel, 1, r++);
        form.add(label("Email"), 0, r);          form.add(tfEmail, 1, r++);
        form.add(label("Date abonnement *"), 0, r); form.add(dpAbonnement, 1, r++);
        form.add(label("Date expiration"), 0, r);   form.add(dpExpiration, 1, r++);
        form.add(label("Statut"), 0, r);         form.add(cbActif, 1, r);

        GridPane.setHgrow(tfNom, Priority.ALWAYS);

        dialog.getDialogPane().setContent(form);

        ButtonType btnSave = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSave, ButtonType.CANCEL);

        dialog.setResultConverter(bt -> {
            if (bt == btnSave) {
                try {
                    Abonne a = existing != null ? existing : new Abonne();
                    a.setNumeroAbonne(tfNum.getText().trim());
                    a.setNomAbonne(tfNom.getText().trim().toUpperCase());
                    a.setPrenomAbonne(tfPrenom.getText().trim());
                    a.setAdresseAbonne(tfAdr.getText().trim());
                    a.setTelephone(tfTel.getText().trim());
                    a.setEmail(tfEmail.getText().trim());
                    a.setDateAbonnement(dpAbonnement.getValue());
                    a.setDateExpiration(dpExpiration.getValue());
                    a.setActif(cbActif.isSelected());
                    if (existing == null) dao.insert(a);
                    else dao.update(a);
                    loadData();
                    alert(Alert.AlertType.INFORMATION, "Succès", "Abonné enregistré avec succès !");
                } catch (Exception e) {
                    alert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
                }
            }
            return null;
        });

        dialog.showAndWait();
    }

    private void deleteSelected() {
        Abonne a = table.getSelectionModel().getSelectedItem();
        if (a == null) { alert(Alert.AlertType.WARNING, "Sélection", "Veuillez sélectionner un abonné."); return; }
        if (!confirm("Supprimer l'abonné " + a.getNomComplet() + " ?")) return;
        try {
            dao.delete(a.getId());
            loadData();
        } catch (SQLException e) {
            alert(Alert.AlertType.ERROR, "Erreur", e.getMessage());
        }
    }

    private Label subtitle(String text) {
        Label l = new Label(text);
        l.setTextFill(Color.rgb(150, 150, 180));
        l.setFont(Font.font("Arial", 13));
        return l;
    }
}
