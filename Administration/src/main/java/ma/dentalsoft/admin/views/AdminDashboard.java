
package ma.dentalsoft.admin.views;

import ma.dentalsoft.admin.config.ConnexionDB;
import ma.dentalsoft.admin.controller.AuthController;
import ma.dentalsoft.admin.controller.UtilisateurController;

import javax.swing.*;
import java.awt.*;
import java.util.Objects;

public class AdminDashboard extends JFrame {

    private final AuthController authController;
    private final UtilisateurController utilisateurController;

    public AdminDashboard(
            AuthController authController,
            UtilisateurController utilisateurController
    ) {
        this.authController = Objects.requireNonNull(authController);
        this.utilisateurController = Objects.requireNonNull(utilisateurController);

        setTitle(ConnexionDB.isLocalTestEnabled()
                ? "DentalSoft - Administration (test local)" : "DentalSoft - Administration");
        setSize(1100, 650);
        setMinimumSize(new Dimension(900, 500));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JLabel title = new JLabel("Espace Administration");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));

        JButton logoutButton = new JButton("Déconnexion");

        JPanel header = new JPanel(new BorderLayout(10, 10));
        header.setBorder(
                BorderFactory.createEmptyBorder(15, 20, 5, 20)
        );

        header.add(title, BorderLayout.WEST);
        header.add(logoutButton, BorderLayout.EAST);

        panel.add(header, BorderLayout.NORTH);
        UtilisateursPanel utilisateurs = new UtilisateursPanel(this.utilisateurController);
        panel.add(utilisateurs, BorderLayout.CENTER);
        utilisateurs.addPropertyChangeListener("busy",
                event -> logoutButton.setEnabled(!Boolean.TRUE.equals(event.getNewValue())));
        logoutButton.setEnabled(false);

        add(panel);

        logoutButton.addActionListener(e -> deconnecter());
    }

    private void deconnecter() {
        authController.deconnecter();

        Login loginFrame = new Login(
                authController,
                utilisateurController
        );

        loginFrame.setVisible(true);
        dispose();
    }
}
