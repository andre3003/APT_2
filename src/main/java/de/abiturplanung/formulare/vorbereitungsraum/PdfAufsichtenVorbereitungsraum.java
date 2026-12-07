package de.abiturplanung.formulare.vorbereitungsraum;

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
import java.util.List;

public class PdfAufsichtenVorbereitungsraum {
    public static void erstelle(Abitur abitur, List<Vorbereitungsraum> vorbereitungsraeume, File datei) {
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
                    mastertabelle.addCell(erzeugeVorbereitungsraumTabelle(vorbereitungsraeume.get(i + j)));
                }
                dokument.add(mastertabelle);
                dokument.add(PdfUtilities.erzeugeSeitenzahl("S. " + seite, 7).setMarginTop(20));
            }
            dokument.close();
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private static Table erzeugeVorbereitungsraumTabelle(Vorbereitungsraum vorbereitungsraum) {
        Table tabelle = new Table(1);
        tabelle.addCell(new Paragraph(Utilities.formatiereDatumVollerWochentag(vorbereitungsraum.getPruefungstag().getDatum()) + "\nRaum: " + vorbereitungsraum.getRaum().getBezeichnung())
                .setFontSize(12).setBold().setTextAlignment(TextAlignment.CENTER).setBorder(Border.NO_BORDER));
        Table datenTabelle = new Table(new float[]{50f, 50f, 50f});
        datenTabelle.setBorderLeft(Border.NO_BORDER);
        datenTabelle.setBorderRight(Border.NO_BORDER);
        datenTabelle.addHeaderCell(erzeugeSpaltenkopf("Zeit"));
        datenTabelle.addHeaderCell(erzeugeSpaltenkopf("Kürzel"));
        datenTabelle.addHeaderCell(erzeugeSpaltenkopf("Paraphe"));
        for (int i = 0; i < vorbereitungsraum.getAnzahlZeitslots(); i++) {
            Lehrer lehrer = vorbereitungsraum.getAufsicht(i);
            String aufsicht = lehrer == null ? "" : lehrer.getKuerzel();
            datenTabelle.addCell(erzeugeDatenzelle(vorbereitungsraum.getSlotBeginn(i).toString()));
            datenTabelle.addCell(erzeugeDatenzelle(aufsicht));
            datenTabelle.addCell(erzeugeDatenzelle(""));
        }
        tabelle.addCell(datenTabelle);
        return tabelle.setBorder(Border.NO_BORDER);
    }

    private static Cell erzeugeDatenzelle(String text) {
        Paragraph p = new Paragraph(text).setFontSize(10).setBorder(Border.NO_BORDER);
        return new Cell().setMinHeight(10f).setBorderLeft(Border.NO_BORDER).add(p);
    }

    private static Cell erzeugeSpaltenkopf(String text) {
        Paragraph p = new Paragraph(text).setFontSize(10).setBorder(Border.NO_BORDER).setBold().setTextAlignment(TextAlignment.CENTER);
        return new Cell().setMinHeight(10f).setBorderLeft(Border.NO_BORDER).add(p);
    }
}
