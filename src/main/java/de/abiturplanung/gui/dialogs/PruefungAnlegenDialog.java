package de.abiturplanung.gui.dialogs;

import de.abiturplanung.gui.model.NeuePruefungenVorschautableModel;
import de.abiturplanung.gui.planung.Pruefungsanlass;
import de.abiturplanung.model.*;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;

public class PruefungAnlegenDialog extends JDialog {
    private final JComboBox<Schueler> cbSchueler;
    private final JComboBox<Kurs> cbKurs;
    private final JComboBox<String> sequenzSelector;
    private final JComboBox<Pruefungsanlass> cbPruefungsAnlass;
    private final JButton btBearbeitungBestaetigen;
    private final JButton btBearbeitungVerwerfen;
    private final JButton btPruefungHinzufuegen;
    private final JButton btAllesBestaetigen;
    private final JButton btAllesAbbrechen;
    private final JPopupMenu popupMenu;
    private final NeuePruefungenVorschautableModel tableModel;
    private final JTable vorschauTabelle;
//    private Schueler ausgewaehlterSchueler = null;
//    private Kurs ausgewaehlterKurs = null;
    private final ArrayList<Pruefung> ausstehendePruefungen = new ArrayList<>();
    private Pruefung ausgewaehltePruefung = null;
    private int selectedRow = -1;
    private boolean isEditMode = false;
    private final Abitur abitur;
    private boolean fuerUebernahmeBestaetigt = false;

