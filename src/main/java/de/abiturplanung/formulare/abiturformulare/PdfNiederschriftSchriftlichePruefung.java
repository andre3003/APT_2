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
import de.abiturplanung.model.Kurs;
import de.abiturplanung.model.Pruefung;

import java.util.List;

public class PdfNiederschriftSchriftlichePruefung {
    public record NiederschriftDaten(Abiturklausur klausur, Kurs kurs) {
    }


    public static void erstelle(Document dokument, Abitur abitur, NiederschriftDaten daten) {
        String datum = Utilities.formatiereDatum(daten.klausur.getPruefungstag().getDatum());
        List<RaumbelegungAbiturklausuren> belegungen = daten.klausur.getPruefungstag().getRaumbelegungen();
        String raum = "";
        for (RaumbelegungAbiturklausuren belegung : belegungen) {
            if (belegung.getKurse().contains(daten.kurs)) {
                raum = belegung.getRaum().getBezeichnung();
                break;
            }
        }
        String kurs = daten.kurs.getBezeichnung();
        String lehrkraft = daten.kurs.getFachlehrer() == null ? "" : daten.kurs.getFachlehrer().getNachname();

        dokument.add(PdfUtilities.erstelleStempelkopf(abitur.getAbiturjahrgang()));
        Paragraph p2 = new Paragraph("Niederschrift über die schriftliche Prüfung¹").setFontSize(11).setBold().setTextAlignment(TextAlignment.LEFT);
        dokument.add(p2);

        Table datenkopfTabelle = new Table((new float[]{120f, 200})).setMarginTop(0);

// Zeile 1: Datum
        datenkopfTabelle.addCell(new Cell().add(new Paragraph("Datum:").setFontSize(10)).setBorder(Border.NO_BORDER));
        datenkopfTabelle.addCell(erzeugePlatzhalterZelle(1));

// Zeile 2: Raum
        datenkopfTabelle.addCell(new Cell().add(new Paragraph("Raum:").setFontSize(10)).setBorder(Border.NO_BORDER));
        datenkopfTabelle.addCell(erzeugePlatzhalterZelle(1));

// Zeile 3: Kurs(e)
        datenkopfTabelle.addCell(new Cell().add(new Paragraph("Kurs(e):").setFontSize(10)).setBorder(Border.NO_BORDER));
        datenkopfTabelle.addCell(erzeugePlatzhalterZelle(1));

// Zeile 4: Fachlehrkraft
        datenkopfTabelle.addCell(new Cell().add(new Paragraph("Fachlehrkraft:").setFontSize(10)).setBorder(Border.NO_BORDER));
        datenkopfTabelle.addCell(erzeugePlatzhalterZelle(1));

        //Daten hinzufügen:
        datenkopfTabelle.getCell(0, 1).add(new Paragraph(datum)).setFontSize(10);
        datenkopfTabelle.getCell(1, 1).add(new Paragraph(raum)).setFontSize(10);
        datenkopfTabelle.getCell(2, 1).add(new Paragraph(kurs)).setFontSize(10);
        datenkopfTabelle.getCell(3, 1).add(new Paragraph(lehrkraft)).setFontSize(10);

        dokument.add(datenkopfTabelle);


        Table arbeitszeitTable = new Table(new float[]{110f, 50f, 300f});
        arbeitszeitTable.setWidth(UnitValue.createPointValue(460));

        arbeitszeitTable.addCell(new Cell().add(new Paragraph("Arbeitszeit" + '\u00B2' + ":").setFontSize(10)).setBorder(Border.NO_BORDER));

        arbeitszeitTable.addCell(erzeugePlatzhalterZelle(1)); // kleiner Placeholder

        arbeitszeitTable.addCell(new Cell().add(new Paragraph("Minuten (bei Schülerauswahl: Auswahlzeit inkludiert)").setFontSize(10)).setBorder(Border.NO_BORDER));

        arbeitszeitTable.getCell(0, 1).add(new Paragraph(berechneArbeitszeit(daten.klausur)));

        dokument.add(arbeitszeitTable);

        Paragraph absatz1 = new Paragraph(
                "Der unversiegelte Umschlag, der die Aufgaben für den Kurs enthält, wird in Gegenwart der Prüflinge geöffnet. " +
                        "Die Fachlehrkraft übergibt den Prüflingen die Aufgabe(n)" + '\u00B3' + ".").setFontSize(10).setMarginTop(10).setTextAlignment(TextAlignment.JUSTIFIED);

        dokument.add(absatz1);
        Table zeitInfo = new Table(new float[]{20f, 50f, 180f, 50f, 100f, 50f, 20f});

        zeitInfo.addCell(new Cell().add(new Paragraph("Die").setFontSize(10)).setBorder(Border.NO_BORDER));
        zeitInfo.addCell(erzeugePlatzhalterZelle(1).add(new Paragraph(berechneArbeitszeit(daten.klausur))));
        zeitInfo.addCell(new Cell().add(new Paragraph("–minütige Arbeitszeit (s.o.) beginnt um").setFontSize(10)).setBorder(Border.NO_BORDER));
        zeitInfo.addCell(erzeugePlatzhalterZelle(1));
        zeitInfo.addCell(new Cell().add(new Paragraph("Uhr und endet um").setFontSize(10)).setBorder(Border.NO_BORDER));
        zeitInfo.addCell(erzeugePlatzhalterZelle(1));
        zeitInfo.addCell(new Cell().add(new Paragraph("Uhr.").setFontSize(10)).setBorder(Border.NO_BORDER));

        zeitInfo.setMarginTop(5);
        dokument.add(zeitInfo);
        // Überschrift
        Paragraph aufsichtLabel = new Paragraph("Die Aufsicht führen:")
                .setFontSize(10)
                .setMarginTop(10)
                .setMultipliedLeading(0.5f);
        ;
        dokument.add(aufsichtLabel);


        // Äußere Tabelle mit 2 Zellen: linke Hälfte + rechte Hälfte
        Table aeussereTabelle = new Table(new float[]{1, 1});
        aeussereTabelle.setWidth(UnitValue.createPercentValue(100));

// Zwei identische Innentabellen erstellen
        Table linkerBlock = erzeugeProtokollTabelle1();
        Table rechterBlock = erzeugeProtokollTabelle1();
        linkerBlock.setWidth(UnitValue.createPercentValue(100));
        rechterBlock.setWidth(UnitValue.createPercentValue(100));

// Blöcke in äußere Tabelle einfügen
        aeussereTabelle.addCell(new Cell().add(linkerBlock).setBorder(Border.NO_BORDER).setPadding(0));
        aeussereTabelle.addCell(new Cell().add(rechterBlock).setBorder(Border.NO_BORDER).setPadding(0));

        dokument.add(aeussereTabelle);


        Paragraph verlassenLabel = new Paragraph("Den Arbeitsraum verlassen:")
                .setFontSize(10)
                .setMarginTop(10)
                .setMultipliedLeading(0.5f);
        dokument.add(verlassenLabel);

        // Äußere Tabelle mit zwei Blöcken nebeneinander
        Table aeussereTabelle2 = new Table(2);
        aeussereTabelle2.setWidth(UnitValue.createPercentValue(100));
        aeussereTabelle2.setMarginTop(5);
        aeussereTabelle2.setMarginBottom(10);

// Innentabellen
        Table left = erzeugeProtokollTabelle2();
        Table right = erzeugeProtokollTabelle2();

// Zellen ohne Abstand
        aeussereTabelle2.addCell(new Cell().add(left).setBorder(Border.NO_BORDER).setPadding(0));
        aeussereTabelle2.addCell(new Cell().add(right).setBorder(Border.NO_BORDER).setPadding(0));

        dokument.add(aeussereTabelle2);


        // Horizontale Linie
        LineSeparator line = new LineSeparator(new SolidLine());
        line.setMarginTop(10); // etwas Abstand nach oben
        dokument.add(line);

        // Fußnotenabschnitt
        Paragraph footnote1 = new Paragraph("¹ Für die Fächer Mathematik und die modernen Fremdsprachen (LK/GK) bitte die entsprechenden Formulare nutzen.")
                .setFontSize(7)
                .setMultipliedLeading(0.5f);

        Paragraph footnote2 = new Paragraph("² ggf. verlängerte Arbeitszeit gemäß § 32 Absatz 2 APO-GOSt eintragen")
                .setFontSize(7)
                .setMultipliedLeading(0.5f);
        ;

        Paragraph footnote3 = new Paragraph("³ In den Fächern Biologie, Chemie und Physik weist die Fachlehrkraft die Prüflinge darauf hin, dass das Vorblatt zu den Prüfungsaufgaben ausgefüllt werden muss.")
                .setFontSize(7)
                .setMultipliedLeading(0.5f);

        Paragraph pageInfo = new Paragraph("S. 1/2")
                .setFontSize(7)
                .setTextAlignment(TextAlignment.RIGHT);

        dokument.add(footnote1);
        dokument.add(footnote2);
        dokument.add(footnote3);
        dokument.add(pageInfo);

        dokument.add(new AreaBreak(AreaBreakType.NEXT_PAGE));


        //Abgabetabelle:
        int anzahlZeilen = 11;
        Table abgabe = new Table(UnitValue.createPercentArray(new float[]{100, 50, 100, 50, 100, 50})).useAllAvailableWidth().setMarginTop(5).setMarginBottom(10);

        for (int i = 0; i < 6; i++) {
            abgabe.addCell(new Cell().setBackgroundColor(new DeviceRgb(220, 220, 220)).setTextAlignment(TextAlignment.CENTER));

        }
        dokument.add(new Paragraph("Die Arbeit liefern ab:").setFontSize(9).setMultipliedLeading(0.5f));
        //Spaltennamen hinzufügen:
        abgabe.getCell(0, 0).add(new Paragraph("Name").setFontSize(10).setBold());
        abgabe.getCell(0, 1).add(new Paragraph("Uhrzeit").setFontSize(10).setBold());
        abgabe.getCell(0, 2).add(new Paragraph("Name").setFontSize(10).setBold());
        abgabe.getCell(0, 3).add(new Paragraph("Uhrzeit").setFontSize(10).setBold());
        abgabe.getCell(0, 4).add(new Paragraph("Name").setFontSize(10).setBold());
        abgabe.getCell(0, 5).add(new Paragraph("Uhrzeit").setFontSize(10).setBold());

        for (int i = 0; i < (anzahlZeilen * 6); i++) {
            abgabe.addCell(new Cell().setMinHeight(14).setBackgroundColor(new DeviceRgb(240, 240, 255)));
        }

        //Daten hinzufügen:
        List<Pruefung> pruefungen = abitur.ermittelechriftlichePruefungenEinesKurses(daten.kurs);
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
            throw new IllegalStateException("Zu viele Klausurschreiber im Kurs " + daten.kurs.getBezeichnung());
        }

