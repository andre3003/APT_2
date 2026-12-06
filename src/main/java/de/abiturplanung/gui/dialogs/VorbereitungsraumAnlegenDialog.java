package de.abiturplanung.gui.dialogs;

import de.abiturplanung.Utilities;
import de.abiturplanung.model.Pruefungstag;
import de.abiturplanung.model.Raum;
import de.abiturplanung.model.Vorbereitungsraum;
import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class VorbereitungsraumAnlegenDialog {

    public record Eingabe(Pruefungstag pruefungstag, Raum raum, LocalTime beginn, LocalTime ende) {}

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

        JSpinner spBeginn = erzeugeZeitSpinner(LocalTime.of(7, 30));
        JSpinner spEnde = erzeugeZeitSpinner(LocalTime.of(17, 30));

        JLabel lbAnzahlSlots = new JLabel();

        Runnable aktualisiereAnzahl = () -> {
            LocalTime beginn = gibUhrzeit(spBeginn);
            LocalTime ende = gibUhrzeit(spEnde);
            if (ende.isAfter(beginn)) {
                int anzahl = Vorbereitungsraum.berechneAnzahlZeitslots(beginn, ende);
                LocalTime tatsaechlichesEnde = beginn.plusMinutes((long) anzahl * Vorbereitungsraum.SLOTDAUER);
                String hinweis = tatsaechlichesEnde.equals(ende) ? "" : " (bis " + tatsaechlichesEnde + " Uhr)";
                lbAnzahlSlots.setText(anzahl + hinweis);
            } else {
                lbAnzahlSlots.setText("---");
            }
        };

        spBeginn.addChangeListener(e -> aktualisiereAnzahl.run());
        spEnde.addChangeListener(e -> aktualisiereAnzahl.run());

        aktualisiereAnzahl.run();

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        fuegeZeileHinzu(panel, 0, "Prüfungstag:", cbPruefungstag);
        fuegeZeileHinzu(panel, 1, "Raum:", cbRaum);
        fuegeZeileHinzu(panel, 2, "Beginn:", spBeginn);
        fuegeZeileHinzu(panel, 3, "Ende:", spEnde);
        fuegeZeileHinzu(panel, 4, "Anzahl der Zeitslots (à 30 Min.):", lbAnzahlSlots);

        while (true) {
            int auswahl = JOptionPane.showConfirmDialog(parent, panel, "Vorbereitungsraum einrichten",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (auswahl != JOptionPane.OK_OPTION) return null;

            try {
                spBeginn.commitEdit();
                spEnde.commitEdit();
            } catch (java.text.ParseException e) {
                JOptionPane.showMessageDialog(parent, "Bitte gültige Uhrzeiten eingeben.");
                continue;
            }

            LocalTime beginn = gibUhrzeit(spBeginn);
            LocalTime ende = gibUhrzeit(spEnde);

            Pruefungstag pt = (Pruefungstag) cbPruefungstag.getSelectedItem();
            Raum raum = (Raum) cbRaum.getSelectedItem();

            if (raum == null) {
                JOptionPane.showMessageDialog(parent, "Für diesen Prüfungstag steht kein weiterer Vorbereitungsraum zur Verfügung.");
            } else if (ende.isAfter(beginn)) {
                return new Eingabe(pt, raum, beginn, ende);
            } else {
                JOptionPane.showMessageDialog(parent, "Das Ende muss nach dem Beginn liegen.");
            }

            if (ende.isAfter(beginn)) {
                return new Eingabe((Pruefungstag) cbPruefungstag.getSelectedItem(),
                        (Raum) cbRaum.getSelectedItem(), beginn, ende);
            }

            JOptionPane.showMessageDialog(parent, "Das Ende muss nach dem Beginn liegen.");
        }
    }

    private static JSpinner erzeugeZeitSpinner(LocalTime zeit) {
        Calendar kalender = Calendar.getInstance();
        kalender.set(Calendar.HOUR_OF_DAY, zeit.getHour());
        kalender.set(Calendar.MINUTE, zeit.getMinute());
        kalender.set(Calendar.SECOND, 0);
        kalender.set(Calendar.MILLISECOND, 0);

        JSpinner spinner = new JSpinner(new SpinnerDateModel(kalender.getTime(), null, null, Calendar.MINUTE));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "HH:mm"));
        return spinner;
    }

    private static LocalTime gibUhrzeit(JSpinner spinner) {
        Date datum = (Date) spinner.getValue();
        return datum.toInstant().atZone(ZoneId.systemDefault()).toLocalTime().withSecond(0).withNano(0);
    }

    private static void fuegeZeileHinzu(JPanel panel, int zeile, String bezeichnung, JComponent komponente) {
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
