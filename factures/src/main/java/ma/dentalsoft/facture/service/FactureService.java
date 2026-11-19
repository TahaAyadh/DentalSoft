package ma.dentalsoft.facture.service;



import ma.dentalsoft.facture.dao.FactureDAO;
import java.math.BigDecimal;
import java.util.List;

public class FactureService {

    private FactureDAO factureDAO;

    public FactureService() {
        factureDAO = new FactureDAO();
    }

    // Ajouter une facture
    public boolean ajouterFacture(long consultationId, BigDecimal total) {

        if (consultationId <= 0) {
            throw new IllegalArgumentException(
                    "ID consultation invalide"
            );
        }

        if (total == null ||
                total.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Le montant doit être supérieur à zéro"
            );
        }

        return factureDAO.ajouter(
                consultationId,
                total.doubleValue()
        );
    }

    // Afficher toutes les factures
    public List<String[]> afficherFactures() {
        return factureDAO.afficherToutes();
    }

    // Rechercher une facture
    public String[] rechercherFacture(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "ID facture invalide"
            );
        }

        return factureDAO.rechercher(id);
    }

    // Supprimer une facture brouillon
    public boolean supprimerFacture(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "ID facture invalide"
            );
        }

        return factureDAO.supprimer(id);
    }
}

