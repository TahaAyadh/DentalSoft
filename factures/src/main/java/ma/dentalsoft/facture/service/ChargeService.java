package ma.dentalsoft.facture.service;


import ma.dentalsoft.facture.dao.ChargeDAO;

import java.math.BigDecimal;
import java.util.List;

public class ChargeService {

    private ChargeDAO chargeDAO;

    public ChargeService() {
        chargeDAO = new ChargeDAO();
    }

    // Ajouter une charge
    public boolean ajouterCharge(
            long auteurId,
            String titre,
            String description,
            BigDecimal montant) {

        if (auteurId <= 0) {
            throw new IllegalArgumentException(
                    "Auteur invalide"
            );
        }

        if (titre == null || titre.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Le titre est obligatoire"
            );
        }

        if (montant == null ||
                montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Le montant doit être positif"
            );
        }

        return chargeDAO.ajouter(
                auteurId,
                titre.trim(),
                description,
                montant
        );
    }

    // Afficher toutes les charges
    public List<String[]> afficherCharges() {
        return chargeDAO.afficherToutes();
    }

    // Supprimer une charge
    public boolean supprimerCharge(long id) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                    "ID charge invalide"
            );
        }

        return chargeDAO.supprimer(id);
    }
}

