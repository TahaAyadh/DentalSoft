
package ma.dentalsoft.admin.controller;

import ma.dentalsoft.admin.service.AuthService;

import java.util.Objects;

public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = Objects.requireNonNull(authService);
    }

    public boolean connecter(String login, char[] password) {
        if (login == null || login.isBlank()
                || password == null || password.length == 0) {
            return false;
        }

        try {
            authService.login(login.trim(), new String(password));
            return true;
        } catch (SecurityException | IllegalArgumentException e) {
            return false;
        }
    }

    public void deconnecter() {
        authService.logout();
    }

    public boolean estConnecte() {
        return authService.isAuthenticated();
    }
}
