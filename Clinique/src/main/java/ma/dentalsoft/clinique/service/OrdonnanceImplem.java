package ma.dentalsoft.clinique.service;
import ma.dentalsoft.clinique.domain.Ordonnance;
import ma.dentalsoft.clinique.repository.OrdonnanceDAO;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class OrdonnanceImplem implements OrdonnanceService {
    private final OrdonnanceDAO dao;

    public OrdonnanceImplem(OrdonnanceDAO dao) {
        this.dao = dao;
    }

    @Override
    public Ordonnance ajouter(Ordonnance ordonnance) {
        if (ordonnance.getConsultationId() == null) {
            throw new IllegalArgumentException("consultationId obligatoire");
        }
        if (ordonnance.getMedicaments() == null || ordonnance.getMedicaments().isBlank()) {
            throw new IllegalArgumentException("medicaments obligatoire");
        }
        if (ordonnance.getDateOrdonnance() == null) {
            ordonnance.setDateOrdonnance(LocalDate.now());
        }
        return dao.save(ordonnance);
    }

    @Override
    public Optional<Ordonnance> trouver(Long id) {
        return dao.findById(id);
    }

    @Override
    public List<Ordonnance> listerParConsultation(Long consultationId) {
        return dao.findByConsultation(consultationId);
    }

    @Override
    public void supprimer(Long id) {
        dao.delete(id);
    }
}
