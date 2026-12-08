package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Settings page: ledger info, save/reset actions and file-storage
 * notes (the desktop counterpart of the web API settings screen).
 */
class SettingsView implements AppView {

    private final EventWiseUI shell;
    private final JLabel createdValue = new JLabel();
    private final JLabel remainingValue = new JLabel();

    SettingsView(EventWiseUI shell) {
        this.shell = shell;
    }

    @Override
    public String key() {
        return "settings";
    }

    @Override
    public String navTitle() {
        return "Settings";
    }

    @Override
    public JComponent build() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(UiTheme.PAGE_BG);

        JButton saveBtn = UiTheme.primaryButton("Save Ledger Now");
        saveBtn.addActionListener(e -> {
            shell.saveToFile();
            shell.refreshAll();
        });
        JButton refreshBtn = UiTheme.secondaryButton("Refresh Dashboard");
        refreshBtn.addActionListener(e -> shell.refreshAll());

        page.add(UiTheme.pageHeader(
                "SYSTEM CONFIGURATION & STORAGE",
                "Committee Settings & Ledger Storage",
                "Configure file storage and ledger export options. All amounts strictly use RM.",
                new JComponent[]{refreshBtn, saveBtn}), BorderLayout.NORTH);

        // Left: storage configuration card
        JPanel configCard = UiTheme.card();
        configCard.setLayout(new BorderLayout(0, 10));
        configCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel configTitle = new JLabel("Ledger File Storage");
        configTitle.setFont(configTitle.getFont().deriveFont(Font.BOLD, 13f));
        configTitle.setForeground(UiTheme.TEXT_DARK);
        configCard.add(configTitle, BorderLayout.NORTH);

        JPanel configBody = new JPanel(new GridLayout(4, 1, 0, 8));
        configBody.setOpaque(false);
        JLabel storageMode = new JLabel("Mode: Local file storage (events.txt)");
        storageMode.setFont(storageMode.getFont().deriveFont(Font.PLAIN, 12f));
        storageMode.setForeground(UiTheme.TEXT_DARK);
        configBody.add(storageMode);

        JTextField pathField = new JTextField("events.txt");
        pathField.setEditable(false);
        pathField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.ACCENT, 1, true),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        configBody.add(pathField);

        JLabel autoSave = new JLabel("Auto-save: ledger is written on exit and on every change");
        autoSave.setFont(autoSave.getFont().deriveFont(Font.PLAIN, 12f));
        autoSave.setForeground(UiTheme.TEXT_GRAY);
        configBody.add(autoSave);

        JTextArea endpointNote = new JTextArea(8, 40);
        endpointNote.setEditable(false);
        endpointNote.setFont(new Font("Monospaced", Font.PLAIN, 11));
        endpointNote.setText(
                "Storage contract:\n"
                + "  save   -> events.txt (EVENT,INCOME,EXPENSE records)\n"
                + "  load   -> events.txt at application startup\n"
                + "  reload -> FileHandler.loadEvents(Event[], 0)\n"
                + "  export -> copy events.txt for audit archives");
        endpointNote.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        configBody.add(endpointNote);

        configCard.add(configBody, BorderLayout.CENTER);

        // Right: committee info card
        JPanel infoCard = UiTheme.card();
        infoCard.setLayout(new BorderLayout(0, 10));
        infoCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel infoTitle = new JLabel("Student Event Finance Committee");
        infoTitle.setFont(infoTitle.getFont().deriveFont(Font.BOLD, 13f));
        infoTitle.setForeground(UiTheme.TEXT_DARK);
        infoCard.add(infoTitle, BorderLayout.NORTH);

        JPanel stats = new JPanel(new GridLayout(1, 2, 10, 0));
        stats.setOpaque(false);
        stats.add(statCard("CREATED EVENTS", createdValue, UiTheme.TEXT_DARK));
        stats.add(statCard("REMAINING BALANCE", remainingValue, UiTheme.GREEN));

        JLabel note = new JLabel("▣ All budgets, income, expenses and reports strictly use RM.");
        note.setFont(note.getFont().deriveFont(Font.PLAIN, 11f));
        note.setForeground(UiTheme.TEXT_GRAY);

        JPanel infoBody = new JPanel(new BorderLayout(0, 10));
        infoBody.setOpaque(false);
        infoBody.add(stats, BorderLayout.NORTH);
        infoBody.add(note, BorderLayout.CENTER);
        infoCard.add(infoBody, BorderLayout.CENTER);

        JPanel columns = new JPanel(new GridLayout(1, 2, 14, 0));
        columns.setOpaque(false);
        columns.add(configCard);
        columns.add(infoCard);

        page.add(columns, BorderLayout.CENTER);
        return page;
    }

    private JComponent statCard(String title, JLabel value, Color color) {
        JPanel card = UiTheme.card();
        card.setLayout(new BorderLayout(0, 4));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 10f));
        titleLabel.setForeground(UiTheme.TEXT_GRAY);
        value.setFont(value.getFont().deriveFont(Font.BOLD, 20f));
        value.setForeground(color);
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    @Override
    public void refresh() {
        model.Event[] all = shell.manager().getAllEvents();
        double remaining = 0;
        for (model.Event e : all) {
            remaining += e.getRemainingBalance();
        }
        createdValue.setText(String.valueOf(all.length));
        remainingValue.setText("RM" + String.format("%.2f", remaining));
    }
}
