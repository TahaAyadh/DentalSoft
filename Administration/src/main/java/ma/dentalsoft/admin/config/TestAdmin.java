package ma.dentalsoft.admin.config;

import ma.dentalsoft.admin.security.PasswordHasher;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public final class TestAdmin {

    private static final String LOGIN = "admin";
    private static final String PASSWORD = "admin123";

    private TestAdmin() {
    }

    public static void seed(PasswordHasher hasher) {
        try (Connection connection = ConnexionDB.getConnection()) {
            connection.setAutoCommit(false);
            try {
                if (!exists(connection)) {
                    insert(connection, hasher.hash(PASSWORD));
                }
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Impossible de créer le compte administrateur de test.", e);
        }
    }

    private static boolean exists(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM utilisateur WHERE login = ?")) {
            statement.setString(1, LOGIN);
            try (var rows = statement.executeQuery()) {
                return rows.next();
            }
        }
    }

    private static void insert(Connection connection, String passwordHash) throws SQLException {
        try (PreparedStatement role = connection.prepareStatement("""
                INSERT INTO role (code, libelle)
                SELECT 'ADMIN', 'Administrateur'
                WHERE NOT EXISTS (SELECT 1 FROM role WHERE code = 'ADMIN')
                """);
             PreparedStatement user = connection.prepareStatement("""
                INSERT INTO utilisateur
                    (login, password_hash, nom, prenom, email, actif, created_at)
                VALUES (?, ?, 'Test', 'Admin', 'admin@example.test', TRUE, CURRENT_TIMESTAMP)
                """, java.sql.Statement.RETURN_GENERATED_KEYS);
             PreparedStatement assignment = connection.prepareStatement("""
                INSERT INTO utilisateur_role (utilisateur_id, role_code)
                VALUES (?, 'ADMIN')
                """)) {
            role.executeUpdate();
            user.setString(1, LOGIN);
            user.setString(2, passwordHash);
            user.executeUpdate();
            try (var keys = user.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("ID du compte administrateur de test introuvable.");
                }
                assignment.setLong(1, keys.getLong(1));
            }
            assignment.executeUpdate();
        }
    }
}
