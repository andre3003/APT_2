package de.abiturplanung.gui.planung;

import de.abiturplanung.gui.dialogs.VorbereitungsraumAnlegenDialog;
import de.abiturplanung.gui.model.VorbereitungsraumTableModel;
import de.abiturplanung.model.Abitur;
import de.abiturplanung.model.Pruefungstag;
import de.abiturplanung.model.Vorbereitungsraum;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.function.Consumer;

public class VorbereitungsraumPlanungsPanel extends JPanel {
    private final Abitur abitur;
    private final JPanel kartenPanel;
    private final Consumer<VorbereitungsraumAnlegenDialog.Eingabe> eingabeConsumer;
    private final Consumer<VorbereitungsraumTableModel.AufsichtAenderung> aufsichtAenderungConsumer;

    public VorbereitungsraumPlanungsPanel(Abitur abitur, Consumer<VorbereitungsraumAnlegenDialog.Eingabe> eingabeConsumer, Consumer<VorbereitungsraumTableModel.AufsichtAenderung> aufsichtAenderungConsumer) {
        this.abitur = abitur;
        this.setLayout(new BorderLayout());
        this.eingabeConsumer = eingabeConsumer;
        this.aufsichtAenderungConsumer = aufsichtAenderungConsumer;
        JPanel control = new JPanel(new FlowLayout());
        JButton btHinzufuegen = new JButton("Vorbereitungsraum hinzufügen");
        btHinzufuegen.addActionListener(this::btHizufuegenAction);
        control.add(btHinzufuegen);
        this.add(control, BorderLayout.SOUTH);
        kartenPanel = new JPanel(new GridLayout(1, 0, 10, 10));
        kartenPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel container = new JPanel(new BorderLayout());
        container.add(kartenPanel, BorderLayout.NORTH);
        add(new JScrollPane(container), BorderLayout.CENTER);
        ansichtAktualisieren();
    }

    private void btHizufuegenAction(ActionEvent event) {
        VorbereitungsraumAnlegenDialog.Eingabe eingabe = VorbereitungsraumAnlegenDialog.anzeigen(this, abitur.getPruefungstage(), abitur.getRaeume());
        if (eingabe != null) {
            eingabeConsumer.accept(eingabe);
            ansichtAktualisieren();
        }
    }

    public void ansichtAktualisieren() {
        kartenPanel.removeAll();
        kartenPanel.removeAll();
        for (Pruefungstag pt : abitur.getPruefungstage()) {
            for (Vorbereitungsraum vorbereitungsraum : pt.gibVorbereitungsraeume()) {
                VorbereitungsraumKarte karte = new VorbereitungsraumKarte(vorbereitungsraum, abitur, aufsichtAenderungConsumer);
                kartenPanel.add(karte);
            }
        }
        kartenPanel.revalidate();
        kartenPanel.repaint();
    }
}

