import model.*;
import arrays.*;     // EventManager and all the custom exceptions
import advisor.*;
import storage.*;

/**
 * Temporary integration test for Members 1, 2 and 3.
 * Replace the Main class contents with this to test, then restore the real Main later.
 */
public class Main {

    public static void main(String[] args) {
        EventManager manager = new EventManager();
        FileHandler files = new FileHandler("events.txt");
        BudgetAdvisor advisor = new BudgetAdvisor();

        // ---------- TEST 1: load saved data (empty on the very first run) ----------
        System.out.println("=== TEST 1: load ===");
        try {
            Event[] loaded = new Event[100];             // big enough that FileHandler never has to grow it
            int loadedCount = files.loadEvents(loaded, 0);
            for (int i = 0; i < loadedCount; i++) {
                manager.addExistingEvent(loaded[i]);     
            }
            System.out.println("Events loaded: " + loadedCount);
        } catch (Exception e) {
            System.out.println("Load failed: " + e);
        }

        // ---------- TEST 2: normal flow (Leadership Camp example) ----------
        System.out.println("\n=== TEST 2: normal flow ===");
        try {
            manager.addEvent("Leadership Camp", 2000, "20/12/2026");  
            Event camp = manager.findEvent("E001");                 

            camp.addIncome("Sponsorship", 500, "Company A", "05/12/2026");
            camp.addIncome("Ticket sales", 300, "Early bird", "06/12/2026");
            camp.addExpense("Food", 600, "Catering", "10/12/2026");
            camp.addExpense("Decoration", 200, "Banners", "11/12/2026");

            System.out.println("Available funds : RM" + camp.getTotalAvailableFunds() + "  (expect 2800.0)");
            System.out.println("Total expenses  : RM" + camp.getTotalExpenses() + "  (expect 800.0)");
            System.out.println("Remaining       : RM" + camp.getRemainingBalance() + "  (expect 2000.0)");

            // ---------- TEST 3: Budget Advisor ----------
            System.out.println("\n=== TEST 3: advisor (healthy budget) ===");
            advisor.printAdvice(camp);

            camp.addExpense("Venue", 1500, "Hall rental", "12/12/2026");   // pushes spending above 80%
            System.out.println("\n--- after a large venue expense (expect the 'less than 20% of available funds remain' advice,"
                    + " and the largest expense shown as Hall rental) ---");
            advisor.printAdvice(camp);

            camp.addExpense("Transport", 1000, "Bus", "13/12/2026");       // pushes spending above 100%
            System.out.println("\n--- after overspending (expect the 'over your available funds' advice) ---");
            advisor.printAdvice(camp);
        } catch (Exception e) {
            System.out.println("UNEXPECTED ERROR in normal flow: " + e);
        }

        // ---------- TEST 4: custom exceptions (each must be caught, none may crash) ----------
        System.out.println("\n=== TEST 4: exceptions ===");
        try {
            manager.findEvent("E001").addExpense("Food", -50, "Negative", "10/12/2026");
            System.out.println("FAIL: negative amount was accepted");
        } catch (Exception e) {
            System.out.println("OK negative amount -> " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
        try {
            manager.findEvent("E001").addExpense("", 50, "No category", "10/12/2026");
            System.out.println("FAIL: empty category was accepted");
        } catch (Exception e) {
            System.out.println("OK empty category -> " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
        try {
            manager.addEvent("Leadership Camp", 1000, "20/12/2026");
            System.out.println("FAIL: duplicate event was accepted");
        } catch (Exception e) {
            System.out.println("OK duplicate event -> " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
        try {
            manager.findEvent("E999");
            System.out.println("FAIL: unknown event ID was accepted");
        } catch (Exception e) {
            System.out.println("OK unknown event -> " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }
        try {
            manager.addEvent("Bad Date Event", 500, "2026-12-20");   // wrong format on purpose
            System.out.println("FAIL: wrong date format was accepted");
        } catch (Exception e) {
            System.out.println("OK wrong date -> " + e.getClass().getSimpleName() + ": " + e.getMessage());
        }

        // ---------- TEST 5: save (then run again and check the data comes back) ----------
        System.out.println("\n=== TEST 5: save ===");
        try {
            Event[] all = manager.getAllEvents();
            files.saveEvents(all, all.length);
            System.out.println("Saved to events.txt (in the project folder, next to build.xml).");
        } catch (Exception e) {
            System.out.println("Save failed: " + e);
        }
    }

}