package ma.dentalsoft.facture.dao;


import ma.dentalsoft.facture.config.DatabaseConnection;
import java.sql.*;
import java.util.*;

public class FactureDAO {

    // Ajouter une facture
    public boolean ajouter(long consultationId, double total) {

        String sql = "INSERT INTO facture " +
                "(consultation_id, numero, date_facture, total, statut) " +
                "VALUES (?, ?, NOW(), ?, 'BROUILLON')";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, consultationId);
            ps.setString(2, "FAC-" + UUID.randomUUID());
            ps.setDouble(3, total);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    // Afficher toutes les factures
    public List<String[]> afficherToutes() {

        List<String[]> liste = new ArrayList<>();

        String sql = "SELECT * FROM facture ORDER BY date_facture DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(new String[]{
                        String.valueOf(rs.getLong("id")),
                        rs.getString("numero"),
                        rs.getString("date_facture"),
                        rs.getString("total"),
                        rs.getString("statut")
                });
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return liste;
    }

    // Rechercher une facture
    public String[] rechercher(long id) {

        String sql = "SELECT * FROM facture WHERE id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new String[]{
                            String.valueOf(rs.getLong("id")),
                            rs.getString("numero"),
                            rs.getString("total"),
                            rs.getString("statut")
                    };
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return null;
    }

    // Supprimer une facture brouillon
    public boolean supprimer(long id) {

        String sql = "DELETE FROM facture WHERE id = ? AND statut = 'BROUILLON'";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }
}

