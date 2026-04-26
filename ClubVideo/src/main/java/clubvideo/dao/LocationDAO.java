package clubvideo.dao;

import clubvideo.model.Location;
import clubvideo.model.Retour;
import clubvideo.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LocationDAO {

    private static final String SELECT_FULL = """
        SELECT l.*, a.nom_abonne, a.prenom_abonne, a.numero_abonne,
               c.numero_cassette, t.nom_titre
        FROM LOCATION l
        JOIN ABONNE a ON l.id_abonne = a.id_abonne
        JOIN CASSETTE c ON l.id_cassette = c.id_cassette
        JOIN TITRE t ON c.id_titre = t.id_titre
        """;

    public List<Location> findAll() throws SQLException {
        List<Location> list = new ArrayList<>();
        String sql = SELECT_FULL + " ORDER BY l.date_location DESC";
        try (Connection cn = DatabaseConnection.getInstance();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Location> findEnCours() throws SQLException {
        List<Location> list = new ArrayList<>();
        String sql = SELECT_FULL + " WHERE l.statut = 'EN_COURS' ORDER BY l.date_retour_prevue";
        try (Connection cn = DatabaseConnection.getInstance();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public List<Location> findByAbonne(int idAbonne) throws SQLException {
        List<Location> list = new ArrayList<>();
        String sql = SELECT_FULL + " WHERE l.id_abonne = ? ORDER BY l.date_location DESC";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idAbonne);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    public List<Location> findEnRetard() throws SQLException {
        List<Location> list = new ArrayList<>();
        String sql = SELECT_FULL + " WHERE l.statut = 'EN_COURS' AND l.date_retour_prevue < CURDATE() ORDER BY l.date_retour_prevue";
        try (Connection cn = DatabaseConnection.getInstance();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    public Location findByAbonneCassette(int idAbonne, int idCassette) throws SQLException {
        String sql = SELECT_FULL + " WHERE l.id_abonne = ? AND l.id_cassette = ? AND l.statut = 'EN_COURS'";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idAbonne);
            ps.setInt(2, idCassette);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        }
        return null;
    }

    public void insert(Location l) throws SQLException {
        // ON DUPLICATE KEY UPDATE : remplace la dernière location pour cet abonné+cassette
        String sql = """
            INSERT INTO LOCATION (id_abonne, id_cassette, date_location, date_retour_prevue, statut, montant)
            VALUES (?, ?, ?, ?, 'EN_COURS', ?)
            ON DUPLICATE KEY UPDATE
                date_location = VALUES(date_location),
                date_retour_prevue = VALUES(date_retour_prevue),
                statut = 'EN_COURS',
                montant = VALUES(montant),
                date_retour_reelle = NULL
            """;
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, l.getIdAbonne());
            ps.setInt(2, l.getIdCassette());
            ps.setDate(3, Date.valueOf(l.getDateLocation()));
            ps.setDate(4, Date.valueOf(l.getDateRetourPrevue()));
            ps.setDouble(5, l.getMontant());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) l.setId(rs.getInt(1));
            }
        }
    }

    public void marquerRetournee(int idLocation, java.time.LocalDate dateRetour) throws SQLException {
        String sql = "UPDATE LOCATION SET statut='RETOURNEE', date_retour_reelle=? WHERE id_location=?";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(dateRetour));
            ps.setInt(2, idLocation);
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM LOCATION WHERE id_location = ?";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // --------- RETOUR ---------

    public void enregistrerRetour(Retour r) throws SQLException {
        String sql = "INSERT INTO RETOUR (id_location, id_abonne, id_cassette, date_retour, penalite, observations) VALUES (?,?,?,?,?,?)";
        try (Connection cn = DatabaseConnection.getInstance();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getIdLocation());
            ps.setInt(2, r.getIdAbonne());
            ps.setInt(3, r.getIdCassette());
            ps.setDate(4, Date.valueOf(r.getDateRetour()));
            ps.setDouble(5, r.getPenalite());
            ps.setString(6, r.getObservations());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) r.setId(rs.getInt(1));
            }
        }
    }

    public List<Retour> findAllRetours() throws SQLException {
        List<Retour> list = new ArrayList<>();
        String sql = """
            SELECT r.*, CONCAT(a.prenom_abonne,' ',a.nom_abonne) AS nom_abonne,
                   c.numero_cassette, t.nom_titre
            FROM RETOUR r
            JOIN ABONNE a ON r.id_abonne = a.id_abonne
            JOIN CASSETTE c ON r.id_cassette = c.id_cassette
            JOIN TITRE t ON c.id_titre = t.id_titre
            ORDER BY r.date_retour DESC
            """;
        try (Connection cn = DatabaseConnection.getInstance();
             Statement st = cn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Retour ret = new Retour();
                ret.setId(rs.getInt("id_retour"));
                ret.setIdLocation(rs.getInt("id_location"));
                ret.setIdAbonne(rs.getInt("id_abonne"));
                ret.setIdCassette(rs.getInt("id_cassette"));
                ret.setDateRetour(rs.getDate("date_retour").toLocalDate());
                ret.setPenalite(rs.getDouble("penalite"));
                ret.setObservations(rs.getString("observations"));
                ret.setNomAbonne(rs.getString("nom_abonne"));
                ret.setNumeroCassette(rs.getString("numero_cassette"));
                ret.setNomTitre(rs.getString("nom_titre"));
                list.add(ret);
            }
        }
        return list;
    }

    private Location map(ResultSet rs) throws SQLException {
        Location l = new Location();
        l.setId(rs.getInt("id_location"));
        l.setIdAbonne(rs.getInt("id_abonne"));
        l.setIdCassette(rs.getInt("id_cassette"));
        l.setDateLocation(rs.getDate("date_location").toLocalDate());
        l.setDateRetourPrevue(rs.getDate("date_retour_prevue").toLocalDate());
        Date dr = rs.getDate("date_retour_reelle");
        if (dr != null) l.setDateRetourReelle(dr.toLocalDate());
        l.setStatut(rs.getString("statut"));
        l.setMontant(rs.getDouble("montant"));
        l.setNomAbonne(rs.getString("prenom_abonne") + " " + rs.getString("nom_abonne"));
        l.setNumeroAbonne(rs.getString("numero_abonne"));
        l.setNumeroCassette(rs.getString("numero_cassette"));
        l.setNomTitre(rs.getString("nom_titre"));
        return l;
    }
}
