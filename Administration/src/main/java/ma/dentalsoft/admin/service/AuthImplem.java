package ma.dentalsoft.admin.service;

import ma.dentalsoft.admin.domain.utilisateur;
import ma.dentalsoft.admin.repository.utilisateurDAO;
import ma.dentalsoft.admin.security.PasswordHasher;

import java.util.Objects;

public class AuthImplem implements AuthService {

    private final utilisateurDAO utilisateurDao;
    private final PasswordHasher passwordHasher;
    private final SessionService sessionService;

    // Injection des dépendances
    public AuthImplem(
            utilisateurDAO utilisateurDao,
            PasswordHasher passwordHasher,
            SessionService sessionService
    ) {
        this.utilisateurDao = Objects.requireNonNull(utilisateurDao);
        this.passwordHasher = Objects.requireNonNull(passwordHasher);
        this.sessionService = Objects.requireNonNull(sessionService);
    }

    @Override
    public utilisateur login(String login, String password) {

        // 1. Vérifier si une session est déjà active
        if (sessionService.isAuthenticated()) {
            throw new IllegalStateException(
                    "Une session est déjà active"
            );
        }

        // 2. Vérifier les paramètres reçus
        if (login == null || login.isBlank()
                || password == null || password.isEmpty()) {

            throw new SecurityException(
                    "Identifiants invalides"
            );
        }

        // 3. Rechercher l'utilisateur dans le DAO
        utilisateur user = utilisateurDao.findByLogin(login)
                .orElseThrow(() ->
                        new SecurityException("Identifiants invalides")
                );

        // 4. Vérifier que le compte est actif
        if (!Boolean.TRUE.equals(user.getActif())) {
            throw new SecurityException(
                    "Identifiants invalides"
            );
        }

        // 5. Vérifier le mot de passe avec PBKDF2
        boolean valid = passwordHasher.verify(
                password,
                user.getPasswordHash()
        );

        if (!valid) {
            throw new SecurityException(
                    "Identifiants invalides"
            );
        }

        // 6. Créer la session
        sessionService.openSession(user);

        // 7. Retourner l'utilisateur authentifié
        return user;
    }

    @Override
    public void logout() {
        // Fermer et invalider la session
        sessionService.closeSession();
    }


    @Override
    public boolean isAuthenticated() {
        return sessionService.isAuthenticated();
    }
}