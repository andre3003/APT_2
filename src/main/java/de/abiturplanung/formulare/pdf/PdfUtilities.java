package de.abiturplanung.formulare.pdf;

import com.itextpdf.io.image.ImageData;
import com.itextpdf.io.image.ImageDataFactory;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.layout.borders.SolidBorder;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Image;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.hyphenation.HyphenationConfig;
import com.itextpdf.layout.properties.HorizontalAlignment;
import com.itextpdf.layout.properties.TextAlignment;
import com.itextpdf.layout.properties.UnitValue;
import com.itextpdf.layout.properties.VerticalAlignment;
import com.itextpdf.layout.borders.Border;
import de.abiturplanung.gui.planung.Abiturklausur;
import de.abiturplanung.model.Pruefung;
import de.config.AppPfade;

import java.util.List;

public class PdfUtilities {

    public static Table erstelleDokumentKopf(String titel, int logoBreite, int logoHoehe, String stand) {
        try {
            ImageData logoDaten = ImageDataFactory.create(AppPfade.getLogoPfad().toString());
            Image logo = new Image(logoDaten);
            logo.scaleToFit(logoBreite, logoHoehe);
            logo.setHorizontalAlignment(HorizontalAlignment.LEFT);

            Paragraph titelAbsatz = new Paragraph(titel)
                    .setFontSize(20)
                    .setBold()
                    .setTextAlignment(TextAlignment.CENTER);

            Table kopf = new Table(new float[]{1, 3});
            kopf.setWidth(UnitValue.createPercentValue(100));

            Cell logoZelle = new Cell().add(logo).setBorder(Border.NO_BORDER);
            logoZelle.setVerticalAlignment(VerticalAlignment.MIDDLE);

            Cell titelZelle = new Cell().add(titelAbsatz).setBorder(Border.NO_BORDER);
            titelZelle.setVerticalAlignment(VerticalAlignment.MIDDLE);
            titelZelle.setTextAlignment(TextAlignment.CENTER);
            titelZelle.add(new Paragraph("Stand: " + stand)
                    .setFontSize(10)
                    .setTextAlignment(TextAlignment.CENTER));

            kopf.addCell(logoZelle);
            kopf.addCell(titelZelle);

            return kopf;
        } catch (Exception e) {
            throw new RuntimeException("Dokumentkopf konnte nicht erstellt werden.", e);
        }
    }

    public static Table erstelleStempelkopf(int abiturjahrgang) {
        float[] spaltenBreiten = {400, 150};
        Table tabelle = new Table(spaltenBreiten);
        tabelle.setWidth(UnitValue.createPercentValue(100));

        Cell titelZelle = new Cell()
                .add(new Paragraph("Abiturprüfung " + abiturjahrgang).setBold().setFontSize(14))
                .setBorder(Border.NO_BORDER)
                .setTextAlignment(TextAlignment.LEFT)
                .setVerticalAlignment(VerticalAlignment.TOP);

        Cell stempelZelle = new Cell()
                .add(new Paragraph("Schulstempel").setFontSize(8).setItalic())
                .setMinHeight(70)
                .setBorder(new SolidBorder(1))
                .setTextAlignment(TextAlignment.CENTER)
                .setVerticalAlignment(VerticalAlignment.TOP);
        tabelle.addCell(titelZelle);
        tabelle.addCell(stempelZelle);

        return tabelle;
    }

