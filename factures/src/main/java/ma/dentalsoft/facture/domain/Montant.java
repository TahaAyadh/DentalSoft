package ma.dentalsoft.facture.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Montant {
    private static final BigDecimal MAXIMUM = new BigDecimal("9999999999.99");

    private Montant() {
    }

    public static BigDecimal verifier(BigDecimal valeur) {
        if (valeur == null || valeur.signum() <= 0 || valeur.stripTrailingZeros().scale() > 2
                || valeur.compareTo(MAXIMUM) > 0) {
            throw new IllegalArgumentException("Saisissez un montant positif, avec deux décimales au maximum.");
        }
        return valeur.setScale(2, RoundingMode.UNNECESSARY);
    }
}
