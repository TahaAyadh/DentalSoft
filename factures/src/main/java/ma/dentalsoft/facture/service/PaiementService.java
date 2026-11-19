package ma.dentalsoft.facture.service;

import ma.dentalsoft.facture.dao.PaiementDAO;
import ma.dentalsoft.facture.dao.FactureDAO;

import java.math.BigDecimal;
import java.util.List;
import java.util.Arrays;

public class PaiementService {

    private PaiementDAO paiementDAO;
    private FactureDAO factureDAO;

    public PaiementService() {
        paiementDAO = new PaiementDAO();
        factureDAO = new FactureDAO();
    }

    // Ajouter un paiement
    public boolean ajouterPaiement(
            long factureId,
            long auteurId,
            BigDecimal montant,
            String mode) {

        if (factureId <= 0 || auteurId <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant invalide"
            );
        }

        if (montant == null ||
                montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Le montant doit être positif"
            );
        }

        List<String> modes = Arrays.asList(
                "ESPECES",
                "CARTE",
                "CHEQUE",
                "VIREMENT",
                "AUTRE"
        );

        if (mode == null || !modes.contains(mode)) {
            throw new IllegalArgumentException(
                    "Mode de paiement invalide"
            );
        }

        // Vérifier l'existence de la facture
        if (factureDAO.rechercher(factureId) == null) {
            throw new IllegalArgumentException(
                    "Facture introuvable"
            );
        }

        return paiementDAO.ajouter(
                factureId,
                auteurId,
                montant,
                mode
        );
    }

    // Afficher les paiements
    public List<String[]> afficherPaiements(long factureId) {

        if (factureId <= 0) {
            throw new IllegalArgumentException(
                    "ID facture invalide"
            );
        }

        return paiementDAO.afficher(factureId);
    }

    // Calculer le total payé
    public BigDecimal calculerTotalPaye(long factureId) {

        if (factureId <= 0) {
            throw new IllegalArgumentException(
                    "ID facture invalide"
            );
        }

        return paiementDAO.totalPaye(factureId);
    }

    // Calculer le reste à payer
    public BigDecimal calculerReste(long factureId) {

        String[] facture = factureDAO.rechercher(factureId);

        if (facture == null) {
            throw new IllegalArgumentException(
                    "Facture introuvable"
            );
        }

        BigDecimal total = new BigDecimal(facture[2]);

        BigDecimal paye =
                paiementDAO.totalPaye(factureId);

        BigDecimal reste = total.subtract(paye);

        return reste.max(BigDecimal.ZERO);
    }
}

