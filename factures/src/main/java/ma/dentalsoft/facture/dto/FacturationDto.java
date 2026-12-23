package ma.dentalsoft.facture.dto;

import java.math.BigDecimal;
import java.util.List;

public final class FacturationDto {
    private FacturationDto() {
    }

    public record NouvelleFacture(long consultationId, BigDecimal total) {}
    public record NouveauPaiement(long factureId, BigDecimal montant, String mode) {}
    public record NouvelleCharge(String titre, String description, BigDecimal montant) {}

    public record FactureLigne(long id, long consultationId, String numero, String date, BigDecimal total,
                               String statut, String motif) {}
    public record PaiementLigne(long id, String reference, String date, BigDecimal montant, String mode) {}
    public record ChargeLigne(long id, String titre, String description, BigDecimal montant, String date) {}
    public record Encaissement(BigDecimal paye, BigDecimal reste, List<PaiementLigne> historique) {}
}
