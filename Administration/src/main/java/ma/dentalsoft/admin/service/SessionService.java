package ma.dentalsoft.admin.service;
import ma.dentalsoft.admin.domain.utilisateur;
public interface SessionService {
    void openSession(utilisateur utilisateur);
    void closeSession();
    boolean isAuthenticated();
    Long getCurrentUserId();
}
