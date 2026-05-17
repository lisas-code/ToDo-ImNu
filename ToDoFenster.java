package org.example;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;

public class ToDoFenster extends JFrame {

    private ToDoManager manager;

    private DefaultListModel<ToDo> listenModel;
    private JList<ToDo> todoListe;

    private JLabel statusText;
    private JLabel datumText;

    private JTextField titelFeld;
    private JTextField beschreibungFeld;
    private JTextField kategorieFeld;
    private JTextField datumFeld;

    private JComboBox<Prioritaet> prioritaetBox;
    private JSpinner uhrzeitSpinner;

    private LocalDate ausgewaehltesDatum;

    private final DateTimeFormatter datumAnzeigeFormat =
            DateTimeFormatter.ofPattern("dd.MM.yy");

    private final String SCHRIFTART = "Lucida Bright";

    private final Color schwarz = new Color(15, 15, 15);
    private final Color dunkelGrau = new Color(30, 30, 30);
    private final Color hellGruen = new Color(150, 230, 170);
    private final Color mint = new Color(180, 245, 205);
    private final Color orange = new Color(255, 180, 90);
    private final Color rot = new Color(255, 120, 120);
    private final Color gelb = new Color(255, 230, 140);
    private final Color blau = new Color(150, 200, 255);

    public ToDoFenster() {
        globaleSchriftartSetzen();

        manager = Speicher.laden();

        manager.verschiebenNaechsterTag();

        setTitle("ToDo-ImNu");
        setSize(1050, 620);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        getContentPane().setBackground(schwarz);

        listenModel = new DefaultListModel<>();
        todoListe = new JList<>(listenModel);
        todoListe.setCellRenderer(new ToDoRenderer());
        todoListe.setBackground(schwarz);
        todoListe.setForeground(Color.BLACK);
        todoListe.setFixedCellHeight(42);

        todoListe.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                todoInFelderLaden();
            }
        });

        statusText = new JLabel();
        statusText.setHorizontalAlignment(SwingConstants.CENTER);
        statusText.setFont(new Font(SCHRIFTART, Font.BOLD, 26));
        statusText.setForeground(hellGruen);

        datumText = new JLabel("Heute: " + LocalDate.now().format(datumAnzeigeFormat));
        datumText.setHorizontalAlignment(SwingConstants.CENTER);
        datumText.setFont(new Font(SCHRIFTART, Font.PLAIN, 16));
        datumText.setForeground(mint);

        titelFeld = new JTextField();
        beschreibungFeld = new JTextField();
        kategorieFeld = new JTextField();

        styleTextField(titelFeld);
        styleTextField(beschreibungFeld);
        styleTextField(kategorieFeld);

        prioritaetBox = new JComboBox<>(new Prioritaet[]{
                Prioritaet.NIEDRIG,
                Prioritaet.MITTEL,
                Prioritaet.HOCH
        });
        prioritaetBox.setBackground(dunkelGrau);
        prioritaetBox.setForeground(mint);
        prioritaetBox.setFont(new Font(SCHRIFTART, Font.BOLD, 14));

        ausgewaehltesDatum = LocalDate.now();

        datumFeld = new JTextField(ausgewaehltesDatum.format(datumAnzeigeFormat));
        datumFeld.setEditable(false);
        datumFeld.setPreferredSize(new Dimension(90, 32));
        datumFeld.setMinimumSize(new Dimension(90, 32));
        styleTextField(datumFeld);

        JButton kalenderButton = new JButton("Kalender");
        kalenderButton.setPreferredSize(new Dimension(95, 32));
        styleButton(kalenderButton, blau);
        kalenderButton.addActionListener(e -> kalenderOeffnen());

        JPanel datumPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        datumPanel.setBackground(schwarz);
        datumPanel.add(datumFeld);
        datumPanel.add(kalenderButton);

        uhrzeitSpinner = new JSpinner(new SpinnerDateModel());
        JSpinner.DateEditor uhrzeitEditor =
                new JSpinner.DateEditor(uhrzeitSpinner, "HH:mm");
        uhrzeitSpinner.setEditor(uhrzeitEditor);
        uhrzeitSpinner.setValue(new Date());
        uhrzeitSpinner.setPreferredSize(new Dimension(75, 32));
        uhrzeitSpinner.setMinimumSize(new Dimension(75, 32));
        styleSpinner(uhrzeitSpinner);

        JPanel fristPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        fristPanel.setBackground(schwarz);
        fristPanel.add(datumPanel);
        fristPanel.add(uhrzeitSpinner);

        JButton hinzufuegenButton = new JButton("Hinzufügen");
        JButton aenderungSpeichernButton = new JButton("Änderung speichern");
        JButton erledigtButton = new JButton("Erledigt");
        JButton offenButton = new JButton("Wieder offen");
        JButton duplizierenButton = new JButton("Duplizieren");
        JButton loeschenButton = new JButton("Löschen");
        JButton speichernSchliessenButton = new JButton("Speichern & schließen");

        styleButton(hinzufuegenButton, hellGruen);
        styleButton(aenderungSpeichernButton, blau);
        styleButton(erledigtButton, mint);
        styleButton(offenButton, gelb);
        styleButton(duplizierenButton, orange);
        styleButton(loeschenButton, rot);
        styleButton(speichernSchliessenButton, hellGruen);

        hinzufuegenButton.addActionListener(e -> hinzufuegen());
        aenderungSpeichernButton.addActionListener(e -> bearbeiten());
        erledigtButton.addActionListener(e -> erledigen());
        offenButton.addActionListener(e -> oeffnen());
        duplizierenButton.addActionListener(e -> duplizieren());
        loeschenButton.addActionListener(e -> loeschen());
        speichernSchliessenButton.addActionListener(e -> speichernUndSchliessen());

        JPanel kopfBereich = new JPanel(new GridLayout(2, 1));
        kopfBereich.setBackground(schwarz);
        kopfBereich.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        kopfBereich.add(statusText);
        kopfBereich.add(datumText);

        JPanel eingabePanel = new JPanel(new GridLayout(5, 2, 8, 8));
        eingabePanel.setBackground(schwarz);

        TitledBorder eingabeRahmen = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(hellGruen, 2),
                "Aufgabe"
        );
        eingabeRahmen.setTitleColor(hellGruen);
        eingabeRahmen.setTitleFont(new Font(SCHRIFTART, Font.BOLD, 14));
        eingabePanel.setBorder(eingabeRahmen);

        eingabePanel.add(label("Titel:", hellGruen));
        eingabePanel.add(titelFeld);

        eingabePanel.add(label("Beschreibung:", mint));
        eingabePanel.add(beschreibungFeld);

        eingabePanel.add(label("Kategorie:", gelb));
        eingabePanel.add(kategorieFeld);

        eingabePanel.add(label("Priorität:", orange));
        eingabePanel.add(prioritaetBox);

        eingabePanel.add(label("Frist Datum / Uhrzeit:", blau));
        eingabePanel.add(fristPanel);

        JPanel buttonPanel = new JPanel(new GridLayout(0, 2, 8, 8));
        buttonPanel.setBackground(schwarz);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 5));

        buttonPanel.add(hinzufuegenButton);
        buttonPanel.add(aenderungSpeichernButton);
        buttonPanel.add(erledigtButton);
        buttonPanel.add(offenButton);
        buttonPanel.add(duplizierenButton);
        buttonPanel.add(loeschenButton);
        buttonPanel.add(speichernSchliessenButton);

        JPanel untererBereich = new JPanel(new BorderLayout());
        untererBereich.setBackground(schwarz);
        untererBereich.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        untererBereich.add(eingabePanel, BorderLayout.CENTER);
        untererBereich.add(buttonPanel, BorderLayout.EAST);

        JScrollPane scrollPane = new JScrollPane(todoListe);
        scrollPane.getViewport().setBackground(schwarz);
        scrollPane.setBorder(BorderFactory.createLineBorder(hellGruen, 2));

        add(kopfBereich, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(untererBereich, BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                beenden();
            }
        });

        listeAktualisieren();

        // WICHTIG:
        // Hier wird NICHT automatisch gespeichert.
        // Sonst kann eine fehlerhaft geladene leere Liste deine Datei überschreiben.

        Erinnerung erinnerung = new Erinnerung(manager, this);
        erinnerung.starten();

        TrayManager.einrichten(this, this::beenden);

        setVisible(true);
        toFront();
        requestFocus();

        Motivation.anzeigen(this);
    }

    private void hinzufuegen() {
        String titel = titelFeld.getText();
        String beschreibung = beschreibungFeld.getText();
        String kategorieName = kategorieFeld.getText();

        if (titel.isBlank()) {
            JOptionPane.showMessageDialog(this, "Bitte einen Titel eingeben.");
            return;
        }

        if (kategorieName.isBlank()) {
            kategorieName = "Allgemein";
        }

        Kategorie kategorie = new Kategorie(kategorieName);
        Prioritaet prioritaet = (Prioritaet) prioritaetBox.getSelectedItem();
        LocalDateTime frist = fristAusEingabe();

        manager.hinzufuegen(
                titel,
                beschreibung,
                kategorie,
                prioritaet,
                frist
        );

        eingabenLeeren();
        listeAktualisieren();
        Speicher.speichern(manager);
    }

    private void bearbeiten() {
        ToDo ausgewaehlt = todoListe.getSelectedValue();

        if (ausgewaehlt == null) {
            JOptionPane.showMessageDialog(this, "Bitte zuerst ein ToDo auswählen.");
            return;
        }

        String titel = titelFeld.getText();
        String beschreibung = beschreibungFeld.getText();
        String kategorieName = kategorieFeld.getText();

        if (titel.isBlank()) {
            JOptionPane.showMessageDialog(this, "Bitte einen Titel eingeben.");
            return;
        }

        if (kategorieName.isBlank()) {
            kategorieName = "Allgemein";
        }

        Kategorie kategorie = new Kategorie(kategorieName);
        Prioritaet prioritaet = (Prioritaet) prioritaetBox.getSelectedItem();
        LocalDateTime frist = fristAusEingabe();

        manager.bearbeiten(
                ausgewaehlt.getId(),
                titel,
                beschreibung,
                kategorie,
                prioritaet,
                frist
        );

        listeAktualisieren();
        Speicher.speichern(manager);

        JOptionPane.showMessageDialog(this, "Änderung wurde gespeichert.");
    }

    private void loeschen() {
        ToDo ausgewaehlt = todoListe.getSelectedValue();

        if (ausgewaehlt == null) {
            JOptionPane.showMessageDialog(this, "Bitte zuerst ein ToDo auswählen.");
            return;
        }

        manager.loeschen(ausgewaehlt.getId());
        eingabenLeeren();
        listeAktualisieren();
        Speicher.speichern(manager);
    }

    private void erledigen() {
        ToDo ausgewaehlt = todoListe.getSelectedValue();

        if (ausgewaehlt == null) {
            JOptionPane.showMessageDialog(this, "Bitte zuerst ein ToDo auswählen.");
            return;
        }

        manager.erledigen(ausgewaehlt.getId());
        TonManager.erfolgston();

        listeAktualisieren();
        Speicher.speichern(manager);
    }

    private void oeffnen() {
        ToDo ausgewaehlt = todoListe.getSelectedValue();

        if (ausgewaehlt == null) {
            JOptionPane.showMessageDialog(this, "Bitte zuerst ein ToDo auswählen.");
            return;
        }

        manager.oeffnen(ausgewaehlt.getId());

        listeAktualisieren();
        Speicher.speichern(manager);
    }

    private void duplizieren() {
        ToDo ausgewaehlt = todoListe.getSelectedValue();

        if (ausgewaehlt == null) {
            JOptionPane.showMessageDialog(this, "Bitte zuerst ein ToDo auswählen.");
            return;
        }

        manager.duplizieren(ausgewaehlt.getId());

        listeAktualisieren();
        Speicher.speichern(manager);
    }

    private void kalenderOeffnen() {
        LocalDate neuesDatum = KalenderDialog.waehlen(this, ausgewaehltesDatum);

        if (neuesDatum != null) {
            ausgewaehltesDatum = neuesDatum;
            datumFeld.setText(ausgewaehltesDatum.format(datumAnzeigeFormat));
        }
    }

    private LocalDateTime fristAusEingabe() {
        Date zeitWert = (Date) uhrzeitSpinner.getValue();

        LocalTime uhrzeit = zeitWert
                .toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalTime()
                .withSecond(0)
                .withNano(0);

        return LocalDateTime.of(ausgewaehltesDatum, uhrzeit);
    }

    private void todoInFelderLaden() {
        ToDo ausgewaehlt = todoListe.getSelectedValue();

        if (ausgewaehlt == null) {
            return;
        }

        titelFeld.setText(ausgewaehlt.getTitel());
        beschreibungFeld.setText(ausgewaehlt.getBeschreibung());

        if (ausgewaehlt.getKategorie() != null) {
            kategorieFeld.setText(ausgewaehlt.getKategorie().toString());
        } else {
            kategorieFeld.setText("");
        }

        prioritaetBox.setSelectedItem(ausgewaehlt.getPrioritaet());

        if (ausgewaehlt.getFaelligkeitsDatum() != null) {
            ausgewaehltesDatum = ausgewaehlt.getFaelligkeitsDatum().toLocalDate();
            datumFeld.setText(ausgewaehltesDatum.format(datumAnzeigeFormat));

            Date datumAlsDate = Date.from(
                    ausgewaehlt.getFaelligkeitsDatum()
                            .atZone(ZoneId.systemDefault())
                            .toInstant()
            );

            uhrzeitSpinner.setValue(datumAlsDate);
        }
    }

    private void eingabenLeeren() {
        titelFeld.setText("");
        beschreibungFeld.setText("");
        kategorieFeld.setText("");

        prioritaetBox.setSelectedItem(Prioritaet.NIEDRIG);

        ausgewaehltesDatum = LocalDate.now();
        datumFeld.setText(ausgewaehltesDatum.format(datumAnzeigeFormat));
        uhrzeitSpinner.setValue(new Date());

        todoListe.clearSelection();
    }

    private void listeAktualisieren() {
        listenModel.clear();

        for (ToDo todo : manager.alle()) {
            listenModel.addElement(todo);
        }

        if (manager.alle().isEmpty()) {
            statusText.setText("Toppi Frutti, alles auf dem neusten Stand");
        } else {
            statusText.setText("Deine ToDos");
        }
    }

    private JLabel label(String text, Color farbe) {
        JLabel label = new JLabel(text);
        label.setForeground(farbe);
        label.setFont(new Font(SCHRIFTART, Font.BOLD, 14));
        return label;
    }

    private void globaleSchriftartSetzen() {
        Font standard = new Font(SCHRIFTART, Font.PLAIN, 14);
        Font fett = new Font(SCHRIFTART, Font.BOLD, 14);

        UIManager.put("Label.font", standard);
        UIManager.put("Button.font", fett);
        UIManager.put("TextField.font", standard);
        UIManager.put("ComboBox.font", standard);
        UIManager.put("List.font", standard);
        UIManager.put("OptionPane.messageFont", standard);
        UIManager.put("OptionPane.buttonFont", fett);
        UIManager.put("TitledBorder.font", fett);
    }

    private void styleTextField(JTextField feld) {
        feld.setBackground(dunkelGrau);
        feld.setForeground(mint);
        feld.setCaretColor(Color.WHITE);
        feld.setFont(new Font(SCHRIFTART, Font.PLAIN, 14));
        feld.setBorder(BorderFactory.createLineBorder(hellGruen, 1));
    }

    private void styleSpinner(JSpinner spinner) {
        spinner.setFont(new Font(SCHRIFTART, Font.PLAIN, 14));

        if (spinner.getEditor() instanceof JSpinner.DefaultEditor editor) {
            JTextField textFeld = editor.getTextField();
            textFeld.setBackground(dunkelGrau);
            textFeld.setForeground(mint);
            textFeld.setCaretColor(Color.WHITE);
            textFeld.setFont(new Font(SCHRIFTART, Font.PLAIN, 14));
            textFeld.setBorder(BorderFactory.createLineBorder(hellGruen, 1));
        }
    }

    private void styleButton(JButton button, Color farbe) {
        button.setBackground(Color.BLACK);
        button.setForeground(farbe);
        button.setFont(new Font(SCHRIFTART, Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);

        Border rand = BorderFactory.createLineBorder(farbe, 3);
        Border innenAbstand = BorderFactory.createEmptyBorder(8, 12, 8, 12);

        button.setBorder(BorderFactory.createCompoundBorder(rand, innenAbstand));
    }

    private void speichernUndSchliessen() {
        Speicher.speichern(manager);
        dispose();
        System.exit(0);
    }

    private void beenden() {
        Speicher.speichern(manager);
        dispose();
        System.exit(0);
    }

    private static class KalenderDialog extends JDialog {

        private LocalDate angezeigterMonat;
        private LocalDate ausgewaehltesDatum;

        private JLabel monatLabel;
        private JPanel tagePanel;

        public static LocalDate waehlen(JFrame parent, LocalDate startDatum) {
            KalenderDialog dialog = new KalenderDialog(parent, startDatum);
            dialog.setVisible(true);
            return dialog.ausgewaehltesDatum;
        }

        private KalenderDialog(JFrame parent, LocalDate startDatum) {
            super(parent, "Datum auswählen", true);

            this.ausgewaehltesDatum = startDatum;
            this.angezeigterMonat = startDatum.withDayOfMonth(1);

            setSize(360, 320);
            setLocationRelativeTo(parent);
            setLayout(new BorderLayout());

            baueOberflaeche();
            aktualisiereKalender();
        }

        private void baueOberflaeche() {
            JButton zurueckButton = new JButton("<");
            JButton weiterButton = new JButton(">");

            monatLabel = new JLabel("", SwingConstants.CENTER);
            monatLabel.setFont(new Font("Lucida Bright", Font.BOLD, 18));

            zurueckButton.addActionListener(e -> {
                angezeigterMonat = angezeigterMonat.minusMonths(1);
                aktualisiereKalender();
            });

            weiterButton.addActionListener(e -> {
                angezeigterMonat = angezeigterMonat.plusMonths(1);
                aktualisiereKalender();
            });

            JPanel kopf = new JPanel(new BorderLayout());
            kopf.add(zurueckButton, BorderLayout.WEST);
            kopf.add(monatLabel, BorderLayout.CENTER);
            kopf.add(weiterButton, BorderLayout.EAST);

            tagePanel = new JPanel(new GridLayout(0, 7, 4, 4));
            tagePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JButton heuteButton = new JButton("Heute");
            heuteButton.addActionListener(e -> {
                ausgewaehltesDatum = LocalDate.now();
                dispose();
            });

            JButton abbrechenButton = new JButton("Abbrechen");
            abbrechenButton.addActionListener(e -> {
                ausgewaehltesDatum = null;
                dispose();
            });

            JPanel unten = new JPanel(new GridLayout(1, 2, 8, 8));
            unten.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
            unten.add(heuteButton);
            unten.add(abbrechenButton);

            add(kopf, BorderLayout.NORTH);
            add(tagePanel, BorderLayout.CENTER);
            add(unten, BorderLayout.SOUTH);
        }

        private void aktualisiereKalender() {
            tagePanel.removeAll();

            monatLabel.setText(
                    angezeigterMonat.format(
                            DateTimeFormatter.ofPattern("MMMM yyyy", Locale.GERMAN)
                    )
            );

            String[] wochentage = {"Mo", "Di", "Mi", "Do", "Fr", "Sa", "So"};

            for (String tag : wochentage) {
                JLabel label = new JLabel(tag, SwingConstants.CENTER);
                label.setFont(new Font("Lucida Bright", Font.BOLD, 13));
                tagePanel.add(label);
            }

            int ersterWochentag = angezeigterMonat.getDayOfWeek().getValue();
            int tageImMonat = angezeigterMonat.lengthOfMonth();

            for (int i = 1; i < ersterWochentag; i++) {
                tagePanel.add(new JLabel(""));
            }

            for (int tag = 1; tag <= tageImMonat; tag++) {
                LocalDate datum = angezeigterMonat.withDayOfMonth(tag);

                JButton tagButton = new JButton(String.valueOf(tag));
                tagButton.setFont(new Font("Lucida Bright", Font.BOLD, 12));
                tagButton.setFocusPainted(false);

                if (datum.equals(LocalDate.now())) {
                    tagButton.setBackground(new Color(180, 235, 190));
                }

                tagButton.addActionListener(e -> {
                    ausgewaehltesDatum = datum;
                    dispose();
                });

                tagePanel.add(tagButton);
            }

            tagePanel.revalidate();
            tagePanel.repaint();
        }
    }
}