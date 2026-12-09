package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;
import model.Event;
import model.Transaction;

/**
 * Expense management page: expense KPIs, per-category burn cards
 * and the expense master ledger.
 */
class ExpenseView implements AppView {

    private final EventWiseUI shell;
    private final CategoryLedgerPanel ledger;
    private final JLabel totalValue = new JLabel();
    private final JLabel burnPctValue = new JLabel();
    private final JPanel categoryHost = new JPanel(new java.awt.GridLayout(1, 6, 10, 0));

    ExpenseView(EventWiseUI shell) {
        this.shell = shell;
        this.ledger = new CategoryLedgerPanel("EXPENSE");
    }

    @Override
    public String key() {
        return "expenses";
    }

    @Override
    public String navTitle() {
        return "Expense Management";
    }

    @Override
    public JComponent build() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(UiTheme.PAGE_BG);

        JButton addBtn = UiTheme.primaryButton("+ Record Expense");
        addBtn.addActionListener(e -> shell.showAddTransactionDialog());

        page.add(UiTheme.pageHeader(
                "FISCAL AUDIT & TREASURY TRACK • RM",
                "Expense Management",
                "Record and monitor committee expenses in Malaysian Ringgit (RM)",
                new JComponent[]{addBtn}), BorderLayout.NORTH);

        JPanel kpis = new JPanel(new java.awt.GridLayout(1, 2, 14, 0));
        kpis.setOpaque(false);
        kpis.add(kpiCard("TOTAL EXPENSES", totalValue, UiTheme.TEXT_DARK));
        kpis.add(kpiCard("COMMITTED BURN", burnPctValue, UiTheme.ACCENT));

        categoryHost.setOpaque(false);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(kpis, BorderLayout.NORTH);
        body.add(categoryHost, BorderLayout.CENTER);
        body.add(ledger.build(), BorderLayout.SOUTH);
        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JComponent kpiCard(String title, JLabel value, Color color) {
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
        double total = 0;
        double budget = 0, income = 0;
        java.util.Map<String, Double> byCategory = new java.util.LinkedHashMap<>();
        List<Object[]> rows = new ArrayList<>();
        for (Event e : shell.manager().getAllEvents()) {
            budget += e.getAllocatedBudget();
            income += e.getTotalIncome();
            for (int i = 0; i < e.getTransactionCount(); i++) {
                Transaction t = e.getTransaction(i);
                if (t == null || !"EXPENSE".equals(t.getType())) {
                    continue;
                }
                total += t.getAmount();
                byCategory.merge(t.getCategory(), t.getAmount(), Double::sum);
                rows.add(new Object[]{
                    e.getEventId(),
                    t.getCategory(),
                    t.getDescription(),
                    t.getDate(),
                    String.format("%.2f", t.getAmount())
                });
            }
        }

        totalValue.setText("RM" + String.format("%.2f", total));
        double available = budget + income;
        burnPctValue.setText(String.format("%.1f%% of available funds",
                available > 0 ? total / available * 100 : 0));

        // Per-category burn cards
        categoryHost.removeAll();
        if (byCategory.isEmpty()) {
            JLabel empty = new JLabel("No expenses recorded yet", JLabel.CENTER);
            empty.setFont(empty.getFont().deriveFont(Font.PLAIN, 12f));
            empty.setForeground(UiTheme.TEXT_GRAY);
            categoryHost.add(empty);
        } else {
            for (java.util.Map.Entry<String, Double> entry : byCategory.entrySet()) {
                double pct = total > 0 ? entry.getValue() / total * 100 : 0;
                JPanel card = UiTheme.card();
                card.setLayout(new BorderLayout(0, 2));
                card.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
                JLabel nameLabel = new JLabel(entry.getKey());
                nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD, 11f));
                nameLabel.setForeground(UiTheme.TEXT_DARK);
                JLabel amountLabel = new JLabel("RM" + String.format("%.2f", entry.getValue()));
                amountLabel.setFont(amountLabel.getFont().deriveFont(Font.BOLD, 14f));
                amountLabel.setForeground(UiTheme.TEXT_DARK);
                JLabel pctLabel = new JLabel(String.format("%.0f%% of total", pct));
                pctLabel.setFont(pctLabel.getFont().deriveFont(Font.PLAIN, 10f));
                pctLabel.setForeground(UiTheme.ACCENT);
                card.add(nameLabel, BorderLayout.NORTH);
                card.add(amountLabel, BorderLayout.CENTER);
                card.add(pctLabel, BorderLayout.SOUTH);
                categoryHost.add(card);
            }
        }
        categoryHost.revalidate();
        categoryHost.repaint();

        ledger.setRows(rows);
    }
}
