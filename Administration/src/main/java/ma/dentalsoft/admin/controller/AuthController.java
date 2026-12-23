
package ma.dentalsoft.admin.controller;

import ma.dentalsoft.admin.service.AuthService;
import ma.dentalsoft.admin.service.AutorisationService;

import java.util.Objects;

public class AuthController {

    private final AuthService authService;
    private final AutorisationService autorisationService;

    public AuthController(AuthService authService, AutorisationService autorisationService) {
        this.authService = Objects.requireNonNull(authService);
        this.autorisationService = Objects.requireNonNull(autorisationService);
    }

    public boolean connecter(String login, char[] password) {
        if (login == null || login.isBlank()
                || password == null || password.length == 0) {
            return false;
        }

        try {
            authService.login(login.trim(), new String(password));
        } catch (SecurityException | IllegalArgumentException e) {
            return false;
        }

        boolean autorise = false;
        try {
            autorise = autorisationService.hasPermission("UTILISATEUR_LIRE");
            return autorise;
        } finally {
            if (!autorise) {
                authService.logout();
            }
        }
    }

    public void deconnecter() {
        authService.logout();
    }

    public boolean estConnecte() {
        return authService.isAuthenticated();
    }
}
