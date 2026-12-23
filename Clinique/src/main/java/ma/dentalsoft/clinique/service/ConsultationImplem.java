package ma.dentalsoft.clinique.service;
import ma.dentalsoft.clinique.domain.Consultation;
import ma.dentalsoft.clinique.repository.ConsultationDAO;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class ConsultationImplem implements ConsultationService {
    private final ConsultationDAO dao;

    public ConsultationImplem(ConsultationDAO dao) {
        this.dao = dao;
    }

    @Override
    public Consultation ajouter(Consultation consultation) {
        if (consultation.getPatientId() == null) {
            throw new IllegalArgumentException("patientId obligatoire");
        }
        if (consultation.getMedecinId() == null) {
            throw new IllegalArgumentException("medecinId obligatoire");
        }
        if (consultation.getMotif() == null || consultation.getMotif().isBlank()) {
            throw new IllegalArgumentException("motif obligatoire");
        }
        if (consultation.getDateConsultation() == null) {
            consultation.setDateConsultation(LocalDateTime.now());
        }
        return dao.save(consultation);
    }

    @Override
    public Optional<Consultation> trouver(Long id) {
        return dao.findById(id);
    }

    @Override
    public List<Consultation> listerParPatient(Long patientId) {
        return dao.findByPatient(patientId);
    }

    @Override
    public void supprimer(Long id) {
        dao.delete(id);
    }
}
