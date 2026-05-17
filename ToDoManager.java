package org.example;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Diese Klasse verwaltet alle ToDos.
// Sie ist die zentrale Steuerung für Hinzufügen, Löschen, Bearbeiten,
// Erledigen, Wieder-öffnen und Duplizieren.
public class ToDoManager implements Serializable {

    private static final long serialVersionUID = 1L;

    // Liste mit allen ToDos.
    private List<ToDo> todos;

    // Speichert, welche ID das nächste neue ToDo bekommt.
    private int naechsteId;

    public ToDoManager() {
        this.todos = new ArrayList<>();
        this.naechsteId = 1;
    }

    // Fügt ein neues ToDo aus den Eingaben der Oberfläche hinzu.
    // Wichtig: prioritaet ist jetzt vom Typ Prioritaet, nicht mehr int.
    public void hinzufuegen(String titel, String beschreibung, Kategorie kategorie, Prioritaet prioritaet, LocalDateTime faelligkeitsDatum) {
        ToDo neuesTodo = new ToDo(
                naechsteId,
                titel,
                beschreibung,
                kategorie,
                prioritaet,
                faelligkeitsDatum
        );

        todos.add(neuesTodo);

        // Nach jedem neuen ToDo erhöhen wir die ID.
        naechsteId++;
    }

    // Fügt ein bereits existierendes ToDo hinzu.
    // Diese Methode wird beim Laden aus der Textdatei benutzt.
    public void hinzufuegen(ToDo todo) {
        todos.add(todo);

        // Wenn z. B. ein gespeichertes ToDo die ID 7 hat,
        // muss das nächste neue ToDo mindestens ID 8 bekommen.
        if (todo.getId() >= naechsteId) {
            naechsteId = todo.getId() + 1;
        }
    }

    // Bearbeitet ein vorhandenes ToDo.
    // Diese Methode wird vom Button "Bearbeiten" im Fenster benutzt.
    public void bearbeiten(int id, String titel, String beschreibung, Kategorie kategorie, Prioritaet prioritaet, LocalDateTime faelligkeitsDatum) {
        ToDo todo = suchen(id);

        if (todo != null) {
            todo.setTitel(titel);
            todo.setBeschreibung(beschreibung);
            todo.setKategorie(kategorie);
            todo.setPrioritaet(prioritaet);
            todo.setFaelligkeitsDatum(faelligkeitsDatum);
        }
    }

    // Löscht ein ToDo anhand seiner ID.
    public void loeschen(int id) {
        todos.removeIf(todo -> todo.getId() == id);
    }

    // Sucht ein ToDo anhand seiner ID.
    public ToDo suchen(int id) {
        for (ToDo todo : todos) {
            if (todo.getId() == id) {
                return todo;
            }
        }

        return null;
    }

    // Markiert ein ToDo als erledigt.
    public void erledigen(int id) {
        ToDo todo = suchen(id);

        if (todo != null) {
            todo.alsErledigtMarkieren();
        }
    }

    // Setzt ein erledigtes ToDo wieder auf offen.
    public void oeffnen(int id) {
        ToDo todo = suchen(id);

        if (todo != null) {
            todo.alsOffenMarkieren();
        }
    }

    // Gibt alle ToDos zurück.
    public List<ToDo> alle() {
        return todos;
    }

    // Gibt nur offene ToDos zurück.
    public List<ToDo> offene() {
        List<ToDo> offeneTodos = new ArrayList<>();

        for (ToDo todo : todos) {
            if (!todo.istErledigt()) {
                offeneTodos.add(todo);
            }
        }

        return offeneTodos;
    }

    // Gibt nur erledigte ToDos zurück.
    public List<ToDo> erledigte() {
        List<ToDo> erledigteTodos = new ArrayList<>();

        for (ToDo todo : todos) {
            if (todo.istErledigt()) {
                erledigteTodos.add(todo);
            }
        }

        return erledigteTodos;
    }

    // Gibt alle ToDos zurück, die zu einer bestimmten Kategorie gehören.
    public List<ToDo> nachKategorie(Kategorie kategorie) {
        List<ToDo> gefilterteTodos = new ArrayList<>();

        for (ToDo todo : todos) {
            if (todo.getKategorie() != null && todo.getKategorie().equals(kategorie)) {
                gefilterteTodos.add(todo);
            }
        }

        return gefilterteTodos;
    }

    // Verschiebt abgelaufene offene ToDos automatisch auf den nächsten Tag.
    public void verschiebenNaechsterTag() {
        for (ToDo todo : todos) {
            todo.verschiebenNaechsterTag();
        }
    }

    // Dupliziert ein vorhandenes ToDo.
    public void duplizieren(int id) {
        ToDo original = suchen(id);

        if (original != null) {
            ToDo kopie = new ToDo(
                    naechsteId,
                    original.getTitel(),
                    original.getBeschreibung(),
                    original.getKategorie(),
                    original.getPrioritaet(),
                    original.getFaelligkeitsDatum()
            );

            todos.add(kopie);
            naechsteId++;
        }
    }

    // Gibt alle ToDos in der Konsole aus.
    public void ausgeben() {
        for (ToDo todo : todos) {
            System.out.println(todo);
        }
    }
}