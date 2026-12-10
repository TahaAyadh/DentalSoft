import ma.dentalsoft.rendezvous.dao.RendezVousDAO;
import ma.dentalsoft.rendezvous.dao.IndisponibiliteDAO;
import ma.dentalsoft.rendezvous.model.RendezVous;
import ma.dentalsoft.rendezvous.model.Indisponibilite;

import java.time.LocalDateTime;
import java.util.List;

public class RendezVousService {

    private static final String STATUT_ANNULE = "ANNULE";

    private final RendezVousDAO rendezVousDAO;
    private final IndisponibiliteDAO indisponibiliteDAO;

    public RendezVousService(
            RendezVousDAO rendezVousDAO,
            IndisponibiliteDAO indisponibiliteDAO) {

        this.rendezVousDAO = rendezVousDAO;
        this.indisponibiliteDAO = indisponibiliteDAO;
    }

    // Vérifier les informations du rendez-vous
    private void verifierDonnees(RendezVous rdv) {

        if (rdv == null) {
            throw new IllegalArgumentException(
                    "Le rendez-vous est obligatoire.");
        }

        if (rdv.getDossierId() <= 0 || rdv.getMedecinId() <= 0) {
            throw new IllegalArgumentException(
                    "Le dossier et le médecin sont obligatoires.");
        }

        if (rdv.getDebut() == null || rdv.getFin() == null
                || !rdv.getFin().isAfter(rdv.getDebut())) {

            throw new IllegalArgumentException(
                    "Les dates du rendez-vous sont invalides.");
        }

        if (rdv.getStatut() == null || rdv.getStatut().isBlank()) {
            throw new IllegalArgumentException(
                    "Le statut du rendez-vous est obligatoire.");
        }
    }

    // Vérifier si deux périodes se chevauchent
    private boolean chevauchement(
            LocalDateTime debut1,
            LocalDateTime fin1,
            LocalDateTime debut2,
            LocalDateTime fin2) {

        return debut1.isBefore(fin2)
                && fin1.isAfter(debut2);
    }

    // Vérifier la disponibilité du médecin
    private void verifierDisponibilite(RendezVous nouveauRdv) {

        // Vérification des autres rendez-vous
        List<RendezVous> rendezVous =
                rendezVousDAO.rechercherParMedecin(
                        nouveauRdv.getMedecinId());

        for (RendezVous rdv : rendezVous) {

            // Ignorer le rendez-vous en cours de modification
            if (rdv.getId() == nouveauRdv.getId()) {
                continue;
            }

            // Ignorer les rendez-vous annulés
            if (STATUT_ANNULE.equalsIgnoreCase(rdv.getStatut())) {
                continue;
            }

            if (chevauchement(
                    nouveauRdv.getDebut(),
                    nouveauRdv.getFin(),
                    rdv.getDebut(),
                    rdv.getFin())) {

                throw new IllegalArgumentException(
                        "Le médecin possède déjà un rendez-vous "
                                + "pendant cette période.");
            }
        }

        // Vérification des indisponibilités
        List<Indisponibilite> indisponibilites =
                indisponibiliteDAO.rechercherParMedecin(
                        nouveauRdv.getMedecinId());

        for (Indisponibilite i : indisponibilites) {

            if (chevauchement(
                    nouveauRdv.getDebut(),
                    nouveauRdv.getFin(),
                    i.getDebut(),
                    i.getFin())) {

                throw new IllegalArgumentException(
                        "Le médecin est indisponible pendant "
                                + "cette période.");
            }
        }
    }

    // Planifier un rendez-vous
    public void ajouter(RendezVous rdv) {

        verifierDonnees(rdv);

        verifierDisponibilite(rdv);

        rendezVousDAO.ajouter(rdv);
    }

    // Modifier ou déplacer un rendez-vous
    public void modifier(RendezVous rdv) {

        verifierDonnees(rdv);

        if (rendezVousDAO.rechercherParId(rdv.getId()) == null) {
            throw new IllegalArgumentException(
                    "Rendez-vous introuvable.");
        }

        verifierDisponibilite(rdv);

        rendezVousDAO.modifier(rdv);
    }

    // Annuler un rendez-vous sans le supprimer
    public void annuler(long id) {

        RendezVous rdv = rendezVousDAO.rechercherParId(id);

        if (rdv == null) {
            throw new IllegalArgumentException(
                    "Rendez-vous introuvable.");
        }

        if (STATUT_ANNULE.equalsIgnoreCase(rdv.getStatut())) {
            throw new IllegalArgumentException(
                    "Ce rendez-vous est déjà annulé.");
        }

        rdv.setStatut(STATUT_ANNULE);
    }

    // Enregistrer l'arrivée du patient
    public void enregistrerArrivee(long id) {

        RendezVous rdv = rendezVousDAO.rechercherParId(id);

        if (rdv == null) {
            throw new IllegalArgumentException(
                    "Rendez-vous introuvable.");
        }

        if (STATUT_ANNULE.equalsIgnoreCase(rdv.getStatut())) {
            throw new IllegalArgumentException(
                    "Impossible d'enregistrer l'arrivée "
                            + "d'un rendez-vous annulé.");
        }

        if (rdv.getArriveeAt() != null) {
            throw new IllegalArgumentException(
                    "L'arrivée est déjà enregistrée.");
        }

        rdv.setArriveeAt(LocalDateTime.now());
    }

    // Consulter tous les rendez-vous
    public List<RendezVous> afficherTous() {
        return rendezVousDAO.afficherTous();
    }

    // Rechercher un rendez-vous
    public RendezVous rechercherParId(long id) {
        return rendezVousDAO.rechercherParId(id);
    }

    // Consulter les rendez-vous d'un médecin
    public List<RendezVous> rechercherParMedecin(long medecinId) {
        return rendezVousDAO.rechercherParMedecin(medecinId);
    }

    // Consulter les rendez-vous d'un dossier
    public List<RendezVous> rechercherParDossier(long dossierId) {
        return rendezVousDAO.rechercherParDossier(dossierId);
    }
}
