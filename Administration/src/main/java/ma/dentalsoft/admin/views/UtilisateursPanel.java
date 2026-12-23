
package ma.dentalsoft.admin.views;

import ma.dentalsoft.admin.controller.UtilisateurController;
import ma.dentalsoft.admin.dto.UtilisateurDTO;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public class UtilisateursPanel extends JPanel {

    private final UtilisateurController controller;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField searchField;
    private final JLabel statusLabel;

    private final JButton addButton;
    private final JButton editButton;
    private final JButton toggleButton;
    private final JButton rolesButton;
    private final JButton refreshButton;

    private List<UtilisateurDTO> utilisateurs = List.of();
    private boolean busy = false;

    public UtilisateursPanel(UtilisateurController controller) {
        this.controller = Objects.requireNonNull(controller);

        setLayout(new BorderLayout(12, 12));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Gestion des utilisateurs");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));

        searchField = new JTextField(24);
        addButton = new JButton("Ajouter");
        editButton = new JButton("Modifier");
        toggleButton = new JButton("Activer / Désactiver");
        rolesButton = new JButton("Rôles");
        refreshButton = new JButton("Actualiser");
        statusLabel = new JLabel("Chargement...");

        String[] columns = {
                "ID", "Login", "Nom", "Prénom",
                "Email", "Téléphone", "Statut"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(28);
        table.setAutoCreateRowSorter(false);

        TableRowSorter<DefaultTableModel> sorter =
                new TableRowSorter<>(tableModel);

        table.setRowSorter(sorter);

        JPanel top = new JPanel(new BorderLayout(10, 10));
        top.add(title, BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.add(searchField, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.add(addButton);
        actions.add(editButton);
        actions.add(toggleButton);
        actions.add(rolesButton);
        actions.add(refreshButton);

        toolbar.add(actions, BorderLayout.EAST);
        top.add(toolbar, BorderLayout.SOUTH);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        searchField.getDocument().addDocumentListener(
                new DocumentListener() {
                    @Override
                    public void insertUpdate(DocumentEvent e) {
                        filtrer(sorter);
                    }

                    @Override
                    public void removeUpdate(DocumentEvent e) {
                        filtrer(sorter);
                    }

                    @Override
                    public void changedUpdate(DocumentEvent e) {
                        filtrer(sorter);
                    }
                }
        );

        addButton.addActionListener(e -> ajouter());
        editButton.addActionListener(e -> modifier());
        toggleButton.addActionListener(e -> changerStatut());
        rolesButton.addActionListener(e -> gererRoles());
        refreshButton.addActionListener(e -> chargerUtilisateurs());

        table.getSelectionModel().addListSelectionListener(
                e -> actualiserBoutons()
        );

        actualiserBoutons();
        chargerUtilisateurs();
    }

    private void filtrer(TableRowSorter<DefaultTableModel> sorter) {
        String recherche = searchField.getText().trim();

        if (recherche.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(
                    RowFilter.regexFilter(
                            "(?i)" + java.util.regex.Pattern.quote(recherche)
                    )
            );
        }

        actualiserBoutons();
    }

    private void chargerUtilisateurs() {
        executer(
                controller::listerUtilisateurs,
                resultat -> {
                    utilisateurs = resultat;
                    tableModel.setRowCount(0);

                    for (UtilisateurDTO user : utilisateurs) {
                        tableModel.addRow(new Object[]{
                                user.getId(),
                                user.getLogin(),
                                user.getNom(),
                                user.getPrenom(),
                                user.getEmail(),
                                user.getTelephone(),
                                Boolean.TRUE.equals(user.getActif())
                                        ? "Actif" : "Inactif"
                        });
                    }

                    statusLabel.setText(
                            utilisateurs.size() + " utilisateur(s)"
                    );
                }
        );
    }

    private UtilisateurDTO selectionnerUtilisateur() {
        int viewRow = table.getSelectedRow();

        if (viewRow < 0) {
            return null;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);
        return utilisateurs.get(modelRow);
    }

    private void ajouter() {
        FormulaireUtilisateur formulaire =
                new FormulaireUtilisateur(null, true);

        if (!formulaire.afficher()) {
            return;
        }

        UtilisateurDTO dto = formulaire.construireDTO();
        char[] password = formulaire.motDePasse();

        String passwordValue = new String(password);
        Arrays.fill(password, '\0');

        executer(
                () -> {
                    controller.creerUtilisateur(dto, passwordValue);
                    return null;
                },
                resultat -> chargerUtilisateurs()
        );
    }

    private void modifier() {
        UtilisateurDTO selection = selectionnerUtilisateur();

        if (selection == null) {
            return;
        }

        FormulaireUtilisateur formulaire =
                new FormulaireUtilisateur(selection, false);

        if (!formulaire.afficher()) {
            return;
        }

        UtilisateurDTO dto = formulaire.construireDTO();

        executer(
                () -> {
                    controller.modifierUtilisateur(dto);
                    return null;
                },
                resultat -> chargerUtilisateurs()
        );
    }

    private void changerStatut() {
        UtilisateurDTO selection = selectionnerUtilisateur();

        if (selection == null) {
            return;
        }

        boolean actif = Boolean.TRUE.equals(selection.getActif());

        String action = actif ? "désactiver" : "activer";

        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Voulez-vous " + action + " le compte "
                        + selection.getLogin() + " ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        executer(
                () -> {
                    if (actif) {
                        controller.desactiverUtilisateur(selection.getId());
                    } else {
                        controller.activerUtilisateur(selection.getId());
                    }
                    return null;
                },
                resultat -> chargerUtilisateurs()
        );
    }

    private <T> void executer(
            java.util.concurrent.Callable<T> operation,
            Consumer<T> onSuccess
    ) {
        setBusy(true);
        statusLabel.setText("Opération en cours...");

        SwingWorker<T, Void> worker = new SwingWorker<>() {

            @Override
            protected T doInBackground() throws Exception {
                return operation.call();
            }

            @Override
            protected void done() {
                setBusy(false);

                try {
                    T resultat = get();
                    onSuccess.accept(resultat);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    afficherErreur(e);
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    afficherErreur(cause == null ? e : cause);
                } catch (RuntimeException e) {
                    afficherErreur(e);
                }
            }
        };

        worker.execute();
    }

    private void gererRoles() {
        UtilisateurDTO selection = selectionnerUtilisateur();
        if (selection == null) {
            return;
        }
        Long id = selection.getId();
        executer(() -> new RolesDisponibles(controller.listerCodesRoles(),
                controller.trouverRolesUtilisateur(id)), resultat -> {
            statusLabel.setText(utilisateurs.size() + " utilisateur(s)");
            String code = RolesPanel.choisirRole(this, selection.getLogin(),
                    resultat.disponibles(), resultat.attribues());
            if (code == null) {
                return;
            }
            boolean retirer = resultat.attribues().contains(code);
            String action = retirer ? "Retirer" : "Attribuer";
            if (JOptionPane.showConfirmDialog(this,
                    action + " le rôle " + code + " pour " + selection.getLogin() + " ?",
                    "Confirmer la modification", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }
            executer(() -> {
                if (retirer) {
                    controller.retirerRole(id, code);
                } else {
                    controller.attribuerRole(id, code);
                }
                return null;
            }, ignore -> statusLabel.setText("Rôles mis à jour pour " + selection.getLogin()));
        });
    }

    private record RolesDisponibles(List<String> disponibles, List<String> attribues) {
    }

    private void afficherErreur(Throwable e) {
        statusLabel.setText("Opération échouée");

        boolean erreurMetier = e instanceof SecurityException || e instanceof IllegalArgumentException;
        if (!erreurMetier) {
            e.printStackTrace();
        }
        JOptionPane.showMessageDialog(
                this,
                erreurMetier ? e.getMessage() : "Impossible d'effectuer l'opération.",
                "Erreur",
                JOptionPane.ERROR_MESSAGE
        );
    }

    private void setBusy(boolean value) {
        boolean previous = busy;
        busy = value;
        actualiserBoutons();
        firePropertyChange("busy", previous, value);
    }

    private void actualiserBoutons() {
        boolean selected = table.getSelectedRow() >= 0;

        addButton.setEnabled(!busy);
        editButton.setEnabled(!busy && selected);
        toggleButton.setEnabled(!busy && selected);
        rolesButton.setEnabled(!busy && selected);
        refreshButton.setEnabled(!busy);
    }

    private class FormulaireUtilisateur {

        private final UtilisateurDTO original;
        private final boolean creation;

        private final JTextField login = new JTextField(20);
        private final JTextField nom = new JTextField(20);
        private final JTextField prenom = new JTextField(20);
        private final JTextField email = new JTextField(20);
        private final JTextField telephone = new JTextField(20);
        private final JPasswordField password = new JPasswordField(20);

        FormulaireUtilisateur(UtilisateurDTO original, boolean creation) {
            this.original = original;
            this.creation = creation;

            if (original != null) {
                login.setText(original.getLogin());
                nom.setText(original.getNom());
                prenom.setText(original.getPrenom());
                email.setText(original.getEmail());
                telephone.setText(original.getTelephone());
            }
        }

        boolean afficher() {
            JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

            panel.add(new JLabel("Login"));
            panel.add(login);

            panel.add(new JLabel("Nom"));
            panel.add(nom);

            panel.add(new JLabel("Prénom"));
            panel.add(prenom);

            panel.add(new JLabel("Email"));
            panel.add(email);

            panel.add(new JLabel("Téléphone"));
            panel.add(telephone);

            if (creation) {
                panel.add(new JLabel("Mot de passe"));
                panel.add(password);
            }

            int result = JOptionPane.showConfirmDialog(
                    UtilisateursPanel.this,
                    panel,
                    creation ? "Nouvel utilisateur" : "Modifier utilisateur",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            return result == JOptionPane.OK_OPTION;
        }

        UtilisateurDTO construireDTO() {
            UtilisateurDTO dto = new UtilisateurDTO();

            if (original != null) {
                dto.setId(original.getId());
                dto.setAdresse(original.getAdresse());
                dto.setSpecialite(original.getSpecialite());
            }

            dto.setLogin(login.getText().trim());
            dto.setNom(nom.getText().trim());
            dto.setPrenom(prenom.getText().trim());
            dto.setEmail(email.getText().trim());
            dto.setTelephone(telephone.getText().trim());

            return dto;
        }

        char[] motDePasse() {
            char[] valeur = password.getPassword();
            password.setText("");
            return valeur;
        }
    }
}
