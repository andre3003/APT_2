package de.abiturplanung.gui.planung;

import de.abiturplanung.model.Fach;
import de.abiturplanung.model.Kurs;
import de.abiturplanung.model.Kursart;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Abiturklausur {

    private Long id;
    private Fach fach;
    private Kursart kursart;
    private Integer bearbeitungszeit;
    private Integer auswahlzeit;
    private boolean externeZweitkorrektur;
    private List<Hilfsmittel> hilfsmittel = new ArrayList<>();
    private SchriftlicherPruefungstag pruefungstag;
    private List<Kurs> abikurse;

    public Abiturklausur(Fach fach, Kursart kursart) {
        this.fach = Objects.requireNonNull(fach);
        this.kursart = Objects.requireNonNull(kursart);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Fach getFach() {
        return fach;
    }

    public Kursart getKursart() {
        return kursart;
    }

    public Integer getBearbeitungszeit() {
        return bearbeitungszeit;
    }

    public void setBearbeitungszeit(Integer bearbeitungszeit) {
        pruefeZeit(bearbeitungszeit);
        this.bearbeitungszeit = bearbeitungszeit;
    }

    public Integer getAuswahlzeit() {
        return auswahlzeit;
    }

    public void setAuswahlzeit(Integer auswahlzeit) {
        pruefeZeit(auswahlzeit);
        this.auswahlzeit = auswahlzeit;
    }

    public boolean isExterneZweitkorrektur() {
        return externeZweitkorrektur;
    }

    public void setExterneZweitkorrektur(boolean externeZweitkorrektur) {
        this.externeZweitkorrektur = externeZweitkorrektur;
    }

    public List<Hilfsmittel> getHilfsmittel() {
        return hilfsmittel;
    }

    public void addHilfsmittel(Hilfsmittel hilfsmittel) {
        if (!this.hilfsmittel.contains(hilfsmittel)) {
            this.hilfsmittel.add(hilfsmittel);
        }
    }

    public SchriftlicherPruefungstag getPruefungstag() {
        return pruefungstag;
    }

    void setPruefungstag(SchriftlicherPruefungstag pruefungstag) {
        this.pruefungstag = pruefungstag;
    }

    private void pruefeZeit(Integer minuten) {
        if (minuten != null && minuten < 0) {
            throw new IllegalArgumentException("Eine Zeitangabe darf nicht negativ sein.");
        }
    }

    public void addAbikurs(Kurs kurs) {
        if (kurs == null) {
            return;
        }
        abikurse.add(kurs);
    }

    public List<Kurs> getAbikurse() {
        return abikurse;
    }

    public void setAbikurse(List<Kurs> kurse) {
        abikurse = kurse;
    }
}