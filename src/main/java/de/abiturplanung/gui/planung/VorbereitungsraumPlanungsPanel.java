package de.abiturplanung.gui.planung;

import de.abiturplanung.formulare.pdf.PdfErsteller;
import de.abiturplanung.formulare.vorbereitungsraum.PdfAufsichtenVorbereitungsraum;
import de.abiturplanung.gui.dialogs.VorbereitungsraumAnlegenDialog;
import de.abiturplanung.gui.model.VorbereitungsraumTableModel;
import de.abiturplanung.model.Abitur;
import de.abiturplanung.model.Pruefung;
import de.abiturplanung.model.Pruefungstag;
import de.abiturplanung.model.Vorbereitungsraum;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class VorbereitungsraumPlanungsPanel extends JPanel {
    private final Abitur abitur;
    private final JPanel kartenPanel;
    private final Consumer<VorbereitungsraumAnlegenDialog.Eingabe> eingabeConsumer;
    private final Consumer<VorbereitungsraumTableModel.AufsichtAenderung> aufsichtAenderungConsumer;
    private final Consumer<Vorbereitungsraum> vorbereitungsraumEntfernenConsumer;
    private List<VorbereitungsraumKarte> raumkarten = new ArrayList<>();


    public VorbereitungsraumPlanungsPanel(Abitur abitur, Consumer<VorbereitungsraumAnlegenDialog.Eingabe> eingabeConsumer,
                                          Consumer<VorbereitungsraumTableModel.AufsichtAenderung> aufsichtAenderungConsumer, Consumer<Vorbereitungsraum> vorbereitungsraumEntfernenConsumer) {
        this.abitur = abitur;
        this.setLayout(new BorderLayout());
        this.eingabeConsumer = eingabeConsumer;
        this.aufsichtAenderungConsumer = aufsichtAenderungConsumer;
        this.vorbereitungsraumEntfernenConsumer = vorbereitungsraumEntfernenConsumer;
        JPanel control = new JPanel(new FlowLayout());
        JButton btHinzufuegen = new JButton("Vorbereitungsraum hinzufügen");
        btHinzufuegen.addActionListener(this::btHinzufuegenAction);
        control.add(btHinzufuegen);
        JButton btPdf = new JButton("PDF erzeugen");
        btPdf.addActionListener(this::btPdfAction);
        control.add(btPdf);
        this.add(control, BorderLayout.SOUTH);
        kartenPanel = new JPanel();
        kartenPanel.setLayout(new BoxLayout(kartenPanel, BoxLayout.X_AXIS));
        kartenPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel container = new JPanel(new BorderLayout());
        container.add(kartenPanel, BorderLayout.NORTH);
        add(new JScrollPane(container), BorderLayout.CENTER);
        ansichtAktualisieren();
    }

    private void btPdfAction(ActionEvent event) {
        List<Vorbereitungsraum> vorbereitungsraeume = new ArrayList<>();
        for (Pruefungstag pt : abitur.getPruefungstage()) {
                vorbereitungsraeume.addAll(pt.gibVorbereitungsraeume());
        }
        PdfErsteller.erstelle(this, "Aufsichtsplan Vorbereitungsräume", true, datei -> PdfAufsichtenVorbereitungsraum.erstelle(abitur, vorbereitungsraeume, datei) );
    }

    private void btHinzufuegenAction(ActionEvent event) {
        VorbereitungsraumAnlegenDialog.Eingabe eingabe = VorbereitungsraumAnlegenDialog.anzeigen(this, abitur.getPruefungstage(), abitur.getRaeume());
        if (eingabe != null) {
            eingabeConsumer.accept(eingabe);
            ansichtAktualisieren();
        }
    }

    public void setzeKollisionen(Vorbereitungsraum raum, Map<Integer, List<Pruefung>> kollisionen) {
        for (VorbereitungsraumKarte karte : raumkarten) {
            if (karte.gibVorbereitungsraum().equals(raum)) {
                karte.setzeKollisionen(kollisionen);
            }
        }
    }

    public void aendereKollisionen(Vorbereitungsraum raum,  List<Pruefung> kollisionen, int slot){
        for (VorbereitungsraumKarte karte : raumkarten) {
            if (karte.gibVorbereitungsraum().equals(raum)) {
                karte.aendereKollisionen(slot, kollisionen);
            }
        }
    }

    public void ansichtAktualisieren() {
        kartenPanel.removeAll();
        raumkarten.clear();
        for (Pruefungstag pt : abitur.getPruefungstage()) {
            for (Vorbereitungsraum vorbereitungsraum : pt.gibVorbereitungsraeume()) {
                VorbereitungsraumKarte karte = new VorbereitungsraumKarte(vorbereitungsraum, abitur, aufsichtAenderungConsumer, vorbereitungsraumEntfernenConsumer);
                raumkarten.add(karte);
                kartenPanel.add(karte);
                kartenPanel.add(Box.createHorizontalStrut(10));
            }
        }
        kartenPanel.revalidate();
        kartenPanel.repaint();
    }
}

