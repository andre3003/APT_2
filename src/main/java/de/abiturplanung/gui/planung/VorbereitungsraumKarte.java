package de.abiturplanung.gui.planung;

import de.abiturplanung.Utilities;
import de.abiturplanung.gui.model.VorbereitungsraumTableModel;
import de.abiturplanung.model.Abitur;
import de.abiturplanung.model.Lehrer;
import de.abiturplanung.model.Vorbereitungsraum;

import javax.swing.*;
import javax.swing.table.TableModel;
import java.awt.*;
import java.util.function.Consumer;

public class VorbereitungsraumKarte extends JPanel {
    private JTable tabelle;
    private VorbereitungsraumTableModel model;
    private Vorbereitungsraum vorbereitungsraum;
    private final Abitur abitur;


    public VorbereitungsraumKarte(Vorbereitungsraum vorbereitungsraum, Abitur abitur, Consumer<VorbereitungsraumTableModel.AufsichtAenderung> aufsichtAenderungConsumer) {
        this.vorbereitungsraum = vorbereitungsraum;
        this.model = new VorbereitungsraumTableModel(vorbereitungsraum);
        model.setAufsichtAenderungConsumer(aufsichtAenderungConsumer);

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

        revalidate();
        repaint();
    }

    public void ansichtAktualisieren() {
        model.aktualisieren();
    }

}
