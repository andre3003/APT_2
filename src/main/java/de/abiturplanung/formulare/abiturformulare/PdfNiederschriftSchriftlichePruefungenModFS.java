package de.abiturplanung.formulare.abiturformulare;

import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.kernel.pdf.canvas.draw.SolidLine;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.AreaBreakType;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import de.abiturplanung.Utilities;
import de.abiturplanung.formulare.pdf.PdfUtilities;
import de.abiturplanung.gui.planung.RaumbelegungAbiturklausuren;
import de.abiturplanung.model.Abitur;
import de.abiturplanung.model.Pruefung;

import java.util.List;

public class PdfNiederschriftSchriftlichePruefungenModFS {

    public static void erstelle(Document dokument, Abitur abitur, NiederschriftDaten daten) {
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
        Paragraph p2 = new Paragraph("Niederschrift über die schriftliche Prüfung in den Fächern der\nmodernen Fremdsprachen (LK/GK)*").setFontSize(11).setBold().setTextAlignment(TextAlignment.LEFT);
        dokument.add(p2);
        Table datenkopfTabelle = PdfUtilities.erstelleDatenkopfTabelleNiederschriftSchriftlichePruefungen(datum, raum, kurs, lehrkraft, PdfUtilities.berechneArbeitszeit(daten.abiturklausur()), false);
        datenkopfTabelle.setBorder(Border.NO_BORDER);
        dokument.add(datenkopfTabelle);
        Paragraph textBelehrung1 = PdfUtilities.erzeugeBlocksatz("Der unversehrte Umschlag, der die Aufgaben für den Kurs enthält, wird in Gegenwart der Prüflinge geöffnet.\n" +
                "Die Fachlehrkraft übergibt den Prüflingen zunächst die Aufgaben des Klausurteils Hörverstehen. Nach Abschluss dieses " +
                "Klausurteils werden die Aufgaben eingesammelt. (Dies gilt nicht für neu einsetzende Kurse. In diesen ist kein Klausurteil Hörverstehen vorgesehen.)", 9f);
        dokument.add(textBelehrung1);
        Paragraph textBelehrung2 = PdfUtilities.erzeugeBlocksatz("Anschließend erhalten die Prüflinge die Unterlagen für die Klausurteile Sprachmittlung und Schreiben  Leseverstehen (integriert)./" +
                "Der Klausurteil Sprachmittlung wird nach Bearbeitung durch den Prüfling abgegeben, spätestens jedoch nach 60 Minuten eingesammelt. " +
                "Für Prüflinge, die den Klausurteil Sprachmittlung vor Ablauf von 60 Minuten abgeben, verlängert sich die Zeit für den Klausurteil Schreiben" +
                "/ Leseverstehen (integriert) entsprechend.", 9f);
        dokument.add(textBelehrung2);

        Paragraph textArbeiteszeitHoerverstehen = PdfUtilities.erzeugeBlocksatz("Die 30-minütige Arbeitszeit für den Prüfungsteil Hörverstehen beginnt um _______ Uhr und endet um _______ Uhr (entfällt in neu einsetzenden Kursen).", 9f)
                .setMarginBottom(6);
        dokument.add(textArbeiteszeitHoerverstehen);

        Paragraph textArbeitszeitSprachmittlung = PdfUtilities.erzeugeBlocksatz("Die 255-minütige Arbeitszeit inklusive Auswahlzeit (GK) bzw. die 285-minütige Arbeitszeit inklusive Auswahlzeit (LK) " +
                "für die Prüfungsteile Sprachmittlung und Schreiben / Leseverstehen (integriert) beginnt um _______ Uhr und endet um _______ Uhr.\nDer Prüfungsteil Sprachmittlung endet spätestens um _______ Uhr.)", 9f);

        dokument.add(textArbeitszeitSprachmittlung);

        dokument.add(tabelleTextblockBestaetigung().setMarginBottom(10));

        Paragraph aufsichtLabel = new Paragraph("Die Aufsicht führen:").setFontSize(9).setMultipliedLeading(0.5f).setBold();

        dokument.add(aufsichtLabel.setMarginBottom(10));
        dokument.add(PdfUtilities.erzeugeTabelleAufsichtenAbwesenheiten(5)).setTopMargin(6);;

        LineSeparator line = new LineSeparator(new SolidLine());
        line.setMarginTop(25);
        dokument.add(line);

        Paragraph fussnote = new Paragraph("* bis auf Chinesisch und Japanisch").setFontSize(7).setMultipliedLeading(0.5f);
        dokument.add(fussnote);

        Paragraph seitenzahl = new Paragraph("S. 1/2").setFontSize(7).setTextAlignment(TextAlignment.RIGHT);
        dokument.add(seitenzahl);

        dokument.add(new AreaBreak(AreaBreakType.NEXT_PAGE));

        Paragraph abwesenhetenLabel = new Paragraph("Den Arbeitsraum verlassen:").setFontSize(10).setMarginBottom(10).setMarginTop(30).setMultipliedLeading(0.5f).setBold();
        dokument.add(abwesenhetenLabel);
        dokument.add(PdfUtilities.erzeugeTabelleAufsichtenAbwesenheiten(11).setMarginBottom(10));

        dokument.add(new Paragraph("Die Arbeit inklusive aller drei Prüfungsteile liegt vor:").setFontSize(9).setMultipliedLeading(0.5f).setBold());
        int anzahlZeilen = 15;
        Table abgabe = erzeugeAbgabeTabelle(anzahlZeilen);
        abgabe.setMarginTop(5).setMarginBottom(15);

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
        if (pruefungen.size() > 3 * anzahlZeilen) {
            throw new IllegalStateException("Zu viele Klausurschreiber im Kurs " + daten.kurs().getBezeichnung());
        }

        dokument.add(abgabe);

        // Seitenzahl (rechts unten)
        Paragraph pageNumber = new Paragraph("S. 2/3").setFontSize(7).setTextAlignment(TextAlignment.RIGHT).setMarginTop(180);
        dokument.add(pageNumber);

        dokument.add(new AreaBreak(AreaBreakType.NEXT_PAGE));

        // Abschnitt: Zusätzliche Hinweise der Fachlehrkraft
        dokument.add(new Paragraph("Die Fachlehrkraft gibt folgende zusätzliche Hinweise⁴:").setFontSize(10).setMarginBottom(5).setMarginTop((15)));
        dokument.add(PdfUtilities.erzeugeLeerzeilenTabelle(4));

// Abschnitt: keine Hilfsmittel
        dokument.add(PdfUtilities.erklaerungAndereHilfsmittel());

        // Abschnitt: Unregelmäßigkeiten
        dokument.add(PdfUtilities.erzeugeBlocksatz("Für folgende Prüflinge wurde infolge von Unregelmäßigkeiten (§ 24 APO-GOSt), z.B. durch Nutzung unerlaubter Hilfsmittel, die nachfolgend genannte Maßnahme getroffen⁴:", 9f)
                .setFontSize(10)
                .setMarginBottom(5)
                .setMarginTop(5));
        dokument.add(PdfUtilities.erzeugeLeerzeilenTabelle(4));

        // Abschnitt: Bemerkungen
        dokument.add(new Paragraph("Besondere Vorkommnisse/Bemerkungen⁴:")
                .setFontSize(10)
                .setMarginBottom(5)
                .setMarginTop(5));
        dokument.add(PdfUtilities.erzeugeLeerzeilenTabelle(4).setMarginBottom(15));

        dokument.add(PdfUtilities.erzeugeTabelleUnterschrift());

        // Seitenzahl (rechts unten)
        pageNumber = new Paragraph("S. 3/3").setFontSize(7).setTextAlignment(TextAlignment.RIGHT).setMarginTop(300);
        dokument.add(pageNumber);
    }

