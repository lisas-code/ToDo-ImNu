package org.example;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JList;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

public class ToDoRenderer extends DefaultListCellRenderer {

    private final String SCHRIFTART = "Lucida Bright";

    // Prioritätsfarben
    private final Color gruen = new Color(200, 245, 210);      // niedrig
    private final Color orange = new Color(255, 210, 150);     // mittel
    private final Color rot = new Color(255, 180, 180);        // hoch

    // Erledigte Aufgaben
    private final Color erledigtGruen = new Color(145, 220, 160);

    // Randfarbe bei Auswahl
    private final Color auswahlRand = new Color(30, 30, 30);

    @Override
    public Component getListCellRendererComponent(
            JList<?> liste,
            Object wert,
            int index,
            boolean istAusgewaehlt,
            boolean hatFokus
    ) {
        Component component = super.getListCellRendererComponent(
                liste,
                wert,
                index,
                istAusgewaehlt,
                hatFokus
        );

        if (wert instanceof ToDo todo) {
            setText(todo.toString());

            // Vollflächige Farbe je nach Status/Priorität
            if (todo.istErledigt()) {
                setBackground(erledigtGruen);
            } else if (todo.getPrioritaet() == Prioritaet.HOCH) {
                setBackground(rot);
            } else if (todo.getPrioritaet() == Prioritaet.MITTEL) {
                setBackground(orange);
            } else {
                setBackground(gruen);
            }

            // Prioritätszeilen behalten schwarze Schrift
            setForeground(Color.BLACK);

            // Wenn ausgewählt, bleibt die Farbe erhalten,
            // aber der Rand wird stärker sichtbar.
            if (istAusgewaehlt) {
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(auswahlRand, 3),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)
                ));
            } else {
                setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
            }

            setFont(new Font(SCHRIFTART, Font.BOLD, 15));
            setOpaque(true);
        }

        return component;
    }
}