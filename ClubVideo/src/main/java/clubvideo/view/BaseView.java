package clubvideo.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

/**
 * Classe utilitaire de base pour les vues CRUD
 */
public abstract class BaseView {

    // ---- Styles communs ----
    protected static final String STYLE_DARK_BG    = "-fx-background-color: #12121f;";
    protected static final String STYLE_CARD        = "-fx-background-color: rgba(255,255,255,0.05); -fx-background-radius: 12;";
    protected static final String STYLE_BTN_PRIMARY = "-fx-background-color: #e94560; -fx-text-fill: white; -fx-background-radius: 8; -fx-cursor: hand; -fx-font-size: 13;";
    protected static final String STYLE_BTN_SUCCESS = "-fx-background-color: #00c896; -fx-text-fill: white; -fx-background-radius: 8; -fx-cursor: hand; -fx-font-size: 13;";
    protected static final String STYLE_BTN_WARNING = "-fx-background-color: #f7971e; -fx-text-fill: white; -fx-background-radius: 8; -fx-cursor: hand; -fx-font-size: 13;";
    protected static final String STYLE_BTN_DANGER  = "-fx-background-color: #c0392b; -fx-text-fill: white; -fx-background-radius: 8; -fx-cursor: hand; -fx-font-size: 13;";
    protected static final String STYLE_BTN_NEUTRAL = "-fx-background-color: rgba(255,255,255,0.12); -fx-text-fill: white; -fx-background-radius: 8; -fx-cursor: hand; -fx-font-size: 13;";

    protected Text pageTitle(String icon, String title) {
        Text t = new Text(icon + "  " + title);
        t.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        t.setFill(Color.WHITE);
        return t;
    }

    protected Label label(String text) {
        Label l = new Label(text);
        l.setTextFill(Color.rgb(200, 200, 220));
        l.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        return l;
    }

    protected TextField field(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle("""
            -fx-background-color: rgba(255,255,255,0.08);
            -fx-text-fill: white;
            -fx-prompt-text-fill: rgba(180,180,200,0.6);
            -fx-border-color: rgba(255,255,255,0.15);
            -fx-border-radius: 6;
            -fx-background-radius: 6;
            -fx-padding: 8 10;
            """);
        return tf;
    }

    protected TextArea textArea(String prompt) {
        TextArea ta = new TextArea();
        ta.setPromptText(prompt);
        ta.setPrefRowCount(3);
        ta.setStyle("""
            -fx-background-color: rgba(255,255,255,0.08);
            -fx-text-fill: white;
            -fx-prompt-text-fill: rgba(180,180,200,0.6);
            -fx-border-color: rgba(255,255,255,0.15);
            -fx-border-radius: 6;
            -fx-background-radius: 6;
            -fx-padding: 8 10;
            """);
        return ta;
    }

    protected Button btn(String text, String style) {
        Button b = new Button(text);
        b.setStyle(style);
        b.setPadding(new Insets(8, 18, 8, 18));
        return b;
    }

    protected <T> ComboBox<T> combo() {
        ComboBox<T> cb = new ComboBox<>();
        cb.setMaxWidth(Double.MAX_VALUE);
        cb.setStyle("""
            -fx-background-color: rgba(255,255,255,0.08);
            -fx-text-fill: white;
            -fx-border-color: rgba(255,255,255,0.15);
            -fx-border-radius: 6;
            """);
        return cb;
    }

    protected DatePicker datePicker() {
        DatePicker dp = new DatePicker();
        dp.setMaxWidth(Double.MAX_VALUE);
        dp.setStyle("""
            -fx-background-color: rgba(255,255,255,0.08);
            -fx-text-fill: white;
            -fx-border-color: rgba(255,255,255,0.15);
            -fx-border-radius: 6;
            """);
        return dp;
    }

    protected void alert(Alert.AlertType type, String title, String msg) {
        Alert a = new Alert(type);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(msg);
        DialogPane dp = a.getDialogPane();
        dp.setStyle("-fx-background-color: #1a1a2e; -fx-text-fill: white;");
        a.showAndWait();
    }

    protected boolean confirm(String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle("Confirmation");
        a.setHeaderText(null);
        a.setContentText(msg);
        DialogPane dp = a.getDialogPane();
        dp.setStyle("-fx-background-color: #1a1a2e;");
        return a.showAndWait().filter(r -> r == ButtonType.OK).isPresent();
    }

    protected TableView<?> styledTable() {
        TableView<?> tv = new TableView<>();
        tv.setStyle("""
            -fx-background-color: transparent;
            -fx-table-cell-border-color: transparent;
            -fx-text-fill: white;
            """);
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        return tv;
    }

    protected <T> TableColumn<T, String> col(String title, int pref) {
        TableColumn<T, String> col = new TableColumn<>(title);
        col.setPrefWidth(pref);
        col.setStyle("-fx-text-fill: white; -fx-alignment: CENTER-LEFT;");
        return col;
    }

    protected TextField searchField() {
        TextField tf = field("🔍 Rechercher...");
        tf.setPrefWidth(300);
        return tf;
    }

    protected HBox actionBar(javafx.scene.Node... nodes) {
        HBox bar = new HBox(10);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(10, 0, 10, 0));
        bar.getChildren().addAll(nodes);
        return bar;
    }
}
