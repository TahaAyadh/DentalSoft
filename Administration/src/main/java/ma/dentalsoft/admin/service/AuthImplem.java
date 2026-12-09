package ma.dentalsoft.admin.service;

import ma.dentalsoft.admin.domain.utilisateur;
import ma.dentalsoft.admin.repository.utilisateurDAO;
import ma.dentalsoft.admin.security.PasswordHasher;

public class AuthImplem implements AuthService {

    private final utilisateurDAO utilisateurDao;
    private final PasswordHasher passwordHasher;
    private final SessionService sessionService;

    public AuthImplem(
            utilisateurDAO utilisateurDao,
            PasswordHasher passwordHasher,
            SessionService sessionService
    ) {
        this.utilisateurDao = utilisateurDao;
        this.passwordHasher = passwordHasher;
        this.sessionService = sessionService;
    }

    @Override
    public utilisateur login(String login, String password) {

        // Vérifier qu'aucune session n'est active
        if (sessionService.isAuthenticated()) {
            throw new IllegalStateException(
                    "Une session est déjà active"
            );
        }

        // Valider les paramètres
        if (login == null || login.isBlank()
                || password == null || password.isEmpty()) {
            throw new SecurityException("Identifiants invalides");
        }

        // Rechercher l'utilisateur
        utilisateur user = utilisateurDao.findByLogin(login)
                .orElseThrow(() ->
                        new SecurityException("Identifiants invalides")
                );

        // Vérifier si le compte est actif
        if (!Boolean.TRUE.equals(user.getActif())) {
            throw new SecurityException("Identifiants invalides");
        }

        // Vérifier le mot de passe avec PBKDF2
        boolean valid = passwordHasher.verify(
                password,
                user.getPasswordHash()
        );

        if (!valid) {
            throw new SecurityException("Identifiants invalides");
        }

        // Ouvrir la session
        sessionService.openSession(user);

        return user;
    }

    @Override
    public void logout() {
        sessionService.closeSession();
    }

    @Override
    public boolean isAuthenticated() {
        return sessionService.isAuthenticated();
    }
}