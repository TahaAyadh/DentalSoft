
package ma.dentalsoft.admin;

import ma.dentalsoft.admin.controller.AuthController;
import ma.dentalsoft.admin.controller.UtilisateurController;
import ma.dentalsoft.admin.repository.roleDAO;
import ma.dentalsoft.admin.repository.roleJdbc;
import ma.dentalsoft.admin.repository.utilisateurDAO;
import ma.dentalsoft.admin.repository.utilisateurJdbc;
import ma.dentalsoft.admin.repository.utilisateur_roleDAO;
import ma.dentalsoft.admin.repository.utilisateur_roleJdbc;
import ma.dentalsoft.admin.security.PBKDF2_Integration;
import ma.dentalsoft.admin.security.PasswordHasher;
import ma.dentalsoft.admin.service.AuthImplem;
import ma.dentalsoft.admin.service.AuthService;
import ma.dentalsoft.admin.service.AutorisationImplem;
import ma.dentalsoft.admin.service.AutorisationService;
import ma.dentalsoft.admin.service.RoleImplem;
import ma.dentalsoft.admin.service.RoleService;
import ma.dentalsoft.admin.service.SessionImplem;
import ma.dentalsoft.admin.service.SessionService;
import ma.dentalsoft.admin.service.UtilisateurService;
import ma.dentalsoft.admin.service.UtilisateurImplem;
import ma.dentalsoft.admin.views.Login;

import javax.swing.SwingUtilities;
import javax.swing.JOptionPane;
import javax.swing.UIManager;

public class AdministrationApp {

    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
            );
        } catch (Exception e) {
            System.err.println(
                    "Apparence système indisponible : " + e.getMessage()
            );
        }

        SwingUtilities.invokeLater(() -> {

            try {
                utilisateurDAO utilisateurDao = new utilisateurJdbc();
                roleDAO roleDao = new roleJdbc();
                utilisateur_roleDAO utilisateurRoleDao =
                        new utilisateur_roleJdbc();

                PasswordHasher passwordHasher =
                        PBKDF2_Integration.fromEnvironment();

                SessionService sessionService = new SessionImplem();

                AuthService authService = new AuthImplem(
                        utilisateurDao,
                        passwordHasher,
                        sessionService
                );

                AutorisationService autorisationService =
                        new AutorisationImplem(
                                sessionService,
                                utilisateurRoleDao
                        );

                UtilisateurService utilisateurService =
                        new UtilisateurImplem(
                                utilisateurDao,
                                utilisateurRoleDao,
                                passwordHasher,
                                autorisationService
                        );

                RoleService roleService = new RoleImplem(
                        roleDao,
                        utilisateurDao,
                        utilisateurRoleDao,
                        autorisationService
                );

                AuthController authController =
                        new AuthController(authService);

                UtilisateurController utilisateurController =
                        new UtilisateurController(utilisateurService);

                Login login = new Login(
                        authController,
                        utilisateurController
                );

                login.setVisible(true);

            } catch (RuntimeException e) {
                JOptionPane.showMessageDialog(
                        null,
                        "Impossible de démarrer DentalSoft Administration.",
                        "Erreur de démarrage",
                        JOptionPane.ERROR_MESSAGE
                );

                e.printStackTrace();
            }
        });
    }
}
