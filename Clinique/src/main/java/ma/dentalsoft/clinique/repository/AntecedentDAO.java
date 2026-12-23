package ma.dentalsoft.clinique.repository;
import ma.dentalsoft.clinique.domain.Antecedent;
import java.util.List;
import java.util.Optional;

public interface AntecedentDAO {
    Optional<Antecedent> findById(Long id);
    List<Antecedent> findByPatient(Long patientId);
    Antecedent save(Antecedent antecedent);
    void delete(Long id);
}
