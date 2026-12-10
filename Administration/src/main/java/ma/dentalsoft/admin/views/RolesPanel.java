package ma.dentalsoft.admin.views;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.Component;
import java.awt.GridLayout;
import java.util.List;

final class RolesPanel extends JPanel {
    private final JComboBox<String> roles;

    private RolesPanel(List<String> disponibles, List<String> attribues) {
        super(new GridLayout(0, 1, 0, 8));
        roles = new JComboBox<>(disponibles.toArray(String[]::new));
        add(new JLabel("Rôles actuels : "
                + (attribues.isEmpty() ? "aucun" : String.join(", ", attribues))));
        add(new JLabel("Rôle à attribuer ou retirer"));
        add(roles);
    }

    static String choisirRole(Component parent, String login,
                              List<String> disponibles, List<String> attribues) {
        RolesPanel panel = new RolesPanel(disponibles, attribues);
        int choix = JOptionPane.showConfirmDialog(parent, panel, "Rôles de " + login,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return choix == JOptionPane.OK_OPTION ? (String) panel.roles.getSelectedItem() : null;
    }
}
