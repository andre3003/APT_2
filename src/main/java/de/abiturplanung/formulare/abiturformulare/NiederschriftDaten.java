package de.abiturplanung.formulare.abiturformulare;

import de.abiturplanung.gui.planung.Abiturklausur;
import de.abiturplanung.gui.planung.RaumbelegungAbiturklausuren;
import de.abiturplanung.model.Kurs;

public record NiederschriftDaten(Abiturklausur abiturklausur, Kurs kurs) {

    public String ermittleRaumbezeichnung() {
        for (RaumbelegungAbiturklausuren belegung : abiturklausur().getPruefungstag().getRaumbelegungen()) {
            if (belegung.getKurse().contains(kurs())) {
                return belegung.getRaum().getBezeichnung();
            }
        }
        return "";
    }
}
