package de.abiturplanung.formulare.abiturformulare;

import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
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
        if (fach.istModerneFremdsprache()){
            PdfNiederschriftSchriftlichePruefungenModFS.erstelle(dokument, abitur, daten);
            return;
        }
        erstelleStandardformular(dokument, abitur, daten);
    }

    public static void erstelleStandardformular(Document dokument, Abitur abitur, NiederschriftDaten daten) {
        String datum = Utilities.formatiereDatum(daten.abiturklausur().getPruefungstag().getDatum());
        List<RaumbelegungAbiturklausuren> belegungen = daten.abiturklausur().getPruefungstag().getRaumbelegungen();
        String raum = "";
        for (RaumbelegungAbiturklausuren belegung : belegungen) {
            if (belegung.getKurse().contains(daten.kurs())) {
                raum = belegung.getRaum().getBezeichnung();
                break;
            }
        }
        String kurs = daten.kurs().getBezeichnung();
        String lehrkraft = daten.kurs().getFachlehrer() == null ? "" : daten.kurs().getFachlehrer().getNachname();

        dokument.add(PdfUtilities.erstelleStempelkopf(abitur.getAbiturjahrgang()));
        Paragraph p2 = new Paragraph("Niederschrift über die schriftliche Prüfung¹").setFontSize(11).setBold().setTextAlignment(TextAlignment.LEFT);
        dokument.add(p2);

        Table datenkopfTabelle = PdfUtilities.erstelleDatenkopfTabelleNiederschriftSchriftlichePruefungen(datum, raum, kurs, lehrkraft, berechneArbeitszeit(daten.abiturklausur()), true);
        datenkopfTabelle.setBorder(Border.NO_BORDER);
        dokument.add(datenkopfTabelle);

        Paragraph absatz1 = new Paragraph("Der unversiegelte Umschlag, der die Aufgaben für den Kurs enthält, wird in Gegenwart der Prüflinge geöffnet. " +
                "Die Fachlehrkraft übergibt den Prüflingen die Aufgabe(n)" + '\u00B3' + ".").setFontSize(10).setMarginTop(10).setTextAlignment(TextAlignment.JUSTIFIED);

        dokument.add(absatz1);
        Table zeitInfo = erzeugeZeitinfoTabelle(berechneArbeitszeit(daten.abiturklausur()));
        zeitInfo.setMarginTop(5);
        dokument.add(zeitInfo);

        //Aufsichten:
        Paragraph aufsichtLabel = new Paragraph("Die Aufsicht führen:").setFontSize(10).setMarginTop(10).setMultipliedLeading(0.5f);
        dokument.add(aufsichtLabel);
        dokument.add(PdfUtilities.erzeugeTabelleAufsichtenAbwesenheiten(4));

        Paragraph abwesenhetenLabel = new Paragraph("Den Arbeitsraum verlassen:").setFontSize(10).setMarginTop(10).setMultipliedLeading(0.5f);
        dokument.add(abwesenhetenLabel);
        dokument.add(PdfUtilities.erzeugeTabelleAufsichtenAbwesenheiten(11));

        // Horizontale Linie
        LineSeparator line = new LineSeparator(new SolidLine());
        line.setMarginTop(10);
        dokument.add(line);

        // Fußnotenabschnitt
        Paragraph fussnote1 = new Paragraph("¹ Für die Fächer Mathematik und die modernen Fremdsprachen (LK/GK) bitte die entsprechenden Formulare nutzen.").setFontSize(7).setMultipliedLeading(0.5f);
        Paragraph fussnote2 = new Paragraph("² ggf. verlängerte Arbeitszeit gemäß § 32 Absatz 2 APO-GOSt eintragen").setFontSize(7).setMultipliedLeading(0.5f);
        Paragraph fussnote3 = new Paragraph("³ In den Fächern Biologie, Chemie und Physik weist die Fachlehrkraft die Prüflinge darauf hin, dass das Vorblatt zu den Prüfungsaufgaben ausgefüllt werden muss.")
                .setFontSize(7).setMultipliedLeading(0.5f);

        Paragraph pageInfo = new Paragraph("S. 1/2").setFontSize(7).setTextAlignment(TextAlignment.RIGHT);

        dokument.add(fussnote1);
        dokument.add(fussnote2);
        dokument.add(fussnote3);
        dokument.add(pageInfo);

        dokument.add(new AreaBreak(AreaBreakType.NEXT_PAGE));

        //Abgabetabelle:
        dokument.add(new Paragraph("Die Arbeit liefern ab:").setFontSize(9).setMultipliedLeading(0.5f));
        int anzahlZeilen = 11;
        Table abgabe = erzeugeAbgabeTabelle(anzahlZeilen);
        abgabe.setMarginTop(5).setMarginBottom(10);

        //Daten hinzufügen:
        List<Pruefung> pruefungen = abitur.ermittelechriftlichePruefungenEinesKurses(daten.kurs());
        int datensaetze = 0;
        int column = 0;
        for (int i = 0; i < 3; i++) {
            for (int j = 1; j <= anzahlZeilen; j++) {
                if (datensaetze == pruefungen.size()) {
                    break;
                }
                abgabe.getCell(j, column).add(new Paragraph(pruefungen.get(datensaetze).getSchueler().getKurzname(20)).setFontSize(9));
                datensaetze++;
            }
            column += 2;
        }
        dokument.add(abgabe);

        if (pruefungen.size() > 3 * anzahlZeilen) {
            throw new IllegalStateException("Zu viele Klausurschreiber im Kurs " + daten.kurs().getBezeichnung());
        }

        // Abschnitt: Zusätzliche Hinweise der Fachlehrkraft
        dokument.add(new Paragraph("Die Fachlehrkraft gibt folgende zusätzliche Hinweise⁴:").setFontSize(10).setMarginBottom(5));
        dokument.add(PdfUtilities.erzeugeLeerzeilenTabelle(3));

// Abschnitt: keine Hilfsmittel
        dokument.add(PdfUtilities.erklaerungAndereHilfsmittel());

        // Abschnitt: Unregelmäßigkeiten
        dokument.add(new Paragraph("Für folgende Prüflinge wurde infolge von Unregelmäßigkeiten (§ 24 APO-GOSt), z.B. durch Nutzung unerlaubter Hilfsmittel, die nachfolgend genannte Maßnahme getroffen⁴:")
                .setFontSize(10)
                .setMarginBottom(5)
                .setMarginTop(5));
        dokument.add(PdfUtilities.erzeugeLeerzeilenTabelle(3));

        // Abschnitt: Bemerkungen
        dokument.add(new Paragraph("Besondere Vorkommnisse/Bemerkungen⁴:")
                .setFontSize(10)
                .setMarginBottom(5)
                .setMarginTop(5));
        dokument.add(PdfUtilities.erzeugeLeerzeilenTabelle(4));

        dokument.add(PdfUtilities.erzeugeTabelleUnterschrift());

        // Fußnote
        dokument.add(new Paragraph("⁴hier ist ggf. „entfällt“ einzutragen")
                .setFontSize(7)
                .setMarginTop(30)
                .setBorderTop(new SolidBorder(0.5f))
                .setPaddingTop(2)
                .setWidth(150));

// Seitenzahl (rechts unten)
        Paragraph pageNumber = new Paragraph("S. 2/2").setFontSize(7).setTextAlignment(TextAlignment.RIGHT);
        dokument.add(pageNumber);
    }

    private static Table erzeugeAbgabeTabelle(int anzahlZeilen) {
        Table abgabe = new Table(UnitValue.createPercentArray(new float[]{100, 50, 100, 50, 100, 50}))
                .useAllAvailableWidth()
                .setMarginTop(5)
                .setMarginBottom(10);
        for (int i = 0; i < 6; i++) {
            abgabe.addCell(new Cell().setBackgroundColor(new DeviceRgb(220, 220, 220)).setTextAlignment(TextAlignment.CENTER));
        }
        abgabe.getCell(0, 0).add(new Paragraph("Name").setFontSize(10).setBold());
        abgabe.getCell(0, 1).add(new Paragraph("Uhrzeit").setFontSize(10).setBold());
        abgabe.getCell(0, 2).add(new Paragraph("Name").setFontSize(10).setBold());
        abgabe.getCell(0, 3).add(new Paragraph("Uhrzeit").setFontSize(10).setBold());
        abgabe.getCell(0, 4).add(new Paragraph("Name").setFontSize(10).setBold());
        abgabe.getCell(0, 5).add(new Paragraph("Uhrzeit").setFontSize(10).setBold());
        for (int i = 0; i < (anzahlZeilen * 6); i++) {
            abgabe.addCell(new Cell().setMinHeight(14).setBackgroundColor(new DeviceRgb(240, 240, 255)));
        }
        return abgabe;
    }

    private static Table erzeugeZeitinfoTabelle(String arbeitszeit) {
        Table zeitInfo = new Table(new float[]{20f, 50f, 180f, 50f, 100f, 50f, 20f});
        zeitInfo.addCell(new Cell().add(new Paragraph("Die").setFontSize(10)).setBorder(Border.NO_BORDER));
        zeitInfo.addCell(erzeugePlatzhalterZelle(1).add(new Paragraph(arbeitszeit)));
        zeitInfo.addCell(new Cell().add(new Paragraph("–minütige Arbeitszeit (s.o.) beginnt um").setFontSize(10)).setBorder(Border.NO_BORDER));
        zeitInfo.addCell(erzeugePlatzhalterZelle(1));
        zeitInfo.addCell(new Cell().add(new Paragraph("Uhr und endet um").setFontSize(10)).setBorder(Border.NO_BORDER));
        zeitInfo.addCell(erzeugePlatzhalterZelle(1));
        zeitInfo.addCell(new Cell().add(new Paragraph("Uhr.").setFontSize(10)).setBorder(Border.NO_BORDER));
        return zeitInfo;
    }

    private static Cell erzeugePlatzhalterZelle(int breite) {
        return new Cell()
                .setBorderTop(Border.NO_BORDER)
                .setBorderLeft(Border.NO_BORDER)
                .setBorderRight(Border.NO_BORDER)
                .setBorderBottom(new SolidBorder(breite));
    }

    private static String berechneArbeitszeit(Abiturklausur klausur) {
        if (klausur.getBearbeitungszeit() == null) return "";
        int auswahlzeit = klausur.getAuswahlzeit() == null ? 0 : klausur.getAuswahlzeit();
        return Integer.toString(klausur.getBearbeitungszeit() + auswahlzeit);
    }
}
