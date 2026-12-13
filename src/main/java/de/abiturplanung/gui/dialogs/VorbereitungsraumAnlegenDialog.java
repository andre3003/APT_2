package de.abiturplanung.gui.dialogs;

import de.abiturplanung.Utilities;
import de.abiturplanung.model.Pruefungstag;
import de.abiturplanung.model.Raum;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class VorbereitungsraumAnlegenDialog {

    public record Eingabe(Pruefungstag pruefungstag, Raum raum) {
    }

    public static Eingabe anzeigen(Component parent, List<Pruefungstag> pruefungstage, List<Raum> raeume) {

        if (pruefungstage.isEmpty() || raeume.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Es müssen zunächst Prüfungstage und Räume angelegt werden.");
            return null;
        }
        JComboBox<Pruefungstag> cbPruefungstag = new JComboBox<>();

        for (Pruefungstag pt : pruefungstage) {
            cbPruefungstag.addItem(pt);
        }

        cbPruefungstag.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Pruefungstag pt) {
                    setText(Utilities.formatiereDatumVollerWochentag(pt.getDatum()));
                }
                return this;
            }
        });
        JComboBox<Raum> cbRaum = new JComboBox<>();
        Runnable aktualisiereRaeume = () -> {
            Pruefungstag pt = (Pruefungstag) cbPruefungstag.getSelectedItem();
            cbRaum.removeAllItems();
            for (Raum raum : raeume) {
                if (!pt.hatVorbereitungsraum(raum)) {
                    cbRaum.addItem(raum);
                }
            }
        };
        cbPruefungstag.addActionListener(e -> aktualisiereRaeume.run());
        aktualisiereRaeume.run();

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        fuegeZeileHinzu(panel, 0, "Prüfungstag:", cbPruefungstag);
        fuegeZeileHinzu(panel, 1, "Raum:", cbRaum);

        while (true) {
            int auswahl = JOptionPane.showConfirmDialog(parent, panel, "Vorbereitungsraum einrichten",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (auswahl != JOptionPane.OK_OPTION) return null;

            Pruefungstag pt = (Pruefungstag) cbPruefungstag.getSelectedItem();
            Raum raum = (Raum) cbRaum.getSelectedItem();
            System.out.println(raum.getBezeichnung());

            if (raum == null) {
                JOptionPane.showMessageDialog(parent, "Für diesen Prüfungstag steht kein weiterer Vorbereitungsraum zur Verfügung.");
            } else {

                return new Eingabe(pt, raum);
            }
        }
    }

        private static void fuegeZeileHinzu (JPanel panel,int zeile, String bezeichnung, JComponent komponente){
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridy = zeile;
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.anchor = GridBagConstraints.WEST;

            gbc.gridx = 0;
            panel.add(new JLabel(bezeichnung), gbc);

            gbc.gridx = 1;
            gbc.weightx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            panel.add(komponente, gbc);
        }
    }
