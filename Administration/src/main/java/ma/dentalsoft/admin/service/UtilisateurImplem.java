
package ma.dentalsoft.admin.service;

import ma.dentalsoft.admin.domain.utilisateur;
import ma.dentalsoft.admin.repository.utilisateurDAO;
import ma.dentalsoft.admin.repository.utilisateur_roleDAO;
import ma.dentalsoft.admin.security.PasswordHasher;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class UtilisateurImplem implements UtilisateurService {

    private final utilisateurDAO utilisateurDao;
    private final utilisateur_roleDAO utilisateurRoleDao;
    private final PasswordHasher passwordHasher;
    private final AutorisationService autorisationService;

    public UtilisateurImplem(
            utilisateurDAO utilisateurDao,
            utilisateur_roleDAO utilisateurRoleDao,
            PasswordHasher passwordHasher,
            AutorisationService autorisationService
    ) {
        this.utilisateurDao = Objects.requireNonNull(utilisateurDao);
        this.utilisateurRoleDao = Objects.requireNonNull(utilisateurRoleDao);
        this.passwordHasher = Objects.requireNonNull(passwordHasher);
        this.autorisationService = Objects.requireNonNull(autorisationService);
    }

    @Override
    public utilisateur creerUtilisateur(
            utilisateur user,
            String password
    ) {
        autorisationService.requirePermission("UTILISATEUR_CREER");

        Objects.requireNonNull(user, "Utilisateur obligatoire");

        verifierLogin(user.getLogin());
        verifierMotDePasse(password);

        String login = user.getLogin().trim();
        if (utilisateurDao.findByLogin(login).isPresent()) {
            throw new IllegalArgumentException(
                    "Login déjà utilisé"
            );
        }

        utilisateur nouveau = new utilisateur();

        nouveau.setLogin(login);
        nouveau.setPasswordHash(passwordHasher.hash(password));
        nouveau.setNom(user.getNom());
        nouveau.setPrenom(user.getPrenom());
        nouveau.setEmail(user.getEmail());
        nouveau.setTelephone(user.getTelephone());
        nouveau.setAdresse(user.getAdresse());
        nouveau.setSpecialite(user.getSpecialite());
        nouveau.setActif(true);

        return utilisateurDao.save(nouveau);
    }

    @Override
    public Optional<utilisateur> trouverParId(Long id) {
        autorisationService.requirePermission("UTILISATEUR_LIRE");
        verifierId(id);

        return utilisateurDao.findById(id);
    }

    @Override
    public List<utilisateur> listerUtilisateurs() {
        autorisationService.requirePermission("UTILISATEUR_LIRE");

        return utilisateurDao.findAll();
    }

    @Override
    public void modifierUtilisateur(utilisateur user) {
        autorisationService.requirePermission("UTILISATEUR_MODIFIER");

        Objects.requireNonNull(user, "Utilisateur obligatoire");
        verifierId(user.getId());
        verifierLogin(user.getLogin());

        utilisateur existant = rechercherUtilisateur(user.getId());

        String nouveauLogin = user.getLogin().trim();

        if (!existant.getLogin().equals(nouveauLogin)
                && utilisateurDao.findByLogin(nouveauLogin).isPresent()) {
            throw new IllegalArgumentException(
                    "Login déjà utilisé"
            );
        }

        existant.setLogin(nouveauLogin);
        existant.setNom(user.getNom());
        existant.setPrenom(user.getPrenom());
        existant.setEmail(user.getEmail());
        existant.setTelephone(user.getTelephone());
        existant.setAdresse(user.getAdresse());
        existant.setSpecialite(user.getSpecialite());

        utilisateurDao.update(existant);
    }

    @Override
    public void changerMotDePasse(
            Long id,
            String nouveauMotDePasse
    ) {
        autorisationService.requirePermission("UTILISATEUR_MODIFIER");

        verifierId(id);
        verifierMotDePasse(nouveauMotDePasse);

        rechercherUtilisateur(id);
        utilisateurDao.updatePasswordHash(id, passwordHasher.hash(nouveauMotDePasse));
    }

    @Override
    public void activerUtilisateur(Long id) {
        autorisationService.requirePermission("UTILISATEUR_MODIFIER");

        verifierId(id);
        if (Boolean.TRUE.equals(rechercherUtilisateur(id).getActif())) {
            return;
        }

        utilisateurDao.updateActif(id, true);
    }

    @Override
    public void desactiverUtilisateur(Long id) {
        autorisationService.requirePermission("UTILISATEUR_DESACTIVER");

        verifierId(id);

        synchronized (utilisateurRoleDao) {
            desactiverSiPossible(id);
        }
    }

    private void desactiverSiPossible(Long id) {
        utilisateur user = rechercherUtilisateur(id);

        if (!Boolean.TRUE.equals(user.getActif())) {
            return;
        }

        if (utilisateurRoleDao.possedeRole(id, "ADMIN")) {
            long adminsActifs = utilisateurDao.findAll()
                    .stream()
                    .filter(u -> Boolean.TRUE.equals(u.getActif()))
                    .filter(u -> utilisateurRoleDao.possedeRole(
                            u.getId(),
                            "ADMIN"
                    ))
                    .count();

            if (adminsActifs <= 1) {
                throw new SecurityException(
                        "Impossible de désactiver le dernier administrateur actif"
                );
            }
        }

        utilisateurDao.updateActif(id, false);
    }

    private utilisateur rechercherUtilisateur(Long id) {
        return utilisateurDao.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Utilisateur introuvable"
                        )
                );
    }

    private void verifierId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant utilisateur invalide"
            );
        }
    }

    private void verifierLogin(String login) {
        if (login == null || login.isBlank()) {
            throw new IllegalArgumentException(
                    "Login obligatoire"
            );
        }
    }

    private void verifierMotDePasse(String password) {
        if (password == null || password.length() < 8
                || !password.matches(".*[A-Z].*")
                || !password.matches(".*[0-9].*")
                || !password.matches(".*[^a-zA-Z0-9].*")) {
            throw new IllegalArgumentException(
                    "Le mot de passe doit contenir au moins 8 caractères, "
                            + "une majuscule, un chiffre et un caractère spécial"
            );
        }
    }
}