    public PruefungAnlegenDialog(Component parent, Abitur abitur) {
        this.abitur = abitur;
        this.setTitle("Prüfungen im 1. bis 3. Fach anlegen");
        this.setSize(810, 300);
        this.setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                btAllesAbbrechen.doClick();;
            }
        });
        this.setLocationRelativeTo(parent);
        this.setModal(true);
        tableModel = new NeuePruefungenVorschautableModel();
        vorschauTabelle = new JTable(tableModel);
        vorschauTabelle.getSelectionModel().addListSelectionListener(this::tableSelectionAction);
        vorschauTabelle.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseReleased(MouseEvent e) {
                mouseAction(e);
            }
        });


        this.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;

        cbSchueler = new JComboBox<>();
        cbSchueler.setBorder(BorderFactory.createTitledBorder("Prüfling"));
        cbSchueler.setRenderer(new ListCellRenderer<Schueler>() {
            private final DefaultListCellRenderer defaultRenderer = new DefaultListCellRenderer();

            @Override
            public Component getListCellRendererComponent(JList<? extends Schueler> list, Schueler value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel renderer = (JLabel) defaultRenderer.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value != null) {
                    renderer.setText(value.getNachname() + ", " + value.getVorname());
                }
                return renderer;
            }
        });
        cbSchueler.addActionListener(this::schuelerSelectorAction);

        cbKurs = new JComboBox();
        cbKurs.setBorder(BorderFactory.createTitledBorder("Kurs"));
        cbKurs.setPreferredSize(new Dimension(220, 50));
        cbKurs.setRenderer(new ListCellRenderer<Kurs>() {
            private final DefaultListCellRenderer defaultRenderer = new DefaultListCellRenderer();

            @Override
            public Component getListCellRendererComponent(JList<? extends Kurs> list, Kurs value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel renderer = (JLabel) defaultRenderer.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value != null) {
                    renderer.setText(value.getBezeichnung());
                }
                return renderer;
            }
        });

        this.add(cbSchueler, gbc);
        updateComboBox();
        gbc.gridy = 1;
        cbKurs.setEnabled(false);

        this.add(cbKurs, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;

        cbPruefungsAnlass = new JComboBox<>();
        cbPruefungsAnlass.addItem(Pruefungsanlass.EXISTENZ);
        cbPruefungsAnlass.addItem(Pruefungsanlass.FREIWILLIG);
//        cbPruefungsAnlass.addItem(Pruefungsanlass.ERGAENZUNGSPRUEFUNG);
        cbPruefungsAnlass.setBorder(BorderFactory.createTitledBorder("Prüfungsanlass:"));
        cbPruefungsAnlass.setPreferredSize(new Dimension(220, 50));
        this.add(cbPruefungsAnlass, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;

        sequenzSelector = new JComboBox<>();
        sequenzSelector.setBorder(BorderFactory.createTitledBorder("Prüfungsfolge"));
        sequenzSelector.addItem("1");
        sequenzSelector.addItem("2");
        sequenzSelector.addItem("3");
        sequenzSelector.setPreferredSize(new Dimension(100, 50));
        this.add(sequenzSelector, gbc);

        JScrollPane scrollPane = new JScrollPane(vorschauTabelle);
        scrollPane.setPreferredSize(new Dimension(300, 150));

        gbc.gridx = 1;
        gbc.gridy = 0;
        gbc.gridheight = 4;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        this.add(scrollPane, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btPruefungHinzufuegen = new JButton("Prüfung hinzufügen");
        btBearbeitungBestaetigen = new JButton("Bearbeitung übernehmen");
        btBearbeitungBestaetigen.setEnabled(false);
        btBearbeitungVerwerfen = new JButton("Bearbeitung abbrechen");
        btBearbeitungVerwerfen.setEnabled(false);
        btAllesBestaetigen = new JButton("Alles übernehmen");
        btAllesAbbrechen = new JButton("Abbrechen");

        btPruefungHinzufuegen.addActionListener(this::pruefungHinzufuegenAction);
        btBearbeitungBestaetigen.addActionListener(this::bearbeitungBestaetigenAction);
        btBearbeitungVerwerfen.addActionListener(this::bearbeitungVerwerfenAction);
        btAllesBestaetigen.addActionListener(this::allesBestaetigenAction);
        btAllesAbbrechen.addActionListener(this::allesAbbrechenAction);

        buttonPanel.add(btPruefungHinzufuegen);
        buttonPanel.add(btBearbeitungBestaetigen);
        buttonPanel.add(btBearbeitungVerwerfen);
        buttonPanel.add(btAllesBestaetigen);
        buttonPanel.add(btAllesAbbrechen);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2; // über beide Spalten
        gbc.gridheight = 1;
        gbc.anchor = GridBagConstraints.CENTER; // rechtsbündig
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(10, 0, 0, 0); // Abstand nach oben
        this.add(buttonPanel, gbc);
        popupMenu = new JPopupMenu();
        JMenuItem loeschenItem = new JMenuItem("Datensatz löschen");
        loeschenItem.addActionListener(this::loeschenPopupItemAction);
        popupMenu.add(loeschenItem);

        updateUIState();
        this.setVisible(true);
    }

    private void mouseAction(MouseEvent e) {
        if (SwingUtilities.isRightMouseButton(e)) {
            int viewRow = vorschauTabelle.rowAtPoint(e.getPoint());
            int viewCol = vorschauTabelle.columnAtPoint(e.getPoint());
            if (viewRow == -1 || viewCol == -1){
                return;
            }
            int currentViewRow = viewRow;
            int currentModelRow = vorschauTabelle.convertRowIndexToModel(viewRow);
            int column = vorschauTabelle.columnAtPoint(e.getPoint());
            if (currentModelRow != -1 && column != -1) {
                vorschauTabelle.setRowSelectionInterval(currentViewRow, currentViewRow);
                vorschauTabelle.setColumnSelectionInterval(viewCol, viewCol);
                ausgewaehltePruefung = ausstehendePruefungen.get(currentViewRow);
                popupMenu.show(vorschauTabelle, e.getX(), e.getY());
            }
        }
    }

    private void loeschenPopupItemAction(ActionEvent event) {
        int result = JOptionPane.showConfirmDialog(this, "Wollen Sie den Datensatz wirklich löschen?", "Bestätigung", JOptionPane.YES_NO_OPTION);
        if (result == JOptionPane.YES_OPTION) {
            ausstehendePruefungen.remove(ausgewaehltePruefung);
            tableModel.aktualisieren(ausstehendePruefungen);
            bearbeitungBeenden();
        }
    }

    private void allesAbbrechenAction(ActionEvent event) {
        if (!ausstehendePruefungen.isEmpty()) {
            int result = JOptionPane.showConfirmDialog(this, "Alle bisher angelegten Prüfungen werden verworfen.\nMöchten Sie wirklich abbrechen?",
                    "Abbrechen bestätigen", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (result != JOptionPane.YES_OPTION) {
                return;
            }
        }
        dispose();
    }

    private void updateUIState() {
        btBearbeitungBestaetigen.setEnabled(isEditMode);
        btBearbeitungVerwerfen.setEnabled(isEditMode);
        btPruefungHinzufuegen.setEnabled(!isEditMode);

        cbSchueler.setEnabled(!isEditMode);
        cbKurs.setEnabled(true);
        sequenzSelector.setEnabled(true);
        cbPruefungsAnlass.setEnabled(true);
    }

    private void bearbeitungVerwerfenAction(ActionEvent e) {
       bearbeitungBeenden();
    }

    private void bearbeitungBeenden() {
        vorschauTabelle.clearSelection();
        selectedRow = -1;
        ausgewaehltePruefung = null;
        cbSchueler.setSelectedItem(null);
        cbKurs.removeAllItems();
        isEditMode = false;
        updateUIState();
    }

    private void bearbeitungBestaetigenAction(ActionEvent e) {
        bearbeitungUebernehmen();
    }

    private boolean bearbeitungUebernehmen() {
        if (selectedRow >= 0) {
            ausgewaehltePruefung = ausstehendePruefungen.get(selectedRow);
            Kurs ausgewaehlterKurs = (Kurs) cbKurs.getSelectedItem();
            Schueler ausgewaehlterSchueler = (Schueler) cbSchueler.getSelectedItem();
            Pruefungsanlass anlass = (Pruefungsanlass) cbPruefungsAnlass.getSelectedItem();
            String pruefungsfolge = (String) sequenzSelector.getSelectedItem();
            if (anlass == null) {
                JOptionPane.showMessageDialog(this, "Es wurde kein Prüfungsanlass ausgewählt.");
                return false;
            }
            if (!ausgewaehltePruefung.getKurs().equals(ausgewaehlterKurs)) {
                if (checkDuplikateInAusstehendePruefungen(ausgewaehltePruefung, ausgewaehlterKurs)) {
                    JOptionPane.showMessageDialog(this, "Die Prüfung wurde bereits angelegt.");
                    vorschauTabelle.clearSelection();
                    isEditMode = false;
                    updateUIState();
                    return false;
                }
            }
            if (abitur.pruefePruefungsdoublette(ausgewaehltePruefung)) {
                JOptionPane.showMessageDialog(this, "Eine mündliche Prüfung für " + ausgewaehltePruefung.getSchueler().getNachname() + ", " + ausgewaehltePruefung.getSchueler().getVorname() +
                        "\nim Fach " + ausgewaehltePruefung.getKurs().getFach().getBezeichnung() + " ist schon im Datenbestand vorhanden.");
                return false;
            }
            ausgewaehltePruefung.setKurs(ausgewaehlterKurs);
            ausgewaehltePruefung.setPruefer(ausgewaehlterKurs.getFachlehrer());
            Abiturfach abiturfach = ausgewaehlterSchueler.gibAbifachZuKurs(ausgewaehlterKurs);
            ausgewaehltePruefung.setAbiturfach(abiturfach);
            ausgewaehltePruefung.setPruefungsFolge(pruefungsfolge);
            ausgewaehltePruefung.setPruefungsanlass(anlass);
            vorschauTabelle.clearSelection();
            isEditMode = false;
            updateUIState();
            tableModel.aktualisieren(ausstehendePruefungen);
        }
        return true;
    }

    private void tableSelectionAction(ListSelectionEvent e) {
        if (!e.getValueIsAdjusting()) {
            selectedRow = vorschauTabelle.getSelectedRow();
            if (selectedRow >= 0) {
                ausgewaehltePruefung = ausstehendePruefungen.get(selectedRow);
                cbSchueler.setSelectedItem(ausgewaehltePruefung.getSchueler());
                cbKurs.setSelectedItem(ausgewaehltePruefung.getKurs());
                sequenzSelector.setSelectedItem(ausgewaehltePruefung.getPruefungsFolge());
                cbPruefungsAnlass.setSelectedItem(ausgewaehltePruefung.getPruefungsanlass());
                isEditMode = true;
                updateUIState();
            }
        }
    }

    private void allesBestaetigenAction(ActionEvent actionEvent) {
        if (isEditMode && !bearbeitungUebernehmen()) {
            return;
        }
        fuerUebernahmeBestaetigt = true;
        dispose();
    }

    private boolean checkDuplikateInAusstehendePruefungen(Pruefung pPruefung,  Kurs kurs) {
        if (ausstehendePruefungen.isEmpty()) {
            return false;
        }
        for (Pruefung p : ausstehendePruefungen) {
            if (p == pPruefung) {
                continue;
            }
            if (p.getSchueler().getSchildId().equals(pPruefung.getSchueler().getSchildId()) && p.getKurs().equals(kurs)) {
                return true;
            }
        }
        return false;
    }

    private void pruefungHinzufuegenAction(ActionEvent actionEvent) {
        Schueler ausgewaehlterSchueler = (Schueler) cbSchueler.getSelectedItem();
        Kurs ausgewaehlterKurs = (Kurs) cbKurs.getSelectedItem();
        if (ausgewaehlterSchueler == null || ausgewaehlterKurs == null) {
            return;
        }
        Abiturfach abiturfach = ausgewaehlterSchueler.gibAbifachZuKurs(ausgewaehlterKurs);
        ausgewaehltePruefung = new Pruefung(ausgewaehlterSchueler, ausgewaehlterKurs, ausgewaehlterKurs.getFachlehrer(), abiturfach);
        ausgewaehltePruefung.setAbiturfach(abiturfach);
        ausgewaehltePruefung.setPruefungsFolge((String) sequenzSelector.getSelectedItem());
        Pruefungsanlass anlass = (Pruefungsanlass) cbPruefungsAnlass.getSelectedItem();
        if (anlass == null) {
            JOptionPane.showMessageDialog(this, "Es wurde kein Prüfungsanlass ausgewählt.");
            return;
        }
        ausgewaehltePruefung.setPruefungsanlass(anlass);
        ausgewaehltePruefung.setPruefungsform(Pruefungsform.MUENDLICH);

        if (checkDuplikateInAusstehendePruefungen(ausgewaehltePruefung, ausgewaehlterKurs)) {
            JOptionPane.showMessageDialog(this, "Die Prüfung ist schon im Datenpool des Eingabefensters");
            return;
        }
        if (abitur.pruefePruefungsdoublette(ausgewaehltePruefung)) {
            JOptionPane.showMessageDialog(this, "Eine mündliche Prüfung für " + ausgewaehltePruefung.getSchueler().getNachname() + ", " + ausgewaehltePruefung.getSchueler().getVorname() +
                    "\nim Fach " + ausgewaehltePruefung.getKurs().getFach().getBezeichnung() + " ist schon im Datenbestand vorhanden.");
            return;
        }

        ausstehendePruefungen.add(ausgewaehltePruefung);
        tableModel.aktualisieren(ausstehendePruefungen);
    }

    private void schuelerSelectorAction(ActionEvent actionEvent) {
        Schueler ausgewaehlterSchueler = (Schueler) cbSchueler.getSelectedItem();
        if (ausgewaehlterSchueler != null) {
            cbKurs.removeAllItems();
            cbKurs.addItem(ausgewaehlterSchueler.getPruefung(Abiturfach.AB1).getKurs());
            cbKurs.addItem(ausgewaehlterSchueler.getPruefung(Abiturfach.AB2).getKurs());
            cbKurs.addItem(ausgewaehlterSchueler.getPruefung(Abiturfach.AB3).getKurs());

//            if (ausgewaehlterStudent.isLatinum()) {
//                Course latein = Starter.dataManager.findCourseByName("L0 G1");
//                if (latein != null) {
//                    cbKurs.addItem(latein);
//                }
//            }
            cbKurs.revalidate();
            cbKurs.repaint();
            cbKurs.setEnabled(true);
        }
    }

    public void updateComboBox() {
        cbSchueler.removeAllItems();
        List<Schueler> schueler = abitur.getSchuelerList();
        for (Schueler s : schueler) {
            cbSchueler.addItem(s);
        }
        cbSchueler.revalidate();
        cbSchueler.repaint();
        SwingUtilities.invokeLater(() -> cbSchueler.setSelectedItem(null));
        cbKurs.removeAllItems();
        cbKurs.setSelectedItem(null);
    }

    public List<Pruefung> gibPruefungen() {
        return fuerUebernahmeBestaetigt ? ausstehendePruefungen : List.of();
    }
}

