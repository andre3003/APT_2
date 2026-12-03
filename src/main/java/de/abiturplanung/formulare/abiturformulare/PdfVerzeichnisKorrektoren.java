package de.abiturplanung.formulare.abiturformulare;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.colors.DeviceRgb;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.*;
import com.itextpdf.layout.properties.*;
import de.abiturplanung.formulare.pdf.PdfUtilities;
import de.abiturplanung.model.Abitur;
import de.abiturplanung.model.Kurs;
import de.abiturplanung.model.Lehrer;

import java.util.List;

public class PdfVerzeichnisKorrektoren {

    public static void erstelle(Document dokument, Abitur abitur, List<Kurs> abikurse) {
        dokument.add(PdfUtilities.erstelleStempelkopf(abitur.getAbiturjahrgang()));

        Text zusatz = new Text("(nach Fächern geordnet)").setFontSize(10);
        zusatz.setProperty(Property.BOLD_SIMULATION, false);

        dokument.add(PdfUtilities.erzeugeUeberschrift("Verzeichnis der innerschulischen Korrektorinnen und Korrektoren\n" +
                "für die schriftliche Abiturprüfung\n", 12, true).add(zusatz));

        Table tabelle = erzeugeTabelle().setMarginTop(10);
        int zeilen = 0;
        for (Kurs kurs : abikurse) {
            if (zeilen == 25) {
                dokument.add(tabelle);
                dokument.add(new AreaBreak(AreaBreakType.NEXT_PAGE));
                tabelle = erzeugeTabelle();
                zeilen = 0;
            }
            String fach = kurs.getFach().getKuerzel();
            String kursart = kurs.getKursart().getKuerzel();
            Lehrer ek = kurs.getFachlehrer();
            Lehrer zk = kurs.getZweitkorrektor1();

            String erstkorrektor = ek == null ? "" : ek.gibKurnamen();
            String zweitkorrektor = zk == null ? "" : zk.gibKurnamen();
            String amtEk = ek == null || ek.getAmtsbezeichnung() == null ? "" : ek.getAmtsbezeichnung().getKuerzel();
            String amtZk = zk == null || zk.getAmtsbezeichnung() == null ? "" : zk.getAmtsbezeichnung().getKuerzel();

            String[] row = {fach, kursart, erstkorrektor, amtEk, zweitkorrektor, amtZk, ""};

            for (String text : row) {
                tabelle.addCell(new Cell()
                        .add(new Paragraph(text).setFontSize(10).setMargin(0))
                        .setMinHeight(15)
                        .setBackgroundColor(new DeviceRgb(240, 240, 255))
                        .setVerticalAlignment(VerticalAlignment.MIDDLE)
                        .setKeepTogether(true));
            }
            zeilen++;
        }
        dokument.add(tabelle);
        dokument.add(PdfUtilities.erzeugeFussnote("Schulleiter/in", 10, 30, 150).setTextAlignment(TextAlignment.CENTER));
    }

    private static Cell erzeugeSpaltenkopf(String text, int rowSpan, int colSpan) {
        return new Cell(rowSpan, colSpan)
                .add(new Paragraph(text).setBold().setTextAlignment(TextAlignment.CENTER).setFontSize(10))
                .setBackgroundColor(ColorConstants.LIGHT_GRAY)
                .setTextAlignment(TextAlignment.CENTER)
                .setVerticalAlignment(VerticalAlignment.MIDDLE);
    }

    private static Table erzeugeTabelle() {
        Table tabelle = new Table(UnitValue.createPointArray(new float[]{40, 40, 120, 40, 120, 40, 120}));
        tabelle.addHeaderCell(erzeugeSpaltenkopf("Fach", 2, 1));
        tabelle.addHeaderCell(erzeugeSpaltenkopf("Kursart\nLK/GK", 2, 1));
        tabelle.addHeaderCell(erzeugeSpaltenkopf("Erstkorrektor/in", 1, 2));
        tabelle.addHeaderCell(erzeugeSpaltenkopf("Zweitkorrektor/in", 1, 2));
        tabelle.addHeaderCell(erzeugeSpaltenkopf("Bemerkungen", 2, 1));
        tabelle.addHeaderCell(erzeugeSpaltenkopf("Name", 1, 1));
        tabelle.addHeaderCell(erzeugeSpaltenkopf("Amts-\nbez.", 1, 1));
        tabelle.addHeaderCell(erzeugeSpaltenkopf("Name", 1, 1));
        tabelle.addHeaderCell(erzeugeSpaltenkopf("Amts-\nbez.", 1, 1));
        return tabelle;
    }

}
