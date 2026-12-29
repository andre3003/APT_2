package de.abiturplanung.gui.planung;

import de.abiturplanung.model.Abitur;
import de.abiturplanung.model.Event;
import de.abiturplanung.model.Pruefung;
import de.abiturplanung.persistence.Datenbank;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class MuendlichePruefungenPanel extends JPanel {
    private final PruefungstagePanel pruefungstagePanel;
    private final PlanungsvorratPanel planungsvorratPanel;
    private final Pruefungphase pruefungphase;
    private final Datenbank datenbank;
    private final Abitur abitur;

    public MuendlichePruefungenPanel(Abitur abitur, Datenbank datenbank, Function<Event, List<Event>> kollisionsabfrage, Runnable nachPlanungsaenderung, BiConsumer<Pruefung,
            String> nachPruefungsfolgeAenderung, Pruefungphase pruefungphase) {
        this.datenbank = datenbank;
        this.abitur = abitur;
        this.pruefungphase = pruefungphase;
        this.setLayout(new BorderLayout());
        planungsvorratPanel = new PlanungsvorratPanel(abitur, nachPruefungsfolgeAenderung, pruefungphase, this::pruefungenHinzufuegen);
        pruefungstagePanel = new PruefungstagePanel(abitur, datenbank, planungsvorratPanel::ansichtAktualisieren, kollisionsabfrage, nachPlanungsaenderung, pruefungphase);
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

    public void ansichtAktualisieren() {
        planungsvorratPanel.ansichtAktualisieren();
        pruefungstagePanel.ansichtAktualisieren();
    }

    public void planungsvorratAktualisieren() {
        planungsvorratPanel.ansichtAktualisieren();
    }

    public void pruefungstagHinzufuegen(LocalDate datum, Pruefungphase pruefungphase) {
        pruefungstagePanel.pruefungstagHinzufuegen(datum, pruefungphase);
    }

    public void pruefungenHinzufuegen(List<Pruefung> neuePruefungen) {
        try {
            datenbank.fuegePruefungenHinzu(neuePruefungen);
            for (Pruefung p : neuePruefungen) {
                abitur.addPruefung(p);
            }
            planungsvorratPanel.ansichtAktualisieren();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Die neu angelegten Prüfungen konnten nicht gespeichert werden." +
                    "\n" + e.getMessage(), "Datenbankfehler", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void pruefungstagEntfernen() {
        pruefungstagePanel.pruefungstagEntfernen();
    }

    public void datumPruefungstagAendern() {
        pruefungstagePanel.datumPruefungstagAendern();
    }
}
