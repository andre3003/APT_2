package de.abiturplanung.formulare.vorbereitungsraum;

import com.itextpdf.kernel.colors.ColorConstants;
import com.itextpdf.kernel.geom.PageSize;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.borders.Border;
import com.itextpdf.layout.element.AreaBreak;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.AreaBreakType;
import com.itextpdf.layout.properties.TextAlignment;
import de.abiturplanung.Utilities;
import de.abiturplanung.formulare.pdf.PdfUtilities;
import de.abiturplanung.model.Abitur;
import de.abiturplanung.model.Lehrer;
import de.abiturplanung.model.Vorbereitungsraum;

import java.io.File;
import java.time.Duration;
import java.time.LocalTime;
import java.util.List;

public class PdfAufsichtenVorbereitungsraum {
    public static void erstelle(Abitur abitur, List<Vorbereitungsraum> vorbereitungsraeume, File datei) {
        if (vorbereitungsraeume.isEmpty()) return;

        LocalTime beginn = vorbereitungsraeume.get(0).getBeginn();
        LocalTime ende = vorbereitungsraeume.get(0).getEnde();
        for (Vorbereitungsraum raum : vorbereitungsraeume) {
            if (raum.getBeginn().isBefore(beginn)) beginn = raum.getBeginn();
            if (raum.getEnde().isAfter(ende)) ende = raum.getEnde();
        }
        for (Vorbereitungsraum raum : vorbereitungsraeume) {
            if (Duration.between(beginn, raum.getBeginn()).getSeconds() % (Vorbereitungsraum.SLOTDAUER * 60L) != 0) {
                throw new IllegalArgumentException("Die Vorbereitungsräume haben kein gemeinsames 30-Minuten-Raster.");
            }
        }

        String pfad = datei.getAbsolutePath();
        try {
            PdfWriter writer = new PdfWriter(pfad);
            PdfDocument pdf = new PdfDocument(writer);
            Document dokument = new Document(pdf, PageSize.A4.rotate());
            dokument.setBottomMargin(10);
            dokument.setTopMargin(15);
            String titel = "Abitur " + abitur.getAbiturjahrgang() + " - Aufsichten im Vorbereitungsraum ";
            dokument.add(new Paragraph(titel).setFontSize(14).setTextAlignment(TextAlignment.CENTER).setBold().setMarginBottom(15));
            int maxSpalten = 5;
            int seite = 1;
            for (int i = 0; i < vorbereitungsraeume.size(); i += maxSpalten) {
                if (i > 0) {
                    dokument.add(new AreaBreak(AreaBreakType.NEXT_PAGE));
                    seite++;
                }
                int anzahlSpalten = Math.min(maxSpalten, vorbereitungsraeume.size() - i);
                Table mastertabelle = new Table(anzahlSpalten);
                for (int j = 0; j < anzahlSpalten; j++) {
                    mastertabelle.addCell(erzeugeVorbereitungsraumTabelle(vorbereitungsraeume.get(i + j), beginn, ende));
                }
                dokument.add(mastertabelle);
                dokument.add(PdfUtilities.erzeugeSeitenzahl("S. " + seite, 7).setMarginTop(20));
            }
            dokument.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static Table erzeugeVorbereitungsraumTabelle(Vorbereitungsraum vorbereitungsraum, LocalTime beginn, LocalTime ende) {
        Table tabelle = new Table(1);
        tabelle.addCell(new Paragraph(Utilities.formatiereDatumVollerWochentag(vorbereitungsraum.getPruefungstag().getDatum()) + "\nRaum: " + vorbereitungsraum.getRaum().getBezeichnung())
                .setFontSize(12).setBold().setTextAlignment(TextAlignment.CENTER).setBorder(Border.NO_BORDER));
        Table datenTabelle = new Table(new float[]{50f, 50f, 50f});
        datenTabelle.setBorderLeft(Border.NO_BORDER);
        datenTabelle.setBorderRight(Border.NO_BORDER);
        datenTabelle.addHeaderCell(erzeugeSpaltenkopf("Zeit"));
        datenTabelle.addHeaderCell(erzeugeSpaltenkopf("Kürzel"));
        datenTabelle.addHeaderCell(erzeugeSpaltenkopf("Paraphe"));
        int anzahlZeitslots = (int) (Duration.between(beginn, ende).toMinutes() / Vorbereitungsraum.SLOTDAUER);
        int versatz = (int) (Duration.between(beginn, vorbereitungsraum.getBeginn()).toMinutes() / Vorbereitungsraum.SLOTDAUER);
        for (int i = 0; i < anzahlZeitslots; i++) {
            int slot = i - versatz;
            if (slot >= 0 && slot < vorbereitungsraum.getAnzahlZeitslots()) {
                Lehrer lehrer = vorbereitungsraum.getAufsicht(slot).getLehrerDerAufsicht();
                String aufsicht = lehrer == null ? "" : lehrer.getKuerzel();
                datenTabelle.addCell(erzeugeDatenzelle(vorbereitungsraum.getSlotBeginn(slot).toString()));
                datenTabelle.addCell(erzeugeDatenzelle(aufsicht));
                datenTabelle.addCell(erzeugeDatenzelle(""));
            } else {
                for (int j = 0; j < 3; j++) {
                    datenTabelle.addCell(erzeugeDatenzelle(" ").setBackgroundColor(ColorConstants.LIGHT_GRAY));
                }
            }
        }
        tabelle.addCell(datenTabelle);
        return tabelle.setBorder(Border.NO_BORDER);
    }

    private static Cell erzeugeDatenzelle(String text) {
        Paragraph p = new Paragraph(text).setFontSize(10).setBorder(Border.NO_BORDER);
        return new Cell().setHeight(14f).setBorderLeft(Border.NO_BORDER).add(p);
    }

    private static Cell erzeugeSpaltenkopf(String text) {
        Paragraph p = new Paragraph(text).setFontSize(10).setBorder(Border.NO_BORDER).setBold().setTextAlignment(TextAlignment.CENTER);
        return new Cell().setHeight(14).setBorderLeft(Border.NO_BORDER).add(p);
    }
}
