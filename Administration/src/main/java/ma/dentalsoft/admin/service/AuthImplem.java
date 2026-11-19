
package ma.dentalsoft.admin.service;
import ma.dentalsoft.admin.domain.utilisateur;
import ma.dentalsoft.admin.repository.utilisateurDAO;
import ma.dentalsoft.admin.security.PasswordHasher;

import java.util.Objects;

public class AuthImplem implements AuthService {

    private final utilisateurDAO utilisateurDao;
    private final PasswordHasher passwordHasher;
    private final SessionService sessionService;

    public AuthImplem(
            utilisateurDAO utilisateurDao,
            PasswordHasher passwordHasher,
            SessionService sessionService) {
        this.utilisateurDao = Objects.requireNonNull(utilisateurDao);
        this.passwordHasher = Objects.requireNonNull(passwordHasher);
        this.sessionService = Objects.requireNonNull(sessionService);
    }

    @Override
    public utilisateur login(String login, String password) {

        if (login == null || login.isBlank() || password == null || password.isEmpty()) {
            throw new SecurityException("Identifiants invalides");
        }

        utilisateur user = utilisateurDao.findByLogin(login).orElseThrow(() -> new SecurityException("Identifiants invalides"));

        if (!Boolean.TRUE.equals(user.getActif())) {
            throw new SecurityException("Identifiants invalides");
        }

        boolean valid = passwordHasher.verify(
                password,
                user.getPasswordHash()
        );

        if (!valid) {
            throw new SecurityException("Identifiants invalides");
        }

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
