package org.example;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;

public class Speicher {

    private static final String APP_NAME = "ToDo-ImNu";

    // Neues Trennzeichen
    private static final String TRENNER = "◊|◊";

    private static final DateTimeFormatter DATEI_DATUM =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final DateTimeFormatter DATUM_ZEIT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void speichern(ToDoManager manager) {
        File ordner = getSpeicherOrdner();

        if (!ordner.exists()) {
            ordner.mkdirs();
        }

        String heutigesDatum = LocalDate.now().format(DATEI_DATUM);
        File datei = new File(ordner, "todos_" + heutigesDatum + ".txt");

        // Erst in eine temporäre Datei schreiben.
        // Dadurch wird die echte Datei nicht sofort zerstört, falls beim Speichern etwas schiefgeht.
        File tempDatei = new File(ordner, "todos_" + heutigesDatum + ".tmp");

        try (PrintWriter writer = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(tempDatei), StandardCharsets.UTF_8)
        )) {

            for (ToDo todo : manager.alle()) {
                String faelligkeit = "";

                if (todo.getFaelligkeitsDatum() != null) {
                    faelligkeit = todo.getFaelligkeitsDatum().format(DATUM_ZEIT);
                }

                String kategorie = "Allgemein";

                if (todo.getKategorie() != null) {
                    kategorie = todo.getKategorie().toString();
                }

                // Saubere Zeile OHNE Trennzeichen am Anfang und OHNE Trennzeichen am Ende.
                writer.println(
                        todo.getId() + TRENNER
                                + textSicher(todo.getTitel()) + TRENNER
                                + textSicher(todo.getBeschreibung()) + TRENNER
                                + textSicher(kategorie) + TRENNER
                                + todo.getPrioritaet().name() + TRENNER
                                + faelligkeit + TRENNER
                                + todo.istErledigt()
                );
            }

        } catch (IOException e) {
            System.out.println("Fehler beim Speichern.");
            e.printStackTrace();
            return;
        }

        // Alte Datei ersetzen.
        if (datei.exists() && !datei.delete()) {
            System.out.println("Alte Speicherdatei konnte nicht gelöscht werden.");
            return;
        }

        if (!tempDatei.renameTo(datei)) {
            System.out.println("Temporäre Speicherdatei konnte nicht umbenannt werden.");
            return;
        }

        System.out.println("ToDos wurden gespeichert in:");
        System.out.println(datei.getAbsolutePath());
    }

    public static ToDoManager laden() {
        File ordner = getSpeicherOrdner();
        File neuesteDatei = findeNeuesteDatei(ordner);

        if (neuesteDatei == null) {
            File alterProjektOrdner = new File("speicher");
            File alteDatei = findeNeuesteDatei(alterProjektOrdner);

            if (alteDatei != null) {
                System.out.println("Alte Speicherdatei gefunden:");
                System.out.println(alteDatei.getAbsolutePath());

                ToDoManager manager = ladeAusDatei(alteDatei);

                // Nur speichern, wenn wirklich ToDos geladen wurden.
                if (!manager.alle().isEmpty()) {
                    speichern(manager);
                }

                return manager;
            }

            System.out.println("Keine Speicherdatei gefunden. Neuer leerer Manager wird erstellt.");
            return new ToDoManager();
        }

        System.out.println("Lade ToDos aus:");
        System.out.println(neuesteDatei.getAbsolutePath());

        return ladeAusDatei(neuesteDatei);
    }

    private static ToDoManager ladeAusDatei(File datei) {
        ToDoManager manager = new ToDoManager();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(datei), StandardCharsets.UTF_8)
        )) {
            String zeile;

            while ((zeile = reader.readLine()) != null) {
                if (zeile.isBlank()) {
                    continue;
                }

                try {
                    String[] teile = teileAusZeile(zeile);

                    if (teile.length < 7) {
                        System.out.println("Ungültige Zeile übersprungen:");
                        System.out.println(zeile);
                        continue;
                    }

                    int id = Integer.parseInt(teile[0]);
                    String titel = teile[1];
                    String beschreibung = teile[2];
                    Kategorie kategorie = kategorieAusPfad(teile[3]);
                    Prioritaet prioritaet = Prioritaet.ausText(teile[4]);

                    LocalDateTime faelligkeit = null;

                    if (!teile[5].isBlank()) {
                        faelligkeit = LocalDateTime.parse(teile[5], DATUM_ZEIT);
                    }

                    boolean erledigt = Boolean.parseBoolean(teile[6]);

                    ToDo todo = new ToDo(
                            id,
                            titel,
                            beschreibung,
                            kategorie,
                            prioritaet,
                            faelligkeit
                    );

                    if (erledigt) {
                        todo.alsErledigtMarkieren();
                    }

                    manager.hinzufuegen(todo);

                } catch (Exception fehlerInZeile) {
                    System.out.println("Fehlerhafte ToDo-Zeile wurde übersprungen:");
                    System.out.println(zeile);
                    fehlerInZeile.printStackTrace();
                }
            }

        } catch (Exception e) {
            System.out.println("Fehler beim Laden. Es wird mit leerer Liste weitergemacht.");
            e.printStackTrace();
        }

        return manager;
    }

    private static String[] teileAusZeile(String zeile) {
        String[] teile;

        if (zeile.contains(TRENNER)) {
            teile = zeile.split(Pattern.quote(TRENNER), -1);
        } else {
            // Unterstützung für alte Dateien mit einfachem |
            teile = zeile.split("\\|", -1);
        }

        // Reparatur für Zeilen, die versehentlich mit dem Trennzeichen anfangen.
        // Beispiel:
        // ◊|◊1◊|◊hi...
        if (teile.length > 0 && teile[0].isBlank()) {
            teile = entferneErstesElement(teile);
        }

        // Reparatur für Zeilen, die versehentlich mit dem Trennzeichen enden.
        if (teile.length > 0 && teile[teile.length - 1].isBlank()) {
            teile = entferneLetztesElement(teile);
        }

        return teile;
    }

    private static String[] entferneErstesElement(String[] original) {
        String[] neu = new String[original.length - 1];

        for (int i = 1; i < original.length; i++) {
            neu[i - 1] = original[i];
        }

        return neu;
    }

    private static String[] entferneLetztesElement(String[] original) {
        String[] neu = new String[original.length - 1];

        for (int i = 0; i < original.length - 1; i++) {
            neu[i] = original[i];
        }

        return neu;
    }

    private static File getSpeicherOrdner() {
        String appData = System.getenv("APPDATA");

        if (appData != null && !appData.isBlank()) {
            return new File(appData + File.separator + APP_NAME + File.separator + "speicher");
        }

        return new File(System.getProperty("user.home") + File.separator + APP_NAME + File.separator + "speicher");
    }

    private static File findeNeuesteDatei(File ordner) {
        if (ordner == null || !ordner.exists()) {
            return null;
        }

        File[] dateien = ordner.listFiles((dir, name) ->
                name.startsWith("todos_") && name.endsWith(".txt")
        );

        if (dateien == null || dateien.length == 0) {
            return null;
        }

        File neueste = dateien[0];

        for (File datei : dateien) {
            if (datei.getName().compareTo(neueste.getName()) > 0) {
                neueste = datei;
            }
        }

        return neueste;
    }

    private static String textSicher(String text) {
        if (text == null) {
            return "";
        }

        return text
                .replace(TRENNER, "/")
                .replace("\n", " ")
                .replace("\r", " ");
    }

    private static Kategorie kategorieAusPfad(String pfad) {
        if (pfad == null || pfad.isBlank()) {
            return new Kategorie("Allgemein");
        }

        String[] teile = pfad.split("/");
        Kategorie aktuelleKategorie = null;

        for (String teil : teile) {
            aktuelleKategorie = new Kategorie(teil, aktuelleKategorie);
        }

        return aktuelleKategorie;
    }
}