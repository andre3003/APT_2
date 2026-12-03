package de.abiturplanung.formulare.abiturformulare;

import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.AreaBreakType;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import de.abiturplanung.Utilities;
import de.abiturplanung.formulare.pdf.PdfUtilities;
import de.abiturplanung.gui.planung.Abiturklausur;
import de.abiturplanung.gui.planung.RaumbelegungAbiturklausuren;
import de.abiturplanung.model.Abitur;
import de.abiturplanung.model.Fach;
import de.abiturplanung.model.Pruefung;

import java.util.List;

public class PdfNiederschriftSchriftlichePruefung {

    public static void erstelle(Document dokument, Abitur abitur, NiederschriftDaten daten) {
        Fach fach = daten.abiturklausur().getFach();
        if (fach.getKuerzel().equals("M")) {
            PdfNiederschriftSchriftlichePruefungMathe.erstelle(dokument, abitur, daten);
            return;
        }
        if (fach.istModerneFremdsprache()) {
            PdfNiederschriftSchriftlichePruefungenModFS.erstelle(dokument, abitur, daten);
            return;
        }
        erstelleStandardformular(dokument, abitur, daten);
    }

    public static void erstelleStandardformular(Document dokument, Abitur abitur, NiederschriftDaten daten) {
        String datum = Utilities.formatiereDatum(daten.abiturklausur().getPruefungstag().getDatum());
        String raum = daten.ermittleRaumbezeichnung();
        String kurs = daten.kurs().getBezeichnung();
        String lehrkraft = daten.kurs().getFachlehrer() == null ? "" : daten.kurs().getFachlehrer().getNachname();

        dokument.add(PdfUtilities.erstelleStempelkopf(abitur.getAbiturjahrgang()));
        Paragraph ueberschrift = PdfUtilities.erzeugeUeberschrift("Niederschrift über die schriftliche Prüfung¹", 12, true);
        dokument.add(ueberschrift);

        Table datenkopfTabelle = PdfUtilities.erstelleDatenkopfTabelleNiederschriftSchriftlichePruefungen(datum, raum, kurs, lehrkraft, PdfUtilities.berechneArbeitszeit(daten.abiturklausur()), true);
        datenkopfTabelle.setBorder(Border.NO_BORDER);
        dokument.add(datenkopfTabelle);

        Paragraph absatz1 = PdfUtilities.erzeugeBlocksatz("Der unversiegelte Umschlag, der die Aufgaben für den Kurs enthält, wird in Gegenwart der Prüflinge geöffnet. " +
                "Die Fachlehrkraft übergibt den Prüflingen die Aufgabe(n)" + '\u00B3' + ".", 10).setMarginTop(10);

        dokument.add(absatz1);
        Table zeitInfo = erzeugeZeitinfoTabelle(PdfUtilities.berechneArbeitszeit(daten.abiturklausur()));
        zeitInfo.setMarginTop(5);
        dokument.add(zeitInfo);

        //Aufsichten:
        dokument.add(PdfUtilities.erzeugeUeberschrift("Die Aufsicht führen:", 10, false).setMarginTop(10));
        dokument.add(PdfUtilities.erzeugeTabelleAufsichtenAbwesenheiten(4));

        dokument.add(PdfUtilities.erzeugeUeberschrift("Den Arbeitsraum verlassen:", 10, false).setMarginTop(10));
        dokument.add(PdfUtilities.erzeugeTabelleAufsichtenAbwesenheiten(11).setMarginBottom(40));

        // Fußnotenabschnitt
        Paragraph fussnote1 = PdfUtilities.erzeugeFussnote("¹ Für die Fächer Mathematik und die modernen Fremdsprachen (LK/GK) bitte die entsprechenden Formulare nutzen.", 7, 15, 400);
        Paragraph fussnote2 = PdfUtilities.erzeugeFussnote("² ggf. verlängerte Arbeitszeit gemäß § 32 Absatz 2 APO-GOSt eintragen", 7, 2, 0);
        Paragraph fussnote3 = PdfUtilities.erzeugeFussnote("³ In den Fächern Biologie, Chemie und Physik weist die Fachlehrkraft die Prüflinge darauf hin, " +
                "dass das Vorblatt zu den Prüfungsaufgaben ausgefüllt werden muss.", 7, 2, 0);
        dokument.add(fussnote1);
        dokument.add(fussnote2);
        dokument.add(fussnote3);

        Paragraph seitenzahl = PdfUtilities.erzeugeSeitenzahl("S. 1/2", 7);
        dokument.add(seitenzahl);

        dokument.add(new AreaBreak(AreaBreakType.NEXT_PAGE));

        //Abgabetabelle:
        dokument.add(PdfUtilities.erzeugeUeberschrift("Die Arbeit liefern ab:", 10, false)); //.setFontSize(10).setMultipliedLeading(0.5f));
        int anzahlZeilen = 11;
        Table abgabe = PdfUtilities.erzeugeAbgabeTabelle(anzahlZeilen);
        abgabe.setMarginTop(5).setMarginBottom(10);

        //Daten hinzufügen:
        List<Pruefung> pruefungen = abitur.ermittelechriftlichePruefungenEinesKurses(daten.kurs());
        PdfUtilities.befuelleAbgabetabelle(abgabe, pruefungen, anzahlZeilen, 2);
        dokument.add(abgabe);

        if (pruefungen.size() > 3 * anzahlZeilen) {
            throw new IllegalStateException("Zu viele Klausurschreiber im Kurs " + daten.kurs().getBezeichnung());
        }

        // Abschnitt: Zusätzliche Hinweise der Fachlehrkraft
        dokument.add(PdfUtilities.erzeugeUeberschrift("Die Fachlehrkraft gibt folgende zusätzliche Hinweise⁴:", 10, false)); //.setFontSize(10).setMarginBottom(5));
        dokument.add(PdfUtilities.erzeugeLeerzeilenTabelle(3));

// Abschnitt: keine Hilfsmittel
        dokument.add(PdfUtilities.erklaerungAndereHilfsmittel());

        // Abschnitt: Unregelmäßigkeiten
        dokument.add(PdfUtilities.erzeugeBlocksatz("Für folgende Prüflinge wurde infolge von Unregelmäßigkeiten (§ 24 APO-GOSt), z.B. durch Nutzung unerlaubter Hilfsmittel, " +
                "die nachfolgend genannte Maßnahme getroffen⁴:", 10).setMarginBottom(5).setMarginTop(5));
        dokument.add(PdfUtilities.erzeugeLeerzeilenTabelle(3));

        // Abschnitt: Bemerkungen
        dokument.add(PdfUtilities.erzeugeUeberschrift("Besondere Vorkommnisse/Bemerkungen⁴:", 10, false).setMarginBottom(5).setMarginTop(10));
        dokument.add(PdfUtilities.erzeugeLeerzeilenTabelle(4).setMarginBottom(20));

        dokument.add(PdfUtilities.erzeugeTabelleUnterschrift().setMarginBottom(20));

// Fußnote
        dokument.add(PdfUtilities.erzeugeFussnote("⁴hier ist ggf. „entfällt“ einzutragen", 7, 30, 150));

// Seitenzahl (rechts unten)
        Paragraph setenzahl = PdfUtilities.erzeugeSeitenzahl("S. 2/2", 7);
        dokument.add(setenzahl);
    }

    private static Table erzeugeZeitinfoTabelle(String arbeitszeit) {
        Table zeitInfo = new Table(new float[]{20f, 50f, 180f, 50f, 100f, 50f, 20f});
        zeitInfo.addCell(new Cell().add(new Paragraph("Die").setFontSize(10)).setBorder(Border.NO_BORDER));
        zeitInfo.addCell(PdfUtilities.erzeugePlatzhalterZelle(1).add(new Paragraph(arbeitszeit)));
        zeitInfo.addCell(new Cell().add(new Paragraph("–minütige Arbeitszeit (s.o.) beginnt um").setFontSize(10)).setBorder(Border.NO_BORDER));
        zeitInfo.addCell(PdfUtilities.erzeugePlatzhalterZelle(1));
        zeitInfo.addCell(new Cell().add(new Paragraph("Uhr und endet um").setFontSize(10)).setBorder(Border.NO_BORDER));
        zeitInfo.addCell(PdfUtilities.erzeugePlatzhalterZelle(1));
        zeitInfo.addCell(new Cell().add(new Paragraph("Uhr.").setFontSize(10)).setBorder(Border.NO_BORDER));
        return zeitInfo;
    }
}
