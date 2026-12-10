
package ma.dentalsoft.admin.repository;

import java.util.List;

public interface utilisateur_roleDAO {

    List<String> findRolesByUtilisateurId(Long utilisateurId);

    void attribuerRole(Long utilisateurId, String roleCode);

    void retirerRole(Long utilisateurId, String roleCode);

    boolean possedeRole(Long utilisateurId, String roleCode);
}
