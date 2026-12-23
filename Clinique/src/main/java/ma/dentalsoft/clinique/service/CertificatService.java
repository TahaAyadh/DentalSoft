package ma.dentalsoft.clinique.service;
import ma.dentalsoft.clinique.domain.Certificat;
import java.util.List;
import java.util.Optional;

public interface CertificatService {
    Certificat ajouter(Certificat certificat);
    Optional<Certificat> trouver(Long id);
    List<Certificat> listerParConsultation(Long consultationId);
    void supprimer(Long id);
}
