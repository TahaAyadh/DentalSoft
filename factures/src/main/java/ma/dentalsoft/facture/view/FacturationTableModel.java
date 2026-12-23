package ma.dentalsoft.facture.view;

import javax.swing.table.AbstractTableModel;
import java.util.List;
import java.util.function.Function;

final class FacturationTableModel<T> extends AbstractTableModel {
    record Colonne<T>(String titre, Function<T, ?> valeur) {}

    private final List<Colonne<T>> colonnes;
    private List<T> lignes = List.of();

    FacturationTableModel(List<Colonne<T>> colonnes) {
        this.colonnes = colonnes;
    }

    void remplacer(List<T> lignes) {
        this.lignes = List.copyOf(lignes);
        fireTableDataChanged();
    }

    T ligne(int index) {
        return lignes.get(index);
    }

    @Override public int getRowCount() {
        return lignes.size();
    }

    @Override public int getColumnCount() {
        return colonnes.size();
    }

    @Override public String getColumnName(int colonne) {
        return colonnes.get(colonne).titre();
    }

    @Override public Object getValueAt(int ligne, int colonne) {
        return colonnes.get(colonne).valeur().apply(lignes.get(ligne));
    }
}
