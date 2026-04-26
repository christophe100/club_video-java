package clubvideo.dao;

import clubvideo.model.Abonne;
import clubvideo.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AbonneDAO {

    public List<Abonne> findAll() throws SQLException {
        List<Abonne> list = new ArrayList<>();
        String sql = "SELECT * FROM ABONNE ORDER BY nom_abonne";
        try (Connection cn = DatabaseConnection.getInstance();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Abonne> search(String keyword) throws SQLException {
        List<Abonne> list = new ArrayList<>();
        String sql = "SELECT * FROM ABONNE WHERE nom_abonne LIKE ? OR prenom_abonne LIKE ? OR numero_abonne LIKE ? ORDER BY nom_abonne";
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

    public Abonne findById(int id) throws SQLException {
        String sql = "SELECT * FROM ABONNE WHERE id_abonne = ?";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public Abonne findByNumero(String numero) throws SQLException {
        String sql = "SELECT * FROM ABONNE WHERE numero_abonne = ?";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public void insert(Abonne a) throws SQLException {
        String sql = "INSERT INTO ABONNE (numero_abonne, nom_abonne, prenom_abonne, adresse_abonne, telephone, email, date_abonnement, date_expiration, actif) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, a.getNumeroAbonne());
            ps.setString(2, a.getNomAbonne());
            ps.setString(3, a.getPrenomAbonne());
            ps.setString(4, a.getAdresseAbonne());
            ps.setString(5, a.getTelephone());
            ps.setString(6, a.getEmail());
            ps.setDate(7, Date.valueOf(a.getDateAbonnement()));
            ps.setDate(8, a.getDateExpiration() != null ? Date.valueOf(a.getDateExpiration()) : null);
            ps.setBoolean(9, a.isActif());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) a.setId(rs.getInt(1));
            }
        }
    }

    public void update(Abonne a) throws SQLException {
        String sql = "UPDATE ABONNE SET numero_abonne=?, nom_abonne=?, prenom_abonne=?, adresse_abonne=?, telephone=?, email=?, date_abonnement=?, date_expiration=?, actif=? WHERE id_abonne=?";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, a.getNumeroAbonne());
            ps.setString(2, a.getNomAbonne());
            ps.setString(3, a.getPrenomAbonne());
            ps.setString(4, a.getAdresseAbonne());
            ps.setString(5, a.getTelephone());
            ps.setString(6, a.getEmail());
            ps.setDate(7, Date.valueOf(a.getDateAbonnement()));
            ps.setDate(8, a.getDateExpiration() != null ? Date.valueOf(a.getDateExpiration()) : null);
            ps.setBoolean(9, a.isActif());
            ps.setInt(10, a.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM ABONNE WHERE id_abonne = ?";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Génère un numéro d'abonné automatique */
    public String generateNumero() throws SQLException {
        String sql = "SELECT COUNT(*) FROM ABONNE";
        try (Connection cn = DatabaseConnection.getInstance();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                int count = rs.getInt(1) + 1;
                return String.format("AB-%03d", count);
            }
        }
        return "AB-001";
    }

    private Abonne map(ResultSet rs) throws SQLException {
        Abonne a = new Abonne();
        a.setId(rs.getInt("id_abonne"));
        a.setNumeroAbonne(rs.getString("numero_abonne"));
        a.setNomAbonne(rs.getString("nom_abonne"));
        a.setPrenomAbonne(rs.getString("prenom_abonne"));
        a.setAdresseAbonne(rs.getString("adresse_abonne"));
        a.setTelephone(rs.getString("telephone"));
        a.setEmail(rs.getString("email"));
        a.setDateAbonnement(rs.getDate("date_abonnement").toLocalDate());
        Date exp = rs.getDate("date_expiration");
        if (exp != null) a.setDateExpiration(exp.toLocalDate());
        a.setNombreLocation(rs.getInt("nombre_location"));
        a.setActif(rs.getBoolean("actif"));
        return a;
    }
}
