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
        String kurs = daten.kurs().getBezeichnung();
        String raum = daten.ermittleRaumbezeichnung();
        String lehrkraft = daten.kurs().getFachlehrer() == null ? "" : daten.kurs().getFachlehrer().getNachname();
        dokument.add(PdfUtilities.erstelleStempelkopf(abitur.getAbiturjahrgang()));
        dokument.add(PdfUtilities.erzeugeUeberschrift("Niederschrift über die schriftliche Prüfung in den Fächern der\nmodernen Fremdsprachen (LK/GK)*", 11, true));
        Table datenkopfTabelle = PdfUtilities.erstelleDatenkopfTabelleNiederschriftSchriftlichePruefungen(datum, raum, kurs, lehrkraft, PdfUtilities.berechneArbeitszeit(daten.abiturklausur()), false);
        datenkopfTabelle.setBorder(Border.NO_BORDER);
        dokument.add(datenkopfTabelle);
        Paragraph textBelehrung1 = PdfUtilities.erzeugeBlocksatz("Der unversehrte Umschlag, der die Aufgaben für den Kurs enthält, wird in Gegenwart der Prüflinge geöffnet.\n" +
                "Die Fachlehrkraft übergibt den Prüflingen zunächst die Aufgaben des Klausurteils Hörverstehen. Nach Abschluss dieses " +
                "Klausurteils werden die Aufgaben eingesammelt. (Dies gilt nicht für neu einsetzende Kurse. In diesen ist kein Klausurteil Hörverstehen vorgesehen.)", 9f);
        dokument.add(textBelehrung1);
        Paragraph textBelehrung2 = PdfUtilities.erzeugeBlocksatz("Anschließend erhalten die Prüflinge die Unterlagen für die Klausurteile Sprachmittlung und Schreiben / Leseverstehen (integriert)" +
                "Der Klausurteil Sprachmittlung wird nach Bearbeitung durch den Prüfling abgegeben, spätestens jedoch nach 60 Minuten eingesammelt. " +
                "Für Prüflinge, die den Klausurteil Sprachmittlung vor Ablauf von 60 Minuten abgeben, verlängert sich die Zeit für den Klausurteil Schreiben" +
                "/ Leseverstehen (integriert) entsprechend.", 9f);
        dokument.add(textBelehrung2);

        Paragraph textArbeiteszeitHoerverstehen = PdfUtilities.erzeugeBlocksatz("Die 30-minütige Arbeitszeit für den Prüfungsteil " +
                        "Hörverstehen beginnt um _______ Uhr und endet um _______ Uhr (entfällt in neu einsetzenden Kursen).", 9f)
                .setMarginBottom(6);
        dokument.add(textArbeiteszeitHoerverstehen);

        Paragraph textArbeitszeitSprachmittlung = PdfUtilities.erzeugeBlocksatz("Die 255-minütige Arbeitszeit inklusive Auswahlzeit (GK) bzw. die 285-minütige Arbeitszeit inklusive Auswahlzeit (LK) " +
                "für die Prüfungsteile Sprachmittlung und Schreiben / Leseverstehen (integriert) beginnt um _______ Uhr und endet um _______ Uhr.\nDer Prüfungsteil Sprachmittlung endet spätestens um _______ Uhr.)", 9f);

        dokument.add(textArbeitszeitSprachmittlung);

        dokument.add(tabelleTextblockBestaetigung().setMarginBottom(6));

        dokument.add(PdfUtilities.erzeugeUeberschrift("Die Aufsicht führen:", 10, false).setMarginBottom(5));
        dokument.add(PdfUtilities.erzeugeTabelleAufsichtenAbwesenheiten(5));

        dokument.add(PdfUtilities.erzeugeFussnote("* bis auf Chinesisch und Japanisch", 7, 15, 150));

        dokument.add(PdfUtilities.erzeugeSeitenzahl("S. 1/3", 7)); ;

        dokument.add(new AreaBreak(AreaBreakType.NEXT_PAGE));

        dokument.add(PdfUtilities.erzeugeUeberschrift("Den Arbeitsraum verlassen:", 10, false).setMarginBottom(10).setMarginTop(30));
        dokument.add(PdfUtilities.erzeugeTabelleAufsichtenAbwesenheiten(11).setMarginBottom(5));

        dokument.add(PdfUtilities.erzeugeUeberschrift("Die Arbeit inklusive aller drei Prüfungsteile liegt vor:", 10, false));
        int anzahlZeilen = 15;
        Table abgabe = PdfUtilities.erzeugeAbgabeTabelle(anzahlZeilen);
        abgabe.setMarginTop(5).setMarginBottom(15);

        //Daten hinzufügen:
        List<Pruefung> pruefungen = abitur.ermittelechriftlichePruefungenEinesKurses(daten.kurs());
        PdfUtilities.befuelleAbgabetabelle(abgabe, pruefungen, anzahlZeilen, 2);
        dokument.add(abgabe);

        // Seitenzahl (rechts unten)
        dokument.add(PdfUtilities.erzeugeSeitenzahl("S. 2/3", 7).setMarginTop(80));

        dokument.add(new AreaBreak(AreaBreakType.NEXT_PAGE));

        // Abschnitt: Zusätzliche Hinweise der Fachlehrkraft
        dokument.add(PdfUtilities.erzeugeUeberschrift("Die Fachlehrkraft gibt folgende zusätzliche Hinweise²:", 10, false).setMarginBottom(5).setMarginTop((15)));
        dokument.add(PdfUtilities.erzeugeLeerzeilenTabelle(4));

// Abschnitt: keine Hilfsmittel
        dokument.add(PdfUtilities.erklaerungAndereHilfsmittel());

        // Abschnitt: Unregelmäßigkeiten
        dokument.add(PdfUtilities.erzeugeBlocksatz("Für folgende Prüflinge wurde infolge von Unregelmäßigkeiten (§ 24 APO-GOSt), " +
                        "z.B. durch Nutzung unerlaubter Hilfsmittel, die nachfolgend genannte Maßnahme getroffen²:", 10f)
                .setMarginBottom(5)
                .setMarginTop(5));
        dokument.add(PdfUtilities.erzeugeLeerzeilenTabelle(4));

        // Abschnitt: Bemerkungen
        dokument.add(PdfUtilities.erzeugeUeberschrift("Besondere Vorkommnisse/Bemerkungen²:", 10, false)
                .setMarginBottom(5)
                .setMarginTop(5));
        dokument.add(PdfUtilities.erzeugeLeerzeilenTabelle(4).setMarginBottom(15));

        dokument.add(PdfUtilities.erzeugeTabelleUnterschrift());

        dokument.add(PdfUtilities.erzeugeFussnote("² hier ist ggf. „entfällt“ einzutragen", 7, 50, 150));

        // Seitenzahl (rechts unten)
        dokument.add(PdfUtilities.erzeugeSeitenzahl("S. 3/3", 7));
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
}
