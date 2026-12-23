package ma.dentalsoft.clinique.service;
import ma.dentalsoft.clinique.domain.Acte;
import ma.dentalsoft.clinique.repository.ActeDAO;
import java.util.List;
import java.util.Optional;

public class ActeImplem implements ActeService {
    private final ActeDAO dao;

    public ActeImplem(ActeDAO dao) {
        this.dao = dao;
    }

    @Override
    public Acte ajouter(Acte acte) {
        if (acte.getCode() == null || acte.getCode().isBlank()) {
            throw new IllegalArgumentException("code obligatoire");
        }
        if (acte.getLibelle() == null || acte.getLibelle().isBlank()) {
            throw new IllegalArgumentException("libelle obligatoire");
        }
        if (acte.getPrix() != null && acte.getPrix() < 0) {
            throw new IllegalArgumentException("prix invalide");
        }
        return dao.save(acte);
    }

    @Override
    public Optional<Acte> trouver(Long id) {
        return dao.findById(id);
    }

    @Override
    public List<Acte> listerTous() {
        return dao.findAll();
    }

    @Override
    public void supprimer(Long id) {
        dao.delete(id);
    }
}
