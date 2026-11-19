package ma.dentalsoft.facture.admin.repository;
import ma.dentalsoft.facture.admin.domain.role;
import java.util.List;
import java.util.Optional;

public interface roleDAO {
    Optional<role> findByCode(String code);
    List<role> findAll();
}
