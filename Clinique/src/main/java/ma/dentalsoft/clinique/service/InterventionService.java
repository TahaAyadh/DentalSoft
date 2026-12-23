package ma.dentalsoft.clinique.service;
import ma.dentalsoft.clinique.domain.Intervention;
import java.util.List;
import java.util.Optional;

public interface InterventionService {
    Intervention ajouter(Intervention intervention);
    Optional<Intervention> trouver(Long id);
    List<Intervention> listerParConsultation(Long consultationId);
    void supprimer(Long id);
}
