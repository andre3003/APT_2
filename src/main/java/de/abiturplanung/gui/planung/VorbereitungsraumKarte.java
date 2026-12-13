package de.abiturplanung.gui.planung;

import de.abiturplanung.Utilities;
import de.abiturplanung.gui.model.VorbereitungsraumTableModel;
import de.abiturplanung.model.Abitur;
import de.abiturplanung.model.Lehrer;
import de.abiturplanung.model.Pruefung;
import de.abiturplanung.model.Vorbereitungsraum;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.List;

public class VorbereitungsraumKarte extends JPanel {
    private JTable tabelle;
    private VorbereitungsraumTableModel model;
    private Vorbereitungsraum vorbereitungsraum;
    private final Abitur abitur;
    private final Consumer<Vorbereitungsraum> vorbereitungsraumEnfernenConsumer;
    private Map<Integer, List<Pruefung>> kollisionen = new HashMap<>();


    public VorbereitungsraumKarte(Vorbereitungsraum vorbereitungsraum, Abitur abitur, Consumer<VorbereitungsraumTableModel.AufsichtAenderung> aufsichtAenderungConsumer,
                                  Consumer<Vorbereitungsraum> vorbereitungsraumEnfernenConsumer) {
        this.vorbereitungsraum = vorbereitungsraum;
        this.model = new VorbereitungsraumTableModel(vorbereitungsraum);
        model.setAufsichtAenderungConsumer(aufsichtAenderungConsumer);
        this.vorbereitungsraumEnfernenConsumer = vorbereitungsraumEnfernenConsumer;
        this.abitur = abitur;
        setLayout(new BorderLayout(5, 10));
        setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Color.GRAY), BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        setBackground(new Color(237, 242, 247));
        JPanel kopfPanel = new JPanel(new BorderLayout(10, 0));
        kopfPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Color.LIGHT_GRAY));
        kopfPanel.setOpaque(false);
        JLabel lbRaum = new JLabel("Raum: " + vorbereitungsraum.getRaum().getBezeichnung());
        lbRaum.setFont(lbRaum.getFont().deriveFont(Font.BOLD, 15f));
        kopfPanel.add(lbRaum, BorderLayout.CENTER);
        JLabel lbPt = new JLabel("Prüfungstag: " + Utilities.formatiereDatumKurz(vorbereitungsraum.getPruefungstag().getDatum()));
        lbPt.setFont(lbRaum.getFont().deriveFont(Font.BOLD, 15f));
        kopfPanel.add(lbPt, BorderLayout.NORTH);
        this.add(kopfPanel, BorderLayout.NORTH);
        tabelle = new JTable(model);
        JPanel tabellenPanel = new JPanel(new BorderLayout());
        tabellenPanel.add(tabelle.getTableHeader(), BorderLayout.NORTH);
        tabellenPanel.add(tabelle, BorderLayout.CENTER);
        this.add(tabellenPanel, BorderLayout.CENTER);
        this.add(tabellenPanel, BorderLayout.CENTER);
        JComboBox<Lehrer> comboBox = new JComboBox<>();
        comboBox.addItem(null);
        for (Lehrer lehrer : abitur.getLehrer()) {
            comboBox.addItem(lehrer);
        }
        tabelle.getColumnModel().getColumn(1).setCellEditor(new DefaultCellEditor(comboBox));
        tabelle.getColumnModel().getColumn(1).setCellRenderer(renderer);
        JPopupMenu popupMenu = new JPopupMenu();
        JMenuItem entfernen = new JMenuItem("Vorbereitungsraum entfernen");
        entfernen.addActionListener(this::vorbereitungsraumLoeschenAction);
        popupMenu.add(entfernen);
        this.setComponentPopupMenu(popupMenu);
        tabellenPanel.setComponentPopupMenu(popupMenu);
        tabelle.setComponentPopupMenu(popupMenu);
        this.setPreferredSize(new Dimension(220, getPreferredSize().height));
        setMaximumSize(getPreferredSize());
        setAlignmentY(Component.TOP_ALIGNMENT);
        revalidate();
        repaint();
    }

    private void vorbereitungsraumLoeschenAction(ActionEvent event) {
        int auswahl = JOptionPane.showConfirmDialog(null, "Wollen Sie den Vorbereitungsraum " + vorbereitungsraum.getRaum()
                + " am " + (Utilities.formatiereDatum(vorbereitungsraum.getPruefungstag().getDatum()) + " wirklich löschen?"), "Vorbereitungsraum löschen", JOptionPane.YES_NO_CANCEL_OPTION);
        if (auswahl == JOptionPane.YES_OPTION) {
            vorbereitungsraumEnfernenConsumer.accept(vorbereitungsraum);
        }
    }

    public void setzeKollisionen(Map<Integer, List<Pruefung>> kollisionen) {
        this.kollisionen = kollisionen;
        tabelle.repaint();
    }

//    public void aendereKollisionen(Map<Integer, List<Pruefung>> kollisionen, int slot) {
//        if (kollisionen.isEmpty()) {
//            this.kollisionen.remove(slot);
//            return;
//        }
//        for (var eintrag : kollisionen.entrySet()) {
//            int key = eintrag.getKey();
//            if (this.kollisionen.containsKey(key)) {
//                this.kollisionen.replace(key, eintrag.getValue());
//                return;
//            }
//            this.kollisionen.put(eintrag.getKey(), eintrag.getValue());
//        }
//    }

    public void aendereKollisionen(int slot, List<Pruefung> kollisionen) {
        if (kollisionen.isEmpty()) {
            this.kollisionen.remove(slot);
            return;
        }
            if (this.kollisionen.containsKey(slot)) {
                this.kollisionen.replace(slot, kollisionen);
                return;
            }
            this.kollisionen.put(slot, kollisionen);
        }


    public void ansichtAktualisieren() {
        model.aktualisieren();
    }

    DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (kollisionen.containsKey(row)) {
                c.setBackground(Color.RED);
            } else {
                c.setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            }
            return c;
        }
    };

    public Vorbereitungsraum gibVorbereitungsraum() {
        return vorbereitungsraum;
    }

}
