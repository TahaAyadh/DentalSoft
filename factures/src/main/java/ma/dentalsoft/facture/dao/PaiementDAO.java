package ma.dentalsoft.facture.dao;

import ma.dentalsoft.facture.config.DatabaseConnection;
import java.sql.*;
import java.util.*;
import java.math.BigDecimal;

public class PaiementDAO {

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
                            throw new SQLException("Facture introuvable");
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
                    throw new SQLException("Montant invalide");
                }

                if (!Arrays.asList("ESPECES", "CARTE", "CHEQUE",
                        "VIREMENT", "AUTRE").contains(mode)) {
                    throw new SQLException("Mode invalide");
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

            } catch (SQLException e) {
                con.rollback();
                System.out.println(e.getMessage());
                return false;
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
            return false;
        }
    }

    // Afficher les paiements
    public List<String[]> afficher(long factureId) {

        List<String[]> liste = new ArrayList<>();

        String sql = "SELECT * FROM paiement WHERE facture_id = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, factureId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(new String[]{
                            String.valueOf(rs.getLong("id")),
                            rs.getString("reference"),
                            rs.getString("date_paiement"),
                            rs.getString("montant"),
                            rs.getString("mode")
                    });
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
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
            System.out.println(e.getMessage());
            return BigDecimal.ZERO;
        }
    }
}
