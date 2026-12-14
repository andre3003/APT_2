package de.abiturplanung.model;

import java.time.LocalTime;
import java.util.List;

public interface Event {

    Pruefungstag getPruefungstag();
    LocalTime getBeginn();
    LocalTime getEnde();
    List<Lehrer> getLehrer();
    Raum getRaum();
    default Integer getPlanungsspalte() {
        return -1;
    }
    boolean benoetigtSicherheitsabstand();

    String getBeschreibung();
}
