package de.abiturplanung.gui.planung;

/**
 * Fachliche Klassifikation der Prüfungstage.
 *
 * Bewusste Trennung vom technischen Enum Modul, das auch
 * Funktionsbereiche ohne Bezug zu einer Prüfungsphase enthält
 * (z. B. Stammdaten und Formulare).
 *
 * Die teilweise Übereinstimmung der Enum-Werte wird bewusst
 * in Kauf genommen, um das fachliche Datenmodell unabhängig
 * von der Anwendungssteuerung zu halten und fachlich
 * unzulässige Zuordnungen bereits typseitig auszuschließen.
 */


public enum Pruefungphase {

    MUENDLICH_AB4("Mündliche Prüfungen im 4. Fach"),
    MUENDLICH_AB1_3("Mündliche Prüfungen im 1.–3. Fach"),
    SCHRIFTLICH("Schriftliche Prüfungen");

    private final String label;

    Pruefungphase(String label) {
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