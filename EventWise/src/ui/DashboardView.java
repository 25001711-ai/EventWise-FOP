package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.Event;
import model.Transaction;

/**
 * Landing page: KPI metric cards, budget-vs-actuals chart, committee
 * alerts and a recent financial activity log.
 */
class DashboardView implements AppView {

    private final EventWiseUI shell;

    private final JLabel eventsValue = new JLabel();
    private final JLabel eventsSub = new JLabel();
    private final JLabel budgetValue = new JLabel();
    private final JLabel incomeValue = new JLabel();
    private final JLabel incomeSub = new JLabel();
    private final JLabel expensesValue = new JLabel();
    private final JLabel expensesSub = new JLabel();
    private final JLabel remainingValue = new JLabel();
    private final JLabel remainingSub = new JLabel();

    private final JPanel chartHost = new JPanel(new BorderLayout(0, 6));
    private final JPanel alertsHost = new JPanel(new BorderLayout(0, 8));
    private final DefaultTableModel activityModel = new DefaultTableModel(
            new String[]{"EVENT", "CATEGORY", "TYPE", "AMOUNT (RM)", "DATE"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    DashboardView(EventWiseUI shell) {
        this.shell = shell;
    }

    @Override
    public String key() {
        return "dashboard";
    }

    @Override
    public String navTitle() {
        return "Dashboard";
    }

    @Override
    public String navBadge() {
        return "Live";
    }

    @Override
    public Color navBadgeColor() {
        return UiTheme.ACCENT;
    }

    @Override
    public JComponent build() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(UiTheme.PAGE_BG);

        JButton newEvent = UiTheme.primaryButton("+ Add New Event");
        newEvent.addActionListener(e -> shell.showAddEventDialog());
        JButton newTxn = UiTheme.secondaryButton("New Transaction");
        newTxn.addActionListener(e -> shell.showAddTransactionDialog());

        page.add(UiTheme.pageHeader(
                "FISCAL YEAR 2024-2025 LEDGER  •  MALAYSIAN RINGGIT (RM)",
                "Executive Financial Overview",
                "Spring Semester 2025 / Live Dynamic Ledger / All Events",
                new JComponent[]{newTxn, newEvent}), BorderLayout.NORTH);

        // KPI row
        JPanel kpis = new JPanel(new GridLayout(1, 5, 14, 0));
        kpis.setOpaque(false);

        JPanel eventsCard = UiTheme.card();
        eventsCard.setLayout(new BorderLayout(0, 4));
        eventsCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        eventsCard.add(cardTitleRow("TOTAL NUMBER OF EVENTS", "0 Active", UiTheme.ACCENT), BorderLayout.NORTH);
        eventsValue.setFont(eventsValue.getFont().deriveFont(Font.BOLD, 20f));
        eventsValue.setForeground(UiTheme.TEXT_DARK);
        eventsSub.setFont(eventsSub.getFont().deriveFont(Font.PLAIN, 11f));
        eventsSub.setForeground(UiTheme.TEXT_GRAY);
        JPanel eventsCenter = new JPanel(new BorderLayout(0, 4));
        eventsCenter.setOpaque(false);
        eventsCenter.add(eventsValue, BorderLayout.NORTH);
        eventsCenter.add(eventsSub, BorderLayout.CENTER);
        eventsCard.add(eventsCenter, BorderLayout.CENTER);

        JPanel budgetCard = UiTheme.card();
        budgetCard.setLayout(new BorderLayout(0, 4));
        budgetCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        budgetCard.add(cardTitleRow("TOTAL ALLOCATED BUDGET", "MYR Pool", UiTheme.TEXT_GRAY), BorderLayout.NORTH);
        budgetValue.setFont(budgetValue.getFont().deriveFont(Font.BOLD, 20f));
        budgetValue.setForeground(UiTheme.TEXT_DARK);
        JLabel budgetSub = new JLabel("Sum across all created events");
        budgetSub.setFont(budgetSub.getFont().deriveFont(Font.PLAIN, 11f));
        budgetSub.setForeground(UiTheme.TEXT_GRAY);
        JPanel budgetCenter = new JPanel(new BorderLayout(0, 4));
        budgetCenter.setOpaque(false);
        budgetCenter.add(budgetValue, BorderLayout.NORTH);
        budgetCenter.add(budgetSub, BorderLayout.CENTER);
        budgetCard.add(budgetCenter, BorderLayout.CENTER);

        JPanel incomeCard = UiTheme.card();
        incomeCard.setLayout(new BorderLayout(0, 4));
        incomeCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        incomeCard.add(cardTitleRow("TOTAL INCOME", "0% of budget", UiTheme.GREEN), BorderLayout.NORTH);
        incomeValue.setFont(incomeValue.getFont().deriveFont(Font.BOLD, 20f));
        incomeValue.setForeground(UiTheme.GREEN);
        incomeSub.setFont(incomeSub.getFont().deriveFont(Font.PLAIN, 11f));
        incomeSub.setForeground(UiTheme.TEXT_GRAY);
        JPanel incomeCenter = new JPanel(new BorderLayout(0, 4));
        incomeCenter.setOpaque(false);
        incomeCenter.add(incomeValue, BorderLayout.NORTH);
        incomeCenter.add(incomeSub, BorderLayout.CENTER);
        incomeCard.add(incomeCenter, BorderLayout.CENTER);

        JPanel expensesCard = UiTheme.card();
        expensesCard.setLayout(new BorderLayout(0, 4));
        expensesCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        expensesCard.add(cardTitleRow("TOTAL EXPENSES", "0.0% spent", UiTheme.TEXT_GRAY), BorderLayout.NORTH);
        expensesValue.setFont(expensesValue.getFont().deriveFont(Font.BOLD, 20f));
        expensesValue.setForeground(UiTheme.TEXT_DARK);
        expensesSub.setFont(expensesSub.getFont().deriveFont(Font.PLAIN, 11f));
        expensesSub.setForeground(UiTheme.TEXT_GRAY);
        JPanel expensesCenter = new JPanel(new BorderLayout(0, 4));
        expensesCenter.setOpaque(false);
        expensesCenter.add(expensesValue, BorderLayout.NORTH);
        expensesCenter.add(expensesSub, BorderLayout.CENTER);
        expensesCard.add(expensesCenter, BorderLayout.CENTER);

        JPanel remainingCard = UiTheme.card();
        remainingCard.setLayout(new BorderLayout(0, 4));
        remainingCard.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        remainingCard.add(cardTitleRow("REMAINING BALANCE", "Positive", UiTheme.GREEN), BorderLayout.NORTH);
        remainingValue.setFont(remainingValue.getFont().deriveFont(Font.BOLD, 20f));
        remainingValue.setForeground(UiTheme.GREEN);
        remainingSub.setFont(remainingSub.getFont().deriveFont(Font.PLAIN, 11f));
        remainingSub.setForeground(UiTheme.TEXT_GRAY);
        JPanel remainingCenter = new JPanel(new BorderLayout(0, 4));
        remainingCenter.setOpaque(false);
        remainingCenter.add(remainingValue, BorderLayout.NORTH);
        remainingCenter.add(remainingSub, BorderLayout.CENTER);
        remainingCard.add(remainingCenter, BorderLayout.CENTER);

        kpis.add(eventsCard);
        kpis.add(budgetCard);
        kpis.add(incomeCard);
        kpis.add(expensesCard);
        kpis.add(remainingCard);

        // Chart + alerts row
        JPanel chartCard = UiTheme.card();
        chartCard.setLayout(new BorderLayout(0, 8));
        chartCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        chartCard.add(cardHeader("Budget vs Actuals by Event",
                "Allocated RM budgets against recorded expenditures"), BorderLayout.NORTH);
        chartCard.add(chartHost, BorderLayout.CENTER);
        chartHost.setOpaque(false);

        JPanel alertsCard = UiTheme.card();
        alertsCard.setLayout(new BorderLayout(0, 8));
        alertsCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        alertsCard.add(cardHeader("⚠ Committee Alerts", null), BorderLayout.NORTH);
        alertsHost.setOpaque(false);
        alertsCard.add(alertsHost, BorderLayout.CENTER);

        JPanel midRow = new JPanel(new GridLayout(1, 2, 14, 0));
        midRow.setOpaque(false);
        midRow.add(chartCard);
        midRow.add(alertsCard);

        // Recent activity
        JPanel activityCard = UiTheme.card();
        activityCard.setLayout(new BorderLayout(0, 8));
        activityCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
        activityCard.add(cardHeader("Recent Financial Activity",
                "Live transaction log in Malaysian Ringgit (RM)"), BorderLayout.NORTH);

        JTable activityTable = UiTheme.table(activityModel);
        UiTheme.rightAlignColumns(activityTable, 3);
        activityCard.add(UiTheme.scrollFor(activityTable), BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(kpis, BorderLayout.NORTH);
        body.add(midRow, BorderLayout.CENTER);

        // Give the chart room while letting the table grow
        JPanel south = new JPanel(new BorderLayout(0, 16));
        south.setOpaque(false);
        south.add(activityCard, BorderLayout.CENTER);
        body.add(south, BorderLayout.SOUTH);

        page.add(body, BorderLayout.CENTER);
        return page;
    }

    private JComponent cardTitleRow(String title, String badgeText, Color badgeColor) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        JLabel label = new JLabel(title);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 10f));
        label.setForeground(UiTheme.TEXT_GRAY);
        row.add(label, BorderLayout.WEST);
        if (badgeText != null) {
            row.add(UiTheme.badge(badgeText, badgeColor, Color.WHITE), BorderLayout.EAST);
        }
        return row;
    }

    private JComponent cardHeader(String title, String subtitle) {
        JPanel header = new JPanel(new BorderLayout(0, 2));
        header.setOpaque(false);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 13f));
        titleLabel.setForeground(UiTheme.TEXT_DARK);
        header.add(titleLabel, BorderLayout.NORTH);
        if (subtitle != null) {
            JLabel subtitleLabel = new JLabel(subtitle);
            subtitleLabel.setFont(subtitleLabel.getFont().deriveFont(Font.PLAIN, 11f));
            subtitleLabel.setForeground(UiTheme.TEXT_GRAY);
            header.add(subtitleLabel, BorderLayout.SOUTH);
        }
        return header;
    }

    @Override
    public void refresh() {
        Event[] all = shell.manager().getAllEvents();
        double budget = 0, income = 0, expenses = 0;
        int txnCount = 0;
        for (Event e : all) {
            budget += e.getAllocatedBudget();
            income += e.getTotalIncome();
            expenses += e.getTotalExpenses();
            txnCount += e.getTransactionCount();
        }
        double remaining = budget + income - expenses;

        eventsValue.setText(all.length + " committee events");
        eventsSub.setText("0 Planning • 0 Closed");
        budgetValue.setText("RM" + String.format("%.2f", budget));
        double incomePct = budget > 0 ? income / budget * 100 : 0;
        incomeValue.setText("RM" + String.format("%.2f", income));
        incomeSub.setText("Sponsors + Tickets + Other");
        double available = budget + income;
        double spentPct = available > 0 ? expenses / available * 100 : 0;
        expensesValue.setText("RM" + String.format("%.2f", expenses));
        expensesSub.setText(txnCount + " recorded items");
        remainingValue.setText("RM" + String.format("%.2f", remaining));
        remainingValue.setForeground(remaining >= 0 ? UiTheme.GREEN : UiTheme.RED);
        remainingSub.setText(remaining >= 0
                ? "Budget Headroom: RM" + String.format("%.2f", Math.max(0, remaining))
                : "Over available funds");

        // Chart: allocated vs expenses per event
        chartHost.removeAll();
        List<String> labels = new ArrayList<>();
        List<Double> allocated = new ArrayList<>();
        List<Double> spent = new ArrayList<>();
        for (Event e : all) {
            labels.add(e.getEventName());
            allocated.add(e.getAllocatedBudget());
            spent.add(e.getTotalExpenses());
        }
        if (labels.isEmpty()) {
            chartHost.add(emptyState("No Events Created Yet",
                    "Create your first event to start tracking RM budgets."), BorderLayout.CENTER);
        } else {
            chartHost.add(UiTheme.barChart(labels, allocated, spent, "Allocated", "Expenses"),
                    BorderLayout.CENTER);
        }
        chartHost.revalidate();
        chartHost.repaint();

        // Alerts: events above 90% of available funds
        alertsHost.removeAll();
        List<String> alerts = new ArrayList<>();
        for (Event e : all) {
            double availableFunds = e.getTotalAvailableFunds();
            if (availableFunds > 0 && e.getTotalExpenses() / availableFunds > 0.9) {
                alerts.add(e.getEventName() + " has spent over 90% of its RM allocation");
            }
            if (e.getRemainingBalance() < 0) {
                alerts.add(e.getEventName() + " is over its available funds");
            }
        }
        if (alerts.isEmpty()) {
            alertsHost.add(emptyState("✔ All Budgets Healthy",
                    "Any event crossing 90% of its RM allocation will surface here."),
                    BorderLayout.CENTER);
        } else {
            JPanel list = new JPanel(new GridLayout(alerts.size(), 1, 0, 6));
            list.setOpaque(false);
            for (String alert : alerts) {
                list.add(UiTheme.dotPill(alert, UiTheme.RED));
            }
            alertsHost.add(list, BorderLayout.CENTER);
        }
        alertsHost.revalidate();
        alertsHost.repaint();

        // Recent activity log (latest first)
        activityModel.setRowCount(0);
        List<Object[]> rows = new ArrayList<>();
        for (Event e : all) {
            for (int i = 0; i < e.getTransactionCount(); i++) {
                Transaction t = e.getTransaction(i);
                if (t != null) {
                    rows.add(new Object[]{
                        e.getEventName(),
                        t.getCategory(),
                        t.getType(),
                        String.format("%.2f", t.getAmount()),
                        t.getDate()
                    });
                }
            }
        }
        for (int i = rows.size() - 1; i >= 0 && i > rows.size() - 21; i--) {
            activityModel.addRow(rows.get(i));
        }
    }

    private JComponent emptyState(String title, String subtitle) {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        panel.setOpaque(false);
        JLabel titleLabel = new JLabel(title, JLabel.CENTER);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 14f));
        titleLabel.setForeground(UiTheme.TEXT_DARK);
        JLabel subtitleLabel = new JLabel(subtitle, JLabel.CENTER);
        subtitleLabel.setFont(subtitleLabel.getFont().deriveFont(Font.PLAIN, 11f));
        subtitleLabel.setForeground(UiTheme.TEXT_GRAY);
        panel.add(titleLabel, BorderLayout.CENTER);
        panel.add(subtitleLabel, BorderLayout.SOUTH);
        panel.setPreferredSize(new Dimension(200, 140));
        return panel;
    }
}
