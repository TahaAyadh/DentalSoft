import ma.dentalsoft.rendezvous.dao.IndisponibiliteDAO;
import ma.dentalsoft.rendezvous.dao.RendezVousDAO;

import ma.dentalsoft.rendezvous.model.Indisponibilite;
import ma.dentalsoft.rendezvous.model.RendezVous;

import java.time.LocalDateTime;
import java.util.List;

public class IndisponibiliteService {

    private static final String STATUT_ANNULE = "ANNULE";

    private final IndisponibiliteDAO indisponibiliteDAO;
    private final RendezVousDAO rendezVousDAO;

    public IndisponibiliteService(
            IndisponibiliteDAO indisponibiliteDAO,
            RendezVousDAO rendezVousDAO) {

        this.indisponibiliteDAO = indisponibiliteDAO;
        this.rendezVousDAO = rendezVousDAO;
    }

    // Vérifier les informations
    private void verifierDonnees(Indisponibilite i) {

        if (i == null) {
            throw new IllegalArgumentException(
                    "L'indisponibilité est obligatoire.");
        }

        if (i.getMedecinId() <= 0) {
            throw new IllegalArgumentException(
                    "Le médecin est obligatoire.");
        }

        if (i.getDebut() == null || i.getFin() == null
                || !i.getFin().isAfter(i.getDebut())) {

            throw new IllegalArgumentException(
                    "Les dates d'indisponibilité sont invalides.");
        }
    }

    // Vérifier le chevauchement entre deux périodes
    private boolean chevauchement(
            LocalDateTime debut1,
            LocalDateTime fin1,
            LocalDateTime debut2,
            LocalDateTime fin2) {

        return debut1.isBefore(fin2)
                && fin1.isAfter(debut2);
    }

    // Vérifier les conflits avec les rendez-vous
    private void verifierConflits(Indisponibilite indisponibilite) {

        // Vérifier les rendez-vous du médecin
        List<RendezVous> rendezVous =
                rendezVousDAO.rechercherParMedecin(
                        indisponibilite.getMedecinId());

        for (RendezVous rdv : rendezVous) {

            if (STATUT_ANNULE.equalsIgnoreCase(rdv.getStatut())) {
                continue;
            }

            if (chevauchement(
                    indisponibilite.getDebut(),
                    indisponibilite.getFin(),
                    rdv.getDebut(),
                    rdv.getFin())) {

                throw new IllegalArgumentException(
                        "Un rendez-vous existe déjà pendant "
                                + "cette période.");
            }
        }

        // Vérifier les autres indisponibilités
        List<Indisponibilite> autres =
                indisponibiliteDAO.rechercherParMedecin(
                        indisponibilite.getMedecinId());

        for (Indisponibilite autre : autres) {

            // Ignorer l'indisponibilité en cours de modification
            if (autre.getId() == indisponibilite.getId()) {
                continue;
            }

            if (chevauchement(
                    indisponibilite.getDebut(),
                    indisponibilite.getFin(),
                    autre.getDebut(),
                    autre.getFin())) {

                throw new IllegalArgumentException(
                        "Une autre indisponibilité existe "
                                + "déjà pendant cette période.");
            }
        }
    }

    // Ajouter une indisponibilité
    public void ajouter(Indisponibilite i) {

        verifierDonnees(i);

        verifierConflits(i);

        indisponibiliteDAO.ajouter(i);
    }

    // Modifier une indisponibilité
    public void modifier(Indisponibilite i) {

        verifierDonnees(i);

        if (indisponibiliteDAO.rechercherParId(i.getId()) == null) {
            throw new IllegalArgumentException(
                    "Indisponibilité introuvable.");
        }

        verifierConflits(i);

        indisponibiliteDAO.modifier(i);
    }

    // Supprimer une indisponibilité
    public void supprimer(long id) {

        if (!indisponibiliteDAO.supprimer(id)) {
            throw new IllegalArgumentException(
                    "Indisponibilité introuvable.");
        }
    }

    // Afficher toutes les indisponibilités
    public List<Indisponibilite> afficherTous() {
        return indisponibiliteDAO.afficherTous();
    }

    // Rechercher par ID
    public Indisponibilite rechercherParId(long id) {
        return indisponibiliteDAO.rechercherParId(id);
    }

    // Rechercher par médecin
    public List<Indisponibilite> rechercherParMedecin(long medecinId) {
        return indisponibiliteDAO.rechercherParMedecin(medecinId);
    }
}
