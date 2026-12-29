package de.abiturplanung.model;

import de.abiturplanung.gui.planung.*;
import de.config.Schuldaten;

import java.time.LocalDate;
import java.util.*;

public class Abitur {

    private int abiturjahrgang;

    private final Schuldaten schuldaten = new Schuldaten();

    private final List<Schueler> schuelerList = new ArrayList<>();

    private final List<Lehrer> lehrer = new ArrayList<>();

    private final List<Kurs> kurse = new ArrayList<>();

    private final List<Pruefung> pruefungen = new ArrayList<>();

    private final List<Raum> raeume = new ArrayList<>();

    private final List<Fach> faecher = new ArrayList<>();

    private final List<Pruefungstag> pruefungstage = new ArrayList<>();

    private final List<SchriftlicherPruefungstag> schriftlichePruefungstage = new ArrayList<>();

    private List<Hilfsmittel> hilfsmittel = new ArrayList<>();

    private List<Fach> moderneFremdsprachen = new ArrayList<>();

    public List<Pruefungstag> getPruefungstage() {
        return Collections.unmodifiableList(pruefungstage);
    }

    public void addSchriftlicherPruefungstag(SchriftlicherPruefungstag pruefungstag) {
        Objects.requireNonNull(pruefungstag);
        schriftlichePruefungstage.add(pruefungstag);
        schriftlichePruefungstage.sort(Comparator.comparing(SchriftlicherPruefungstag::getDatum));
    }

    public List<SchriftlicherPruefungstag> getSchriftlichePruefungstage() {
        return Collections.unmodifiableList(schriftlichePruefungstage);
    }

    public void aendereSchriftlicherPruefungstag(SchriftlicherPruefungstag pruefungstag, LocalDate datum) {
        pruefungstag.setDatum(datum);
        schriftlichePruefungstage.sort(Comparator.comparing(SchriftlicherPruefungstag::getDatum));
    }

    public void loescheSchriftlicherPruefungstag(SchriftlicherPruefungstag pruefungstag) {
        schriftlichePruefungstage.remove(pruefungstag);
    }

    public void setAbiturjahrgang(int jahrgang) {
        this.abiturjahrgang = jahrgang;
    }

    public void addHilfsmittel(Hilfsmittel hilfsmittel) {
        this.hilfsmittel.add(hilfsmittel);
    }

    public List<Hilfsmittel> getHilfsmittel() {
        return hilfsmittel;
    }

    public void addPruefungstag(Pruefungstag pruefungstag) {
        pruefungstage.add(pruefungstag);
        pruefungstage.sort(Comparator.comparing(Pruefungstag::getDatum));
    }

    public void aenderePruefungstag(Pruefungstag pruefungstag, LocalDate date) {
        pruefungstag.setDatum(date);
        pruefungstage.sort(Comparator.comparing(Pruefungstag::getDatum));
    }

    public ArrayList<Pruefung> loeschePruefungstag(Pruefungstag pruefungstag, boolean kommissionenBehalten) {
        ArrayList<Pruefung> result = new ArrayList<>();
        LocalDate datum = pruefungstag.getDatum();
        for (Pruefung pruefung : pruefungen) {
            if (datum.equals(pruefung.getPruefungstag())) {
                pruefung.setPruefungstag(null);
                pruefung.setBeginn(null);
                pruefung.setPlanungsspalte(null);
                pruefung.setRaum(null);

                if (!kommissionenBehalten) {
                    pruefung.setPruefer(null);
                    pruefung.setSchriftfuehrer(null);
                    pruefung.setVorsitz(null);
                }
                result.add(pruefung);
            }

        }
        pruefungstage.remove(pruefungstag);
        return result;
    }

    public void schuelerLoeschen(String schildId) {
        Schueler schueler = findeSchueler(schildId);
        if (schueler == null) {
            return;
        }
        pruefungen.removeIf(pruefung -> pruefung.getSchueler().equals(schueler));
        schuelerList.remove(schueler);
    }

    public void addSchueler(Schueler neuerSchueler) {
        schuelerList.add(neuerSchueler);
    }

