package ma.dentalsoft.facture.service;



import ma.dentalsoft.facture.dao.FactureDAO;
import ma.dentalsoft.facture.repository.FactureRepository;
import ma.dentalsoft.facture.domain.Montant;
import ma.dentalsoft.facture.dto.FacturationDto.FactureLigne;

import java.math.BigDecimal;
import java.util.List;

public class FactureService implements FactureOperations {

    private final FactureRepository factureDAO;

    public FactureService() {
        this(new FactureDAO());
    }

    public FactureService(FactureRepository factureDAO) {
        this.factureDAO = factureDAO;
    }

    @Override
    public List<FactureLigne> listerFactures() {
        return factureDAO.lister().stream()
                .map(ligne -> new FactureLigne(ligne.getId(), ligne.getConsultationId(), ligne.getNumero(),
                        ligne.getDateFacture().toString(),
                        ligne.getTotal(), ligne.getStatut(), ligne.getMotifAnnulation()))
                .toList();
    }

    // Ajouter une facture
    public boolean ajouterFacture(long consultationId, BigDecimal total) {

        if (consultationId <= 0) {
            throw new IllegalArgumentException(
                    "ID consultation invalide"
            );
        }

        return factureDAO.ajouter(consultationId, Montant.verifier(total));
    }

    // Afficher toutes les factures
    public List<String[]> afficherFactures() {
        return factureDAO.afficherToutes();
    }

    // Rechercher une facture
    public String[] rechercherFacture(long id) {

        verifierId(id);

        return factureDAO.rechercher(id);
    }

    // Supprimer une facture brouillon
    public boolean supprimerFacture(long id) {

        verifierId(id);

        return factureDAO.supprimer(id);
    }
    public boolean modifierFacture(long id, BigDecimal total) {
        verifierId(id);
        return factureDAO.modifier(id, Montant.verifier(total));
    }

    public boolean validerFacture(long id) {
        verifierId(id);
        return factureDAO.valider(id);
    }

    public boolean annulerFacture(long id, String motif) {
        verifierId(id);
        if (motif == null || motif.isBlank() || motif.trim().length() > 255) {
            throw new IllegalArgumentException("Saisissez un motif de 1 à 255 caractères.");
        }
        return factureDAO.annuler(id, motif.trim());
    }

    private void verifierId(long id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID facture invalide");
        }
    }
}

