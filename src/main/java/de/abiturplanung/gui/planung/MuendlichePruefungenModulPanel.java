package de.abiturplanung.gui.planung;

import de.abiturplanung.gui.dialogs.VorbereitungsraumAnlegenDialog;
import de.abiturplanung.gui.model.VorbereitungsraumTableModel;
import de.abiturplanung.model.*;
import de.abiturplanung.model.Event;
import de.abiturplanung.persistence.Datenbank;
import de.abiturplanung.service.Kollisionspruefer;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class MuendlichePruefungenModulPanel extends JPanel {
    private final MuendlichePruefungenPanel muendlichePruefungenPanel;
    private final VorbereitungsraumPlanungsPanel vorbereitungsraumPlanungsPanel;
    private JTabbedPane tabbedPane;
    private final Abitur abitur;
    private final Datenbank datenbank;
    private final Pruefungphase pruefungphase;
    public Kollisionspruefer kollisionspruefer;

    public MuendlichePruefungenModulPanel(Abitur abitur, Datenbank datenbank, Pruefungphase pruefungphase) {
        this.setLayout(new BorderLayout());
        this.abitur = abitur;
        this.datenbank = datenbank;
        this.pruefungphase = pruefungphase;
        kollisionspruefer = new Kollisionspruefer(abitur);
        kollisionspruefer.findeAlleKollisionen();
        muendlichePruefungenPanel = new MuendlichePruefungenPanel(abitur, datenbank, this::gibKollisionen, this::nachPlanungsaenderung, this::nachPruefungsfolgeAenderung, pruefungphase);
        vorbereitungsraumPlanungsPanel = new VorbereitungsraumPlanungsPanel(abitur, this::vorbereitungsraumHinzufuegen, this::aufsichtAendern, this::vorbereitungsraumEntfernen, this::gibKollisionen);
        tabbedPane = new JTabbedPane();
        tabbedPane.add("Prüfungsplanung", muendlichePruefungenPanel);
        tabbedPane.add("Vorbereitungsraum", vorbereitungsraumPlanungsPanel);
        this.add(tabbedPane, BorderLayout.CENTER);
        muendlichePruefungenPanel.setzeNachZeitrasterAenderung(vorbereitungsraumPlanungsPanel::ansichtAktualisieren);
    }

    public void nachPlanungsaenderung() {
        kollisionspruefer.findeAlleKollisionen();
        muendlichePruefungenPanel.ansichtAktualisieren();
        vorbereitungsraumPlanungsPanel.ansichtAktualisieren();
    }

    public List<Event> gibKollisionen(Event event) {
        return kollisionspruefer.gibKollisionen(event);
    }

    public void ansichtAktualisieren() {
        muendlichePruefungenPanel.ansichtAktualisieren();
        vorbereitungsraumPlanungsPanel.ansichtAktualisieren();
    }

    public void nachPruefungsfolgeAenderung(Pruefung pruefung, String pruefungsfolge) {
        if (pruefung == null) {
            return;
        }
        String folgeAlt = pruefung.getPruefungsFolge();
        try {
            pruefung.setPruefungsFolge(pruefungsfolge.trim());
            datenbank.aktualisierePruefungsfolge(pruefung);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Die Prüfungsfolge konnte nicht gespeichert werden.", "Datenbankfehler", JOptionPane.ERROR_MESSAGE);
            pruefung.setPruefungsFolge(folgeAlt);
        }
    }

        public void planungsvorratAktualisieren() {
        muendlichePruefungenPanel.planungsvorratAktualisieren();
        vorbereitungsraumPlanungsPanel.ansichtAktualisieren();
    }

    public void aufsichtAendern(VorbereitungsraumTableModel.AufsichtAenderung aenderung) {
        Vorbereitungsraum raum = aenderung.vorbereitungsraum();
        int slot = aenderung.slot();
        Lehrer lehrer = aenderung.lehrer();

        try {
            datenbank.aendereAufsichtVorbereitungsraum(raum, raum.getSlotBeginn(slot), lehrer);
            raum.setAufsicht(slot, lehrer);
            nachPlanungsaenderung();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Die Aufsicht konnte nicht geändert werden.\n" + e.getMessage(), "Datenbankfehler", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void pruefungstagHinzufuegen(LocalDate datum, Pruefungphase pruefungphase) {
        tabbedPane.setSelectedComponent(muendlichePruefungenPanel);
        muendlichePruefungenPanel.pruefungstagHinzufuegen(datum, pruefungphase);
        vorbereitungsraumPlanungsPanel.ansichtAktualisieren();
    }

    public void pruefungstagEntfernen() {
        if (istPruefungsplanungAktiv()) {
            muendlichePruefungenPanel.pruefungstagEntfernen();
            vorbereitungsraumPlanungsPanel.ansichtAktualisieren();
        } else {
            JOptionPane.showMessageDialog(this, "Bitte wechseln Sie zunächst zur Prüfungsplanung.");
        }
    }

    public void vorbereitungsraumHinzufuegen(VorbereitungsraumAnlegenDialog.Eingabe eingabe) {
        if (eingabe.pruefungstag().hatVorbereitungsraum(eingabe.raum())) {
            JOptionPane.showMessageDialog(this, "Der Raum ist an diesem Prüfungstag bereits als Vorbereitungsraum eingerichtet.");
            return;
        }
        Vorbereitungsraum vorbereitungsraum = new Vorbereitungsraum(eingabe.pruefungstag(), eingabe.raum());
        try {
            datenbank.fuegeVorbereitungsraumHinzu(vorbereitungsraum);
            vorbereitungsraum.getPruefungstag().vorbereitungsraumHinzufuegen(vorbereitungsraum);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Der Vorbereitungsraum konnte nicht angelegt werden.\n" + e.getMessage(), "Datenbankfehler", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void vorbereitungsraumEntfernen(Vorbereitungsraum vorbereitungsraum) {
        if (vorbereitungsraum == null) return;
        try {
            datenbank.loescheVorbereitungsraum(vorbereitungsraum);
            Pruefungstag pt = vorbereitungsraum.getPruefungstag();
            pt.vorbereitungsraumEntfernen(vorbereitungsraum);
            vorbereitungsraumPlanungsPanel.ansichtAktualisieren();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Vorbereitungsraum konnte nicht entfernt werden", "Datenbankfehler", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void datumPruefungstagAendern() {
        if (istPruefungsplanungAktiv()) {
            muendlichePruefungenPanel.datumPruefungstagAendern();
            vorbereitungsraumPlanungsPanel.ansichtAktualisieren();
        } else {
            JOptionPane.showMessageDialog(this, "Bitte wechseln Sie zunächst zur Prüfungsplanung.");
        }
    }

    public boolean istPruefungsplanungAktiv() {
        return tabbedPane.getSelectedComponent() == muendlichePruefungenPanel;
    }

}