    public void aendereSchueler(Schueler schueler, String nachname, String vorname, LocalDate geburtsdatum, Geschlecht geschlecht) {
        schueler.aktualisiereStammdaten(nachname, vorname, geburtsdatum, geschlecht);
        schuelerList.sort(Comparator.comparing(Schueler::getNachname, String.CASE_INSENSITIVE_ORDER).thenComparing(Schueler::getVorname, String.CASE_INSENSITIVE_ORDER).thenComparing(Schueler::getSchildId));
    }

    public boolean aendereLehrer(Lehrer lehrer, String nachname, String vorname, Amtsbezeichnung amtsbezeichnung, List<Fach> fakultas) {
        Lehrer l = findeLehrer(lehrer.getKuerzel());
        if (l == null) {
            return false;
        }
        l.aktualisiereStammdaten(l.getAnrede(), nachname, vorname, amtsbezeichnung);
        l.aktualisiereFakultas(fakultas);
        sortiereLehrer();
        return true;
    }

    public int getAbiturjahrgang() {
        return abiturjahrgang;
    }

    public void lehrerLoeschen(String kuerzel) {
        Lehrer l = findeLehrer(kuerzel);
        lehrer.remove(l);
        sortiereLehrer();
    }

    public void addLehrer(Lehrer lehrer) {
        this.lehrer.add(lehrer);
    }

    public void addFach(Fach fach) {
        faecher.add(fach);
    }

    public void addKurs(Kurs kurs) {
        this.kurse.add(kurs);
    }

    public void addRaum(Raum raum) {
        raeume.add(raum);
    }

    public void addPruefung(Pruefung pruefung) {
        pruefungen.add(pruefung);
        pruefung.getSchueler().addPruefung(pruefung);
    }

    public List<Schueler> getSchuelerList() {
        return Collections.unmodifiableList(schuelerList);
    }

    public List<Lehrer> getLehrer() {
        return Collections.unmodifiableList(lehrer);
    }

    public List<Kurs> getKurse() {
        return Collections.unmodifiableList(kurse);
    }

    public List<Pruefung> getPruefungen() {
        return Collections.unmodifiableList(pruefungen);
    }

    public List<Pruefung> gibPruefungenAB4Sortiert() {
        return pruefungen.stream().filter(p -> p.getAbiturfach() == Abiturfach.AB4).sorted(Comparator.comparing((Pruefung p) -> p.getSchueler().getNachname()).thenComparing(p -> p.getSchueler().getVorname())).toList();
    }

    public List<Raum> getRaeume() {
        return Collections.unmodifiableList(raeume);
    }

    public List<Fach> getFaecher() {
        return Collections.unmodifiableList(faecher);
    }

    public Schueler findeSchueler(String nachname, String vorname, LocalDate geburtsdatum) {
        for (Schueler schueler : schuelerList) {
            if (schueler.getNachname().equalsIgnoreCase(nachname) && schueler.getVorname().equalsIgnoreCase(vorname) && Objects.equals(schueler.getGeburtsdatum(), geburtsdatum)) {
                return schueler;
            }
        }
        return null;
    }

    public Schueler findeSchueler(String schildId) {
        for (Schueler schueler : schuelerList) {
            if (schueler.getSchildId().equals(schildId)) {
                return schueler;
            }
        }
        return null;
    }

    public Lehrer findeLehrer(String kuerzel) {
        for (Lehrer lehrer : lehrer) {
            if (lehrer.getKuerzel().equalsIgnoreCase(kuerzel)) {
                return lehrer;
            }
        }
        return null;
    }

    public Fach findeFach(String kuerzel) {
        for (Fach fach : faecher) {
            if (fach.getKuerzel().equalsIgnoreCase(kuerzel)) {
                return fach;
            }
        }
        return null;
    }

    public Kurs findeKurs(String bezeichnung) {
        String gesucht = normalisiere(bezeichnung);
        for (Kurs kurs : kurse) {
            if (normalisiere(kurs.getBezeichnung()).equalsIgnoreCase(gesucht)) {
                return kurs;
            }
        }
        return null;
    }

