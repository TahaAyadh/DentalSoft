
package ma.dentalsoft.admin.service;

import ma.dentalsoft.admin.domain.role;

import java.util.List;

public interface RoleService {

    List<role> listerRoles();

    List<String> trouverRolesUtilisateur(Long utilisateurId);

    void attribuerRole(Long utilisateurId, String roleCode);

    void retirerRole(Long utilisateurId, String roleCode);
}
