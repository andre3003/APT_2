package de.abiturplanung.model;
import de.abiturplanung.Utilities;
import de.abiturplanung.gui.planung.Pruefungphase;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Pruefungstag {
    private Long iD;
    private LocalDate datum;
    private int anzahlPlanungsspalten;
    private LocalTime startzeit;
    private LocalTime endzeit; //Ist der Beginn(!) des letzten Prüfungsblocks
    private final List<Vorbereitungsraum> vorbereitungsraeume = new ArrayList<>();
    private Pruefungphase pruefungphase;

    public Pruefungstag(LocalDate datum, LocalTime startzeit, LocalTime endzeit, int planungsspalten) {
        this.datum = datum;
        this.startzeit = startzeit;
        this.endzeit = endzeit;
        this.anzahlPlanungsspalten = planungsspalten;
    }

    public Pruefungstag(LocalDate datum, LocalTime startzeit, LocalTime endzeit, int planungsspalten, Pruefungphase pruefungphase) {
        this.datum = datum;
        this.startzeit = startzeit;
        this.endzeit = endzeit;
        this.anzahlPlanungsspalten = planungsspalten;
        this.pruefungphase = pruefungphase;
    }

    public Pruefungphase getPruefungsphase() {
        return pruefungphase;
    }

    public void setPruefungsphase(Pruefungphase pruefungphase) {
        this.pruefungphase = pruefungphase;
    }

    public LocalDate getDatum() {
        return datum;
    }

    public LocalTime getStartzeit() {
        return startzeit;
    }

    public void setStartzeit(LocalTime startzeit) {
        this.startzeit = startzeit;
    }

    public LocalTime getEndzeit() {
        return endzeit;
    }

    public void setEndzeit(LocalTime endzeit) {
        this.endzeit = endzeit;
    }

    public int getAnzahlPlanungsspalten() {
        return anzahlPlanungsspalten;
    }

    public void setAnzahlPlanungsspalten(int anzahlPlanungsspalten) {
        this.anzahlPlanungsspalten = anzahlPlanungsspalten;
    }

    public void setDatum(LocalDate datum) {
        this.datum = datum;
    }

    public void vorbereitungsraumHinzufuegen(Vorbereitungsraum vorbereitungsraum) {
        if (vorbereitungsraum.getPruefungstag() != this) {
            throw new IllegalArgumentException("Der Vorbereitungsraum gehört zu einem anderen Prüfungstag.");
        }
        if (hatVorbereitungsraum(vorbereitungsraum.getRaum())) {
            throw new IllegalArgumentException("Der Raum ist an diesem Prüfungstag bereits als Vorbereitungsraum eingerichtet.");
        }
        vorbereitungsraeume.add(vorbereitungsraum);
    }

    public List<Vorbereitungsraum> gibVorbereitungsraeume() {
        return Collections.unmodifiableList(vorbereitungsraeume);
    }

    public Vorbereitungsraum gibVorbereitungsraumMitId(Long iD) {
        if (iD == null) return null;
        for (Vorbereitungsraum raum : vorbereitungsraeume) {
            if (Objects.equals(raum.getiD(), iD)) {
                return raum;
            }
        }
        return null;
    }

    public boolean hatVorbereitungsraum(Raum raum) {
        for (Vorbereitungsraum vorbereitungsraum : vorbereitungsraeume) {
            if (vorbereitungsraum.getRaum().equals(raum)) {
                return true;
            }
        }
        return false;
    }

    public void vorbereitungsraumEntfernen(Vorbereitungsraum vorbereitungsraum) {
        vorbereitungsraeume.remove(vorbereitungsraum);
    }

    public Long getiD() {
        return iD;
    }

    public void setiD(Long iD) {
        this.iD = iD;
    }

    @Override
    public String toString() {
        return Utilities.formatiereDatum(datum);
    }
}