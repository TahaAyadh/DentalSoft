package ma.dentalsoft.facture;

import ma.dentalsoft.facture.config.ApplicationContext;
import ma.dentalsoft.facture.view.FacturationView;

import javax.swing.SwingUtilities;

public final class FacturationApplication {
    private FacturationApplication() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FacturationView(new ApplicationContext().facturation(1L)).ouvrir());
    }
}
