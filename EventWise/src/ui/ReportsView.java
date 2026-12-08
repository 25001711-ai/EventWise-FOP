package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import model.Event;

/**
 * Financial reports page: top-level totals and the event-by-event
 * balance sheet with a ledger totals row.
 */
class ReportsView implements AppView {

    private final EventWiseUI shell;
    private final DefaultTableModel balanceModel = new DefaultTableModel(
            new String[]{"EVENT NAME & DATE", "ALLOCATED BUDGET", "TOTAL INCOME",
                "TOTAL EXPENSES", "EFFECTIVE POOL", "REMAINING BALANCE", "% BUDGET SPENT"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JLabel totalsLabel = new JLabel();

    ReportsView(EventWiseUI shell) {
        this.shell = shell;
    }

    @Override
    public String key() {
        return "reports";
    }

    @Override
    public String navTitle() {
        return "Financial Reports";
    }

    @Override
    public JComponent build() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(UiTheme.PAGE_BG);

        page.add(UiTheme.pageHeader(
                "FISCAL AUDIT & TREASURY TRACK • RM",
                "Financial Reports",
                "Real-time ledger audit reconciling allocated pools, income and expenses in RM",
                new JComponent[0]), BorderLayout.NORTH);

        JPanel sheetCard = UiTheme.card();
        sheetCard.setLayout(new BorderLayout(0, 8));
        sheetCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel title = new JLabel("Event-by-Event Balance Sheets");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 13f));
        title.setForeground(UiTheme.TEXT_DARK);
        sheetCard.add(title, BorderLayout.NORTH);

        List<String> extra = new ArrayList<>();
        javax.swing.JTable table = UiTheme.table(balanceModel);
        UiTheme.rightAlignColumns(table, 1, 2, 3, 4, 5, 6);
        sheetCard.add(UiTheme.scrollFor(table), BorderLayout.CENTER);

        totalsLabel.setFont(totalsLabel.getFont().deriveFont(Font.BOLD, 12f));
        totalsLabel.setForeground(UiTheme.TEXT_DARK);
        totalsLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.CARD_BORDER),
                BorderFactory.createEmptyBorder(8, 8, 4, 8)));
        sheetCard.add(totalsLabel, BorderLayout.SOUTH);

        page.add(sheetCard, BorderLayout.CENTER);
        return page;
    }

    @Override
    public void refresh() {
        balanceModel.setRowCount(0);
        double budget = 0, income = 0, expenses = 0, pool = 0, remaining = 0;
        double pctSum = 0;

        for (Event e : shell.manager().getAllEvents()) {
            double poolE = e.getTotalAvailableFunds();
            double remainingE = e.getRemainingBalance();
            double spentPct = poolE > 0 ? e.getTotalExpenses() / poolE * 100 : 0;

            budget += e.getAllocatedBudget();
            income += e.getTotalIncome();
            expenses += e.getTotalExpenses();
            pool += poolE;
            remaining += remainingE;
            pctSum += spentPct;

            balanceModel.addRow(new Object[]{
                e.getEventName() + " (" + e.getEventDate() + ")",
                String.format("%.2f", e.getAllocatedBudget()),
                String.format("%.2f", e.getTotalIncome()),
                String.format("%.2f", e.getTotalExpenses()),
                String.format("%.2f", poolE),
                String.format("%.2f", remainingE),
                String.format("%.1f%%", spentPct)
            });
        }

        int count = balanceModel.getRowCount();
        String avgPct = count > 0 ? String.format("%.1f%% Avg", pctSum / count) : "0.0% Avg";
        totalsLabel.setText(String.format(
                "Ledger Totals   Budget RM%.2f   Income RM%.2f   Expenses RM%.2f   "
                + "Pool RM%.2f   Remaining RM%.2f   %s",
                budget, income, expenses, pool, remaining, avgPct));
    }
}
