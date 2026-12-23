package ma.dentalsoft.facture.controller;

import ma.dentalsoft.facture.dto.FacturationDto.*;
import ma.dentalsoft.facture.service.ChargeOperations;
import ma.dentalsoft.facture.service.FactureOperations;
import ma.dentalsoft.facture.service.PaiementOperations;

import java.math.BigDecimal;
import java.util.List;

public final class FacturationController {
    private final FactureOperations factures;
    private final PaiementOperations paiements;
    private final ChargeOperations charges;
    private final long auteurId;

    public FacturationController(FactureOperations factures, PaiementOperations paiements,
                                 ChargeOperations charges, long auteurId) {
        this.factures = factures;
        this.paiements = paiements;
        this.charges = charges;
        if (auteurId <= 0) {
            throw new IllegalArgumentException("Identifiant de session invalide.");
        }
        this.auteurId = auteurId;
    }

    public List<FactureLigne> factures() {
        return factures.listerFactures();
    }

    public void creer(NouvelleFacture requete) {
        verifier(factures.ajouterFacture(requete.consultationId(), requete.total()), "Création impossible.");
    }

    public void modifier(long id, BigDecimal total) {
        verifier(factures.modifierFacture(id, total), "Sélectionnez une facture en brouillon.");
    }

    public void valider(long id) {
        verifier(factures.validerFacture(id), "Sélectionnez une facture en brouillon.");
    }

    public void annuler(long id, String motif) {
        verifier(factures.annulerFacture(id, motif), "Seul un brouillon peut être annulé.");
    }

    public void supprimerFacture(long id) {
        verifier(factures.supprimerFacture(id), "Seul un brouillon peut être supprimé.");
    }

    public Encaissement encaissement(FactureLigne facture) {
        return paiements.consulterEncaissement(facture.id());
    }

    public void encaisser(NouveauPaiement requete) {
        verifier(paiements.ajouterPaiement(requete.factureId(), auteurId, requete.montant(), requete.mode()),
                "Encaissement impossible.");
    }

    public List<ChargeLigne> charges() {
        return charges.listerCharges();
    }

    public void creerCharge(NouvelleCharge requete) {
        verifier(charges.ajouterCharge(auteurId, requete.titre(), requete.description(), requete.montant()),
                "Création de la charge impossible.");
    }

    public void supprimerCharge(long id) {
        verifier(charges.supprimerCharge(id), "Charge introuvable.");
    }

    private void verifier(boolean resultat, String message) {
        if (!resultat) {
            throw new IllegalArgumentException(message);
        }
    }
}
