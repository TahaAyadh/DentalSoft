package ma.dentalsoft.clinique.service;
import ma.dentalsoft.clinique.domain.Intervention;
import ma.dentalsoft.clinique.repository.InterventionDAO;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class InterventionImplem implements InterventionService {
    private final InterventionDAO dao;

    public InterventionImplem(InterventionDAO dao) {
        this.dao = dao;
    }

    @Override
    public Intervention ajouter(Intervention intervention) {
        if (intervention.getConsultationId() == null) {
            throw new IllegalArgumentException("consultationId obligatoire");
        }
        if (intervention.getActeId() == null) {
            throw new IllegalArgumentException("acteId obligatoire");
        }
        if (intervention.getDateIntervention() == null) {
            intervention.setDateIntervention(LocalDate.now());
        }
        return dao.save(intervention);
    }

    @Override
    public Optional<Intervention> trouver(Long id) {
        return dao.findById(id);
    }

    @Override
    public List<Intervention> listerParConsultation(Long consultationId) {
        return dao.findByConsultation(consultationId);
    }

    @Override
    public void supprimer(Long id) {
        dao.delete(id);
    }
}
