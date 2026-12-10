import ma.dentalsoft.rendezvous.model.RendezVous;

import java.util.ArrayList;
import java.util.List;

public class RendezVousDAO {

    private final List<RendezVous> rendezVousList = new ArrayList<>();

    private long prochainId = 1;

    // Ajouter un rendez-vous
    public void ajouter(RendezVous rdv) {
        rdv.setId(prochainId++);
        rendezVousList.add(rdv);
    }

    // Récupérer tous les rendez-vous
    public List<RendezVous> afficherTous() {
        return new ArrayList<>(rendezVousList);
    }

    // Rechercher un rendez-vous par son ID
    public RendezVous rechercherParId(long id) {
        for (RendezVous rdv : rendezVousList) {
            if (rdv.getId() == id) {
                return rdv;
            }
        }
        return null;
    }

    // Modifier un rendez-vous
    public boolean modifier(RendezVous nouveauRdv) {

        RendezVous ancienRdv = rechercherParId(nouveauRdv.getId());

        if (ancienRdv == null) {
            return false;
        }

        ancienRdv.setDossierId(nouveauRdv.getDossierId());
        ancienRdv.setMedecinId(nouveauRdv.getMedecinId());
        ancienRdv.setDebut(nouveauRdv.getDebut());
        ancienRdv.setFin(nouveauRdv.getFin());
        ancienRdv.setMotif(nouveauRdv.getMotif());
        ancienRdv.setStatut(nouveauRdv.getStatut());
        ancienRdv.setArriveeAt(nouveauRdv.getArriveeAt());

        return true;
    }

    // Rechercher les rendez-vous d'un médecin
    public List<RendezVous> rechercherParMedecin(long medecinId) {

        List<RendezVous> resultat = new ArrayList<>();

        for (RendezVous rdv : rendezVousList) {
            if (rdv.getMedecinId() == medecinId) {
                resultat.add(rdv);
            }
        }

        return resultat;
    }

    // Rechercher les rendez-vous d'un dossier médical
    public List<RendezVous> rechercherParDossier(long dossierId) {

        List<RendezVous> resultat = new ArrayList<>();

        for (RendezVous rdv : rendezVousList) {
            if (rdv.getDossierId() == dossierId) {
                resultat.add(rdv);
            }
        }

        return resultat;
    }
}
