package de.abiturplanung.model;

import de.abiturplanung.gui.planung.Hilfsmittel;

import javax.swing.*;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Vorbereitungsraum {
    private Long iD;
    public static final int SLOTDAUER = 30;
    private final Pruefungstag pruefungstag;
    private final Raum raum;
    private final Map<LocalTime, Lehrer> aufsichtenMap = new HashMap<>();

//    public record Aufsicht (Pruefungstag pruefungungstag, LocalTime beginn, Lehrer aufsicht, Raum raum) { }

    public Vorbereitungsraum(Pruefungstag pruefungstag, Raum raum) {
        this.pruefungstag = pruefungstag;
        this.raum = raum;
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
        setAufsicht(getSlotBeginn(slot), lehrer);
    }

    public void setAufsicht(LocalTime start, Lehrer lehrer) {
        if (lehrer == null) {
            aufsichtenMap.remove(start);
        } else {
            aufsichtenMap.put(start, lehrer);
        }
    }

    public Lehrer getAufsicht(int slot) {
        return aufsichtenMap.get(getSlotBeginn(slot));
    }

    public void entferneUngueltigeAufsichten() {
        aufsichtenMap.keySet().removeIf(zeit -> zeit.isBefore(getBeginn()) || !zeit.isBefore(getEnde()));
    }

    public Pruefungstag getPruefungstag() {
        return pruefungstag;
    }

    public Raum getRaum() {
        return raum;
    }

    public LocalTime getBeginn() {
        return pruefungstag.getStartzeit().minusMinutes(SLOTDAUER);
    }

    public LocalTime getEnde() {
        return pruefungstag.getEndzeit();
    }

    public int getAnzahlZeitslots() {
        return berechneAnzahlZeitslots(getBeginn(), getEnde());
    }

    public LocalTime getSlotBeginn(int slot) {
        return getBeginn().plusMinutes(slot * (long) SLOTDAUER);
    }

    public int getAufsichtsSlot(LocalTime slotBeginn) {
        int anzahlZeitslots = berechneAnzahlZeitslots(pruefungstag.getStartzeit(), pruefungstag.getEndzeit());
        LocalTime start = pruefungstag.getStartzeit();
        int slot = 0;
        while(start.isBefore(slotBeginn)){
            start.plusMinutes(SLOTDAUER);
            slot++;
        }
        return slot;
    }

    public LocalTime getSlotEnde(int slot) {
        return getSlotBeginn(slot).plusMinutes(SLOTDAUER);
    }
}
