package ma.dentalsoft.admin.config;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.IOException;
import java.util.Properties;
public class ConnexionDB {
    private static final String CONFIG_RESOURCE = "application.properties";
    private static final String TEST_URL = "jdbc:h2:mem:dentalsoft;MODE=MySQL;DB_CLOSE_DELAY=-1";
    private static boolean localTestEnabled;

    public static boolean hasDatabaseConfiguration() {
        return ConnexionDB.class.getClassLoader().getResource(CONFIG_RESOURCE) != null;
    }

    public static boolean isLocalTestEnabled() {
        return localTestEnabled;
    }

    public static void enableLocalTest() {
        try (Connection connection = DriverManager.getConnection(TEST_URL);
             var statement = connection.createStatement()) {
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS utilisateur (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        login VARCHAR(100) NOT NULL UNIQUE,
                        password_hash VARCHAR(255) NOT NULL,
                        nom VARCHAR(100), prenom VARCHAR(100),
                        email VARCHAR(255), telephone VARCHAR(50),
                        adresse VARCHAR(255), specialite VARCHAR(100),
                        actif BOOLEAN NOT NULL, created_at TIMESTAMP
                    )
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS role (
                        code VARCHAR(50) PRIMARY KEY,
                        libelle VARCHAR(100) NOT NULL
                    )
                    """);
            statement.execute("""
                    CREATE TABLE IF NOT EXISTS utilisateur_role (
                        utilisateur_id BIGINT REFERENCES utilisateur(id),
                        role_code VARCHAR(50) REFERENCES role(code),
                        PRIMARY KEY (utilisateur_id, role_code)
                    )
                    """);
            statement.execute("""
                    MERGE INTO role (code, libelle) KEY (code)
                    VALUES ('MEDECIN', 'Médecin'), ('SECRETAIRE', 'Secrétaire')
                    """);
            localTestEnabled = true;
        } catch (SQLException e) {
            throw new IllegalStateException("Impossible de démarrer la base de test locale.", e);
        }
    }

    public static Connection getConnection() throws SQLException {
        if (localTestEnabled) {
            return DriverManager.getConnection(TEST_URL);
        }

        Properties properties = new Properties();

        try (InputStream input =
                     ConnexionDB.class
                             .getClassLoader()
                             .getResourceAsStream(CONFIG_RESOURCE)) {

            if (input == null) {
                throw new SQLException(
                        "application.properties introuvable"
                );
            }

            properties.load(input);

        } catch (IOException e) {
            throw new SQLException(
                    "Erreur de lecture de la configuration", e
            );
        }

        String url = properties.getProperty("dataSource.url");
        String user = properties.getProperty("dataSource.user");
        String password = properties.getProperty("dataSource.pass");

        if (url == null || user == null || password == null) {
            throw new SQLException("Configuration JDBC incomplète");
        }

        return DriverManager.getConnection(url, user, password);
    }
}
