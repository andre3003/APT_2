package de.abiturplanung.model;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;

public class Aufsicht implements Event{
    private final Vorbereitungsraum vorbereitungsraum;
    private final LocalTime beginn;
    private Lehrer lehrer;

    public Aufsicht(LocalTime beginn, Lehrer lehrer, Vorbereitungsraum vorbereitungsraum) {
        this.beginn = beginn;
        this.lehrer = lehrer;
        this.vorbereitungsraum = vorbereitungsraum;
    }

    @Override
    public Pruefungstag getPruefungstag() {
        return vorbereitungsraum.getPruefungstag();
    }

    @Override
    public LocalTime getBeginn() {
        return beginn;
    }

    @Override
    public LocalTime getEnde() {
        return beginn.plusMinutes(Vorbereitungsraum.SLOTDAUER);
    }

    @Override
    public List<Lehrer> getLehrer() {
        return List.of(lehrer);
    }

    @Override
    public Raum getRaum() {
        return vorbereitungsraum.getRaum();
    }

    public String getBeschreibung() {
        return "Aufsicht - " + getBeginn() + " - Raum " + getRaum().getBezeichnung();
    }

    @Override
    public boolean benoetigtSicherheitsabstand() {
        return false;
    }

    public Lehrer getLehrerDerAufsicht() {
        return lehrer;
    }

    public void setLehrer(Lehrer lehrer) {
        this.lehrer = Objects.requireNonNull(lehrer);
    }
}
