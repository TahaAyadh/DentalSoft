package ma.dentalsoft.facture.service;

import ma.dentalsoft.facture.dto.FacturationDto.FactureLigne;

import java.math.BigDecimal;
import java.util.List;

public interface FactureOperations {
    List<FactureLigne> listerFactures();
    boolean ajouterFacture(long consultationId, BigDecimal total);
    List<String[]> afficherFactures();
    String[] rechercherFacture(long id);
    boolean modifierFacture(long id, BigDecimal total);
    boolean validerFacture(long id);
    boolean annulerFacture(long id, String motif);
    boolean supprimerFacture(long id);
}
