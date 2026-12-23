package ma.dentalsoft.clinique.service;
import ma.dentalsoft.clinique.domain.Acte;
import java.util.List;
import java.util.Optional;

public interface ActeService {
    Acte ajouter(Acte acte);
    Optional<Acte> trouver(Long id);
    List<Acte> listerTous();
    void modifier(Acte acte);
    void changerEtat(Long id, boolean actif);
}
