package ma.dentalsoft.facture.dao;

import ma.dentalsoft.facture.config.DatabaseConnection;
import ma.dentalsoft.facture.repository.PaiementRepository;
import ma.dentalsoft.facture.repository.PersistenceException;
import ma.dentalsoft.facture.model.Paiement;
import java.sql.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.math.BigDecimal;

public class PaiementDAO implements PaiementRepository {

    // Ajouter un paiement
    public boolean ajouter(long factureId, long auteurId,
                           BigDecimal montant, String mode) {

        String sqlFacture =
                "SELECT total FROM facture WHERE id = ? " +
                        "AND statut = 'VALIDEE' FOR UPDATE";

        String sqlTotal =
                "SELECT COALESCE(SUM(montant), 0) " +
                        "FROM paiement WHERE facture_id = ?";

        String sqlInsert =
                "INSERT INTO paiement " +
                        "(facture_id, auteur_id, reference, date_paiement, montant, mode) " +
                        "VALUES (?, ?, ?, NOW(), ?, ?)";

        try (Connection con = DatabaseConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                BigDecimal total;

                try (PreparedStatement ps = con.prepareStatement(sqlFacture)) {
                    ps.setLong(1, factureId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Seule une facture validée peut être encaissée.");
                        }
                        total = rs.getBigDecimal("total");
                    }
                }

                BigDecimal dejaPaye;

                try (PreparedStatement ps = con.prepareStatement(sqlTotal)) {
                    ps.setLong(1, factureId);

                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        dejaPaye = rs.getBigDecimal(1);
                    }
                }

                BigDecimal reste = total.subtract(dejaPaye);

                if (montant == null ||
                        montant.compareTo(BigDecimal.ZERO) <= 0 ||
                        montant.compareTo(reste) > 0) {
                    throw new IllegalArgumentException("Le montant doit être positif et ne pas dépasser le reste à payer.");
                }

                if (!Arrays.asList("ESPECES", "CARTE", "CHEQUE",
                        "VIREMENT", "AUTRE").contains(mode)) {
                    throw new IllegalArgumentException("Mode de paiement invalide.");
                }

                try (PreparedStatement ps = con.prepareStatement(sqlInsert)) {
                    ps.setLong(1, factureId);
                    ps.setLong(2, auteurId);
                    ps.setString(3, UUID.randomUUID().toString());
                    ps.setBigDecimal(4, montant);
                    ps.setString(5, mode);

                    ps.executeUpdate();
                }

                con.commit();
                return true;

            } catch (SQLException | RuntimeException e) {
                try {
                    con.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }

        } catch (SQLException e) {
            throw new PersistenceException(e);
        }
    }

    // Afficher les paiements
    public List<String[]> afficher(long factureId) {
        DateTimeFormatter horodatage = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm:ss");
        return lister(factureId).stream()
                .map(ligne -> new String[]{String.valueOf(ligne.getId()),
                        ligne.getReference(),
                        horodatage.format(ligne.getDatePaiement()),
                        ligne.getMontant().toPlainString(),
                        ligne.getMode()})
                .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
    }

    public List<Paiement> lister(long factureId) {

        List<Paiement> liste = new ArrayList<>();

        String sql = "SELECT * FROM paiement WHERE facture_id = ? ORDER BY date_paiement DESC, id DESC";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, factureId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new Paiement(rs.getLong("id"), rs.getLong("facture_id"), rs.getLong("auteur_id"),
                            rs.getString("reference"), rs.getTimestamp("date_paiement").toLocalDateTime(),
                            rs.getBigDecimal("montant"), rs.getString("mode")));
                }
            }

        } catch (SQLException e) {
            throw new PersistenceException(e);
        }

        return liste;
    }

    // Calculer le total payé
    public BigDecimal totalPaye(long factureId) {

        String sql = "SELECT COALESCE(SUM(montant), 0) " +
                "FROM paiement WHERE facture_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, factureId);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1);
            }

        } catch (SQLException e) {
            throw new PersistenceException(e);
        }
    }
}
