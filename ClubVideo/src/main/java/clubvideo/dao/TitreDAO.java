package clubvideo.dao;

import clubvideo.model.Titre;
import clubvideo.model.Utilisateur;
import clubvideo.util.DatabaseConnection;
import clubvideo.util.SecurityUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TitreDAO {

    public List<Titre> findAll() throws SQLException {
        List<Titre> list = new ArrayList<>();
        String sql = "SELECT t.*, cat.libelle FROM TITRE t JOIN CATEGORIE cat ON t.id_categorie=cat.id_categorie ORDER BY t.nom_titre";
        try (Connection cn = DatabaseConnection.getInstance();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Titre> search(String keyword) throws SQLException {
        List<Titre> list = new ArrayList<>();
        String sql = "SELECT t.*, cat.libelle FROM TITRE t JOIN CATEGORIE cat ON t.id_categorie=cat.id_categorie WHERE t.nom_titre LIKE ? OR t.auteur LIKE ?";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            String k = "%" + keyword + "%";
            ps.setString(1, k); ps.setString(2, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public Titre findById(int id) throws SQLException {
        String sql = "SELECT t.*, cat.libelle FROM TITRE t JOIN CATEGORIE cat ON t.id_categorie=cat.id_categorie WHERE t.id_titre=?";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public void insert(Titre t) throws SQLException {
        String sql = "INSERT INTO TITRE (nom_titre, auteur, duree, id_categorie, annee, synopsis) VALUES (?,?,?,?,?,?)";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, t.getNomTitre());
            ps.setString(2, t.getAuteur());
            ps.setInt(3, t.getDuree());
            ps.setInt(4, t.getIdCategorie());
            ps.setInt(5, t.getAnnee());
            ps.setString(6, t.getSynopsis());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) t.setId(rs.getInt(1));
            }
        }
    }

    public void update(Titre t) throws SQLException {
        String sql = "UPDATE TITRE SET nom_titre=?, auteur=?, duree=?, id_categorie=?, annee=?, synopsis=? WHERE id_titre=?";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, t.getNomTitre());
            ps.setString(2, t.getAuteur());
            ps.setInt(3, t.getDuree());
            ps.setInt(4, t.getIdCategorie());
            ps.setInt(5, t.getAnnee());
            ps.setString(6, t.getSynopsis());
            ps.setInt(7, t.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM TITRE WHERE id_titre=?";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Titre map(ResultSet rs) throws SQLException {
        return new Titre(
            rs.getInt("id_titre"), rs.getString("nom_titre"), rs.getString("auteur"),
            rs.getInt("duree"), rs.getInt("id_categorie"), rs.getString("libelle"),
            rs.getInt("annee"), rs.getString("synopsis")
        );
    }
}
