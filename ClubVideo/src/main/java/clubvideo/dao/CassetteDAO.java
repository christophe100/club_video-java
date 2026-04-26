package clubvideo.dao;

import clubvideo.model.Cassette;
import clubvideo.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CassetteDAO {

    private static final String SELECT_FULL = """
        SELECT c.*, t.nom_titre, t.auteur, t.duree, cat.libelle AS libelle_categorie
        FROM CASSETTE c
        JOIN TITRE t ON c.id_titre = t.id_titre
        JOIN CATEGORIE cat ON t.id_categorie = cat.id_categorie
        """;

    public List<Cassette> findAll() throws SQLException {
        List<Cassette> list = new ArrayList<>();
        String sql = SELECT_FULL + " ORDER BY c.numero_cassette";
        try (Connection cn = DatabaseConnection.getInstance();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Cassette> findDisponibles() throws SQLException {
        List<Cassette> list = new ArrayList<>();
        String sql = SELECT_FULL + " WHERE c.etat = 'DISPONIBLE' ORDER BY t.nom_titre";
        try (Connection cn = DatabaseConnection.getInstance();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Cassette> search(String keyword) throws SQLException {
        List<Cassette> list = new ArrayList<>();
        String sql = SELECT_FULL + " WHERE t.nom_titre LIKE ? OR c.numero_cassette LIKE ? OR t.auteur LIKE ? ORDER BY t.nom_titre";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            String k = "%" + keyword + "%";
            ps.setString(1, k); ps.setString(2, k); ps.setString(3, k);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public Cassette findById(int id) throws SQLException {
        String sql = SELECT_FULL + " WHERE c.id_cassette = ?";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public void insert(Cassette c) throws SQLException {
        String sql = "INSERT INTO CASSETTE (numero_cassette, date_achat, prix, etat, id_titre) VALUES (?,?,?,?,?)";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNumeroCassette());
            ps.setDate(2, Date.valueOf(c.getDateAchat()));
            ps.setDouble(3, c.getPrix());
            ps.setString(4, c.getEtat() == null ? "DISPONIBLE" : c.getEtat());
            ps.setInt(5, c.getIdTitre());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) c.setId(rs.getInt(1));
            }
        }
    }

    public void update(Cassette c) throws SQLException {
        String sql = "UPDATE CASSETTE SET numero_cassette=?, date_achat=?, prix=?, etat=?, id_titre=? WHERE id_cassette=?";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getNumeroCassette());
            ps.setDate(2, Date.valueOf(c.getDateAchat()));
            ps.setDouble(3, c.getPrix());
            ps.setString(4, c.getEtat());
            ps.setInt(5, c.getIdTitre());
            ps.setInt(6, c.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM CASSETTE WHERE id_cassette = ?";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Cassette map(ResultSet rs) throws SQLException {
        Cassette c = new Cassette();
        c.setId(rs.getInt("id_cassette"));
        c.setNumeroCassette(rs.getString("numero_cassette"));
        c.setDateAchat(rs.getDate("date_achat").toLocalDate());
        c.setPrix(rs.getDouble("prix"));
        c.setEtat(rs.getString("etat"));
        c.setIdTitre(rs.getInt("id_titre"));
        c.setNomTitre(rs.getString("nom_titre"));
        c.setAuteur(rs.getString("auteur"));
        c.setDuree(rs.getInt("duree"));
        c.setLibelleCategorie(rs.getString("libelle_categorie"));
        return c;
    }
}