        dokument.add(abgabe);

        // Abschnitt: Zusätzliche Hinweise der Fachlehrkraft
        dokument.add(new Paragraph("Die Fachlehrkraft gibt folgende zusätzliche Hinweise⁴:").setFontSize(10).setMarginBottom(5));
        dokument.add(erzeugeLeerzeilenTabelle(3));

// Abschnitt: keine Hilfsmittel
        dokument.add(new Paragraph("Andere als die genehmigten Hilfsmittel (z.B. Wörterbücher, Taschenrechner, Formelsammlungen) sind nicht verwendet worden.")
                .setFontSize(10)
                .setMarginBottom(5)
                .setMarginTop(5));

        dokument.add(erzeugeLeerzeilenTabelle(3));

        // Abschnitt: Unregelmäßigkeiten
        dokument.add(new Paragraph("Für folgende Prüflinge wurde infolge von Unregelmäßigkeiten (§ 24 APO-GOSt), z.B. durch Nutzung unerlaubter Hilfsmittel, die nachfolgend genannte Maßnahme getroffen⁴:")
                .setFontSize(10)
                .setMarginBottom(5)
                .setMarginTop(5));
        dokument.add(erzeugeLeerzeilenTabelle(3));

        // Abschnitt: Bemerkungen
        dokument.add(new Paragraph("Besondere Vorkommnisse/Bemerkungen⁴:")
                .setFontSize(10)
                .setMarginBottom(5)
                .setMarginTop(5));
        dokument.add(erzeugeLeerzeilenTabelle(4));

