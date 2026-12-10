
package ma.dentalsoft.admin.views;

import ma.dentalsoft.admin.config.ConnexionDB;
import ma.dentalsoft.admin.controller.AuthController;
import ma.dentalsoft.admin.controller.UtilisateurController;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.ExecutionException;

public class Login extends JFrame {

    private final AuthController authController;
    private final UtilisateurController utilisateurController;

    private final JTextField loginField;
    private final JPasswordField passwordField;
    private final JButton loginButton;

    public Login(
            AuthController authController,
            UtilisateurController utilisateurController
    ) {
        this.authController = Objects.requireNonNull(authController);
        this.utilisateurController =
                Objects.requireNonNull(utilisateurController);

        setTitle(ConnexionDB.isLocalTestEnabled()
                ? "DentalSoft - Connexion (test local)" : "DentalSoft - Connexion");
        setSize(440, 340);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 40, 25, 40)
        );

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.gridx = 0;
        gbc.weightx = 1;

        JLabel titleLabel = new JLabel(
                "DentalSoft",
                SwingConstants.CENTER
        );
        titleLabel.setFont(
                new Font("SansSerif", Font.BOLD, 26)
        );

        JLabel subtitleLabel = new JLabel(
                "Connexion à votre espace",
                SwingConstants.CENTER
        );

        loginField = new JTextField(20);
        passwordField = new JPasswordField(20);
        loginButton = new JButton("Se connecter");

        gbc.gridy = 0;
        mainPanel.add(titleLabel, gbc);

        gbc.gridy = 1;
        mainPanel.add(subtitleLabel, gbc);

        gbc.gridy = 2;
        mainPanel.add(new JLabel("Identifiant"), gbc);

        gbc.gridy = 3;
        mainPanel.add(loginField, gbc);

        gbc.gridy = 4;
        mainPanel.add(new JLabel("Mot de passe"), gbc);

        gbc.gridy = 5;
        mainPanel.add(passwordField, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(20, 0, 0, 0);
        mainPanel.add(loginButton, gbc);

        add(mainPanel);

        loginButton.addActionListener(e -> connecter());
        getRootPane().setDefaultButton(loginButton);
    }

    private void connecter() {
        String login = loginField.getText().trim();
        char[] password = passwordField.getPassword();

        loginButton.setEnabled(false);
        passwordField.setText("");
        loginField.setEnabled(false);
        passwordField.setEnabled(false);

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {
                try {
                    return authController.connecter(login, password);
                } finally {
                    Arrays.fill(password, '\0');
                }
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        new AdminDashboard(authController, utilisateurController).setVisible(true);
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(Login.this,
                                "Identifiants invalides ou accès à l’administration refusé.",
                                "Connexion refusée", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    afficherErreurConnexion(e);
                } catch (ExecutionException e) {
                    afficherErreurConnexion(e.getCause());
                } catch (RuntimeException e) {
                    afficherErreurConnexion(e);
                } finally {
                    loginField.setEnabled(true);
                    passwordField.setEnabled(true);
                    loginButton.setEnabled(true);
                }
            }
        }.execute();
    }

    private void afficherErreurConnexion(Throwable e) {
        authController.deconnecter();
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Impossible de terminer la connexion.",
                "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
