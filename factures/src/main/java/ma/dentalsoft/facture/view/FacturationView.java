package ma.dentalsoft.facture.view;

import ma.dentalsoft.facture.controller.FacturationController;
import ma.dentalsoft.facture.dto.FacturationDto.*;
import ma.dentalsoft.facture.repository.PersistenceException;
import ma.dentalsoft.facture.view.FacturationTableModel.Colonne;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public final class FacturationView extends JPanel {
    private static final System.Logger LOGGER = System.getLogger(FacturationView.class.getName());

    private final FacturationController controller;
    private final FacturationTableModel<FactureLigne> factures = new FacturationTableModel<>(List.of(
            new Colonne<>("ID", FactureLigne::id), new Colonne<>("Consultation", FactureLigne::consultationId),
            new Colonne<>("Numéro", FactureLigne::numero),
            new Colonne<>("Date", FactureLigne::date), new Colonne<>("Total", FactureLigne::total),
            new Colonne<>("Statut", FactureLigne::statut), new Colonne<>("Motif", FactureLigne::motif)));
    private final FacturationTableModel<ChargeLigne> charges = new FacturationTableModel<>(List.of(
            new Colonne<>("ID", ChargeLigne::id), new Colonne<>("Titre", ChargeLigne::titre),
            new Colonne<>("Description", ChargeLigne::description), new Colonne<>("Montant", ChargeLigne::montant),
            new Colonne<>("Date", ChargeLigne::date)));
    private final JTable tableFactures = new JTable(factures);
    private final JTable tableCharges = new JTable(charges);

    public FacturationView(FacturationController controller) {
        super(new BorderLayout());
        this.controller = controller;
        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Factures", panneau(tableFactures,
                bouton("Nouvelle facture", this::creerFacture),
                bouton("Modifier le total", this::modifier),
                bouton("Valider", () -> modifierFactures(() -> controller.valider(facture().id()))),
                bouton("Annuler", this::annuler),
                bouton("Supprimer", this::supprimerFacture),
                bouton("Encaisser", this::encaisser),
                bouton("Paiements", this::voirPaiements),
                bouton("Actualiser", this::chargerFactures)));
        onglets.addTab("Charges", panneau(tableCharges,
                bouton("Nouvelle charge", this::creerCharge),
                bouton("Supprimer", this::supprimerCharge),
                bouton("Actualiser", this::chargerCharges)));
        add(onglets);
    }

    public void ouvrir() {
        JFrame fenetre = new JFrame("DentalSoft | Facturation");
        fenetre.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        fenetre.setContentPane(this);
        fenetre.setSize(1080, 520);
        fenetre.setLocationRelativeTo(null);
        fenetre.setVisible(true);
        executer(() -> {
            chargerFactures();
            chargerCharges();
        });
    }

    private JPanel panneau(JTable table, JButton... actions) {
        JPanel panneau = new JPanel(new BorderLayout());
        JPanel barre = new JPanel();
        for (JButton action : actions) {
            barre.add(action);
        }
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        panneau.add(barre, BorderLayout.NORTH);
        panneau.add(new JScrollPane(table), BorderLayout.CENTER);
        return panneau;
    }

    private JButton bouton(String titre, Runnable action) {
        JButton bouton = new JButton(titre);
        bouton.addActionListener(event -> executer(action));
        return bouton;
    }

    private void executer(Runnable action) {
        try {
            action.run();
        } catch (NumberFormatException e) {
            erreur("Vérifiez l'identifiant ou le montant saisi.");
        } catch (IllegalArgumentException e) {
            erreur(e.getMessage());
        } catch (PersistenceException e) {
            LOGGER.log(System.Logger.Level.ERROR, e.getMessage(), e);
            erreur(e.getMessage());
        }
    }

    private void erreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Facturation", JOptionPane.ERROR_MESSAGE);
    }

    private void chargerFactures() {
        factures.remplacer(controller.factures());
    }

    private void chargerCharges() {
        charges.remplacer(controller.charges());
    }

    private FactureLigne facture() {
        return factures.ligne(selection(tableFactures));
    }

    private int selection(JTable table) {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            throw new IllegalArgumentException("Sélectionnez une ligne.");
        }
        return table.convertRowIndexToModel(ligne);
    }

    private void modifierFactures(Runnable action) {
        action.run();
        chargerFactures();
    }

    private void creerFacture() {
        JTextField consultation = new JTextField();
        JTextField total = new JTextField();
        formulaire("Nouvelle facture", new Object[]{"ID consultation", consultation, "Total", total},
                () -> new NouvelleFacture(Long.parseLong(consultation.getText().trim()), montant(total)))
                .ifPresent(requete -> modifierFactures(() -> controller.creer(requete)));
    }

    private void modifier() {
        FactureLigne facture = facture();
        JTextField total = new JTextField(facture.total().toPlainString());
        formulaire("Modifier le total", new Object[]{"Total", total}, () -> montant(total))
                .ifPresent(valeur -> modifierFactures(() -> controller.modifier(facture.id(), valeur)));
    }

    private void annuler() {
        long id = facture().id();
        JTextField motif = new JTextField();
        formulaire("Annuler la facture", new Object[]{"Motif", motif}, motif::getText)
                .ifPresent(valeur -> modifierFactures(() -> controller.annuler(id, valeur)));
    }

    private void supprimerFacture() {
        long id = facture().id();
        if (confirmer("Supprimer cette facture ?")) {
            modifierFactures(() -> controller.supprimerFacture(id));
        }
    }

    private void encaisser() {
        FactureLigne facture = facture();
        Encaissement encaissement = controller.encaissement(facture);
        JTextField somme = new JTextField(encaissement.reste().toPlainString());
        JComboBox<String> mode = new JComboBox<>(new String[]{"ESPECES", "CARTE", "CHEQUE", "VIREMENT", "AUTRE"});
        formulaire("Encaisser un paiement", new Object[]{"Montant", somme, "Mode", mode},
                () -> new NouveauPaiement(facture.id(), montant(somme), (String) mode.getSelectedItem()))
                .ifPresent(controller::encaisser);
    }

    private void voirPaiements() {
        Encaissement bilan = controller.encaissement(facture());
        FacturationTableModel<PaiementLigne> modele = new FacturationTableModel<>(List.of(
                new Colonne<>("Référence", PaiementLigne::reference), new Colonne<>("Date", PaiementLigne::date),
                new Colonne<>("Montant", PaiementLigne::montant), new Colonne<>("Mode", PaiementLigne::mode)));
        modele.remplacer(bilan.historique());
        JScrollPane historique = new JScrollPane(new JTable(modele));
        historique.setPreferredSize(new Dimension(620, 220));
        String solde = "Payé : " + bilan.paye().toPlainString() + "    Reste : " + bilan.reste().toPlainString();
        JOptionPane.showMessageDialog(this, new Object[]{solde, historique}, "Paiements",
                JOptionPane.PLAIN_MESSAGE);
    }

    private void creerCharge() {
        JTextField titre = new JTextField();
        JTextField description = new JTextField();
        JTextField somme = new JTextField();
        formulaire("Nouvelle charge", new Object[]{"Titre", titre, "Description", description, "Montant", somme},
                () -> new NouvelleCharge(titre.getText(), description.getText(), montant(somme)))
                .ifPresent(requete -> {
                    controller.creerCharge(requete);
                    chargerCharges();
                });
    }

    private void supprimerCharge() {
        long id = charges.ligne(selection(tableCharges)).id();
        if (confirmer("Supprimer cette charge ?")) {
            controller.supprimerCharge(id);
            chargerCharges();
        }
    }

    private boolean confirmer(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Confirmation", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    private <T> Optional<T> formulaire(String titre, Object[] champs, Supplier<T> lecture) {
        JPanel grille = new JPanel(new GridLayout(0, 2, 12, 8));
        grille.setPreferredSize(new Dimension(410, champs.length * 17));
        for (Object champ : champs) {
            grille.add(champ instanceof Component composant ? composant : new JLabel(champ.toString()));
        }
        if (JOptionPane.showConfirmDialog(this, grille, titre, JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return Optional.empty();
        }
        return Optional.of(lecture.get());
    }

    private BigDecimal montant(JTextField champ) {
        return new BigDecimal(champ.getText().trim().replace(',', '.'));
    }
}
