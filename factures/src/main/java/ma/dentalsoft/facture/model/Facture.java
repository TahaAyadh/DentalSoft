package ma.dentalsoft.facture.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Facture {

    private long id;
    private long consultationId;
    private String numero;
    private LocalDateTime dateFacture;
    private BigDecimal total;
    private String statut;
    private String motifAnnulation;

    // Constructeur vide
    public Facture() {
    }

    // Constructeur avec paramètres
    public Facture(long id, long consultationId,
                   String numero, LocalDateTime dateFacture,
                   BigDecimal total, String statut,
                   String motifAnnulation) {

        this.id = id;
        this.consultationId = consultationId;
        this.numero = numero;
        this.dateFacture = dateFacture;
        this.total = total;
        this.statut = statut;
        this.motifAnnulation = motifAnnulation;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getConsultationId() {
        return consultationId;
    }

    public void setConsultationId(long consultationId) {
        this.consultationId = consultationId;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public LocalDateTime getDateFacture() {
        return dateFacture;
    }

    public void setDateFacture(LocalDateTime dateFacture) {
        this.dateFacture = dateFacture;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public String getMotifAnnulation() {
        return motifAnnulation;
    }

    public void setMotifAnnulation(String motifAnnulation) {
        this.motifAnnulation = motifAnnulation;
    }

    @Override
    public String toString() {
        return "Facture{" +
                "id=" + id +
                ", numero='" + numero + '\'' +
                ", total=" + total +
                ", statut='" + statut + '\'' +
                '}';
    }
}
