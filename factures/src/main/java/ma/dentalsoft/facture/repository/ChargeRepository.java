package ma.dentalsoft.facture.repository;

import ma.dentalsoft.facture.model.Charge;

import java.math.BigDecimal;
import java.util.List;

public interface ChargeRepository {
    boolean ajouter(long auteurId, String titre, String description, BigDecimal montant);
    List<String[]> afficherToutes();
    List<Charge> lister();
    boolean supprimer(long id);
}
