package clubvideo.util;

import java.sql.*;
import java.io.InputStream;
import java.util.Properties;

/**
 * Gestionnaire de connexion JDBC - Singleton
 * Connexion à MySQL via DBeaver / JDBC
 */
public class DatabaseConnection {

    private static final String URL      = "jdbc:mysql://localhost:3306/club_video?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8";
    private static final String USER     = "root";
    private static final String PASSWORD = "root"; // Changer selon votre config DBeaver

    private static Connection instance = null;

    private DatabaseConnection() {}

    public static Connection getInstance() throws SQLException {
        if (instance == null || instance.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                instance = DriverManager.getConnection(URL, USER, PASSWORD);
                instance.setAutoCommit(true);
                System.out.println("✅ Connexion à la base de données réussie.");
            } catch (ClassNotFoundException e) {
                throw new SQLException("Driver MySQL introuvable. Vérifiez mysql-connector-java.jar", e);
            }
        }
        return instance;
    }

    public static void closeConnection() {
        try {
            if (instance != null && !instance.isClosed()) {
                instance.close();
                instance = null;
                System.out.println("🔌 Connexion fermée.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /** Utilitaire de fermeture silencieuse */
    public static void close(AutoCloseable... resources) {
        for (AutoCloseable r : resources) {
            if (r != null) try { r.close(); } catch (Exception ignored) {}
        }
    }
}
