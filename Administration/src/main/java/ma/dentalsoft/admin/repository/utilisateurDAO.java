package ma.dentalsoft.admin.repository;
import ma.dentalsoft.admin.domain.utilisateur;
import java.util.List;
import java.util.Optional;
public interface utilisateurDAO {
    Optional<utilisateur> findById(Long id);
    Optional<utilisateur> findByLogin(String login);
    List<utilisateur> findAll();
    utilisateur save(utilisateur user);
    void update(utilisateur user);
    void updatePasswordHash(Long id, String passwordHash);
    void updateActif(Long id, boolean actif);
}
