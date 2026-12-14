package de.abiturplanung.service;

import de.abiturplanung.model.Abitur;
import de.abiturplanung.model.Event;
import java.util.*;

public class Kollisionspruefer {
    private final Abitur abitur;
    private final int  standardabstand = 60;
    private final Map<Event, List<Event>> kollisionen = new HashMap<>();

    public Kollisionspruefer(Abitur abitur) {
        this.abitur = abitur;
    }

    private boolean zeitlichRelevant(Event a, Event b) {
        // Nur zeitlich eingeplante Events berücksichtigen
        if (a.getPruefungstag() == null || b.getPruefungstag() == null
                || a.getBeginn() == null || b.getBeginn() == null
                || a.getEnde() == null || b.getEnde() == null) {
            return false;
        }
        // Nur Events am selben Tag können kollidieren
        if (!a.getPruefungstag().equals(b.getPruefungstag())) {
            return false;
        }

        // Sicherheitsabstand bestimmen
        int abstand = a.benoetigtSicherheitsabstand() || b.benoetigtSicherheitsabstand() ? standardabstand : 0;

        // Prüfungen derselben Planungsspalte benötigen keinen Sicherheitsabstand
        if (a.getPlanungsspalte() != -1 && a.getPlanungsspalte() == b.getPlanungsspalte()) {
            abstand = 0;
        }

        // Zeitliche Überschneidung unter Berücksichtigung des Sicherheitsabstands
        return a.getBeginn().isBefore(b.getEnde().plusMinutes(abstand))
                && b.getBeginn().isBefore(a.getEnde().plusMinutes(abstand));
    }

    private boolean pruefePersonalkollision(Event a, Event b) { //disjoint prüft, ob beide Listen kein gemeinsames Element haben
        return !Collections.disjoint(a.getLehrer(), b.getLehrer());
    }

//    private boolean pruefeRaumkollision(Event a, Event b) {
//        return a.getRaum() != null && a.getRaum().equals(b.getRaum())
//                && a.getBeginn().isBefore(b.getEnde())
//                && b.getBeginn().isBefore(a.getEnde());
//    }

    private boolean pruefeRaumkollision(Event a, Event b) {
        return a.getRaum() != null && a.getRaum().equals(b.getRaum());
    }

    public boolean pruefeKollision(Event a, Event b) {
        if (!zeitlichRelevant(a, b)) {
            return false;
        }
        return pruefePersonalkollision(a, b) || pruefeRaumkollision(a, b);
    }

    public List<Event> gibKollisionen(Event event) {
        List<Event> result = kollisionen.getOrDefault(event, Collections.emptyList());
        return result;
    }

    public void findeAlleKollisionen() {
        kollisionen.clear();
        List<Event> events = abitur.gibAlleEvents();
        for (int i = 0; i < events.size(); i++) {
            Event a = events.get(i);
            for (int j = i + 1; j < events.size(); j++) {
                Event b = events.get(j);
                if (pruefeKollision(a, b)) {
                    kollisionen.computeIfAbsent(a, e -> new ArrayList<>()).add(b);
                    kollisionen.computeIfAbsent(b, e -> new ArrayList<>()).add(a);
                }
            }
        }
    }
}
