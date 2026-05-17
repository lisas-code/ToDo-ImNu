package org.example;
// SwingUtilities hilft dabei, Swing-Fenster korrekt zu starten.
// Swing arbeitet am besten, wenn die Oberfläche über den sogenannten Event Dispatch Thread gestartet wird.
import javax.swing.SwingUtilities;
public class Main {
    // Diese Methode ist der Startpunkt des gesamten Programms.
    public static void main(String[] args) {

// SwingUtilities.invokeLater sorgt dafür, dass das Fenster sauber im Swing-Thread gestartet wird.
// Der Pfeil "() ->" bedeutet: Führe danach diesen Code aus.
// new ToDoFenster() erstellt und öffnet unser Hauptfenster.
        SwingUtilities.invokeLater(() -> new ToDoFenster());
    }
}