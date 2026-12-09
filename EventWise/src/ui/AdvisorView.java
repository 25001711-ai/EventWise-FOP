package ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import model.Event;

/**
 * Budget Advisor page: global health summary and per-event advice
 * reports produced by the BudgetAdvisor backend.
 */
class AdvisorView implements AppView {

    private final EventWiseUI shell;
    private final JTextArea adviceArea = new JTextArea(22, 70);

    AdvisorView(EventWiseUI shell) {
        this.shell = shell;
    }

    @Override
    public String key() {
        return "advisor";
    }

    @Override
    public String navTitle() {
        return "Budget Advisor";
    }

    @Override
    public String navBadge() {
        return "AI";
    }

    @Override
    public Color navBadgeColor() {
        return UiTheme.GREEN;
    }

    @Override
    public JComponent build() {
        JPanel page = new JPanel(new BorderLayout(0, 16));
        page.setBackground(UiTheme.PAGE_BG);

        page.add(UiTheme.pageHeader(
                "CAMPUS TREASURY INTELLIGENCE • MALAYSIAN RINGGIT (RM)",
                "Smart Budget Advisor & Recommendations",
                "Live financial intelligence and RM risk forecasting across your created events",
                new JComponent[0]), BorderLayout.NORTH);

        // Advice report card
        JPanel reportCard = UiTheme.card();
        reportCard.setLayout(new BorderLayout(0, 8));
        reportCard.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        JLabel reportTitle = new JLabel("Advisor Recommendations");
        reportTitle.setFont(reportTitle.getFont().deriveFont(Font.BOLD, 13f));
        reportTitle.setForeground(UiTheme.TEXT_DARK);
        reportCard.add(reportTitle, BorderLayout.NORTH);

        adviceArea.setEditable(false);
        adviceArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        adviceArea.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        reportCard.add(new JScrollPane(adviceArea), BorderLayout.CENTER);

        page.add(reportCard, BorderLayout.CENTER);
        return page;
    }

    @Override
    public void refresh() {
        Event[] all = shell.manager().getAllEvents();

        StringBuilder sb = new StringBuilder();
        for (Event e : all) {
            sb.append(shell.advisor().buildAdvice(e));
            sb.append('\n');
        }
        adviceArea.setText(sb.length() > 0 ? sb.toString()
                : "No events yet. Create events to receive budget advice.");
        adviceArea.setCaretPosition(0);
    }
}