    private static Table tabelleTextblockBestaetigung() {
        Table tabelleTextboxVersicherung = new Table(UnitValue.createPercentArray(1)).useAllAvailableWidth();
        tabelleTextboxVersicherung.setBorder(new SolidBorder(1));
        tabelleTextboxVersicherung.addCell(new Cell().add(new Paragraph("Es wird bestätigt, dass").setBold().setFontSize(8)).setBorder(Border.NO_BORDER).setPaddingBottom(2));
        Paragraph text = new Paragraph("-  der Prüfungsteil Hörverstehen nach der vorgegebenen Zeit eingesammelt wurde (entfällt in neu einsetzenden Kursen),").setFontSize(9).setBorder(Border.NO_BORDER);
        tabelleTextboxVersicherung.addCell(new Cell().add(text).setBorder(Border.NO_BORDER).setBorder(Border.NO_BORDER));
        tabelleTextboxVersicherung.addCell(new Cell().add(tabelleUnterschrift()).setBorder(Border.NO_BORDER));
        text = new Paragraph("- der Prüfungsteil Sprachmittlung spätestens nach der vorgegebenen Zeit abgegeben bzw. eingesammelt wurde.").setFontSize(9).setBorder(Border.NO_BORDER);
        tabelleTextboxVersicherung.addCell(new Cell().add(text).setBorder(Border.NO_BORDER).setBorder(Border.NO_BORDER));
        tabelleTextboxVersicherung.addCell(new Cell().add(tabelleUnterschrift()).setBorder(Border.NO_BORDER));

        return tabelleTextboxVersicherung;
    }

    private static Table tabelleUnterschrift() {
        Table tabelle = new Table(UnitValue.createPercentArray(1))
                .setWidth(UnitValue.createPercentValue(50))
                .setHorizontalAlignment(HorizontalAlignment.LEFT)
                .setBorder(Border.NO_BORDER)
                .setMarginTop(20)
                .setMarginBottom(5);

        Cell zelle = new Cell()
                .add(new Paragraph("Unterschrift der aufsichtführenden Lehrkraft").setFontSize(8))
                .setBorder(Border.NO_BORDER)
                .setBorderTop(new SolidBorder(0.5f))
                .setTextAlignment(TextAlignment.CENTER);

        tabelle.addCell(zelle);
        return tabelle;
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

}
