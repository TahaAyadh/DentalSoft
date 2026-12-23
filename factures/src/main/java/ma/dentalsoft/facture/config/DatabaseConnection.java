package ma.dentalsoft.facture.config;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        Path path = cheminConfiguration();
        Properties properties = new Properties();
        try (var reader = Files.newBufferedReader(path)) {
            properties.load(reader);
            Class.forName(properties.getProperty("dataSource.driver", "com.mysql.cj.jdbc.Driver"));
        } catch (IOException | ClassNotFoundException e) {
            throw new SQLException("Configuration JDBC indisponible : " + path.toAbsolutePath(), e);
        }

        String url = properties.getProperty("dataSource.url");
        if (url == null || url.isBlank()) {
            throw new SQLException("La propriété dataSource.url est obligatoire.");
        }
        return DriverManager.getConnection(url, properties.getProperty("dataSource.user", ""),
                properties.getProperty("dataSource.pass", ""));
    }

    private static Path cheminConfiguration() throws SQLException {
        String chemin = System.getProperty("dentalsoft.config");
        if (chemin != null) {
            return Path.of(chemin);
        }
        try {
            Path origine = Path.of(DatabaseConnection.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            return Files.isRegularFile(origine)
                    ? origine.resolveSibling("application.properties")
                    : Path.of("application.properties");
        } catch (URISyntaxException e) {
            throw new SQLException("Emplacement de la configuration JDBC introuvable.", e);
        }
    }
}
