package org.example;
import java.awt.Toolkit;
public class TonManager {
    // Ton für erfolgreich erledigte Aufgaben.
    public static void erfolgston() {
        Toolkit.getDefaultToolkit().beep();
    }

    // Warnsignal für Erinnerungen.
    public static void warnsignal() {
        Toolkit.getDefaultToolkit().beep();
        try {
// Kurze Pause zwischen zwei Pieptönen.
            Thread.sleep(200);
        } catch (InterruptedException e) {
// Falls der Thread unterbrochen wird, wird das sauber weitergegeben.
                    Thread.currentThread().interrupt();
        }
        Toolkit.getDefaultToolkit().beep();

    }
}