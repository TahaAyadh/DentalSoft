package ma.dentalsoft.clinique.repository;
import ma.dentalsoft.clinique.domain.Intervention;
import java.util.List;
import java.util.Optional;

public interface InterventionDAO {
    Optional<Intervention> findById(Long id);
    List<Intervention> findByConsultation(Long consultationId);
    Intervention save(Intervention intervention);
    void delete(Long id);
}
