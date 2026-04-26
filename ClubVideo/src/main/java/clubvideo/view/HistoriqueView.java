package clubvideo.view;

import clubvideo.dao.AbonneDAO;
import clubvideo.dao.LocationDAO;
import clubvideo.model.Abonne;
import clubvideo.model.Location;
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
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.sql.SQLException;
import java.util.List;

// ============================================================
// HISTORIQUE VIEW
// ============================================================
public class HistoriqueView extends BaseView {

    private final LocationDAO locDAO = new LocationDAO();
    private final AbonneDAO abDAO   = new AbonneDAO();
    private TableView<Location> table;
    private ObservableList<Location> data = FXCollections.observableArrayList();

    @SuppressWarnings("unchecked")
    public Node build() {
        BorderPane root = new BorderPane();
        root.setStyle(STYLE_DARK_BG);
        root.setPadding(new Insets(25));

        VBox header = new VBox(4);
        Label sub = new Label("Historique complet de toutes les locations");
        sub.setTextFill(Color.rgb(150,150,180)); sub.setFont(Font.font("Arial",13));
        header.getChildren().addAll(pageTitle("📊","Historique des Locations"), sub);

        // Filtre par abonné
        ComboBox<Abonne> cbAbonne = combo();
        cbAbonne.setPromptText("Filtrer par abonné...");
        cbAbonne.setMaxWidth(250);
        try { cbAbonne.getItems().addAll(abDAO.findAll()); }
        catch (SQLException ignored) {}

        Button btnFiltrer = btn("🔍 Filtrer", STYLE_BTN_PRIMARY);
        Button btnTout    = btn("📋 Tout afficher", STYLE_BTN_NEUTRAL);
        Button btnRefresh = btn("🔄 Actualiser", STYLE_BTN_NEUTRAL);

        btnFiltrer.setOnAction(e -> {
            Abonne a = cbAbonne.getValue();
            if (a != null) {
                try { data.setAll(locDAO.findByAbonne(a.getId())); }
                catch (SQLException ex) { alert(Alert.AlertType.ERROR,"Erreur",ex.getMessage()); }
            }
        });
        btnTout.setOnAction(e -> { cbAbonne.setValue(null); loadData(); });
        btnRefresh.setOnAction(e -> loadData());

        HBox actionBar = actionBar(cbAbonne, btnFiltrer, btnTout, btnRefresh);

        table = new TableView<>(data);
        table.setStyle("-fx-background-color: rgba(255,255,255,0.04); -fx-background-radius: 10;");
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        VBox.setVgrow(table, Priority.ALWAYS);

        TableColumn<Location,String> colAbonne   = col("Abonné", 160);
        TableColumn<Location,String> colCassette = col("N° Cassette", 100);
        TableColumn<Location,String> colTitre    = col("Titre", 180);
        TableColumn<Location,String> colDateLoc  = col("Date Location", 110);
        TableColumn<Location,String> colDatePrev = col("Retour Prévu", 110);
        TableColumn<Location,String> colDateReel = col("Retour Réel", 110);
        TableColumn<Location,String> colStatut   = col("Statut", 100);
        TableColumn<Location,String> colMontant  = col("Montant", 90);

        colAbonne.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomAbonne()));
        colCassette.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNumeroCassette()));
        colTitre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomTitre()));
        colDateLoc.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDateLocation()!=null?c.getValue().getDateLocation().toString():""));
        colDatePrev.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDateRetourPrevue()!=null?c.getValue().getDateRetourPrevue().toString():""));
        colDateReel.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDateRetourReelle()!=null?c.getValue().getDateRetourReelle().toString():"—"));
        colStatut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatut()));
        colMontant.setCellValueFactory(c -> new SimpleStringProperty(String.format("%,.0f",c.getValue().getMontant())));

        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(String item, boolean empty) {
                super.updateItem(item,empty);
                if (empty||item==null){setText(null);setStyle("");return;}
                setText(item);
                setStyle(switch(item){
                    case "EN_COURS"  -> "-fx-text-fill: #f7971e; -fx-font-weight:bold;";
                    case "RETOURNEE" -> "-fx-text-fill: #00c896; -fx-font-weight:bold;";
                    default          -> "-fx-text-fill: #e94560; -fx-font-weight:bold;";
                });
            }
        });

        table.getColumns().addAll(colAbonne, colCassette, colTitre, colDateLoc, colDatePrev, colDateReel, colStatut, colMontant);

        VBox content = new VBox(12, header, actionBar, table);
        content.setStyle(STYLE_DARK_BG);
        root.setCenter(content);
        loadData();
        return root;
    }

    private void loadData() {
        try { data.setAll(locDAO.findAll()); }
        catch (SQLException e) { alert(Alert.AlertType.ERROR,"Erreur",e.getMessage()); }
    }
}
