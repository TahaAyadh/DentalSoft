
package ma.dentalsoft.admin.service;

import ma.dentalsoft.admin.repository.utilisateur_roleDAO;
import ma.dentalsoft.admin.repository.utilisateurDAO;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Objects;

public class AutorisationImplem implements AutorisationService {

    private final SessionService sessionService;
    private final utilisateur_roleDAO utilisateurRoleDAO;
    private final utilisateurDAO utilisateurDao;

    // Matrice des permissions (à valider avec les règles métier)
    private static final Map<String, Set<String>> PERMISSIONS = Map.of(
            "ADMIN", Set.of(
                    "UTILISATEUR_LIRE",
                    "UTILISATEUR_CREER",
                    "UTILISATEUR_MODIFIER",
                    "UTILISATEUR_DESACTIVER",
                    "ROLE_GERER",
                    "CABINET_GERER"
            ),

            "MEDECIN", Set.of(
                    "DOSSIER_LIRE",
                    "DOSSIER_MODIFIER",
                    "RENDEZ_VOUS_LIRE",
                    "RENDEZ_VOUS_GERER"
            ),

            "SECRETAIRE", Set.of(
                    "RENDEZ_VOUS_LIRE",
                    "RENDEZ_VOUS_GERER",
                    "PATIENT_LIRE"
            )
    );


    public AutorisationImplem(
            SessionService sessionService,
            utilisateur_roleDAO utilisateurRoleDAO,
            utilisateurDAO utilisateurDao
    ) {
        this.sessionService = Objects.requireNonNull(sessionService);
        this.utilisateurRoleDAO = Objects.requireNonNull(utilisateurRoleDAO);
        this.utilisateurDao = Objects.requireNonNull(utilisateurDao);
    }


    @Override
    public boolean hasRole(String roleCode) {

        return roleCode != null && !roleCode.isBlank()
                && rolesActifs().contains(roleCode);
    }

    // =====================================
    // VERIFIER SI L'UTILISATEUR A UNE PERMISSION
    // =====================================

    @Override
    public boolean hasPermission(String permission) {

        if (permission == null || permission.isBlank()) {
            return false;
        }

        for (String role : rolesActifs()) {

            Set<String> autorisations =
                    PERMISSIONS.getOrDefault(role, Set.of());

            if (autorisations.contains(permission)) {
                return true;
            }
        }

        return false;
    }

    private List<String> rolesActifs() {
        if (!sessionService.isAuthenticated()) {
            return List.of();
        }
        Long userId = sessionService.getCurrentUserId();
        return utilisateurDao.findById(userId)
                .filter(user -> Boolean.TRUE.equals(user.getActif()))
                .map(user -> utilisateurRoleDAO.findRolesByUtilisateurId(userId))
                .orElseGet(List::of);
    }


    @Override
    public void requirePermission(String permission) {

        if (!hasPermission(permission)) {
            throw new SecurityException(
                    "Accès non autorisé : permission insuffisante"
            );
        }
    }
}
