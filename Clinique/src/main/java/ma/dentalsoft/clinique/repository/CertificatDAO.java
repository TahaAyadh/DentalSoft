package ma.dentalsoft.clinique.repository;
import ma.dentalsoft.clinique.domain.Certificat;
import java.util.List;
import java.util.Optional;

public interface CertificatDAO {
    Optional<Certificat> findById(Long id);
    List<Certificat> findByConsultation(Long consultationId);
    Certificat save(Certificat certificat);
    void delete(Long id);
}
