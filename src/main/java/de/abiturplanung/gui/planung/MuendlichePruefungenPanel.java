package de.abiturplanung.gui.planung;

import de.abiturplanung.model.Abitur;
import de.abiturplanung.model.Event;
import de.abiturplanung.persistence.Datenbank;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Function;

public class MuendlichePruefungenPanel extends JPanel {
    private final PruefungstagePanel pruefungstagePanel;
    private final PlanungsvorratPanel planungsvorratPanel;

    public MuendlichePruefungenPanel(Abitur abitur, Datenbank datenbank, Function<Event, List<Event>> kollisionsabfrage, Runnable nachPlanungsaenderung) {
        this.setLayout(new BorderLayout());
        planungsvorratPanel = new PlanungsvorratPanel(abitur);
        pruefungstagePanel = new PruefungstagePanel(abitur, datenbank, planungsvorratPanel::ansichtAktualisieren, kollisionsabfrage, nachPlanungsaenderung);
        planungsvorratPanel.setNachPruefungDoppelklick(pruefungstagePanel::fokussierePruefungInMatrix);
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, planungsvorratPanel, pruefungstagePanel);
        splitPane.setOneTouchExpandable(true);
        splitPane.setResizeWeight(0.32);
        splitPane.setDividerLocation(480);
        this.add(splitPane);
    }

    public void setzeNachZeitrasterAenderung(Runnable nachZeitrasterAenderung) {
        pruefungstagePanel.setzeNachZeitrasterAenderung(nachZeitrasterAenderung);
    }

//    public void setzeAufsichtenKollisionenAktualisieren(Runnable aufischtenKollisionenAktualisieren) {
//        pruefungstagePanel.setAufsichtenKollisionenAktualisieren(aufischtenKollisionenAktualisieren);
//    }


    public void ansichtAktualisieren() {
        planungsvorratPanel.ansichtAktualisieren();
        pruefungstagePanel.ansichtAktualisieren();
    }

    public void planungsvorratAktualisieren() {
        planungsvorratPanel.ansichtAktualisieren();
    }

    public void pruefungstagHinzufuegen(LocalDate datum) {
        pruefungstagePanel.pruefungstagHinzufuegen(datum);
    }

    public void pruefungstagEntfernen() {
        pruefungstagePanel.pruefungstagEntfernen();
    }

    public void datumPreufungstagAendern() {
        pruefungstagePanel.datumPruefungstagAendern();
    }
}
