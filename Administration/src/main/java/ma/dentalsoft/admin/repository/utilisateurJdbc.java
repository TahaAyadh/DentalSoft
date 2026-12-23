
package ma.dentalsoft.admin.repository;

import ma.dentalsoft.admin.config.ConnexionDB;
import ma.dentalsoft.admin.domain.utilisateur;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class utilisateurJdbc implements utilisateurDAO {


    @Override
    public Optional<utilisateur> findById(Long id) {

        String sql = """
                SELECT *
                FROM utilisateur
                WHERE id = ?
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur JDBC : recherche par ID", e
            );
        }
    }


    @Override
    public Optional<utilisateur> findByLogin(String login) {

        String sql = """
                SELECT *
                FROM utilisateur
                WHERE login = ?
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, login);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(mapResultSet(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur JDBC : recherche par login", e
            );
        }
    }

    @Override
    public List<utilisateur> findAll() {

        String sql = """
                SELECT *
                FROM utilisateur
                ORDER BY id
                """;

        List<utilisateur> utilisateurs = new ArrayList<>();

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                utilisateurs.add(mapResultSet(rs));
            }

            return utilisateurs;

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur JDBC : récupération des utilisateurs", e
            );
        }
    }


    @Override
    public utilisateur save(utilisateur user) {

        if (user == null) {
            throw new IllegalArgumentException(
                    "Utilisateur obligatoire"
            );
        }

        if (user.getPasswordHash() == null
                || user.getPasswordHash().isBlank()) {
            throw new IllegalArgumentException(
                    "Le hash du mot de passe est obligatoire"
            );
        }

        String sql = """
                INSERT INTO utilisateur
                (login, password_hash, nom, prenom,
                 email, telephone, adresse, specialite,
                 actif, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     sql,
                     Statement.RETURN_GENERATED_KEYS
             )) {

            stmt.setString(1, user.getLogin());
            stmt.setString(2, user.getPasswordHash());
            stmt.setString(3, user.getNom());
            stmt.setString(4, user.getPrenom());
            stmt.setString(5, user.getEmail());
            stmt.setString(6, user.getTelephone());
            stmt.setString(7, user.getAdresse());
            stmt.setString(8, user.getSpecialite());
            stmt.setBoolean(9, Boolean.TRUE.equals(user.getActif()));

            int rows = stmt.executeUpdate();

            if (rows != 1) {
                throw new IllegalStateException(
                        "Insertion de l'utilisateur échouée"
                );
            }

            try (ResultSet keys = stmt.getGeneratedKeys()) {

                if (!keys.next()) {
                    throw new IllegalStateException(
                            "ID généré introuvable"
                    );
                }

                user.setId(keys.getLong(1));
            }

            // Recharger pour obtenir la date créée par MySQL
            return findById(user.getId()).orElseThrow(
                    () -> new IllegalStateException(
                            "Utilisateur inséré mais introuvable"
                    )
            );

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur JDBC : création de l'utilisateur", e
            );
        }
    }


    @Override
    public void update(utilisateur user) {

        if (user == null || user.getId() == null) {
            throw new IllegalArgumentException(
                    "Utilisateur ou ID invalide"
            );
        }

        String sql = """
                UPDATE utilisateur
                SET login = ?,
                    nom = ?,
                    prenom = ?,
                    email = ?,
                    telephone = ?,
                    adresse = ?,
                    specialite = ?
                WHERE id = ?
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, user.getLogin());
            stmt.setString(2, user.getNom());
            stmt.setString(3, user.getPrenom());
            stmt.setString(4, user.getEmail());
            stmt.setString(5, user.getTelephone());
            stmt.setString(6, user.getAdresse());
            stmt.setString(7, user.getSpecialite());
            stmt.setLong(8, user.getId());

            int rows = stmt.executeUpdate();

            if (rows == 0 && findById(user.getId()).isEmpty()) {
                throw new IllegalStateException(
                        "Utilisateur introuvable"
                );
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur JDBC : mise à jour utilisateur", e
            );
        }
    }

    @Override
    public void updatePasswordHash(Long id, String passwordHash) {
        String sql = "UPDATE utilisateur SET password_hash = ? WHERE id = ?";
        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, passwordHash);
            stmt.setLong(2, id);
            if (stmt.executeUpdate() != 1) {
                throw new IllegalStateException("Utilisateur introuvable");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur JDBC : mise à jour du mot de passe", e);
        }
    }


    @Override
    public void updateActif(Long id, boolean actif) {

        String sql = """
                UPDATE utilisateur
                SET actif = ?
                WHERE id = ?
                """;

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setBoolean(1, actif);
            stmt.setLong(2, id);

            int rows = stmt.executeUpdate();

            if (rows == 0) {
                throw new IllegalStateException(
                        "Utilisateur introuvable ou aucune ligne modifiée"
                );
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Erreur JDBC : changement de statut", e
            );
        }
    }


    private utilisateur mapResultSet(ResultSet rs)
            throws SQLException {

        utilisateur user = new utilisateur();

        user.setId(rs.getLong("id"));
        user.setLogin(rs.getString("login"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setNom(rs.getString("nom"));
        user.setPrenom(rs.getString("prenom"));
        user.setEmail(rs.getString("email"));
        user.setTelephone(rs.getString("telephone"));
        user.setAdresse(rs.getString("adresse"));
        user.setSpecialite(rs.getString("specialite"));
        user.setActif(rs.getBoolean("actif"));

        Timestamp createdAt = rs.getTimestamp("created_at");

        if (createdAt != null) {
            user.setCreatedAt(createdAt.toLocalDateTime());
        }

        return user;
    }
}
