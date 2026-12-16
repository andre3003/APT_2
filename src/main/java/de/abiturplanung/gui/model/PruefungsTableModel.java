package de.abiturplanung.gui.model;

import de.abiturplanung.model.Abiturfach;
import de.abiturplanung.model.Pruefung;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.BiConsumer;

public class PruefungsTableModel extends AbstractTableModel {

    public static final int SPALTE_SCHUELER = 0;
    public static final int SPALTE_FACH = 1;
    public static final int SPALTE_KURS = 2;
    public static final int SPALTE_PRUEFER = 3;
    public static final int SPALTE_FOLGE = 4;
    public static final int SPALTE_STATUS = 5;
    private static final String[] SPALTENNAMEN = {"Schüler", "Fach", "Kurs", "Prüfer", "Folge", "Status"};
    private final List<Pruefung> pruefungen = new ArrayList<>();
    private final BiConsumer<Pruefung, String> nachPreufungsfolgeAenderung;

    public PruefungsTableModel(List<Pruefung> allePruefungen, BiConsumer<Pruefung, String> nachPreufungsfolgeAenderung) {
        this.nachPreufungsfolgeAenderung = nachPreufungsfolgeAenderung;
        pruefungenEinlesen(allePruefungen);
    }

    private void pruefungenEinlesen(List<Pruefung> allePruefungen) {
        pruefungen.clear();

        for (Pruefung pruefung : allePruefungen) {
            if (pruefung.getAbiturfach() == Abiturfach.AB4) {
                pruefungen.add(pruefung);
            }
        }
        pruefungen.sort(Comparator.comparing((Pruefung p) -> p.getSchueler().getNachname(), String.CASE_INSENSITIVE_ORDER).thenComparing(p -> p.getSchueler().getVorname(), String.CASE_INSENSITIVE_ORDER));
    }

    public void aktualisieren(List<Pruefung> allePruefungen) {
        pruefungenEinlesen(allePruefungen);
        fireTableDataChanged();
    }

    @Override
    public boolean isCellEditable(int row, int col) {
        return col == SPALTE_FOLGE;
    }

    @Override
    public int getRowCount() {
        return pruefungen.size();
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
        Pruefung pruefung = pruefungen.get(rowIndex);

        return switch (columnIndex) {
            case SPALTE_SCHUELER -> pruefung.getSchueler().getNachname() + ", " + pruefung.getSchueler().getVorname();
            case SPALTE_FACH -> pruefung.getKurs().getFach();
            case SPALTE_KURS -> pruefung.getKurs().getBezeichnung();
            case SPALTE_PRUEFER -> pruefung.getPruefer() == null ? "---" : pruefung.getPruefer().getKuerzel();
            case SPALTE_FOLGE -> pruefung.getPruefungsFolge() == null ? "" : pruefung.getPruefungsFolge();
            case SPALTE_STATUS -> pruefung.istVollstaendigGeplant() ? "vollständig" : "unvollständig";
            default -> "";
        };
    }

    @Override
    public void setValueAt(Object value, int rowIndex, int columnIndex) {
        Pruefung pruefung = pruefungen.get(rowIndex);
        if (columnIndex == SPALTE_FOLGE) {
            nachPreufungsfolgeAenderung.accept(pruefung, (String) value);
        }
    }

    public Pruefung getPruefung(int modelRow) {
        return pruefungen.get(modelRow);
    }
}