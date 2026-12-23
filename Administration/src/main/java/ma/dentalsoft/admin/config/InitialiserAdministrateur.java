package ma.dentalsoft.admin.config;

import ma.dentalsoft.admin.security.PBKDF2_Integration;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;

public final class InitialiserAdministrateur {
    private InitialiserAdministrateur() {
    }

    public static void main(String[] args) throws SQLException {
        var console = System.console();
        if (console == null) {
            throw new IllegalStateException("Lancez cette commande dans un terminal interactif.");
        }
        String login = console.readLine("Identifiant du premier administrateur : ");
        if (login == null || login.isBlank() || login.strip().length() > 100) {
            throw new IllegalArgumentException("Identifiant invalide.");
        }
        char[] motDePasse = console.readPassword("Mot de passe (au moins 12 caractères) : ");
        char[] confirmation = console.readPassword("Confirmer le mot de passe : ");
        String hash;
        try {
            if (motDePasse == null || motDePasse.length < 12 || !Arrays.equals(motDePasse, confirmation)) {
                throw new IllegalArgumentException("Longueur ou confirmation du mot de passe invalide.");
            }
            hash = PBKDF2_Integration.fromEnvironment().hash(new String(motDePasse));
        } finally {
            if (motDePasse != null) {
                Arrays.fill(motDePasse, '\0');
            }
            if (confirmation != null) {
                Arrays.fill(confirmation, '\0');
            }
        }
        try (Connection connexion = ConnexionDB.getConnection()) {
            creer(connexion, login.strip(), hash);
        }
        console.printf("Premier administrateur créé.%n");
    }

    static void creer(Connection connexion, String login, String hash) throws SQLException {
        connexion.setAutoCommit(false);
        try {
            try (var instruction = connexion.createStatement();
                 var role = instruction.executeQuery("SELECT code FROM role WHERE code = 'ADMIN' FOR UPDATE")) {
                if (!role.next()) {
                    throw new IllegalStateException("Exécutez database/seed.sql avant l'initialisation.");
                }
            }
            try (var instruction = connexion.createStatement();
                 var existant = instruction.executeQuery(
                         "SELECT utilisateur_id FROM utilisateur_role WHERE role_code = 'ADMIN' LIMIT 1")) {
                if (existant.next()) {
                    throw new IllegalStateException("Un administrateur existe déjà.");
                }
            }
            try (var utilisateur = connexion.prepareStatement(
                    "INSERT INTO utilisateur (login, password_hash, actif) VALUES (?, ?, TRUE)",
                    Statement.RETURN_GENERATED_KEYS);
                 var lien = connexion.prepareStatement(
                         "INSERT INTO utilisateur_role (utilisateur_id, role_code) VALUES (?, 'ADMIN')")) {
                utilisateur.setString(1, login);
                utilisateur.setString(2, hash);
                utilisateur.executeUpdate();
                try (var cles = utilisateur.getGeneratedKeys()) {
                    if (!cles.next()) {
                        throw new SQLException("Identifiant de l'administrateur introuvable.");
                    }
                    lien.setLong(1, cles.getLong(1));
                }
                lien.executeUpdate();
            }
            connexion.commit();
        } catch (SQLException | RuntimeException e) {
            try {
                connexion.rollback();
            } catch (SQLException erreurRollback) {
                e.addSuppressed(erreurRollback);
            }
            throw e;
        }
    }
}
