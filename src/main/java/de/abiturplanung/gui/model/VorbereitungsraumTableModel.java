package de.abiturplanung.gui.model;

import de.abiturplanung.model.Lehrer;
import de.abiturplanung.model.Vorbereitungsraum;

import javax.swing.table.AbstractTableModel;
import java.util.function.Consumer;

public class VorbereitungsraumTableModel extends AbstractTableModel {
    public static final int SPALTE_ZEIT = 0;
    public static final int SPALTE_AUFSICHT = 1;
    public static final String[] SPALTENNAMEN = {"Zeit", "Aufsicht"};
    private final Vorbereitungsraum vorbereitungsraum;
    private Consumer<AufsichtAenderung> aufsichtAenderungConsumer;

    public record AufsichtAenderung(Vorbereitungsraum vorbereitungsraum, int slot, Lehrer lehrer) {}

    public VorbereitungsraumTableModel(Vorbereitungsraum vorbereitungsraum) {
        this.vorbereitungsraum = vorbereitungsraum;
    }

    public void setAufsichtAenderungConsumer(Consumer<AufsichtAenderung> aufsichtAenderungConsumer) {
        this.aufsichtAenderungConsumer = aufsichtAenderungConsumer;
    }

    @Override
    public int getRowCount() {
        return vorbereitungsraum.getAnzahlZeitslots();
    }

    @Override
    public int getColumnCount() {
        return SPALTENNAMEN.length;
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return columnIndex == SPALTE_AUFSICHT;
    }

    @Override
    public String getColumnName(int col) {
        return SPALTENNAMEN[col];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        return switch (columnIndex) {
            case SPALTE_ZEIT -> vorbereitungsraum.getSlotBeginn(rowIndex);
            case SPALTE_AUFSICHT -> vorbereitungsraum.getAufsicht(rowIndex) == null ? "": vorbereitungsraum.getAufsicht(rowIndex).getLehrerDerAufsicht();
            default -> "";
        };
    }

    @Override
    public void setValueAt(Object value, int rowIndex, int columnIndex) {
        if (columnIndex == SPALTE_AUFSICHT) {
            AufsichtAenderung aenderung = new AufsichtAenderung(vorbereitungsraum, rowIndex, (Lehrer) value);
            aufsichtAenderungConsumer.accept(aenderung);
        }
    }

    public void aktualisieren() {
        fireTableDataChanged();
    }
}
