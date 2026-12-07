
package advisor;

import model.Event;
import model.Transaction;

public class BudgetAdvisor {

    public void printAdvice(Event event) {
        System.out.println(buildAdvice(event));
    }

    public String buildAdvice(Event event) {
        double budget = event.getAllocatedBudget();
        double income = event.getTotalIncome();
        double expenses = event.getTotalExpenses();
        double availableFunds = event.getTotalAvailableFunds();
        double remainingBalance = event.getRemainingBalance();

        String report = "";
        report = report + "=== Budget Advisor: " + event.getEventName() + " (" + event.getEventId() + ") ===\n";
        report = report + "Allocated Budget : " + String.format("%.2f", budget) + "\n";
        report = report + "Total Income     : " + String.format("%.2f", income) + "\n";
        report = report + "Available Funds  : " + String.format("%.2f", availableFunds) + "\n";
        report = report + "Total Expenses   : " + String.format("%.2f", expenses) + "\n";
        report = report + "Remaining Balance: " + String.format("%.2f", remainingBalance) + "\n";

        if (remainingBalance < 0) {
            report = report + "Advice: You are over your available funds. Review expenses and cut non-essential costs or seek additional income.\n";
        } else if (availableFunds > 0 && remainingBalance <= availableFunds * 0.2) {
            report = report + "Advice: Less than 20% of available funds remain. Keep close track of upcoming expenses.\n";
        } else {
            report = report + "Advice: Your spending is currently well-paced within your available funds.\n";
        }

        Transaction largestExpense = null;
        for (int i = 0; i < event.getTransactionCount(); i++) {
            Transaction t = event.getTransaction(i);
            if (t != null && "EXPENSE".equals(t.getType())) {
                if (largestExpense == null || t.getAmount() > largestExpense.getAmount()) {
                    largestExpense = t;
                }
            }
        }

        if (largestExpense != null) {
            report = report + "Largest Expense  : " + largestExpense.getDescription()
                    + " (" + String.format("%.2f", largestExpense.getAmount()) + ")\n";
        }

        return report;
    }
}