        Table sign = new Table(UnitValue.createPercentArray(new float[]{200, 300})).setBorder(Border.NO_BORDER).setMarginTop(10);
        sign.addCell(new Cell().add(new Paragraph("Kenntnis genommen:").setFontSize(10)).setBorder(Border.NO_BORDER));
        sign.addCell(new Cell().setBorderTop(Border.NO_BORDER).setBorderLeft(Border.NO_BORDER).setBorderRight(Border.NO_BORDER));
        sign.addCell(new Cell().setBorder(Border.NO_BORDER));
        sign.addCell(new Cell().add(new Paragraph("Vorsitzende/r des Zentralen Abiturausschusses").setFontSize(8)).setBorder(Border.NO_BORDER).setTextAlignment(TextAlignment.CENTER));
        dokument.add(sign);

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


    private static Table erzeugeLeerzeilenTabelle(int anzahlZeilen) {
        Table table = new Table(new float[]{100.0f});
        table.setWidth(UnitValue.createPercentValue(100));

        for (int i = 0; i < anzahlZeilen; i++) {
            Cell cell = new Cell().setBorderLeft(Border.NO_BORDER).setBorderRight(Border.NO_BORDER).setBorderTop(Border.NO_BORDER).setMinHeight(16).setBackgroundColor(new DeviceRgb(240, 240, 255));
            table.addCell(cell);
        }
        return table;
    }

