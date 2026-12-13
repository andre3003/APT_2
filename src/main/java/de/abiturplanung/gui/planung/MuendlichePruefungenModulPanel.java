package de.abiturplanung.gui.planung;

import de.abiturplanung.gui.dialogs.VorbereitungsraumAnlegenDialog;
import de.abiturplanung.gui.model.VorbereitungsraumTableModel;
import de.abiturplanung.model.*;
import de.abiturplanung.persistence.Datenbank;
import de.abiturplanung.service.KollisionsprueferII;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class MuendlichePruefungenModulPanel extends JPanel {
    private final MuendlichePruefungenPanel muendlichePruefungenPanel;
    private final VorbereitungsraumPlanungsPanel vorbereitungsraumPlanungsPanel;
    private JTabbedPane tabbedPane;
    private final Abitur abitur;
    private final Datenbank datenbank;
    private KollisionsprueferII kollisionsprueferII;

    public MuendlichePruefungenModulPanel(Abitur abitur, Datenbank datenbank) {
        this.setLayout(new BorderLayout());
        this.abitur = abitur;
        this.datenbank = datenbank;
        muendlichePruefungenPanel = new MuendlichePruefungenPanel(abitur, datenbank);
        vorbereitungsraumPlanungsPanel = new VorbereitungsraumPlanungsPanel(abitur, this::vorbereitungsraumHinzufuegen, this::aufsichtAendern, this::vorbereitungsraumEntfernen);
        kollisionsprueferII = new KollisionsprueferII(abitur);
        tabbedPane = new JTabbedPane();
        tabbedPane.add("Prüfungsplanung", muendlichePruefungenPanel);
        tabbedPane.add("Vorbereitungsraum", vorbereitungsraumPlanungsPanel);
        this.add(tabbedPane, BorderLayout.CENTER);
        muendlichePruefungenPanel.setzeNachZeitrasterAenderung(vorbereitungsraumPlanungsPanel::ansichtAktualisieren);
        muendlichePruefungenPanel.setzeAufsichtenKollisionenAktualisieren(this::setzeKollisionen);
        setzeKollisionen();
    }

    public void setzeKollisionen() {
        Map<Vorbereitungsraum, Map<Integer, List<Pruefung>>> alleKollisionen = kollisionsprueferII.findeAlleKollisionen();
        for (var eintrag : alleKollisionen.entrySet()) {
            Vorbereitungsraum raum = eintrag.getKey();
            Map<Integer, List<Pruefung>> kollisionen = eintrag.getValue();
            vorbereitungsraumPlanungsPanel.setzeKollisionen(raum, kollisionen);
        }
    }

    public void ansichtAktualisieren() {
        muendlichePruefungenPanel.ansichtAktualisieren();
        vorbereitungsraumPlanungsPanel.ansichtAktualisieren();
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
            List<Pruefung> kollisionen = kollisionsprueferII.findeKollisionen(slot, raum);
            vorbereitungsraumPlanungsPanel.aendereKollisionen(raum, kollisionen, slot);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Die Aufsicht konnte nicht geändert werden.\n" + e.getMessage(), "Datenbankfehler", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void pruefungstagHinzufuegen(LocalDate datum) {
        tabbedPane.setSelectedComponent(muendlichePruefungenPanel);
        muendlichePruefungenPanel.pruefungstagHinzufuegen(datum);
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
            muendlichePruefungenPanel.datumPreufungstagAendern();
            vorbereitungsraumPlanungsPanel.ansichtAktualisieren();
        } else {
            JOptionPane.showMessageDialog(this, "Bitte wechseln Sie zunächst zur Prüfungsplanung.");
        }
    }

    public boolean istPruefungsplanungAktiv() {
        return tabbedPane.getSelectedComponent() == muendlichePruefungenPanel;
    }

}
