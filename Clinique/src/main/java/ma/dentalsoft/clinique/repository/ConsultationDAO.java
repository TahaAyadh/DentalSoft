package ma.dentalsoft.clinique.repository;
import ma.dentalsoft.clinique.domain.Consultation;
import java.util.List;
import java.util.Optional;

public interface ConsultationDAO {
    Optional<Consultation> findById(Long id);
    List<Consultation> findByPatient(Long patientId);
    Consultation save(Consultation consultation);
    void delete(Long id);
}
