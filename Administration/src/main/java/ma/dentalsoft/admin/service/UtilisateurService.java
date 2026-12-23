
package ma.dentalsoft.admin.service;

import ma.dentalsoft.admin.domain.utilisateur;

import java.util.List;
import java.util.Optional;

public interface UtilisateurService {

    utilisateur creerUtilisateur(utilisateur user, String password);

    Optional<utilisateur> trouverParId(Long id);

    List<utilisateur> listerUtilisateurs();

    void modifierUtilisateur(utilisateur user);

    void changerMotDePasse(Long id, String nouveauMotDePasse);

    void activerUtilisateur(Long id);

    void desactiverUtilisateur(Long id);
}
