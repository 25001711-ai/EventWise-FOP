package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import arrays.EventNotFoundException;
import model.Event;

/**
 * Event portfolio page: event stat cards, the full events ledger and
 * add/delete actions.
 */
class EventManagementView implements AppView {

    private final EventWiseUI shell;

    private final JLabel createdValue = new JLabel();
    private final JLabel budgetValue = new JLabel();
    private final JLabel incomeValue = new JLabel();
    private final JLabel remainingValue = new JLabel();

    private final DefaultTableModel ledgerModel = new DefaultTableModel(
            new String[]{"ID", "EVENT NAME", "DATE", "BUDGET (RM)", "INCOME (RM)",
                "EXPENSES (RM)", "REMAINING (RM)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private JTable ledgerTable;

    EventManagementView(EventWiseUI shell) {
        this.shell = shell;
    }

    @Override
    public String key() {
        return "events";
    }

    @Override
    public String navTitle() {
        return "Event Management";
    }

    @Override
    public JComponent build() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(UiTheme.PAGE_BG);

        JButton addBtn = UiTheme.primaryButton("+ Add New Event");
        addBtn.addActionListener(e -> shell.showAddEventDialog());
        JButton deleteBtn = UiTheme.secondaryButton("Delete Event");
        deleteBtn.addActionListener(e -> deleteSelected());

        page.add(UiTheme.pageHeader(
                "STUDENT AFFAIRS > MYR BUDGET LEDGER",
                "Event Portfolio & Lifecycle Management",
                "Custom committee portfolio • All amounts in RM",
                new JComponent[]{deleteBtn, addBtn}), BorderLayout.NORTH);

        // Stat cards
        JPanel stats = new JPanel(new GridLayout(1, 4, 14, 0));
        stats.setOpaque(false);
        stats.add(statCard("CREATED EVENTS", createdValue, UiTheme.TEXT_DARK, "Committee portfolio"));
        stats.add(statCard("ALLOCATED BUDGET", budgetValue, UiTheme.TEXT_DARK, "Total RM pool"));
        stats.add(statCard("GENERATED INCOME", incomeValue, UiTheme.GREEN, "Sponsorships, tickets & other"));
        stats.add(statCard("REMAINING BALANCE", remainingValue, UiTheme.GREEN, "Allocated + Income - Expenses"));

        // Ledger
        JPanel ledgerCard = UiTheme.card();
        ledgerCard.setLayout(new BorderLayout(0, 8));
        ledgerCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel ledgerTitle = new JLabel("Events Ledger");
        ledgerTitle.setFont(ledgerTitle.getFont().deriveFont(Font.BOLD, 13f));
        ledgerTitle.setForeground(UiTheme.TEXT_DARK);
        ledgerCard.add(ledgerTitle, BorderLayout.NORTH);

        ledgerTable = UiTheme.table(ledgerModel);
        ledgerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiTheme.rightAlignColumns(ledgerTable, 3, 4, 5, 6);
        ledgerTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewTransactions();
                }
            }
        });
        ledgerCard.add(UiTheme.scrollFor(ledgerTable), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(stats, BorderLayout.NORTH);
        body.add(ledgerCard, BorderLayout.CENTER);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JComponent statCard(String title, JLabel value, Color valueColor, String subtext) {
        JPanel card = UiTheme.card();
        card.setLayout(new BorderLayout(0, 4));
        card.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 10f));
        titleLabel.setForeground(UiTheme.TEXT_GRAY);
        value.setFont(value.getFont().deriveFont(Font.BOLD, 20f));
        value.setForeground(valueColor);
        JLabel sub = new JLabel(subtext);
        sub.setFont(sub.getFont().deriveFont(Font.PLAIN, 11f));
        sub.setForeground(UiTheme.TEXT_GRAY);
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        card.add(sub, BorderLayout.SOUTH);
        return card;
    }

    @Override
    public void refresh() {
        Event[] all = shell.manager().getAllEvents();
        double budget = 0, income = 0, expenses = 0;
        for (Event e : all) {
            budget += e.getAllocatedBudget();
            income += e.getTotalIncome();
            expenses += e.getTotalExpenses();
        }

        createdValue.setText(String.valueOf(all.length));
        budgetValue.setText("RM" + String.format("%.2f", budget));
        incomeValue.setText("RM" + String.format("%.2f", income));
        remainingValue.setText("RM" + String.format("%.2f", budget + income - expenses));

        ledgerModel.setRowCount(0);
        for (Event e : all) {
            ledgerModel.addRow(new Object[]{
                e.getEventId(),
                e.getEventName(),
                e.getEventDate(),
                String.format("%.2f", e.getAllocatedBudget()),
                String.format("%.2f", e.getTotalIncome()),
                String.format("%.2f", e.getTotalExpenses()),
                String.format("%.2f", e.getRemainingBalance())
            });
        }
    }

    private void deleteSelected() {
        int row = ledgerTable.getSelectedRow();
        if (row == -1) {
            shell.showError("Select an event in the ledger first.");
            return;
        }
        String id = (String) ledgerModel.getValueAt(row, 0);
        String name = (String) ledgerModel.getValueAt(row, 1);
        int option = JOptionPane.showConfirmDialog(shell,
                "Delete " + name + " (" + id + ") and all its transactions?",
                "Delete Event", JOptionPane.YES_NO_OPTION);
        if (option != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            shell.manager().deleteEvent(id);
            shell.saveAndRefresh();
        } catch (EventNotFoundException e) {
            shell.showError(e.getMessage());
        }
    }

    private void viewTransactions() {
        int row = ledgerTable.getSelectedRow();
        if (row == -1) {
            return;
        }
        String id = (String) ledgerModel.getValueAt(row, 0);
        try {
            Event selected = shell.manager().findEvent(id);
            new TransactionsDialog(shell, selected).showDialog();
        } catch (EventNotFoundException e) {
            shell.showError(e.getMessage());
        }
    }
}
