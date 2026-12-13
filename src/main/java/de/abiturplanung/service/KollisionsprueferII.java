package de.abiturplanung.service;
import de.abiturplanung.model.*;
import java.time.Duration;
import java.time.LocalTime;
import java.util.*;

public class KollisionsprueferII {
    Abitur abitur;

    public KollisionsprueferII(Abitur abitur) {
        this.abitur = abitur;
    }

    private boolean zeitlichRelevant(Pruefung preufung, Vorbereitungsraum raum, int slot) {
        if (preufung.getPruefungstag() == null || raum.getPruefungstag() == null
                || preufung.getBeginn() == null || raum.getBeginn() == null) {
            return false;
        }
        // Nur Prüfungen am selben Tag können kollidieren
        if (!preufung.getPruefungstag().equals(raum.getPruefungstag().getDatum())) {
            return false;
        }
        LocalTime aufsichtBeginn = raum.getSlotBeginn(slot);
        long minutenAbstand = Math.abs(Duration.between(preufung.getBeginn(), aufsichtBeginn).toMinutes()); //Math.abs entfernt ein mögliches negatives Vorzeichen bei der Berechnung des Minutenabstandes.
        return minutenAbstand <= 60;
    }

    public boolean pruefeKollision(Pruefung preufung, int slot, Vorbereitungsraum raum) {
        if (!zeitlichRelevant(preufung, raum, slot)) {
            return false;
        }
        return pruefePersonalkollision(preufung, raum, slot);
    }

    private boolean pruefePersonalkollision(Pruefung pruefung, Vorbereitungsraum raum, int slot) {
        Set<String> kommission = new HashSet<>();
        if (pruefung.getPruefer() != null) {
            kommission.add(pruefung.getPruefer().getKuerzel());
        }
        if (pruefung.getVorsitz() != null) {
            kommission.add(pruefung.getVorsitz().getKuerzel());
        }
        if (pruefung.getSchriftfuehrer() != null) {
            kommission.add(pruefung.getSchriftfuehrer().getKuerzel());
        }
        return (raum.getAufsicht(slot) != null && kommission.contains(raum.getAufsicht(slot).getKuerzel()));
    }

    //Ermittelt die Kollisionen für einen Slot:
    public List<Pruefung> findeKollisionen(int slot, Vorbereitungsraum raum) {
        List<Pruefung> pruefungen = abitur.getPruefungen();
        List<Pruefung> kollisionen = new ArrayList<>();
        for (Pruefung pruefung : pruefungen) {
            if (pruefeKollision(pruefung, slot, raum)) {
                kollisionen.add(pruefung);
            }
        }
        return kollisionen;
    }

    public  Map<Vorbereitungsraum, Map<Integer, List<Pruefung>>> findeAlleKollisionen() {
        Map<Vorbereitungsraum, Map<Integer, List<Pruefung>>> alleKollisionen = new HashMap<>();
        List<Vorbereitungsraum> raeume = new ArrayList<>();
        List<Pruefungstag> pruefungstage = abitur.getPruefungstage();
        for (Pruefungstag pt : pruefungstage) {
            raeume.addAll(pt.gibVorbereitungsraeume());
        }
        for (Vorbereitungsraum raum : raeume) {
            Map<Integer, List<Pruefung>> kollisionen = new HashMap<>();
            for (int i = 0; i < raum.getAnzahlZeitslots(); i++) {
                if (!findeKollisionen(i, raum).isEmpty()) {
                    kollisionen.put(i, findeKollisionen(i, raum)); //Das ist die Map für einen Zeitslot!!!!
                }
            }
            if (!kollisionen.isEmpty()) {
                alleKollisionen.put(raum, kollisionen);
            }
        }
        return alleKollisionen;
    }
}
