package ma.dentalsoft.facture.repository;

import ma.dentalsoft.facture.model.Facture;

import java.math.BigDecimal;
import java.util.List;

public interface FactureRepository {
    boolean ajouter(long consultationId, BigDecimal total);
    List<String[]> afficherToutes();
    List<Facture> lister();
    String[] rechercher(long id);
    boolean modifier(long id, BigDecimal total);
    boolean valider(long id);
    boolean annuler(long id, String motif);
    boolean supprimer(long id);
}
