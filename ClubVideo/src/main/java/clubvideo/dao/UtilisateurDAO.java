package clubvideo.dao;

import clubvideo.model.Utilisateur;
import clubvideo.util.DatabaseConnection;
import clubvideo.util.SecurityUtil;

import java.sql.*;
import java.time.LocalDateTime;

public class UtilisateurDAO {

    public Utilisateur authenticate(String login, String password) throws SQLException {
        String hashed = SecurityUtil.sha256(password);
        String sql = "SELECT * FROM UTILISATEUR WHERE login = ? AND mot_de_passe = ? AND actif = TRUE";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, hashed);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Utilisateur u = map(rs);
                    // Mettre à jour dernière connexion
                    updateLastLogin(u.getId());
                    return u;
                }
            }
        }
        return null;
    }

    private void updateLastLogin(int id) throws SQLException {
        String sql = "UPDATE UTILISATEUR SET derniere_connexion = NOW() WHERE id_user = ?";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Utilisateur map(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setId(rs.getInt("id_user"));
        u.setLogin(rs.getString("login"));
        u.setRole(rs.getString("role"));
        u.setNomComplet(rs.getString("nom_complet"));
        u.setActif(rs.getBoolean("actif"));
        Timestamp ts = rs.getTimestamp("derniere_connexion");
        if (ts != null) u.setDerniereConnexion(ts.toLocalDateTime());
        return u;
    }
}
