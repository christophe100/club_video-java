package clubvideo.dao;

import clubvideo.model.Categorie;
import clubvideo.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategorieDAO {

    public List<Categorie> findAll() throws SQLException {
        List<Categorie> list = new ArrayList<>();
        String sql = "SELECT * FROM CATEGORIE ORDER BY libelle";
        try (Connection cn = DatabaseConnection.getInstance();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    public Categorie findById(int id) throws SQLException {
        String sql = "SELECT * FROM CATEGORIE WHERE id_categorie = ?";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public void insert(Categorie c) throws SQLException {
        String sql = "INSERT INTO CATEGORIE (code_categorie, libelle, description) VALUES (?, ?, ?)";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getCode());
            ps.setString(2, c.getLibelle());
            ps.setString(3, c.getDescription());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) c.setId(rs.getInt(1));
            }
        }
    }

    public void update(Categorie c) throws SQLException {
        String sql = "UPDATE CATEGORIE SET code_categorie=?, libelle=?, description=? WHERE id_categorie=?";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, c.getCode());
            ps.setString(2, c.getLibelle());
            ps.setString(3, c.getDescription());
            ps.setInt(4, c.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM CATEGORIE WHERE id_categorie = ?";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Categorie map(ResultSet rs) throws SQLException {
        return new Categorie(
            rs.getInt("id_categorie"),
            rs.getString("code_categorie"),
            rs.getString("libelle"),
            rs.getString("description")
        );
    }
}
