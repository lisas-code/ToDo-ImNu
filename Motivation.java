package org.example;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import java.time.LocalDate;
import java.util.Random;
public class Motivation {
    // Liste mit möglichen Motivationssprüchen.
    private static final String[] SPRUECHE = {
            "Du schaffst das Schritt für Schritt!",
            "Heute ist ein guter Tag, um Fortschritt zu machen.",
            "Kleine Schritte bringen dich ans Ziel.",
            "Fokus. Ruhe. Eine Aufgabe nach der anderen.",
            "Toppi Frutti, du bist auf Kurs!",
            "Mach es nicht perfekt. Mach es erstmal fertig."
    };
    // Speichert, wann zuletzt ein Spruch angezeigt wurde.
// In dieser einfachen Version gilt das nur während das Programm läuft.
    private static LocalDate letzterSpruchTag = null;
    // Zeigt einen Motivationsspruch an.
    public static void anzeigen(JFrame fenster) {
        LocalDate heute = LocalDate.now();
// Wenn heute schon ein Spruch angezeigt wurde, wird nichts nochmal angezeigt.
        if (heute.equals(letzterSpruchTag)) {
            return;
        }
        letzterSpruchTag = heute;
        Random random = new Random();
        String spruch = SPRUECHE[random.nextInt(SPRUECHE.length)];
        JOptionPane.showMessageDialog(
                fenster,
                spruch,
                "Motivation des Tages",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}