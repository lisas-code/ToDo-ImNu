package org.example;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.Timer;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashSet;

import java.util.Set;
public class Erinnerung {
    // Zugriff auf alle ToDos.
    private ToDoManager manager;
    // Das Hauptfenster, damit Dialoge passend angezeigt werden.
    private JFrame fenster;
    // Speichert IDs von Aufgaben, für die bereits erinnert wurde.
    private Set<Integer> bereitsErinnert;
    // Konstruktor.
    public Erinnerung(ToDoManager manager, JFrame fenster) {
        this.manager = manager;
        this.fenster = fenster;
        this.bereitsErinnert = new HashSet<>();
    }
    // Startet die automatische Prüfung.
    public void starten() {
// Timer prüft alle 30 Sekunden.
// 30000 Millisekunden = 30 Sekunden.
        Timer timer = new Timer(30000, e -> pruefen());
        timer.start();
    }
    // Prüft alle Aufgaben auf bevorstehende Fälligkeit.
    private void pruefen() {
        LocalDateTime jetzt = LocalDateTime.now();
        for (ToDo todo : manager.alle()) {
// Erledigte Aufgaben brauchen keine Erinnerung mehr.
            if (todo.istErledigt()) {
                continue;
            }
// Aufgaben ohne Fälligkeitsdatum werden übersprungen.
            if (todo.getFaelligkeitsDatum() == null) {
                continue;
            }
// Wenn schon erinnert wurde, wird nicht nochmal erinnert.
            if (bereitsErinnert.contains(todo.getId())) {
                continue;
            }
// Berechnet die Minuten zwischen jetzt und dem Fälligkeitsdatum.
            long minutenBisFaellig = Duration.between(jetzt,
                    todo.getFaelligkeitsDatum()).toMinutes();

// Wenn die Aufgabe in maximal 60 Minuten fällig ist, wird erinnert.
            if (minutenBisFaellig <= 60 && minutenBisFaellig >= 0) {
                bereitsErinnert.add(todo.getId());
                TonManager.warnsignal();
                JOptionPane.showMessageDialog(
                        fenster,
                        "Erinnerung: '" + todo.getTitel() + "' ist bald fällig!",
                "ToDo-Erinnerung",
                        JOptionPane.WARNING_MESSAGE
);
            }
        }
    }
}