package de.abiturplanung.gui.planung;

public enum Pruefungsanlass {
    REGULAER("Reguläre mündl. Prüfung im 4. Fach"),
    FREIWILLIG("Freiwillige mündl. Prüfung 1.-3. Fach"),
    EXISTENZ("Bestehensprüfung 1.–3. Fach"),
    ERGAENZUNGSPRUEFUNG("Ergänzungsprüfung (Latinum)");

    private final String label;

    Pruefungsanlass(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }

}
