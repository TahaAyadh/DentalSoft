package ma.dentalsoft.commun.jdbc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class ConfigurationJdbc {
    private final String url;
    private final String utilisateur;
    private final String motDePasse;

    private ConfigurationJdbc(String url, String utilisateur, String motDePasse) {
        this.url = url;
        this.utilisateur = utilisateur;
        this.motDePasse = motDePasse;
    }

    public static boolean estConfiguree() {
        return nonVide(System.getenv("DENTALSOFT_DB_URL"))
                || nonVide(System.getenv("DENTALSOFT_CONFIG"))
                || nonVide(System.getProperty("dentalsoft.config"))
                || Files.exists(Path.of("application.properties"));
    }

    public static ConfigurationJdbc charger() throws SQLException {
        String chemin = System.getProperty("dentalsoft.config");
        if (!nonVide(chemin)) {
            chemin = System.getenv("DENTALSOFT_CONFIG");
        }
        Path fichier = Path.of(nonVide(chemin) ? chemin : "application.properties");
        Properties proprietes = new Properties();
        if (nonVide(chemin) || Files.exists(fichier)) {
            try (var lecteur = Files.newBufferedReader(fichier)) {
                proprietes.load(lecteur);
            } catch (IOException e) {
                throw new SQLException("Impossible de lire la configuration JDBC : " + fichier, e);
            }
        }
        return depuis(proprietes, System.getenv());
    }

    static ConfigurationJdbc depuis(Properties proprietes, java.util.Map<String, String> environnement)
            throws SQLException {
        String url = environnement.getOrDefault("DENTALSOFT_DB_URL", proprietes.getProperty("dataSource.url"));
        String utilisateur = environnement.getOrDefault("DENTALSOFT_DB_USER",
                proprietes.getProperty("dataSource.user"));
        String motDePasse = environnement.getOrDefault("DENTALSOFT_DB_PASSWORD",
                proprietes.getProperty("dataSource.pass"));
        if (!nonVide(url) || !nonVide(utilisateur) || motDePasse == null) {
            throw new SQLException("Configuration JDBC incomplète : URL, utilisateur et mot de passe requis.");
        }
        return new ConfigurationJdbc(url, utilisateur, motDePasse);
    }

    public Connection ouvrir() throws SQLException {
        return DriverManager.getConnection(url, utilisateur, motDePasse);
    }

    private static boolean nonVide(String valeur) {
        return valeur != null && !valeur.isBlank();
    }
}