    public static Table erstelleDatenkopfTabelleNiederschriftSchriftlichePruefungen(String datum, String raum, String kurs, String lehrkraft, String arbeitszeit, boolean fussnonte) {
        Table gesamtTabelle = new Table(UnitValue.createPercentArray(1)).useAllAvailableWidth();
        gesamtTabelle.setBorder(Border.NO_BORDER);
        Table pruefungsdaten = new Table((new float[]{120f, 200})).setMarginTop(0);
        pruefungsdaten.setBorder(Border.NO_BORDER);

// Zeile 1: Datum
        pruefungsdaten.addCell(new Cell().add(new Paragraph("Datum:").setFontSize(10)).setBorder(Border.NO_BORDER));
        pruefungsdaten.addCell(erzeugePlatzhalterZelle(1));

// Zeile 2: Raum
        pruefungsdaten.addCell(new Cell().add(new Paragraph("Raum:").setFontSize(10)).setBorder(Border.NO_BORDER));
        pruefungsdaten.addCell(erzeugePlatzhalterZelle(1));

// Zeile 3: Kurs(e)
        pruefungsdaten.addCell(new Cell().add(new Paragraph("Kurs(e):").setFontSize(10)).setBorder(Border.NO_BORDER));
        pruefungsdaten.addCell(erzeugePlatzhalterZelle(1));

// Zeile 4: Fachlehrkraft
        pruefungsdaten.addCell(new Cell().add(new Paragraph("Fachlehrkraft:").setFontSize(10)).setBorder(Border.NO_BORDER));
        pruefungsdaten.addCell(erzeugePlatzhalterZelle(1));

        pruefungsdaten.getCell(0, 1).add(new Paragraph(datum)).setFontSize(10);
        pruefungsdaten.getCell(1, 1).add(new Paragraph(raum)).setFontSize(10);
        pruefungsdaten.getCell(2, 1).add(new Paragraph(kurs)).setFontSize(10);
        pruefungsdaten.getCell(3, 1).add(new Paragraph(lehrkraft)).setFontSize(10);


        Table arbeitszeitTable = new Table(new float[]{120f, 50f, 300f});
        arbeitszeitTable.setWidth(UnitValue.createPointValue(460));
        arbeitszeitTable.setBorder(Border.NO_BORDER);

        if (fussnonte) {
            arbeitszeitTable.addCell(new Cell().add(new Paragraph("Arbeitszeit" + '\u00B2' + ":").setFontSize(10)).setBorder(Border.NO_BORDER).setBorder(Border.NO_BORDER));
        } else {
            arbeitszeitTable.addCell(new Cell().add(new Paragraph("Arbeitszeit:").setFontSize(10)).setBorder(Border.NO_BORDER).setBorder(Border.NO_BORDER));
        }
        arbeitszeitTable.addCell(erzeugePlatzhalterZelle(1));
        arbeitszeitTable.addCell(new Cell().add(new Paragraph("Minuten (bei Schülerauswahl: Auswahlzeit inkludiert)").setFontSize(10)).setBorder(Border.NO_BORDER).setBorder(Border.NO_BORDER));
        arbeitszeitTable.getCell(0, 1).add(new Paragraph(arbeitszeit));

        gesamtTabelle.addCell(new Cell().add(pruefungsdaten).setBorder(Border.NO_BORDER)).setBorder(Border.NO_BORDER);
        gesamtTabelle.addCell(new Cell().add(arbeitszeitTable).setBorder(Border.NO_BORDER)).setBorder(Border.NO_BORDER);
        return gesamtTabelle;
    }

    public static Table erzeugeTabelleAufsichtenAbwesenheiten(int zeilen) {
        Table aeussereTabelle = new Table(new float[]{1, 1});
        aeussereTabelle.setWidth(UnitValue.createPercentValue(100));

        Table linkerBlock = erzeugeAufsichtenAbwesenheitenBlock(zeilen);
        Table rechterBlock = erzeugeAufsichtenAbwesenheitenBlock(zeilen);
        ;
        linkerBlock.setWidth(UnitValue.createPercentValue(100));
        rechterBlock.setWidth(UnitValue.createPercentValue(100));

        aeussereTabelle.addCell(new Cell().add(linkerBlock).setBorder(Border.NO_BORDER).setPadding(0));
        aeussereTabelle.addCell(new Cell().add(rechterBlock).setBorder(Border.NO_BORDER).setPadding(0));
        return aeussereTabelle;
    }

    public static Table erzeugeLeerzeilenTabelle(int anzahlZeilen) {
        Table table = new Table(new float[]{100.0f});
        table.setWidth(UnitValue.createPercentValue(100));

        for (int i = 0; i < anzahlZeilen; i++) {
            Cell cell = new Cell().setBorderLeft(Border.NO_BORDER).setBorderRight(Border.NO_BORDER).setBorderTop(Border.NO_BORDER).setMinHeight(16).setBackgroundColor(new DeviceRgb(240, 240, 255));
            table.addCell(cell);
        }
        return table;
    }

    public static Table erzeugeTabelleUnterschrift() {
        Table tabelleUnterschrift = new Table(UnitValue.createPercentArray(new float[]{200, 300})).setBorder(Border.NO_BORDER).setMarginTop(10);
        tabelleUnterschrift.addCell(new Cell().add(new Paragraph("Kenntnis genommen:").setFontSize(10)).setBorder(Border.NO_BORDER));
        tabelleUnterschrift.addCell(new Cell().setBorderTop(Border.NO_BORDER).setBorderLeft(Border.NO_BORDER).setBorderRight(Border.NO_BORDER));
        tabelleUnterschrift.addCell(new Cell().setBorder(Border.NO_BORDER));
        tabelleUnterschrift.addCell(new Cell().add(new Paragraph("Vorsitzende/r des Zentralen Abiturausschusses").setFontSize(8)).setBorder(Border.NO_BORDER).setTextAlignment(TextAlignment.CENTER));
        return tabelleUnterschrift;
    }

