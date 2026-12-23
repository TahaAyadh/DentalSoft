package ma.dentalsoft.facture.service;


import ma.dentalsoft.facture.dao.ChargeDAO;
import ma.dentalsoft.facture.repository.ChargeRepository;
import ma.dentalsoft.facture.domain.Montant;

import ma.dentalsoft.facture.dto.FacturationDto.ChargeLigne;

import java.math.BigDecimal;
import java.util.List;

public class ChargeService implements ChargeOperations {

    private final ChargeRepository chargeDAO;

    public ChargeService() {
        this(new ChargeDAO());
    }

    public ChargeService(ChargeRepository chargeDAO) {
        this.chargeDAO = chargeDAO;
    }

    @Override
    public List<ChargeLigne> listerCharges() {
        return chargeDAO.lister().stream()
                .map(ligne -> new ChargeLigne(ligne.getId(), ligne.getTitre(), ligne.getDescription(),
                        ligne.getMontant(), ligne.getDateCharge().toString()))
                .toList();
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

        if (titre == null || titre.isBlank() || titre.trim().length() > 120) {
            throw new IllegalArgumentException(
                    "Saisissez un titre de 1 à 120 caractères."
            );
        }

        if (description != null && description.length() > 500) {
            throw new IllegalArgumentException("La description est limitée à 500 caractères.");
        }
        montant = Montant.verifier(montant);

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

