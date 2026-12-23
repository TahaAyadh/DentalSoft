package ma.dentalsoft.clinique.repository;
import ma.dentalsoft.clinique.domain.Ordonnance;
import java.util.List;
import java.util.Optional;

public interface OrdonnanceDAO {
    Optional<Ordonnance> findById(Long id);
    List<Ordonnance> findByConsultation(Long consultationId);
    Ordonnance save(Ordonnance ordonnance);
    void delete(Long id);
}