    public Pruefungstag findePruefungstagMitId(Long id) {
        for (Pruefungstag pt : pruefungstage) {
            if (pt.getiD() == id) {
                return pt;
            }
        }
        return null;
    }

    public Pruefungstag findePruefungstagUeberDatum(LocalDate datum) {
        for (Pruefungstag pt : pruefungstage) {
            if (pt.getDatum().equals(datum)) {
                return pt;
            }
        }
        return null;
    }

    public Raum findeRaum(String bezeichnung) {
        for (Raum raum : raeume) {
            if (raum.getBezeichnung().equalsIgnoreCase(bezeichnung)) {
                return raum;
            }
        }
        return null;
    }

    public Pruefung findePruefung(Schueler schueler, Abiturfach abiturfach) {
        for (Pruefung pruefung : pruefungen) {
            if (pruefung.getSchueler().getSchildId().equals(schueler.getSchildId()) && pruefung.getAbiturfach() == abiturfach) {
                return pruefung;
            }
        }
        return null;
    }

    private String normalisiere(String text) {
        return text.trim().replaceAll("\\s+", " ");
    }

    public void sortiereSchueler() {
        schuelerList.sort(Comparator.comparing(Schueler::getNachname, String.CASE_INSENSITIVE_ORDER).thenComparing(Schueler::getVorname, String.CASE_INSENSITIVE_ORDER));
    }

    public void sortiereFaecher() {
        faecher.sort(Comparator.comparing(Fach::getKuerzel));
    }

    public void sortiereLehrer() {
        lehrer.sort(Comparator.comparing(Lehrer::getNachname, String.CASE_INSENSITIVE_ORDER).thenComparing(Lehrer::getVorname, String.CASE_INSENSITIVE_ORDER));
    }

    public void sortiereRaeume() {
        raeume.sort(Comparator.comparing(Raum::getBezeichnung, String.CASE_INSENSITIVE_ORDER));
    }

    public record LehrerVerwendungen(List<Kurs> kurse, int alsPruefer, int alsVorsitzender, int alsSchriftfuehrer) {

        public boolean istLeer() {
            return kurse.isEmpty() && alsPruefer == 0 && alsVorsitzender == 0 && alsSchriftfuehrer == 0;
        }
    }

    public LehrerVerwendungen findeVerwendungen(String kuerzel) {
        Lehrer lehrer = findeLehrer(kuerzel);

        List<Kurs> verwendeteKurse = new ArrayList<>();
        int alsPruefer = 0;
        int alsVorsitzender = 0;
        int alsSchriftfuehrer = 0;

        for (Kurs kurs : kurse) {
            if (lehrer.equals(kurs.getFachlehrer())) {
                verwendeteKurse.add(kurs);
            }
        }
        for (Pruefung pruefung : getPruefungen()) {
            if (pruefung.getPruefungsform() == Pruefungsform.SCHRIFTLICH) {
                continue;
            }
            if (lehrer.equals(pruefung.getPruefer())) {
                alsPruefer++;
            }
            if (lehrer.equals(pruefung.getVorsitz())) {
                alsVorsitzender++;
            }
            if (lehrer.equals(pruefung.getSchriftfuehrer())) {
                alsSchriftfuehrer++;
            }
        }
        return new LehrerVerwendungen(verwendeteKurse, alsPruefer, alsVorsitzender, alsSchriftfuehrer);
    }

    public void setzeAnzahlAbiturientenProKurs() {
        for (Kurs kurs : kurse) {
            kurs.setAnzahlKlausurschreiber(ermittelechriftlichePruefungenEinesKurses(kurs).size());
        }
    }

    public List<Pruefung> ermittelechriftlichePruefungenEinesKurses(Kurs kurs) {
        List<Pruefung> result = new ArrayList<>();
        for (Pruefung pruefung : pruefungen) {
            if (pruefung.getKurs() == kurs && pruefung.getAbiturfach() != Abiturfach.AB4) {
                result.add(pruefung);
            }
        }
        return result;
    }

