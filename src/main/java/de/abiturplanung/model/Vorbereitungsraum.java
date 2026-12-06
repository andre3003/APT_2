package de.abiturplanung.model;

import java.time.Duration;
import java.time.LocalTime;

public class Vorbereitungsraum {
    private Long iD;
    public static final int SLOTDAUER = 30;
    private final Pruefungstag pruefungstag;
    private final Raum raum;
    private final LocalTime beginn;
    private Lehrer [] aufsichten;

    public Vorbereitungsraum(Pruefungstag pruefungstag, Raum raum, LocalTime beginn, LocalTime ende) {
        this(pruefungstag, raum, beginn, berechneAnzahlZeitslots(beginn, ende));
    }

    public Vorbereitungsraum(Pruefungstag pruefungstag, Raum raum, LocalTime beginn, int anzahlZeitslots) {
        if (anzahlZeitslots <= 0) {
            throw new IllegalArgumentException("Die Anzahl der Zeitslots muss positiv sein.");
        }
        this.pruefungstag = pruefungstag;
        this.raum = raum;
        this.beginn = beginn;
        aufsichten = new Lehrer[anzahlZeitslots];
    }

    public Long getiD() {
        return iD;
    }

    public void setiD(Long iD) {
        this.iD = iD;
    }

    public static int berechneAnzahlZeitslots(LocalTime beginn, LocalTime ende) {
        if (!ende.isAfter(beginn)) {
            throw new IllegalArgumentException("Das Ende muss nach dem Beginn liegen.");
        }
        long minuten = Duration.between(beginn, ende).toMinutes();
        return (int) Math.ceil(minuten / (double) SLOTDAUER);
    }

    public void setAufsicht(int slot, Lehrer lehrer) {
        aufsichten[slot] = lehrer;
    }

    public Lehrer getAufsicht(int slot){
        return aufsichten[slot];
    }

    public Pruefungstag getPruefungstag() {
        return pruefungstag;
    }

    public Raum getRaum() {
        return raum;
    }

    public LocalTime getBeginn() {
        return beginn;
    }

    public LocalTime getEnde() {
        return beginn.plusMinutes((long) aufsichten.length * SLOTDAUER);
    }

    public int getAnzahlZeitslots() {
        return aufsichten.length;
    }

    public LocalTime getSlotBeginn(int slot) {
        if (slot < 0 || slot >= aufsichten.length) {
            throw new IndexOutOfBoundsException("Ungültiger Zeitslot: " + slot);
        }
        return beginn.plusMinutes((long) slot * SLOTDAUER);
    }

    public LocalTime getSlotEnde(int slot) {
        return getSlotBeginn(slot).plusMinutes(SLOTDAUER);
    }
}
