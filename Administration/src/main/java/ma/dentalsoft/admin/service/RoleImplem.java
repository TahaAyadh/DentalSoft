
package ma.dentalsoft.admin.service;

import ma.dentalsoft.admin.domain.role;
import ma.dentalsoft.admin.domain.utilisateur;
import ma.dentalsoft.admin.repository.roleDAO;
import ma.dentalsoft.admin.repository.utilisateurDAO;
import ma.dentalsoft.admin.repository.utilisateur_roleDAO;

import java.util.List;
import java.util.Objects;

public class RoleImplem implements RoleService {

    private final roleDAO roleDao;
    private final utilisateurDAO utilisateurDao;
    private final utilisateur_roleDAO utilisateurRoleDao;
    private final AutorisationService autorisationService;

    public RoleImplem(
            roleDAO roleDao,
            utilisateurDAO utilisateurDao,
            utilisateur_roleDAO utilisateurRoleDao,
            AutorisationService autorisationService
    ) {
        this.roleDao = Objects.requireNonNull(roleDao);
        this.utilisateurDao = Objects.requireNonNull(utilisateurDao);
        this.utilisateurRoleDao = Objects.requireNonNull(utilisateurRoleDao);
        this.autorisationService = Objects.requireNonNull(autorisationService);
    }

    @Override
    public List<role> listerRoles() {

        autorisationService.requirePermission("ROLE_GERER");

        return roleDao.findAll();
    }

    @Override
    public List<String> trouverRolesUtilisateur(Long utilisateurId) {

        autorisationService.requirePermission("ROLE_GERER");

        verifierUtilisateurId(utilisateurId);
        rechercherUtilisateur(utilisateurId);

        return utilisateurRoleDao.findRolesByUtilisateurId(utilisateurId);
    }

    @Override
    public void attribuerRole(Long utilisateurId, String roleCode) {

        autorisationService.requirePermission("ROLE_GERER");

        verifierUtilisateurId(utilisateurId);
        verifierRoleCode(roleCode);

        rechercherUtilisateur(utilisateurId);
        verifierExistenceRole(roleCode);

        if (utilisateurRoleDao.possedeRole(utilisateurId, roleCode)) {
            throw new IllegalStateException(
                    "L'utilisateur possède déjà ce rôle"
            );
        }

        utilisateurRoleDao.attribuerRole(utilisateurId, roleCode);
    }

    @Override
    public void retirerRole(Long utilisateurId, String roleCode) {

        autorisationService.requirePermission("ROLE_GERER");

        verifierUtilisateurId(utilisateurId);
        verifierRoleCode(roleCode);

        rechercherUtilisateur(utilisateurId);
        verifierExistenceRole(roleCode);

        if (!utilisateurRoleDao.possedeRole(utilisateurId, roleCode)) {
            throw new IllegalStateException(
                    "L'utilisateur ne possède pas ce rôle"
            );
        }

        if ("ADMIN".equals(roleCode)) {
            verifierDernierAdministrateur(utilisateurId);
        }

        utilisateurRoleDao.retirerRole(utilisateurId, roleCode);
    }

    private utilisateur rechercherUtilisateur(Long id) {

        return utilisateurDao.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Utilisateur introuvable"
                        )
                );
    }

    private void verifierExistenceRole(String roleCode) {

        if (roleDao.findByCode(roleCode).isEmpty()) {
            throw new IllegalArgumentException(
                    "Rôle inexistant"
            );
        }
    }

    private void verifierDernierAdministrateur(Long utilisateurId) {

        utilisateur cible = rechercherUtilisateur(utilisateurId);

        if (!Boolean.TRUE.equals(cible.getActif())) {
            return;
        }

        long nombreAdminsActifs = utilisateurDao.findAll()
                .stream()
                .filter(u -> Boolean.TRUE.equals(u.getActif()))
                .filter(u ->
                        utilisateurRoleDao.possedeRole(u.getId(), "ADMIN")
                )
                .count();

        if (nombreAdminsActifs <= 1) {
            throw new SecurityException(
                    "Impossible de retirer le rôle du dernier administrateur actif"
            );
        }
    }

    private void verifierUtilisateurId(Long utilisateurId) {

        if (utilisateurId == null || utilisateurId <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant utilisateur invalide"
            );
        }
    }

    private void verifierRoleCode(String roleCode) {

        if (roleCode == null || roleCode.isBlank()) {
            throw new IllegalArgumentException(
                    "Code du rôle obligatoire"
            );
        }
    }
}
