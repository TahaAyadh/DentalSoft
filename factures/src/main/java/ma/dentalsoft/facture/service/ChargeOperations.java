package ma.dentalsoft.facture.service;

import ma.dentalsoft.facture.dto.FacturationDto.ChargeLigne;

import java.math.BigDecimal;
import java.util.List;

public interface ChargeOperations {
    List<ChargeLigne> listerCharges();
    boolean ajouterCharge(long auteurId, String titre, String description, BigDecimal montant);
    List<String[]> afficherCharges();
    boolean supprimerCharge(long id);
}
