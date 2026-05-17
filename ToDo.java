package org.example;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Diese Klasse beschreibt eine einzelne ToDo-Aufgabe.
// Eine Aufgabe besitzt z. B. Titel, Beschreibung, Kategorie, Priorität,
// Fälligkeitsdatum und den Status "offen" oder "erledigt".
public class ToDo implements Serializable {

    private static final long serialVersionUID = 1L;

    // Eindeutige Nummer der Aufgabe.
    private int id;

    // Kurzer Titel der Aufgabe.
    private String titel;

    // Genauere Beschreibung der Aufgabe.
    private String beschreibung;

    // Kategorie der Aufgabe, z. B. Schule/Projektwoche/Java.
    private Kategorie kategorie;

    // Priorität: NIEDRIG, MITTEL oder HOCH.
    private Prioritaet prioritaet;

    // Datum und Uhrzeit, wann die Aufgabe fällig ist.
    private LocalDateTime faelligkeitsDatum;

    // false = offen, true = erledigt.
    private boolean erledigt;

    // Konstruktor: Wird aufgerufen, wenn ein neues ToDo erstellt wird.
    public ToDo(int id, String titel, String beschreibung, Kategorie kategorie, Prioritaet prioritaet, LocalDateTime faelligkeitsDatum) {
        this.id = id;
        this.titel = titel;
        this.beschreibung = beschreibung;
        this.kategorie = kategorie;

        // Priorität wird über den Setter gesetzt,
        // damit automatisch MITTEL genommen wird, falls null übergeben wurde.
        setPrioritaet(prioritaet);

        this.faelligkeitsDatum = faelligkeitsDatum;

        // Neue Aufgaben sind am Anfang offen.
        this.erledigt = false;
    }

    public int getId() {
        return id;
    }

    public String getTitel() {
        return titel;
    }

    public void setTitel(String titel) {
        this.titel = titel;
    }

    public String getBeschreibung() {
        return beschreibung;
    }

    public void setBeschreibung(String beschreibung) {
        this.beschreibung = beschreibung;
    }

    public Kategorie getKategorie() {
        return kategorie;
    }

    public void setKategorie(Kategorie kategorie) {
        this.kategorie = kategorie;
    }

    public Prioritaet getPrioritaet() {
        return prioritaet;
    }

    public void setPrioritaet(Prioritaet prioritaet) {
        if (prioritaet == null) {
            this.prioritaet = Prioritaet.MITTEL;
        } else {
            this.prioritaet = prioritaet;
        }
    }

    public LocalDateTime getFaelligkeitsDatum() {
        return faelligkeitsDatum;
    }

    public void setFaelligkeitsDatum(LocalDateTime faelligkeitsDatum) {
        this.faelligkeitsDatum = faelligkeitsDatum;
    }

    public boolean istErledigt() {
        return erledigt;
    }

    public void alsErledigtMarkieren() {
        this.erledigt = true;
    }

    public void alsOffenMarkieren() {
        this.erledigt = false;
    }

    // Prüft, ob eine Aufgabe abgelaufen ist.
    public boolean istAbgelaufen() {
        return !erledigt
                && faelligkeitsDatum != null
                && faelligkeitsDatum.isBefore(LocalDateTime.now());
    }

    // Verschiebt offene, abgelaufene Aufgaben auf den nächsten Tag.
    public void verschiebenNaechsterTag() {
        if (istAbgelaufen()) {
            this.faelligkeitsDatum = this.faelligkeitsDatum.plusDays(1);
        }
    }

    // Bestimmt, wie ein ToDo in der Liste angezeigt wird.
    @Override
    public String toString() {
        String status = erledigt ? "erledigt" : "offen";

        String kategorieText = "Allgemein";

        if (kategorie != null) {
            kategorieText = kategorie.toString();
        }

        String frist = "keine Frist";

        if (faelligkeitsDatum != null) {
            // Kurzes Datumsformat:
            // Beispiel: 07.05.26 16:57
            frist = faelligkeitsDatum.format(DateTimeFormatter.ofPattern("dd.MM.yy HH:mm"));
        }

        return "[" + status + "] "
                + titel
                + " | Priorität: " + prioritaet
                + " | Kategorie: " + kategorieText
                + " | Fällig: " + frist;
    }
}

// Priorität direkt in dieser Datei.
// Dadurch brauchst du keine extra Prioritaet.java.
enum Prioritaet {

    NIEDRIG("niedrig"),
    MITTEL("mittel"),
    HOCH("hoch");

    private final String anzeigeName;

    Prioritaet(String anzeigeName) {
        this.anzeigeName = anzeigeName;
    }

    @Override
    public String toString() {
        return anzeigeName;
    }

    // Wichtig für das Laden aus Textdateien.
    // Versteht sowohl neue Werte als auch alte Zahlen.
    public static Prioritaet ausText(String text) {
        if (text == null || text.isBlank()) {
            return MITTEL;
        }

        String wert = text.trim().toLowerCase();

        return switch (wert) {
            case "hoch", "1" -> HOCH;
            case "mittel", "2" -> MITTEL;
            case "niedrig", "3" -> NIEDRIG;
            default -> MITTEL;
        };
    }
}