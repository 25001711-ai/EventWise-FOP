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
 * Income management page: income KPI cards and a filterable
 * income ledger across all events.
 */
class IncomeView implements AppView {

    private final EventWiseUI shell;
    private final CategoryLedgerPanel ledger;
    private final JLabel totalValue = new JLabel();
    private final JLabel sponsorshipValue = new JLabel();
    private final JLabel ticketsValue = new JLabel();
    private final JLabel otherValue = new JLabel();

    IncomeView(EventWiseUI shell) {
        this.shell = shell;
        this.ledger = new CategoryLedgerPanel("INCOME");
    }

    @Override
    public String key() {
        return "income";
    }

    @Override
    public String navTitle() {
        return "Income Management";
    }

    @Override
    public JComponent build() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(UiTheme.PAGE_BG);

        JButton addBtn = UiTheme.primaryButton("+ Record Income");
        addBtn.addActionListener(e -> shell.showAddTransactionDialog());

        page.add(UiTheme.pageHeader(
                "FISCAL AUDIT & TREASURY TRACK • RM",
                "Income & Revenue Management",
                "Record Sponsorship, Ticket Sales and other income in RM",
                new JComponent[]{addBtn}), BorderLayout.NORTH);

        JPanel kpis = new JPanel(new java.awt.GridLayout(1, 4, 14, 0));
        kpis.setOpaque(false);
        kpis.add(kpiCard("TOTAL INCOME", totalValue, UiTheme.TEXT_DARK));
        kpis.add(kpiCard("SPONSORSHIP", sponsorshipValue, UiTheme.TEXT_DARK));
        kpis.add(kpiCard("TICKET SALES", ticketsValue, UiTheme.TEXT_DARK));
        kpis.add(kpiCard("OTHER INCOME", otherValue, UiTheme.TEXT_DARK));

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(kpis, BorderLayout.NORTH);
        body.add(ledger.build(), BorderLayout.CENTER);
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
        double total = 0, sponsorship = 0, tickets = 0, other = 0;
        List<Object[]> rows = new ArrayList<>();
        for (Event e : shell.manager().getAllEvents()) {
            for (int i = 0; i < e.getTransactionCount(); i++) {
                Transaction t = e.getTransaction(i);
                if (t == null || !"INCOME".equals(t.getType())) {
                    continue;
                }
                total += t.getAmount();
                String category = t.getCategory().toLowerCase();
                if (category.contains("sponsor")) {
                    sponsorship += t.getAmount();
                } else if (category.contains("ticket")) {
                    tickets += t.getAmount();
                } else {
                    other += t.getAmount();
                }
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
        sponsorshipValue.setText("RM" + String.format("%.2f", sponsorship));
        ticketsValue.setText("RM" + String.format("%.2f", tickets));
        otherValue.setText("RM" + String.format("%.2f", other));

        ledger.setRows(rows);
    }
}
