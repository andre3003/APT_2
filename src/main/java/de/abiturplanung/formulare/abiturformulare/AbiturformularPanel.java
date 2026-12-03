package de.abiturplanung.formulare.abiturformulare;

import de.abiturplanung.Utilities;
import de.abiturplanung.formulare.FormularTyp;
import de.abiturplanung.formulare.pdf.PdfErsteller;
import de.abiturplanung.formulare.pruefungsplan.KommissionsGruppe;
import de.abiturplanung.formulare.pruefungsplan.PruefungsplanDatenService;
import de.abiturplanung.gui.planung.Abiturklausur;
import de.abiturplanung.gui.planung.SchriftlicherPruefungstag;
import de.abiturplanung.model.*;
import de.config.AppPfade;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AbiturformularPanel extends JPanel {
    private Abitur abitur;
    private FormularTyp formularTyp;
    private JCheckBox cbPdfOeffnen;
    private JComboBox cbAuswahlPruefungstag;

    public AbiturformularPanel(FormularTyp formularTyp, Abitur abitur) {
        this.abitur = abitur;
        this.formularTyp = formularTyp;
        this.setLayout(new BorderLayout());
        JPanel steuerung = new JPanel(new FlowLayout(FlowLayout.CENTER));
        if (formularTyp == FormularTyp.NIEDERSCHRIFTSCHRIFTLICHEPRUEFUNG) {
            cbAuswahlPruefungstag = erstellePruefungstagsauswahl();
            steuerung.add(new JLabel("Welcher Prüfungstag soll gedruckt werden:"));
            steuerung.add(cbAuswahlPruefungstag);
        }
        JButton btDruck = new JButton("PDF erstellen");
        btDruck.addActionListener(this::btDruckAction);
        cbPdfOeffnen = new JCheckBox("PDF nach Erstellung anzeigen");
        cbPdfOeffnen.setSelected(true);
        steuerung.add(btDruck);
        steuerung.add(cbPdfOeffnen);
        this.add(steuerung, BorderLayout.NORTH);
        Path bildpfad = AppPfade.getRessourcenVerzeichnis().resolve(formularTyp.name() + ".png");
        FormularvorschauPanel formularVorschauPanel = new FormularvorschauPanel(bildpfad.toString());
        this.add(formularVorschauPanel, BorderLayout.CENTER);
    }

    private void btDruckAction(ActionEvent e) {
        if (formularTyp == FormularTyp.NIEDERSCHRIFTMUENDLICHEPRUEFUNG_AB4) {
            List<Pruefung> pruefungen = AbiturfomulareDatenService.gibPruefungenAB4FuerFormulardruck(abitur);
            PdfErsteller.erstelle(this, "Niederschriften_AB4.pdf", cbPdfOeffnen.isSelected(),
                    datei -> PdfErsteller.erstelleMehrseitigesFormularDokument(datei, pruefungen, (dokument, pruefung) -> PdfNiederschriftMuendlPruefung_AB4.erstelle(dokument, abitur, pruefung)));
        }
        if (formularTyp == FormularTyp.NIEDERSCHRIFT_FPA_AB4) {
            PruefungsplanDatenService datenService = new PruefungsplanDatenService();
            List<KommissionsGruppe> gruppen = new ArrayList<>();
            for (Pruefungstag tag : abitur.getPruefungstage()) {
                gruppen.addAll(datenService.gibSortierteKommissionsGruppen(abitur, tag));
            }
            PdfErsteller.erstelle(this, "Niederschriften Konferenz FPA_AB4.pdf", cbPdfOeffnen.isSelected(),
                    datei -> PdfErsteller.erstelleMehrseitigesFormularDokument(datei, gruppen, (dokument, gruppe) -> PdfNiederschriftFPA_AB4.erstelle(dokument, abitur, gruppe)));
        }
        if (formularTyp == FormularTyp.LISTE_FPA) {
            List<Fachpruefungsausschuss> fpas = AbiturfomulareDatenService.gibFachpruefungsausschuesseAB4(abitur);
            PdfErsteller.erstelle(this, "Liste der FPAs.pdf", cbPdfOeffnen.isSelected(),
                    datei -> PdfErsteller.erstelleFormularDokument(datei, dokument -> PdfListeFPAs.erstelle(dokument, abitur, fpas)));
        }
        if (formularTyp == FormularTyp.INFORMATIONEN_VORSITZ_FPA_AB4) {
            PruefungsplanDatenService datenService = new PruefungsplanDatenService();
            List<KommissionsGruppe> gruppen = new ArrayList<>();
            for (Pruefungstag tag : abitur.getPruefungstage()) {
                gruppen.addAll(datenService.gibSortierteKommissionsGruppen(abitur, tag));
            }
            PdfErsteller.erstelle(this, "Informationen Vorsitz FPA_AB$.pdf", cbPdfOeffnen.isSelected(),
                    datei -> PdfErsteller.erstelleMehrseitigesFormularDokument(datei, gruppen, (dokument, gruppe) -> PdfHinweiseVorsitzFPA_AB4.erstelle(dokument, abitur, gruppe)));
        }

        if (formularTyp == FormularTyp.AKTENDECKELABITURKLAUSUR) {
            List<Kurs> klausurkurse = new ArrayList<>(abitur.gibSchriftlicheAbiturkurse());
            PdfErsteller.erstelle(this, "Aktendeckel Abiturklausur", cbPdfOeffnen.isSelected(),
                    datei -> PdfErsteller.erstelleMehrseitigesFormularDokument(datei, klausurkurse, (dokument, kurs) -> PdfAkteSchriftlichePruefungen.erstelle(dokument, abitur, kurs)));
        }
        if (formularTyp == FormularTyp.NIEDERSCHRIFTSCHRIFTLICHEPRUEFUNG) {
            List<NiederschriftDaten> daten = new ArrayList<>();

            PruefungstagsEintrag ptEintrag = (PruefungstagsEintrag) cbAuswahlPruefungstag.getSelectedItem();
            LocalDate datum = ptEintrag == null ? null : ptEintrag.datum();

            for (SchriftlicherPruefungstag pt : abitur.getSchriftlichePruefungstage()) {
                if (datum == null || datum.equals(pt.getDatum())) {
                    for (Abiturklausur klausur : pt.getAbiturklausuren()) {
                        for (Kurs kurs : klausur.getAbikurse()) {
                            if (kurs.getAnzahlKlausurschreiber() > 0) {
                                daten.add(new NiederschriftDaten(klausur, kurs));
                            }
                        }
                    }
                }
            }
            if (daten.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Für die aktuelle Auswahl liegen keine Formulardaten vor.");
                return;
            }
            PdfErsteller.erstelle(this, "Niederschrift schriftliche Prüfungen " + (datum == null ? " - Alle" : " - " + Utilities.formatiereDatum(datum)), cbPdfOeffnen.isSelected(),
                    datei -> PdfErsteller.erstelleMehrseitigesFormularDokument(datei, daten, (dokument, eintrag) -> PdfNiederschriftSchriftlichePruefung.erstelle(dokument, abitur, eintrag)));
        }

        if (formularTyp == FormularTyp.VERZEICHNISKORREKTOREN) {
            List<Kurs> abikurse = abitur.gibSchriftlicheAbiturkurse();
            abikurse.sort(Comparator.comparing((Kurs kurs) -> kurs.getFach().getKuerzel()).thenComparing(Kurs::getBezeichnung));
            PdfErsteller.erstelle(this, "Verzeichnis der Korrektoren", cbPdfOeffnen.isSelected(),
                    datei -> PdfErsteller.erstelleFormularDokument(datei, dokument -> PdfVerzeichnisKorrektoren.erstelle(dokument, abitur, abikurse)));
        }
    }

    private JComboBox<PruefungstagsEintrag> erstellePruefungstagsauswahl() {
        JComboBox<PruefungstagsEintrag> comboBox = new JComboBox<>();
        comboBox.addItem(new PruefungstagsEintrag(null));

        List<LocalDate> termine = new ArrayList<>();
        for (SchriftlicherPruefungstag pt : abitur.getSchriftlichePruefungstage()) {
            termine.add(pt.getDatum());
        }
        termine.sort(LocalDate::compareTo);

        for (LocalDate datum : termine) {
            comboBox.addItem(new PruefungstagsEintrag(datum));
        }
        return comboBox;
    }

    private record PruefungstagsEintrag(LocalDate datum) {
        @Override
        public String toString() {
            return datum == null ? "Alle Prüfungstage" : Utilities.formatiereDatum(datum);
        }
    }


}