    public List<Pruefung> gibSchriftlichePruefungenEinerRaumbelegung(RaumbelegungAbiturklausuren belegung) {
        List<Pruefung> result = new ArrayList<>();
        for (Kurs kurs : belegung.getKurse()) {
            result.addAll(ermittelechriftlichePruefungenEinesKurses(kurs));
        }
        result.sort(Comparator.comparing((Pruefung p) -> p.getSchueler().getNachname()).thenComparing(p -> p.getSchueler().getVorname()));
        return result;
    }

    public List<Kurs> gibSchriftlicheAbiturkurse() {
        List<Kurs> result = new ArrayList<>();
        for (Kurs kurs : kurse) {
            if (kurs.getAnzahlKlausurschreiber() > 0) {
                result.add(kurs);
            }
        }
        return result;
    }

    public void aktualisiereKursAbiturklausurZuordnung() {
        for (SchriftlicherPruefungstag pt : schriftlichePruefungstage) {
            List<Abiturklausur> klausuren = pt.getAbiturklausuren();
            for (Abiturklausur klausur : klausuren) {
                List<Kurs> result = new ArrayList<>();
                for (Kurs kurs : kurse) {
                    if (klausur.getFach().equals(kurs.getFach()) && klausur.getKursart().equals(kurs.getKursart()) && kurs.getAnzahlKlausurschreiber() > 0) {
                        result.add(kurs);
                    }
                }
                klausur.setAbikurse(result);
            }
        }
    }

    public List<Aufsicht> gibAlleAufsichten() {
        List<Aufsicht> alleAufsichten = new ArrayList<>();
        for (Pruefungstag pt : pruefungstage) {
            for (Vorbereitungsraum raum : pt.gibVorbereitungsraeume()) {
                alleAufsichten.addAll(raum.gibAufsichten());
            }
        }
        return alleAufsichten;
    }

    public List<Event> gibAlleEvents() {
        List<Event> alleEvents = new ArrayList<>();
        alleEvents.addAll(gibPruefungenAB4Sortiert());
        alleEvents.addAll(gibAlleAufsichten());
       return alleEvents;
    }

    public Abiturklausur gibAbiturklausurZuKurs(Kurs kurs) {
        for (SchriftlicherPruefungstag pt: schriftlichePruefungstage) {
            for (Abiturklausur klausur : pt.getAbiturklausuren()) {
                if (klausur.getFach().equals(kurs.getFach()) && klausur.getKursart().equals(kurs.getKursart())) {
                    return klausur;
                }
            }
        }
        return null;
    }

    public List<Kurs> gibKurseEinerAbiturklausur(Abiturklausur klausur) {
        return kurse.stream()
                .filter(kurs -> klausur.getFach().equals(kurs.getFach()) && klausur.getKursart().equals(kurs.getKursart()))
                .toList();
    }

    public de.config.Schuldaten getSchuldaten() {
        return schuldaten;
    }

    public List<Pruefungstag> gibPruefungstage(Pruefungphase pruefungphase) {
        return pruefungstage.stream().filter( p -> p.getPruefungsphase() == pruefungphase).toList();
    }

    public List<Pruefung> gibPruefungen(Pruefungphase pruefungphase) {
        return pruefungen.stream().filter(p -> switch (pruefungphase) {
            case MUENDLICH_AB4 ->
                    p.getPruefungsform() == Pruefungsform.MUENDLICH && p.getAbiturfach() == Abiturfach.AB4;
            case MUENDLICH_AB1_3 ->
                    p.getPruefungsform() == Pruefungsform.MUENDLICH &&
                            (p.getAbiturfach() == Abiturfach.AB1 || p.getAbiturfach() == Abiturfach.AB2 || p.getAbiturfach() == Abiturfach.AB3);
            case SCHRIFTLICH ->
                    p.getPruefungsform() == Pruefungsform.SCHRIFTLICH;
        }).toList();
    }

    public boolean pruefePruefungsdoublette(Pruefung pruefung) {
        for (Pruefung p : pruefungen) {
            if (p.getSchueler().getSchildId().equals(pruefung.getSchueler().getSchildId()) && p.getKurs().equals(pruefung.getKurs())
                    && p.getPruefungsform().equals(pruefung.getPruefungsform())) {
                return true;
            }
        }
        return false;
    }
}