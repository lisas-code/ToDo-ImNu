package org.example;
import java.io.Serializable;
import java.util.Objects;

public class Kategorie implements Serializable {
    private static final long serialVersionUID = 1L;
    // Name dieser Kategorie, z. B. "Java".
    private String name;
    // Übergeordnete Kategorie, z. B. "Projektwoche".
// Wenn es keine übergeordnete Kategorie gibt, ist der Wert null.
    private Kategorie uebergeordneteKategorie;
    // Konstruktor für eine Hauptkategorie ohne übergeordnete Kategorie.
    public Kategorie(String name) {
        this.name = name;
        this.uebergeordneteKategorie = null;
    }
    // Konstruktor für eine Unterkategorie mit übergeordneter Kategorie.
    public Kategorie(String name, Kategorie uebergeordneteKategorie) {
        this.name = name;
        this.uebergeordneteKategorie = uebergeordneteKategorie;
    }
    // Gibt den Namen zurück.
    public String getName() {
        return name;
    }
    // Ändert den Namen.
    public void setName(String name) {
        this.name = name;
    }
    // Gibt die übergeordnete Kategorie zurück.
    public Kategorie getUebergeordneteKategorie() {
        return uebergeordneteKategorie;
    }
    // Ändert die übergeordnete Kategorie.
    public void setUebergeordneteKategorie(Kategorie
                                                   uebergeordneteKategorie) {
        this.uebergeordneteKategorie = uebergeordneteKategorie;
    }
    // Prüft, ob diese Kategorie eine Hauptkategorie ist.
    public boolean istHauptKategorie() {
        return uebergeordneteKategorie == null;
    }
// Erstellt den kompletten Kategoriepfad.

    public String getPfad() {
// Wenn es keine übergeordnete Kategorie gibt, besteht der Pfad nur aus dem eigenen Namen.
        if (uebergeordneteKategorie == null) {
            return name;
        }
// Wenn es eine übergeordnete Kategorie gibt, wird deren Pfad davor gesetzt.
        return uebergeordneteKategorie.getPfad() + "/" + name;
    }
    // Gibt die Kategorie als Text aus.
    @Override
    public String toString() {
        return getPfad();
    }
// equals wird genutzt, um Kategorien sinnvoll vergleichen zu können.
// Ohne diese Methode würde Java nur prüfen, ob es exakt dasselbe Objekt ist.
    @Override
    public boolean equals(Object objekt) {
// Wenn beide auf dasselbe Objekt zeigen, sind sie gleich.
        if (this == objekt) {
            return true;
        }
// Wenn das andere Objekt keine Kategorie ist, kann es nicht gleich sein.
        if (!(objekt instanceof Kategorie andereKategorie)) {
            return false;
        }
// Zwei Kategorien gelten als gleich, wenn ihr kompletter Pfad gleich ist.
        return Objects.equals(this.getPfad(), andereKategorie.getPfad());
    }
    // hashCode gehört zu equals dazu.
// Wenn man equals überschreibt, sollte man auch hashCode überschreiben.
    @Override
    public int hashCode() {
        return Objects.hash(getPfad());
    }
}