package ma.dentalsoft.facture.service;

import ma.dentalsoft.facture.dto.FacturationDto.PaiementLigne;
import ma.dentalsoft.facture.dto.FacturationDto.Encaissement;

import java.math.BigDecimal;
import java.util.List;

public interface PaiementOperations {
    List<PaiementLigne> listerPaiements(long factureId);
    Encaissement consulterEncaissement(long factureId);
    boolean ajouterPaiement(long factureId, long auteurId, BigDecimal montant, String mode);
    List<String[]> afficherPaiements(long factureId);
    BigDecimal calculerTotalPaye(long factureId);
    BigDecimal calculerReste(long factureId);
}
