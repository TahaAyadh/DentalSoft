package ma.dentalsoft.facture.repository;

import java.sql.SQLException;

public final class PersistenceException extends RuntimeException {
    public PersistenceException(SQLException cause) {
        super("Impossible d'accéder aux données de facturation. Vérifiez la configuration et le schéma.", cause);
    }
}
