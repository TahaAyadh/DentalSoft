package ma.dentalsoft.facture.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Charge {

    private long id;
    private long auteurId;
    private String titre;
    private String description;
    private BigDecimal montant;
    private LocalDateTime dateCharge;

    // Constructeur vide
    public Charge() {
    }

    // Constructeur avec paramètres
    public Charge(long id, long auteurId, String titre,
                  String description, BigDecimal montant,
                  LocalDateTime dateCharge) {

        this.id = id;
        this.auteurId = auteurId;
        this.titre = titre;
        this.description = description;
        this.montant = montant;
        this.dateCharge = dateCharge;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getAuteurId() {
        return auteurId;
    }

    public void setAuteurId(long auteurId) {
        this.auteurId = auteurId;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public LocalDateTime getDateCharge() {
        return dateCharge;
    }

    public void setDateCharge(LocalDateTime dateCharge) {
        this.dateCharge = dateCharge;
    }

    @Override
    public String toString() {
        return "Charge{" +
                "id=" + id +
                ", titre='" + titre + '\'' +
                ", montant=" + montant +
                '}';
    }
}