    public static Paragraph erklaerungAndereHilfsmittel() {
        return erzeugeBlocksatz("Andere als die genehmigten Hilfsmittel (z.B. Wörterbücher, Taschenrechner, Formelsammlungen) sind nicht verwendet worden.", 9f)
                .setFontSize(10)
                .setMarginBottom(5)
                .setMarginTop(5);
    }

//Hilfsmethoden:

    private static Table erzeugeAufsichtenAbwesenheitenBlock(int zeilen) {
        Table block = new Table(new float[]{100f, 40f, 40f, 50f});
        block.setWidth(UnitValue.createPointValue(230));

        // Kopfzeile
        block.addCell(erzeugeSpaltenkopf("Name"));
        block.addCell(erzeugeSpaltenkopf("von"));
        block.addCell(erzeugeSpaltenkopf("bis"));
        block.addCell(erzeugeSpaltenkopf("Paraphe"));

        for (int i = 0; i < zeilen; i++) {
            for (int j = 0; j < 4; j++) {
                block.addCell(erzeugeDatenzelle(""));
            }
        }
        return block;
    }

    public static Cell erzeugePlatzhalterZelle(int strichstaerke) {
        return new Cell()
                .setBorderTop(Border.NO_BORDER)
                .setBorderLeft(Border.NO_BORDER)
                .setBorderRight(Border.NO_BORDER)
                .setBorderBottom(new SolidBorder(strichstaerke));
    }

    private static Cell erzeugeSpaltenkopf(String text) {
        return new Cell().add(new Paragraph(text).setFontSize(9).setBold())
                .setBackgroundColor(new DeviceRgb(230, 230, 230))
                .setTextAlignment(TextAlignment.CENTER)
                .setPadding(1);
    }

    private static Cell erzeugeDatenzelle(String text) {
        return new Cell().add(new Paragraph(text).setFontSize(9))
                .setBackgroundColor(new DeviceRgb(240, 240, 255))
                .setMinHeight(12)
                .setPadding(2);
    }

    public static String berechneArbeitszeit(Abiturklausur klausur) {
        if (klausur.getBearbeitungszeit() == null) return "";
        int auswahlzeit = klausur.getAuswahlzeit() == null ? 0 : klausur.getAuswahlzeit();
        return Integer.toString(klausur.getBearbeitungszeit() + auswahlzeit);
    }

    public static Paragraph erzeugeBlocksatz(String text, float schriftgroesse) {
        return new Paragraph(text).setFontSize(schriftgroesse).setTextAlignment(TextAlignment.JUSTIFIED)
                .setHyphenation(new HyphenationConfig("de", "DE", 2, 2));
    }

    public static Paragraph erzeugeFussnote(String text, float schriftgroesse, float abstand, int laengeTrennzeiele ) {
        Paragraph fussnote = new Paragraph(text).setFontSize(schriftgroesse)
                .setMultipliedLeading(0.5f)
                .setMarginTop(abstand);
        if (laengeTrennzeiele > 0) {
            fussnote.setBorderTop(new SolidBorder(0.5f)).setPaddingTop(5).setWidth(laengeTrennzeiele);
        }
        return fussnote;
    }

    public static Paragraph erzeugeSeitenzahl(String text, float schriftgroesse) {
        return new Paragraph(text).setFontSize(schriftgroesse).setTextAlignment(TextAlignment.RIGHT);
    }

    public static Paragraph erzeugeUeberschrift(String text, float schriftgroesse, boolean fett) {
        Paragraph ueberschrift = new Paragraph(text).setFontSize(schriftgroesse).setTextAlignment(TextAlignment.LEFT);
        if (fett) {
            ueberschrift.setBold();
        }
        return ueberschrift;
    }

    public static void befuelleAbgabetabelle(Table tabelle, List<Pruefung> pruefungen, int anzahlZeilen, int spaltenProGruppe) {
        int anzahlGruppen = tabelle.getNumberOfColumns() / spaltenProGruppe;

        if (pruefungen.size() > anzahlZeilen * anzahlGruppen) {
            throw new IllegalStateException("Zu viele Klausurschreiber für die Abgabetabelle.");
        }

        for (int i = 0; i < pruefungen.size(); i++) {
            int zeile = i % anzahlZeilen + 1;
            int spalte = (i / anzahlZeilen) * spaltenProGruppe;
            tabelle.getCell(zeile, spalte).add(new Paragraph(pruefungen.get(i).getSchueler().getKurzname(20)).setFontSize(9));
        }
    }

    public static Table erzeugeAbgabeTabelle(int anzahlZeilen) {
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