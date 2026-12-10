
package ma.dentalsoft.admin.repository;

import ma.dentalsoft.admin.config.ConnexionDB;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class utilisateur_roleJdbc implements utilisateur_roleDAO {

    @Override
    public List<String> findRolesByUtilisateurId(Long utilisateurId) {

        verifierUtilisateurId(utilisateurId);

        String sql = """
                SELECT role_code
                FROM utilisateur_role
                WHERE utilisateur_id = ?
                ORDER BY role_code
                """;

        List<String> roles = new ArrayList<>();

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, utilisateurId);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    roles.add(rs.getString("role_code"));
                }
            }

            return roles;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur JDBC : récupération des rôles", e
            );
        }
    }

    @Override
    public void attribuerRole(Long utilisateurId, String roleCode) {

        verifierUtilisateurId(utilisateurId);
        verifierRoleCode(roleCode);

        String sql = """
                INSERT INTO utilisateur_role
                    (utilisateur_id, role_code)
                VALUES (?, ?)
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, utilisateurId);
            stmt.setString(2, roleCode);

            int rows = stmt.executeUpdate();

            if (rows != 1) {
                throw new IllegalStateException(
                        "Attribution du rôle échouée"
                );
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur JDBC : attribution du rôle", e
            );
        }
    }

    @Override
    public void retirerRole(Long utilisateurId, String roleCode) {

        verifierUtilisateurId(utilisateurId);
        verifierRoleCode(roleCode);

        String sql = """
                DELETE FROM utilisateur_role
                WHERE utilisateur_id = ?
                  AND role_code = ?
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, utilisateurId);
            stmt.setString(2, roleCode);

            int rows = stmt.executeUpdate();

            if (rows == 0) {
                throw new IllegalStateException(
                        "Association utilisateur-rôle introuvable"
                );
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur JDBC : suppression du rôle", e
            );
        }
    }

    @Override
    public boolean possedeRole(Long utilisateurId, String roleCode) {

        verifierUtilisateurId(utilisateurId);
        verifierRoleCode(roleCode);

        String sql = """
                SELECT 1
                FROM utilisateur_role
                WHERE utilisateur_id = ?
                  AND role_code = ?
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, utilisateurId);
            stmt.setString(2, roleCode);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur JDBC : vérification du rôle", e
            );
        }
    }

    private void verifierUtilisateurId(Long utilisateurId) {

        if (utilisateurId == null || utilisateurId <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant utilisateur invalide"
            );
        }
    }

    private void verifierRoleCode(String roleCode) {

        if (roleCode == null || roleCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Code du rôle obligatoire"
            );
        }
    }
}
