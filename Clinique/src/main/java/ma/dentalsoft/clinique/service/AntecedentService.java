package ma.dentalsoft.clinique.service;
import ma.dentalsoft.clinique.domain.Antecedent;
import java.util.List;
import java.util.Optional;

public interface AntecedentService {
    Antecedent ajouter(Antecedent antecedent);
    Optional<Antecedent> trouver(Long id);
    List<Antecedent> listerParPatient(Long patientId);
    void supprimer(Long id);
}
