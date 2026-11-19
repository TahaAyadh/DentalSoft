package ma.dentalsoft.facture.admin.repository;
import ma.dentalsoft.facture.admin.domain.utilisateur;
import java.util.List;
import java.util.Optional;
public interface utilisateurDAO {
    Optional<utilisateur> findById(Long id);
    Optional<utilisateur> findByLogin(String login);
    List<utilisateur> findAll();
    utilisateur save(utilisateur utilisateur);
    void update(utilisateur utilisateur);
    void updateActif(Long id, boolean actif);
}
