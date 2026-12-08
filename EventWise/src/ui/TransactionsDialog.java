package ui;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import model.Event;
import model.Transaction;

/** Read-only per-event transaction breakdown dialog. */
class TransactionsDialog {

    private final EventWiseUI shell;
    private final Event event;

    TransactionsDialog(EventWiseUI shell, Event event) {
        this.shell = shell;
        this.event = event;
    }

    void showDialog() {
        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Type", "Category", "Amount (RM)", "Description", "Date"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (int i = 0; i < event.getTransactionCount(); i++) {
            Transaction t = event.getTransaction(i);
            if (t != null) {
                model.addRow(new Object[]{
                    t.getType(),
                    t.getCategory(),
                    String.format("%.2f", t.getAmount()),
                    t.getDescription(),
                    t.getDate()
                });
            }
        }

        JTable table = UiTheme.table(model);
        UiTheme.rightAlignColumns(table, 2);

        JLabel summary = new JLabel("<html><pre style='font-family:Monospaced;font-size:12px'>"
                + "Total Income : RM " + String.format("%.2f", event.getTotalIncome()) + "<br>"
                + "Total Expenses: RM " + String.format("%.2f", event.getTotalExpenses()) + "<br>"
                + "Available Funds: RM " + String.format("%.2f", event.getTotalAvailableFunds()) + "<br>"
                + "Remaining Balance: RM " + String.format("%.2f", event.getRemainingBalance())
                + "</pre></html>");
        summary.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JComponent content = UiTheme.card();
        content.setLayout(new BorderLayout(8, 8));
        content.add(new JScrollPane(table), BorderLayout.CENTER);
        content.add(summary, BorderLayout.SOUTH);

        JDialog dialog = new JDialog(shell,
                "Transactions - " + event.getEventName() + " (" + event.getEventId() + ")");
        dialog.setContentPane(content);
        dialog.setSize(680, 420);
        dialog.setLocationRelativeTo(shell);
        dialog.setVisible(true);
    }
}
