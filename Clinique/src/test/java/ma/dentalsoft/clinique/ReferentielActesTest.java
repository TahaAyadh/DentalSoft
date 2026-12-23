package ma.dentalsoft.clinique;

import junit.framework.TestCase;
import ma.dentalsoft.admin.service.AutorisationService;
import ma.dentalsoft.clinique.domain.Acte;
import ma.dentalsoft.clinique.repository.ActeJdbc;
import ma.dentalsoft.clinique.service.ActeImplem;
import ma.dentalsoft.clinique.service.ActeService;
import org.h2.jdbcx.JdbcDataSource;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.UUID;

public final class ReferentielActesTest extends TestCase {
    private JdbcDataSource source;

    @Override
    protected void setUp() throws Exception {
        source = new JdbcDataSource();
        source.setURL("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=MySQL;DB_CLOSE_DELAY=-1");
        try (var connection = source.getConnection();
             var statement = connection.createStatement();
             var migration = Objects.requireNonNull(getClass().getResourceAsStream(
                     "/db/migration/V001__referentiel_actes.sql"))) {
            statement.execute(new String(migration.readAllBytes(), StandardCharsets.UTF_8));
        }
    }

    public void testModificationEtDesactivationConserventLaReference() {
        ActeService service = creerService(true);
        Acte acte = service.ajouter(acte("100.25"));
        Long id = acte.getId();
        assertNotNull(id);
        assertEquals(new BigDecimal("100.25"), service.trouver(id).orElseThrow().getPrix());

        acte.setPrix(new BigDecimal("175.50"));
        service.modifier(acte);
        service.changerEtat(id, false);
        Acte archive = service.trouver(id).orElseThrow();
        assertEquals(new BigDecimal("175.50"), archive.getPrix());
        assertFalse(archive.isActif());
        assertEquals(1, service.listerTous().size());
    }

    public void testTarifsInvalidesRefuses() {
        ActeService service = creerService(true);
        for (String prix : new String[]{"0", "-10", "0.001", "10000000000.00"}) {
            try {
                service.ajouter(acte(prix));
                fail("Tarif accepté : " + prix);
            } catch (IllegalArgumentException expected) {
                assertTrue(service.listerTous().isEmpty());
            }
        }
    }

    public void testLectureEtEcritureRefuseesSansDroitClinique() {
        ActeService service = creerService(false);
        verifierRefus(service::listerTous);
        verifierRefus(() -> service.trouver(1L));
        verifierRefus(() -> service.ajouter(acte("20")));
        verifierRefus(() -> service.modifier(acte("20")));
        verifierRefus(() -> service.changerEtat(1L, false));
    }

    private ActeService creerService(boolean medecin) {
        AutorisationService autorisation = new AutorisationService() {
            public boolean hasRole(String code) {
                return medecin && "MEDECIN".equals(code);
            }

            public boolean hasPermission(String permission) {
                return medecin && ("DOSSIER_LIRE".equals(permission) || "DOSSIER_MODIFIER".equals(permission));
            }

            public void requirePermission(String permission) {
                if (!hasPermission(permission)) {
                    throw new SecurityException("Accès refusé.");
                }
            }
        };
        return new ActeImplem(new ActeJdbc(source), autorisation);
    }

    private static Acte acte(String prix) {
        Acte acte = new Acte();
        acte.setCode("ACTE-TEST");
        acte.setLibelle("Acte fictif");
        acte.setPrix(new BigDecimal(prix));
        return acte;
    }

    private static void verifierRefus(Runnable operation) {
        try {
            operation.run();
            fail("Accès accepté sans permission.");
        } catch (SecurityException expected) {
            assertEquals("Accès refusé.", expected.getMessage());
        }
    }
}
