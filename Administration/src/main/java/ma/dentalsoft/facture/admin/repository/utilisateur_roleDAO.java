package ma.dentalsoft.facture.admin.repository;
import java.util.List;
public interface utilisateur_roleDAO {
    List<String> findrolesByutilisateurId(Long utilisateurId);
    void attribuerrole(Long utilisateurId, String roleCode);
    void retirerrole(Long utilisateurId, String roleCode);
    boolean possederole(Long utilisateurId, String roleCode);
}
