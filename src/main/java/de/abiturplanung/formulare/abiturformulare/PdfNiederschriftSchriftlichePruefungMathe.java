package de.abiturplanung.formulare.abiturformulare;

import com.itextpdf.kernel.colors.DeviceRgb;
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
import de.abiturplanung.model.Pruefung;

import java.util.List;

public class PdfNiederschriftSchriftlichePruefungMathe {

    public static void erstelle(Document dokument, Abitur abitur, NiederschriftDaten daten) {
        String datum = Utilities.formatiereDatum(daten.abiturklausur().getPruefungstag().getDatum());
        String raum = daten.ermittleRaumbezeichnung();
        String kurs = daten.kurs().getBezeichnung();
        String lehrkraft = daten.kurs().getFachlehrer() == null ? "" : daten.kurs().getFachlehrer().getNachname();

        dokument.add(PdfUtilities.erstelleStempelkopf(abitur.getAbiturjahrgang()));
        Paragraph p2 = new Paragraph("Niederschrift über die schriftliche Prüfung im Fach Mathematik").setFontSize(11).setBold().setTextAlignment(TextAlignment.LEFT);
        dokument.add(p2);
        Table datenkopfTabelle = PdfUtilities.erstelleDatenkopfTabelleNiederschriftSchriftlichePruefungen(datum, raum, kurs, lehrkraft, PdfUtilities.berechneArbeitszeit(daten.abiturklausur()), false);
        datenkopfTabelle.setBorder(Border.NO_BORDER);
        dokument.add(datenkopfTabelle);

        dokument.add(PdfUtilities.erzeugeBlocksatz("Der unversehrte Umschlag, der die Aufgaben für den Kurs enthält, wird in Gegenwart der Prüflinge geöffnet. " +
                "Zu Beginn der Prüfungszeit übergibt die Fachlehrkraft den Prüflingen die Aufgaben des Prüfungsteils A (ohne Hilfsmittel) und die Aufgaben des Prüfungsteils B.", 10));

        dokument.add(PdfUtilities.erzeugeBlocksatz("Die ______-minütige Arbeitszeit (Auswahlzeit inkludiert) beginnt um _______ Uhr und endet um _____ Uhr. " +
                "Der Prüfungsteil A (ohne Hilfsmittel) endet spätestens um ______ Uhr.", 10).setMarginTop(6));

        dokument.add(erstelleTextboxVersicherung());

        //Aufsichten:
        dokument.add(PdfUtilities.erzeugeUeberschrift("Die Aufsicht führen:", 10, false));
        dokument.add(PdfUtilities.erzeugeTabelleAufsichtenAbwesenheiten(4));

        dokument.add(PdfUtilities.erzeugeUeberschrift("Den Arbeitsraum verlassen:", 10, false).setMarginBottom(5));
        dokument.add(PdfUtilities.erzeugeTabelleAufsichtenAbwesenheiten(9));


        dokument.add(PdfUtilities.erzeugeFussnote("¹ Zutreffendes bitte ankreuzen.", 7, 5,150));

        dokument.add(new AreaBreak(AreaBreakType.NEXT_PAGE));

        dokument.add(PdfUtilities.erzeugeUeberschrift("Die Arbeit liefern ab: ", 10, false).setMarginBottom(5));

        int anzahlZeilen = 13;
        Table abgabe = erzeugeAbgabeTabelle(anzahlZeilen);
        List<Pruefung> pruefungen = abitur.ermittelechriftlichePruefungenEinesKurses(daten.kurs());
        PdfUtilities.befuelleAbgabetabelle(abgabe, pruefungen, anzahlZeilen, 3);
        dokument.add(abgabe);

        // Abschnitt: Zusätzliche Hinweise der Fachlehrkraft
        dokument.add(PdfUtilities.erzeugeUeberschrift("Die Fachlehrkraft gibt folgende zusätzliche Hinweise⁴:", 10, false).setMarginBottom(5));
        dokument.add(PdfUtilities.erzeugeLeerzeilenTabelle(3));

        // Abschnitt: keine Hilfsmittel
        dokument.add(PdfUtilities.erklaerungAndereHilfsmittel());
        dokument.add(PdfUtilities.erzeugeLeerzeilenTabelle(3));

        // Abschnitt: Unregelmäßigkeiten
        // Abschnitt: Unregelmäßigkeiten
        dokument.add(PdfUtilities.erzeugeBlocksatz("Für folgende Prüflinge wurde infolge von Unregelmäßigkeiten (§ 24 APO-GOSt), " +
                        "z.B. durch Nutzung unerlaubter Hilfsmittel, die nachfolgend genannte Maßnahme getroffen²:", 10).setMarginBottom(5));
        dokument.add(PdfUtilities.erzeugeLeerzeilenTabelle(3));

        // Abschnitt: Bemerkungen
        dokument.add(PdfUtilities.erzeugeUeberschrift("Besondere Vorkommnisse/Bemerkungen²:", 10, false).setMarginBottom(5).setMarginTop(5));
        dokument.add(PdfUtilities.erzeugeLeerzeilenTabelle(3));

        //Unterschrift:
        dokument.add(PdfUtilities.erzeugeTabelleUnterschrift());

        // Fußnote
        dokument.add(PdfUtilities.erzeugeFussnote("² hier ist ggf. „entfällt“ einzutragen", 7, 20, 150));

// Seitenzahl (rechts unten)
        dokument.add(PdfUtilities.erzeugeSeitenzahl("S. 2/2", 7));
    }

