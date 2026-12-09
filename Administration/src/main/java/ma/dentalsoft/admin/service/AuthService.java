package ma.dentalsoft.admin.service;

import ma.dentalsoft.admin.domain.utilisateur;

public interface AuthService {

    utilisateur login(String login, String password);

    void logout();

    boolean isAuthenticated();
}