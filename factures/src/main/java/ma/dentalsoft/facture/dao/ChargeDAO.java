package ma.dentalsoft.facture.dao;

import ma.dentalsoft.facture.config.DatabaseConnection;
import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class ChargeDAO {

    // Ajouter une charge
    public boolean ajouter(long auteurId, String titre,
                           String description, BigDecimal montant) {

        String sql = "INSERT INTO charge " +
                "(auteur_id, titre, description, montant, date_charge) " +
                "VALUES (?, ?, ?, ?, NOW())";

        if (montant == null ||
                montant.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, auteurId);
            ps.setString(2, titre);
            ps.setString(3, description);
            ps.setBigDecimal(4, montant);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    // Afficher toutes les charges
    public List<String[]> afficherToutes() {

        List<String[]> liste = new ArrayList<>();

        String sql = "SELECT * FROM charge ORDER BY date_charge DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(new String[]{
                        String.valueOf(rs.getLong("id")),
                        rs.getString("titre"),
                        rs.getString("description"),
                        rs.getString("montant"),
                        rs.getString("date_charge")
                });
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return liste;
    }

    // Supprimer une charge
    public boolean supprimer(long id) {

        String sql = "DELETE FROM charge WHERE id = ?";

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
