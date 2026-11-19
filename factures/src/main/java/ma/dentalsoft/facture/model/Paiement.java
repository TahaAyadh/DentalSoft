package ma.dentalsoft.facture.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Paiement {

    private long id;
    private long factureId;
    private long auteurId;
    private String reference;
    private LocalDateTime datePaiement;
    private BigDecimal montant;
    private String mode;

    // Constructeur vide
    public Paiement() {
    }

    // Constructeur avec paramètres
    public Paiement(long id, long factureId, long auteurId,
                    String reference, LocalDateTime datePaiement,
                    BigDecimal montant, String mode) {

        this.id = id;
        this.factureId = factureId;
        this.auteurId = auteurId;
        this.reference = reference;
        this.datePaiement = datePaiement;
        this.montant = montant;
        this.mode = mode;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getFactureId() {
        return factureId;
    }

    public void setFactureId(long factureId) {
        this.factureId = factureId;
    }

    public long getAuteurId() {
        return auteurId;
    }

    public void setAuteurId(long auteurId) {
        this.auteurId = auteurId;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public LocalDateTime getDatePaiement() {
        return datePaiement;
    }

    public void setDatePaiement(LocalDateTime datePaiement) {
        this.datePaiement = datePaiement;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    @Override
    public String toString() {
        return "Paiement{" +
                "id=" + id +
                ", reference='" + reference + '\'' +
                ", montant=" + montant +
                ", mode='" + mode + '\'' +
                '}';
    }
}

