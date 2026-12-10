package ma.dentalsoft.admin.config;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.io.IOException;
import java.util.Properties;
public class ConnexionDB {
    public static Connection getConnection() throws SQLException {

        Properties properties = new Properties();

        try (InputStream input =
                     ConnexionDB.class
                             .getClassLoader()
                             .getResourceAsStream("application.properties")) {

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
