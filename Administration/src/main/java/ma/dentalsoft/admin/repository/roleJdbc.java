
package ma.dentalsoft.admin.repository;

import ma.dentalsoft.admin.config.ConnexionDB;
import ma.dentalsoft.admin.domain.role;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class roleJdbc implements roleDAO {

    @Override
    public Optional<role> findByCode(String code) {

        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException(
                    "Code du rôle obligatoire"
            );
        }

        String sql = """
                SELECT code, libelle
                FROM role
                WHERE code = ?
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, code);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur JDBC : recherche du rôle", e
            );
        }
    }

    @Override
    public List<role> findAll() {

        String sql = """
                SELECT code, libelle
                FROM role
                ORDER BY code
                """;

        List<role> roles = new ArrayList<>();

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                roles.add(mapResultSet(rs));
            }

            return roles;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur JDBC : récupération des rôles", e
            );
        }
    }

    private role mapResultSet(ResultSet rs) throws SQLException {

        role role = new role();

        role.setCode(rs.getString("code"));
        role.setLibelle(rs.getString("libelle"));

        return role;
    }
}
