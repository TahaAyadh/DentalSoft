package ma.dentalsoft.admin.service;
import ma.dentalsoft.admin.repository.utilisateur_roleDAO;
public class AutorisationImplem implements AutorisationService{

    private final SessionService sessionService;
    private final utilisateur_roleDAO utilisateur_roleDAO;

    public AutorisationImplem(
            SessionService sessionService,
            utilisateur_roleDAO utilisateur_roleDAO) {
        this.sessionService = sessionService;
        this.utilisateur_roleDAO = utilisateur_roleDAO;
    }

    @Override
    public boolean hasRole(String roleCode) {
    }

    @Override
    public boolean hasPermission(String permission) {
    }

    @Override
    public void requirePermission(String permission) {
        if (!hasPermission(permission)) {
            throw new SecurityException("Acces non autorise");
        }
    }
}
