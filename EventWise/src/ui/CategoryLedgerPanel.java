package ui;

import java.awt.BorderLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Shared ledger table used by the income and expense pages.
 */
class CategoryLedgerPanel {

    private final String typeLabel;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"EVENT", "CATEGORY", "DESCRIPTION", "DATE", "AMOUNT (RM)"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable table = UiTheme.table(model);
    private final JLabel count = new JLabel("0 entries");

    CategoryLedgerPanel(String typeLabel) {
        this.typeLabel = typeLabel;
        UiTheme.rightAlignColumns(table, 4);
    }

    JComponent build() {
        JPanel card = UiTheme.card();
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel title = new JLabel(typeLabel + " Ledger");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 13f));
        title.setForeground(UiTheme.TEXT_DARK);
        count.setFont(count.getFont().deriveFont(Font.PLAIN, 11f));
        count.setForeground(UiTheme.TEXT_GRAY);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title, BorderLayout.WEST);
        header.add(count, BorderLayout.EAST);
        card.add(header, BorderLayout.NORTH);
        card.add(UiTheme.scrollFor(table), BorderLayout.CENTER);
        return card;
    }

    void setRows(List<Object[]> rows) {
        model.setRowCount(0);
        for (Object[] row : rows) {
            model.addRow(row);
        }
        count.setText(rows.size() + " entries");
    }
}
