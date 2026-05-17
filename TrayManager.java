package org.example;
import java.awt.AWTException;
import java.awt.Frame;
import java.awt.Image;
import java.awt.MenuItem;
import java.awt.PopupMenu;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.image.BufferedImage;
public class TrayManager {
    // Richtet das Symbol unten rechts im Windows-Systembereich ein.
    public static void einrichten(Frame fenster, Runnable beendenAktion) {
// Prüft, ob SystemTray auf dem Computer unterstützt wird.
        if (!SystemTray.isSupported()) {
            return;
        }

// Zugriff auf den SystemTray.
        SystemTray tray = SystemTray.getSystemTray();
// Einfaches unsichtbares Bild als Icon.
// Später kann man hier ein richtiges Icon laden.
        Image bild = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
// Rechtsklick-Menü für das TrayIcon.
        PopupMenu menu = new PopupMenu();
// Menüpunkt zum Öffnen des Fensters.
        MenuItem oeffnen = new MenuItem("Öffnen");
// Menüpunkt zum Beenden des Programms.
        MenuItem beenden = new MenuItem("Beenden");
// Aktion für "Öffnen".
        oeffnen.addActionListener(e -> {
            fenster.setVisible(true);
            fenster.toFront();
        });
// Aktion für "Beenden".
        beenden.addActionListener(e -> beendenAktion.run());
// Menüpunkte zum Menü hinzufügen.
        menu.add(oeffnen);
        menu.add(beenden);
// TrayIcon erstellen.
        TrayIcon icon = new TrayIcon(bild, "ToDo-ImNu", menu);
        icon.setImageAutoSize(true);
// Doppelklick oder Klick auf das Symbol öffnet das Fenster.
        icon.addActionListener(e -> {
            fenster.setVisible(true);
            fenster.toFront();
        });
        try {
            tray.add(icon);
        } catch (AWTException e) {
            System.out.println("TrayIcon konnte nicht hinzugefügt werden.");
        }
    }
}