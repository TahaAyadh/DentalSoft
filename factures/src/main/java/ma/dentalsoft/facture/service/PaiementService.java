package ma.dentalsoft.facture.service;

import ma.dentalsoft.facture.dao.PaiementDAO;
import ma.dentalsoft.facture.repository.PaiementRepository;
import ma.dentalsoft.facture.domain.Montant;
import ma.dentalsoft.facture.dao.FactureDAO;
import ma.dentalsoft.facture.repository.FactureRepository;

import ma.dentalsoft.facture.dto.FacturationDto.PaiementLigne;
import ma.dentalsoft.facture.dto.FacturationDto.Encaissement;

import java.math.BigDecimal;
import java.util.List;
import java.util.Arrays;

public class PaiementService implements PaiementOperations {

    private final PaiementRepository paiementDAO;
    private final FactureRepository factureDAO;

    public PaiementService() {
        this(new PaiementDAO(), new FactureDAO());
    }

    public PaiementService(PaiementRepository paiementDAO, FactureRepository factureDAO) {
        this.paiementDAO = paiementDAO;
        this.factureDAO = factureDAO;
    }

    @Override
    public List<PaiementLigne> listerPaiements(long factureId) {
        if (factureId <= 0) {
            throw new IllegalArgumentException("ID facture invalide");
        }
        return paiementDAO.lister(factureId).stream()
                .map(ligne -> new PaiementLigne(ligne.getId(), ligne.getReference(), ligne.getDatePaiement().toString(),
                        ligne.getMontant(), ligne.getMode()))
                .toList();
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

        montant = Montant.verifier(montant);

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
        BigDecimal total = totalFacture(factureId);
        return total.subtract(paiementDAO.totalPaye(factureId)).max(BigDecimal.ZERO);
    }

    @Override
    public Encaissement consulterEncaissement(long factureId) {
        BigDecimal total = totalFacture(factureId);
        List<PaiementLigne> historique = listerPaiements(factureId);
        BigDecimal paye = historique.stream()
                .map(PaiementLigne::montant)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new Encaissement(paye, total.subtract(paye).max(BigDecimal.ZERO), historique);
    }

    private BigDecimal totalFacture(long factureId) {
        String[] facture = factureDAO.rechercher(factureId);

        if (facture == null) {
            throw new IllegalArgumentException(
                    "Facture introuvable"
            );
        }

        return new BigDecimal(facture[2]);
    }
}

