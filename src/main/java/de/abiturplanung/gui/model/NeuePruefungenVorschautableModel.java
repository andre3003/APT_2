package de.abiturplanung.gui.model;

import de.abiturplanung.model.Abitur;
import de.abiturplanung.model.Pruefung;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class NeuePruefungenVorschautableModel extends AbstractTableModel {
    public static final int SPALTE_NAME = 0;
    public static final int SPALTE_VORNAME = 1;
    public static final int SPALTE_ABIFACH = 2;
    public static final int SPALTE_KURS = 3;
    public static final int SPALTE_FOLGE = 4;
    public static final int SPALTE_PRUEFUNGSANLASS = 5;
    private static final String[] SPALTENNAMEN = {"Name", "Vorname", "Abifach", "Kurs", "Folge", "Prüfungsart"};
    private List<Pruefung> neuePruefungen = new ArrayList<>();

    public NeuePruefungenVorschautableModel() {}

    @Override
    public int getRowCount() {
        return neuePruefungen.size();
    }

    @Override
    public int getColumnCount() {
        return SPALTENNAMEN.length;
    }

    @Override
    public String getColumnName(int column) {
        return SPALTENNAMEN[column];
    }


    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Pruefung pruefung = neuePruefungen.get(rowIndex);
        return switch (columnIndex) {
            case SPALTE_NAME -> pruefung.getSchueler().getNachname();
            case SPALTE_VORNAME -> pruefung.getSchueler().getVorname();
            case SPALTE_ABIFACH -> pruefung.getAbiturfach();
            case SPALTE_KURS -> pruefung.getKurs().getBezeichnung();
            case SPALTE_FOLGE -> pruefung.getPruefungsFolge() == null ? "" : pruefung.getPruefungsFolge();
            case SPALTE_PRUEFUNGSANLASS -> pruefung.getPruefungsanlass();
            default -> "";
        };
    }

    public void aktualisieren(List<Pruefung> neuePruefungen){
        this.neuePruefungen = neuePruefungen;
        fireTableDataChanged();
    }
}
