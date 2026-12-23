package ma.dentalsoft.facture.config;

import ma.dentalsoft.commun.jdbc.ConfigurationJdbc;

import java.sql.Connection;
import java.sql.SQLException;

public final class DatabaseConnection {
    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return ConfigurationJdbc.charger().ouvrir();
    }
}
