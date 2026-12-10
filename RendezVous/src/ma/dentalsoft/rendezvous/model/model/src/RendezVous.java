import java.time.LocalDateTime;

public class RendezVous {

    private long id;
    private long dossierId;
    private long medecinId;
    private LocalDateTime debut;
    private LocalDateTime fin;
    private String motif;
    private String statut;
    private LocalDateTime arriveeAt;

    public RendezVous(long dossierId, long medecinId,
                      LocalDateTime debut, LocalDateTime fin,
                      String motif, String statut) {
        this.dossierId = dossierId;
        this.medecinId = medecinId;
        this.debut = debut;
        this.fin = fin;
        this.motif = motif;
        this.statut = statut;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getDossierId() {
        return dossierId;
    }

    public void setDossierId(long dossierId) {
        this.dossierId = dossierId;
    }

    public long getMedecinId() {
        return medecinId;
    }

    public void setMedecinId(long medecinId) {
        this.medecinId = medecinId;
    }

    public LocalDateTime getDebut() {
        return debut;
    }

    public void setDebut(LocalDateTime debut) {
        this.debut = debut;
    }

    public LocalDateTime getFin() {
        return fin;
    }

    public void setFin(LocalDateTime fin) {
        this.fin = fin;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public LocalDateTime getArriveeAt() {
        return arriveeAt;
    }

    public void setArriveeAt(LocalDateTime arriveeAt) {
        this.arriveeAt = arriveeAt;
    }
}
