package ma.dentalsoft.admin.config;

import junit.framework.TestCase;
import ma.dentalsoft.admin.repository.utilisateurJdbc;
import ma.dentalsoft.admin.security.PBKDF2_Integration;
import ma.dentalsoft.admin.service.AuthImplem;
import ma.dentalsoft.admin.service.SessionImplem;

import java.security.SecureRandom;

public final class InitialiserAdministrateurTest extends TestCase {
    public void testCreationConnexionEtRefusDuSecondAdministrateur() throws Exception {
        ConnexionDB.enableLocalTest();
        var hasher = new PBKDF2_Integration(new SecureRandom().generateSeed(32));
        String motDePasse = "Mot-de-passe-fictif-123";
        String hash = hasher.hash(motDePasse);
        try (var connexion = ConnexionDB.getConnection();
             var instruction = connexion.createStatement()) {
            instruction.executeUpdate("INSERT INTO role (code, libelle) VALUES ('ADMIN', 'Administrateur')");
            InitialiserAdministrateur.creer(connexion, "admin-fictif", hash);
        }
        var session = new SessionImplem();
        var auth = new AuthImplem(new utilisateurJdbc(), hasher, session);
        assertEquals("admin-fictif", auth.login("admin-fictif", motDePasse).getLogin());
        assertTrue(session.isAuthenticated());
        auth.logout();
        assertFalse(session.isAuthenticated());

        try (var connexion = ConnexionDB.getConnection()) {
            try {
                InitialiserAdministrateur.creer(connexion, "second-admin-fictif", hash);
                fail("Le second administrateur ne doit pas être créé.");
            } catch (IllegalStateException e) {
                assertEquals("Un administrateur existe déjà.", e.getMessage());
            }
        }
        assertTrue(new utilisateurJdbc().findByLogin("second-admin-fictif").isEmpty());
    }
}
