package ma.dentalsoft.facture.dao;


import ma.dentalsoft.facture.config.DatabaseConnection;
import ma.dentalsoft.facture.repository.FactureRepository;
import ma.dentalsoft.facture.repository.PersistenceException;
import ma.dentalsoft.facture.model.Facture;
import java.sql.*;
import java.time.format.DateTimeFormatter;
import java.math.BigDecimal;
import java.util.*;

public class FactureDAO implements FactureRepository {

    // Ajouter une facture
    public boolean ajouter(long consultationId, BigDecimal total) {

        String sql = "INSERT INTO facture " +
                "(consultation_id, numero, date_facture, total, statut) " +
                "VALUES (?, ?, NOW(), ?, 'BROUILLON')";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, consultationId);
            ps.setString(2, "FAC-" + UUID.randomUUID());
            ps.setBigDecimal(3, total);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new PersistenceException(e);
        }
    }

    // Afficher toutes les factures
    public List<String[]> afficherToutes() {
        DateTimeFormatter horodatage = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss");
        return lister().stream()
                .map(ligne -> new String[]{String.valueOf(ligne.getId()),
                        ligne.getNumero(),
                        horodatage.format(ligne.getDateFacture()),
                        ligne.getTotal().toPlainString(),
                        ligne.getStatut()})
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
    }

    public List<Facture> lister() {

        List<Facture> liste = new ArrayList<>();

        String sql = "SELECT * FROM facture ORDER BY date_facture DESC, id DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(new Facture(rs.getLong("id"), rs.getLong("consultation_id"),
                            rs.getString("numero"), rs.getTimestamp("date_facture").toLocalDateTime(),
                            rs.getBigDecimal("total"), rs.getString("statut"), rs.getString("motif_annulation")));
            }

        } catch (SQLException e) {
            throw new PersistenceException(e);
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
            throw new PersistenceException(e);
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
            throw new PersistenceException(e);
        }
    }
    public boolean modifier(long id, BigDecimal total) {
        String sql = "UPDATE facture SET total = ? WHERE id = ? AND statut = 'BROUILLON'";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, total);
            ps.setLong(2, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new PersistenceException(e);
        }
    }

    public boolean valider(long id) {
        String sql = "UPDATE facture SET statut = 'VALIDEE' WHERE id = ? AND statut = 'BROUILLON'";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new PersistenceException(e);
        }
    }

    public boolean annuler(long id, String motif) {
        String sql = "UPDATE facture SET statut = 'ANNULEE', motif_annulation = ? "
                + "WHERE id = ? AND statut = 'BROUILLON'";
        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, motif);
            ps.setLong(2, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new PersistenceException(e);
        }
    }

    public boolean ajouter(long consultationId, double total) {
        return ajouter(consultationId, BigDecimal.valueOf(total));
    }

}

