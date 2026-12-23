package ma.dentalsoft.clinique.service;
import ma.dentalsoft.admin.service.AutorisationService;
import ma.dentalsoft.clinique.domain.Acte;
import ma.dentalsoft.clinique.repository.ActeDAO;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.math.BigDecimal;

public class ActeImplem implements ActeService {
    private final ActeDAO dao;
    private final AutorisationService autorisation;

    public ActeImplem(ActeDAO dao, AutorisationService autorisation) {
        this.dao = Objects.requireNonNull(dao);
        this.autorisation = Objects.requireNonNull(autorisation);
    }

    @Override
    public Acte ajouter(Acte acte) {
        autorisation.requirePermission("DOSSIER_MODIFIER");
        verifier(acte);
        return dao.save(acte);
    }

    @Override
    public Optional<Acte> trouver(Long id) {
        autorisation.requirePermission("DOSSIER_LIRE");
        return dao.findById(id);
    }

    @Override
    public List<Acte> listerTous() {
        autorisation.requirePermission("DOSSIER_LIRE");
        return dao.findAll();
    }

    @Override
    public void modifier(Acte acte) {
        autorisation.requirePermission("DOSSIER_MODIFIER");
        verifier(acte);
        verifierId(acte.getId());
        dao.update(acte);
    }

    @Override
    public void changerEtat(Long id, boolean actif) {
        autorisation.requirePermission("DOSSIER_MODIFIER");
        verifierId(id);
        dao.updateActif(id, actif);
    }

    private static void verifier(Acte acte) {
        Objects.requireNonNull(acte, "Acte obligatoire");
        if (acte.getCode() == null || acte.getCode().isBlank() || acte.getCode().length() > 40) {
            throw new IllegalArgumentException("Le code doit contenir entre 1 et 40 caractères.");
        }
        if (acte.getLibelle() == null || acte.getLibelle().isBlank() || acte.getLibelle().length() > 150) {
            throw new IllegalArgumentException("Le libellé doit contenir entre 1 et 150 caractères.");
        }
        BigDecimal prix = acte.getPrix();
        if (prix == null || prix.signum() <= 0 || prix.stripTrailingZeros().scale() > 2
                || prix.compareTo(new BigDecimal("9999999999.99")) > 0) {
            throw new IllegalArgumentException("Le tarif doit être positif, avec au plus deux décimales.");
        }
    }

    private static void verifierId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Identifiant d'acte invalide.");
        }
    }
}
