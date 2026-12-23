package ma.dentalsoft.commun.jdbc;

import junit.framework.TestCase;

import java.sql.SQLException;
import java.util.Map;
import java.util.Properties;

public final class ConfigurationJdbcTest extends TestCase {
    public void testConfigurationIncompleteRefusee() {
        try {
            ConfigurationJdbc.depuis(new Properties(), Map.of());
            fail("Une URL et des identifiants sont requis.");
        } catch (SQLException e) {
            assertTrue(e.getMessage().contains("incomplète"));
        }
    }

    public void testVariablesPrioritairesEtErreurDeConnexionPropagee() throws SQLException {
        Properties fichier = new Properties();
        fichier.setProperty("dataSource.url", "jdbc:fichier:local");
        fichier.setProperty("dataSource.user", "compte_fictif");
        fichier.setProperty("dataSource.pass", "valeur_fictive");
        ConfigurationJdbc configuration = ConfigurationJdbc.depuis(fichier,
                Map.of("DENTALSOFT_DB_URL", "jdbc:environnement:test"));
        try {
            configuration.ouvrir().close();
            fail("Un pilote inexistant doit provoquer une erreur JDBC.");
        } catch (SQLException e) {
            assertTrue(e.getMessage().contains("jdbc:environnement:test"));
        }
    }
}
