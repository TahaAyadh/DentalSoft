import ma.dentalsoft.rendezvous.model.Indisponibilite;

import java.util.ArrayList;
import java.util.List;

public class IndisponibiliteDAO {

    private final List<Indisponibilite> indisponibilites =
            new ArrayList<>();

    private long prochainId = 1;

    // Ajouter une indisponibilité
    public void ajouter(Indisponibilite indisponibilite) {
        indisponibilite.setId(prochainId++);
        indisponibilites.add(indisponibilite);
    }

    // Afficher toutes les indisponibilités
    public List<Indisponibilite> afficherTous() {
        return new ArrayList<>(indisponibilites);
    }

    // Rechercher par ID
    public Indisponibilite rechercherParId(long id) {

        for (Indisponibilite i : indisponibilites) {
            if (i.getId() == id) {
                return i;
            }
        }

        return null;
    }

    // Modifier une indisponibilité
    public boolean modifier(Indisponibilite nouvelle) {

        Indisponibilite ancienne =
                rechercherParId(nouvelle.getId());

        if (ancienne == null) {
            return false;
        }

        ancienne.setMedecinId(nouvelle.getMedecinId());
        ancienne.setDebut(nouvelle.getDebut());
        ancienne.setFin(nouvelle.getFin());
        ancienne.setMotif(nouvelle.getMotif());

        return true;
    }

    // Supprimer une indisponibilité
    public boolean supprimer(long id) {
        return indisponibilites.removeIf(
                i -> i.getId() == id
        );
    }

    // Rechercher les indisponibilités d'un médecin
    public List<Indisponibilite> rechercherParMedecin(
            long medecinId) {

        List<Indisponibilite> resultat = new ArrayList<>();

        for (Indisponibilite i : indisponibilites) {
            if (i.getMedecinId() == medecinId) {
                resultat.add(i);
            }
        }

        return resultat;
    }
}
