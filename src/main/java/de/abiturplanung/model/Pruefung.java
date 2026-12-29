package de.abiturplanung.model;

import de.abiturplanung.gui.planung.Pruefungsanlass;

import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

public class Pruefung implements Event {

    private final Schueler schueler;
    private Kurs kurs;
    private Lehrer pruefer;
    private Lehrer schriftfuehrer;
    private Lehrer vorsitz;
    private Abiturfach abiturfach;
    private Pruefungsform pruefungsform;
    private Pruefungstag pruefungstag;
    private LocalTime beginn;
    private Raum raum;
    private Integer planungsspalte;
    private Long pruefungId;
    private String pruefungsFolge;
    private Pruefungsanlass pruefungsanlass = Pruefungsanlass.REGULAER;

    public Pruefung(Schueler schueler, Kurs kurs, Lehrer pruefer, Abiturfach abiturfach) {
        this.schueler = schueler;
        this.kurs = kurs;
        this.pruefer = pruefer;
        this.abiturfach = abiturfach;
        if (abiturfach == Abiturfach.AB4)
            pruefungsform = Pruefungsform.MUENDLICH;
        else
            pruefungsform = Pruefungsform.SCHRIFTLICH;
    }

    public Pruefungsanlass getPruefungsanlass() {
        return pruefungsanlass;
    }

    public void setAbiturfach(Abiturfach abiturfach) {
        this.abiturfach = abiturfach;
    }

    public void setPruefungsanlass(Pruefungsanlass pruefungsanlass) {
        this.pruefungsanlass = pruefungsanlass;
    }

    public String getPruefungsFolge() {
        return pruefungsFolge;
    }

    public void setPruefungsFolge(String pruefungsFolge) {
        this.pruefungsFolge = pruefungsFolge;
    }

    public Long getPruefungId() {
        return pruefungId;
    }

    public void setPruefungId(Long pruefungId) {
        this.pruefungId = pruefungId;
    }

    public Integer getPlanungsspalte() {
        return planungsspalte;
    }

    @Override
    public boolean benoetigtSicherheitsabstand() {
        return true;
    }

    public void setPlanungsspalte(Integer planungsspalte) {
        this.planungsspalte = planungsspalte;
    }

    public void setKurs(Kurs kurs) {
        this.kurs = kurs;
    }

    public Abiturfach getAbiturfach() {
        return abiturfach;
    }

    public Schueler getSchueler() {
        return schueler;
    }

    public Kurs getKurs() {
        return kurs;
    }

    public Lehrer getPruefer() {
        return pruefer;
    }

    public void setPruefer(Lehrer pruefer) {
        this.pruefer = pruefer;
    }

    public Lehrer getSchriftfuehrer() {
        return schriftfuehrer;
    }

    public void setSchriftfuehrer(Lehrer schriftfuehrer) {
        this.schriftfuehrer = schriftfuehrer;
    }

    public Lehrer getVorsitz() {
        return vorsitz;
    }

    public void setVorsitz(Lehrer vorsitz) {
        this.vorsitz = vorsitz;
    }

    public Pruefungsform getPruefungsform() {
        return pruefungsform;
    }

    public void setPruefungsform(Pruefungsform pruefungsform) {
        this.pruefungsform = pruefungsform;
    }



    public Pruefungstag getPruefungstag() {
        return pruefungstag;
    }

    public void setPruefungstag(Pruefungstag pruefungstag) {
        this.pruefungstag = pruefungstag;
    }

    public LocalTime getBeginn() {
        return beginn;
    }

    public LocalTime getEnde() {
        if (beginn == null) {
            return null;
        }
        return beginn.plusMinutes(30);
    }

    @Override
    public List<Lehrer> getLehrer() {
        return Stream.of(pruefer, vorsitz, schriftfuehrer)
                .filter(Objects::nonNull)
                .toList();
    }

    public void setBeginn(LocalTime beginn) {
        this.beginn = beginn;
    }

    public Raum getRaum() {
        return raum;
    }

    public void setRaum(Raum raum) {
        this.raum = raum;
    }

    public String getBeschreibung() {
        return getSchueler().getNachname() + " - " + getBeginn() + " - Spalte " + getPlanungsspalte();
    }

    public boolean istTerminiert() {
        return pruefungstag != null && beginn != null;
    }

    public boolean istKommissionVollstaendig() {
        return pruefer != null && schriftfuehrer != null && vorsitz != null;
    }

    public boolean istVollstaendigGeplant() {
        return istTerminiert() && istKommissionVollstaendig() && raum != null;
    }
}