    public static Table erstelleTextboxVersicherung() {
        Table tabelleTextboxVersicherung = new Table(UnitValue.createPercentArray(1)).useAllAvailableWidth();
        tabelleTextboxVersicherung.setBorder(new SolidBorder(1));

        Paragraph textBelehrung = new Paragraph()
                .add("• alle Prüflinge darauf hingewiesen wurden, dass das Vorblatt zum Prüfungsteil A vollständig auszufüllen und zu unterschreiben ist,\n")
                .add("• alle Prüflinge den Prüfungsteil A inkl. Vorblatt spätestens zur oben eingetragenen Uhrzeit abgegeben haben,\n")
                .add("• jedem Prüfling erst jeweils nach Abgabe seines Prüfungsteils A die zugelassenen Hilfsmittel zur Verfügung gestellt wurde.")
                .setMarginBottom(10).setFontSize(8);

        tabelleTextboxVersicherung.addCell(new Cell().add(new Paragraph("Es wird bestätigt, dass").setBold().setFontSize(8)).setBorder(Border.NO_BORDER).setPaddingBottom(2));
        tabelleTextboxVersicherung.addCell(new Cell().add(textBelehrung).setBorder(Border.NO_BORDER));

// Werkzeugauswahl mit Kästchen
        Table tabelleCheckboxen = new Table(2).useAllAvailableWidth().setMarginTop(5);
        tabelleCheckboxen.addCell(new Cell().add(new Paragraph("")).setWidth(15));
        tabelleCheckboxen.addCell(new Cell().add(new Paragraph("☐ Einfacher wissenschaftl. Taschenrechner (WTR)").setFontSize(9)).setBorder(Border.NO_BORDER));
        tabelleCheckboxen.addCell(new Cell().add(new Paragraph("")).setWidth(15));
        tabelleCheckboxen.addCell(new Cell().add(new Paragraph("☐ Computer-Algebra-System (CAS)").setFontSize(8)).setBorder(Border.NO_BORDER));

//        Einzeilige Tabelle zur Beschriftung + eingerückte Auswahl-Tabelle darunter
        Table tabelleBeschriftung = new Table(2).useAllAvailableWidth();
        tabelleBeschriftung.addCell(new Cell().add(new Paragraph("Im Prüfungsteil B wird folgendes Werkzeug verwendet¹" + "\u00B9" + ":")).setFontSize(9).setBorder(Border.NO_BORDER));
        tabelleBeschriftung.addCell(new Cell().add(tabelleCheckboxen).setBorder(Border.NO_BORDER));

        tabelleBeschriftung.addCell(new Cell().add(new Paragraph(new Text("\nUnterschrift der aufsichtführenden Fachlehrkraft").setTextRise(15)).setTextAlignment(TextAlignment.LEFT).setFontSize(8))
                .setBorderTop(new SolidBorder(0.5f))
                .setBorderRight(Border.NO_BORDER)
                .setBorderLeft(Border.NO_BORDER)
                .setBorderBottom(Border.NO_BORDER));
        tabelleTextboxVersicherung.addCell(new Cell().add(tabelleBeschriftung).setBorder(Border.NO_BORDER));

        return tabelleTextboxVersicherung;
    }

    private static Table erzeugeAbgabeTabelle(int anzahlZeilen) {
        Table tabelle = new Table(UnitValue.createPercentArray(new float[]{100, 50, 50, 100, 50, 50}))
                .useAllAvailableWidth()
                .setMarginTop(5)
                .setMarginBottom(10);
        erzeugeSpatentrenner(tabelle, 6, 2, 3, new DeviceRgb(220, 220, 220), TextAlignment.CENTER);

        //Spaltennamen hinzufügen:
        tabelle.getCell(0, 0).add(new Paragraph("Name").setFontSize(9).setBold());
        tabelle.getCell(0, 1).add(new Paragraph("Uhrzeit Abgabe Teil A").setFontSize(9).setBold());
        tabelle.getCell(0, 2).add(new Paragraph("Uhrzeit Abgabe Teil B").setFontSize(9).setBold());
        tabelle.getCell(0, 3).add(new Paragraph("Name").setFontSize(9).setBold());
        tabelle.getCell(0, 4).add(new Paragraph("Uhrzeit Abgabe Teil A").setFontSize(9).setBold());
        tabelle.getCell(0, 5).add(new Paragraph("Uhrzeit Abgabe Teil B").setFontSize(9).setBold());

        for (int i = 0; i < (anzahlZeilen); i++) {
            erzeugeSpatentrenner(tabelle, 6, 2, 3, new DeviceRgb(240, 240, 255), TextAlignment.LEFT);
        }
        return tabelle;
    }

    public static Table erzeugeSpatentrenner(Table table, int spalten, int separatorColumn, int staerke, DeviceRgb hintergrundfarbe, TextAlignment textausrichtung) {
        for (int i = 0; i < spalten; i++) {
            Cell cell = new Cell().setMinHeight(12).setBackgroundColor(hintergrundfarbe).setTextAlignment(textausrichtung);
            if (i == separatorColumn) {
                cell.setBorderRight(new SolidBorder(staerke));
            }
            table.addCell(cell);
        }
        return table;
    }
}
