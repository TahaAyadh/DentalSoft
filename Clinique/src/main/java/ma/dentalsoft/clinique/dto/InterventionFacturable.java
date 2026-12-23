package ma.dentalsoft.clinique.dto;

import java.math.BigDecimal;

public record InterventionFacturable(
        long interventionId,
        long acteId,
        String libelle,
        int quantite,
        BigDecimal prixUnitaire
) {
    public BigDecimal montant() {
        return prixUnitaire.multiply(BigDecimal.valueOf(quantite));
    }
}
