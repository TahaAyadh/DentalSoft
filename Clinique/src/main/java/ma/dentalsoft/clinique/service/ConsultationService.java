package ma.dentalsoft.clinique.service;
import ma.dentalsoft.clinique.domain.Consultation;
import java.util.List;
import java.util.Optional;

public interface ConsultationService {
    Consultation ajouter(Consultation consultation);
    Optional<Consultation> trouver(Long id);
    List<Consultation> listerParPatient(Long patientId);
    void supprimer(Long id);
}
