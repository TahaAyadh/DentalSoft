package ma.dentalsoft.clinique.repository;
import ma.dentalsoft.clinique.domain.Acte;
import java.util.List;
import java.util.Optional;

public interface ActeDAO {
    Optional<Acte> findById(Long id);
    List<Acte> findAll();
    Acte save(Acte acte);
    void update(Acte acte);
    void updateActif(Long id, boolean actif);
}
