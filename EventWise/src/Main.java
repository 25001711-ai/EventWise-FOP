
import model.Transaction;
import model.Income;
import model.Expense;
import model.Event;

/** Temporary test main. Later: load data, launch the GUI, save on exit. */
public class Main {
    public static void main(String[] args) {
        Event camp = new Event("E001", "Leadership Camp", 2000, "20/12/2026");

        camp.addTransaction(new Income("E001", "Sponsorship", 500, "Company A", "05/12/2026"));
        camp.addTransaction(new Income("E001", "Ticket sales", 300, "Early bird", "06/12/2026"));
        camp.addTransaction(new Expense("E001", "Food", 600, "Catering", "10/12/2026"));
        camp.addTransaction(new Expense("E001", "Decoration", 200, "Banners", "11/12/2026"));

        System.out.println("Event: " + camp.getEventName());
        System.out.println("Allocated budget : RM" + String.format("%.2f", camp.getAllocatedBudget()));
        System.out.println("Total income     : RM" + String.format("%.2f", camp.getTotalIncome()));
        System.out.println("Available funds  : RM" + String.format("%.2f", camp.getTotalAvailableFunds()));
        System.out.println("Total expenses   : RM" + String.format("%.2f", camp.getTotalExpenses()));
        System.out.println("Remaining        : RM" + String.format("%.2f", camp.getRemainingBalance()));

        System.out.println();
        System.out.println("Polymorphism check (same call, different results):");
        for (int i = 0; i < camp.getTransactionCount(); i++) {
            Transaction t = camp.getTransaction(i);
            System.out.println(t.getType() + " " + t.getCategory() + " -> " + t.getSignedAmount());
        }

        System.out.println();
        System.out.println(camp.toFileString());
        System.out.println(camp.getTransaction(0).toFileString());
    }
}