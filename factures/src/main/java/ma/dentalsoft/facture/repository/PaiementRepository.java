package ma.dentalsoft.facture.repository;

import ma.dentalsoft.facture.model.Paiement;

import java.math.BigDecimal;
import java.util.List;

public interface PaiementRepository {
    boolean ajouter(long factureId, long auteurId, BigDecimal montant, String mode);
    List<String[]> afficher(long factureId);
    List<Paiement> lister(long factureId);
    BigDecimal totalPaye(long factureId);
}
