package de.abiturplanung.formulare.abiturformulare;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class FormularvorschauPanel extends JPanel {
    private BufferedImage bild = null; //Null-Initialisierung ist bei Attributvariablen eigentlich überflüssig. steht hier nur als Erinnerung an den Bug beim Laden mit einer RuntimeException,

    public FormularvorschauPanel(String bildPfad) {
        try {
            bild = ImageIO.read(new File(bildPfad));
        } catch (IOException e) {
// Exception wird inm paintComponent abgefangen.
        }
        setBackground(Color.LIGHT_GRAY);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (bild == null) {
            g.setColor(Color.DARK_GRAY);
            g.drawString("Keine Formularvorschau verfügbar.", 20, 30);
            return;
        }
        int rand = 15;
        int breite = Math.max(0, getWidth() - 2 * rand);
        int hoehe = Math.max(0, getHeight() - 2 * rand);
        double faktor = Math.min((double) breite / bild.getWidth(), (double) hoehe / bild.getHeight());

        int bildBreite = (int) (bild.getWidth() * faktor);
        int bildHoehe = (int) (bild.getHeight() * faktor);

        int x = rand + (breite - bildBreite) / 2;
        int y = rand + (hoehe - bildHoehe) / 2;

        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(bild, x, y, bildBreite, bildHoehe, null);
        g2.dispose();
    }
}
