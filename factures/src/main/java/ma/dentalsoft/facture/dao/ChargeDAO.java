package ma.dentalsoft.facture.dao;

import ma.dentalsoft.facture.config.DatabaseConnection;
import ma.dentalsoft.facture.repository.ChargeRepository;
import ma.dentalsoft.facture.repository.PersistenceException;
import ma.dentalsoft.facture.model.Charge;
import java.sql.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.math.BigDecimal;

public class ChargeDAO implements ChargeRepository {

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
            throw new PersistenceException(e);
        }
    }

    // Afficher toutes les charges
    public List<String[]> afficherToutes() {
        DateTimeFormatter horodatage = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss");
        return lister().stream()
                .map(ligne -> new String[]{String.valueOf(ligne.getId()),
                        ligne.getTitre(),
                        ligne.getDescription(),
                        ligne.getMontant().toPlainString(),
                        horodatage.format(ligne.getDateCharge())})
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
    }

    public List<Charge> lister() {

        List<Charge> liste = new ArrayList<>();

        String sql = "SELECT * FROM charge ORDER BY date_charge DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(new Charge(rs.getLong("id"), rs.getLong("auteur_id"), rs.getString("titre"),
                            rs.getString("description"), rs.getBigDecimal("montant"),
                            rs.getTimestamp("date_charge").toLocalDateTime()));
            }

        } catch (SQLException e) {
            throw new PersistenceException(e);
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
            throw new PersistenceException(e);
        }
    }
}
