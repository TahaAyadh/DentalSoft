package ma.dentalsoft.clinique.service;
import ma.dentalsoft.clinique.domain.Ordonnance;
import java.util.List;
import java.util.Optional;

public interface OrdonnanceService {
    Ordonnance ajouter(Ordonnance ordonnance);
    Optional<Ordonnance> trouver(Long id);
    List<Ordonnance> listerParConsultation(Long consultationId);
    void supprimer(Long id);
}
