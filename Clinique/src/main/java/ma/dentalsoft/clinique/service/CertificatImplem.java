package ma.dentalsoft.clinique.service;
import ma.dentalsoft.clinique.domain.Certificat;
import ma.dentalsoft.clinique.repository.CertificatDAO;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class CertificatImplem implements CertificatService {
    private final CertificatDAO dao;

    public CertificatImplem(CertificatDAO dao) {
        this.dao = dao;
    }

    @Override
    public Certificat ajouter(Certificat certificat) {
        if (certificat.getConsultationId() == null) {
            throw new IllegalArgumentException("consultationId obligatoire");
        }
        if (certificat.getType() == null || certificat.getType().isBlank()) {
            throw new IllegalArgumentException("type obligatoire");
        }
        if (certificat.getContenu() == null || certificat.getContenu().isBlank()) {
            throw new IllegalArgumentException("contenu obligatoire");
        }
        if (certificat.getJoursRepos() != null && certificat.getJoursRepos() < 0) {
            throw new IllegalArgumentException("joursRepos invalide");
        }
        if (certificat.getDateEmission() == null) {
            certificat.setDateEmission(LocalDate.now());
        }
        return dao.save(certificat);
    }

    @Override
    public Optional<Certificat> trouver(Long id) {
        return dao.findById(id);
    }

    @Override
    public List<Certificat> listerParConsultation(Long consultationId) {
        return dao.findByConsultation(consultationId);
    }

    @Override
    public void supprimer(Long id) {
        dao.delete(id);
    }
}
