package ma.dentalsoft.clinique.service;
import ma.dentalsoft.clinique.domain.Antecedent;
import ma.dentalsoft.clinique.repository.AntecedentDAO;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class AntecedentImplem implements AntecedentService {
    private final AntecedentDAO dao;

    public AntecedentImplem(AntecedentDAO dao) {
        this.dao = dao;
    }

    @Override
    public Antecedent ajouter(Antecedent antecedent) {
        if (antecedent.getPatientId() == null) {
            throw new IllegalArgumentException("patientId obligatoire");
        }
        if (antecedent.getType() == null || antecedent.getType().isBlank()) {
            throw new IllegalArgumentException("type obligatoire");
        }
        if (antecedent.getDescription() == null || antecedent.getDescription().isBlank()) {
            throw new IllegalArgumentException("description obligatoire");
        }
        if (antecedent.getDateEnregistrement() == null) {
            antecedent.setDateEnregistrement(LocalDate.now());
        }
        return dao.save(antecedent);
    }

    @Override
    public Optional<Antecedent> trouver(Long id) {
        return dao.findById(id);
    }

    @Override
    public List<Antecedent> listerParPatient(Long patientId) {
        return dao.findByPatient(patientId);
    }

    @Override
    public void supprimer(Long id) {
        dao.delete(id);
    }
}