    private static Cell erzeugePlatzhalterZelle(int breite) {
        return new Cell()
                .setBorderTop(Border.NO_BORDER)
                .setBorderLeft(Border.NO_BORDER)
                .setBorderRight(Border.NO_BORDER)
                .setBorderBottom(new SolidBorder(breite));
    }

    private static Table erzeugeProtokollTabelle1() {
        Table block = new Table(new float[]{100f, 40f, 40f, 50f});
        block.setWidth(UnitValue.createPointValue(100));

        // Kopfzeile
        block.addCell(erzeugeSpaltenkopf("Name"));
        block.addCell(erzeugeSpaltenkopf("von"));
        block.addCell(erzeugeSpaltenkopf("bis"));
        block.addCell(erzeugeSpaltenkopf("Paraphe"));

        // 7 leere Zeilen
        for (int i = 0; i < 7; i++) {
            for (int j = 0; j < 4; j++) {
                block.addCell(erzeugeDatenzelle(""));
            }
        }

        return block;
    }

    private static Table erzeugeProtokollTabelle2() {
        Table block = new Table(new float[]{100f, 40f, 40f, 50f});
        block.setWidth(UnitValue.createPercentValue(100)); // relative Breite

        // Kopfzeile
        block.addCell(erzeugeSpaltenkopf("Name"));
        block.addCell(erzeugeSpaltenkopf("von"));
        block.addCell(erzeugeSpaltenkopf("bis"));
        block.addCell(erzeugeSpaltenkopf("Paraphe"));

        // 7 Datenzeilen
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 4; j++) {
                block.addCell(erzeugeDatenzelle(""));
            }
        }
        return block;
    }

    private static Cell erzeugeSpaltenkopf(String text) {
        return new Cell().add(new Paragraph(text).setFontSize(10).setBold())
                .setBackgroundColor(new DeviceRgb(230, 230, 230))
                .setTextAlignment(TextAlignment.CENTER)
                .setPadding(1);
    }

    private static Cell erzeugeDatenzelle(String text) {
        return new Cell().add(new Paragraph(text).setFontSize(10))
                .setBackgroundColor(new DeviceRgb(240, 240, 255))
                .setMinHeight(14)
                .setPadding(2);
    }



    private static String berechneArbeitszeit(Abiturklausur klausur) {
        if (klausur.getBearbeitungszeit() == null) return "";
        int auswahlzeit = klausur.getAuswahlzeit() == null ? 0 : klausur.getAuswahlzeit();
        return Integer.toString(klausur.getBearbeitungszeit() + auswahlzeit);
    }
}
