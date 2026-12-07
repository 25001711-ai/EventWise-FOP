package model;

public class Expense extends Transaction {

    public Expense(String eventId, String category,
            double amount, String description, String date) {
        super(eventId, category, amount, description, date);
    }

    @Override
    public String getType() { return "EXPENSE"; }

    @Override
    public double getSignedAmount() { return -amount; }

    @Override
    public String toString() {
        return String.format("[EXPENSE] %s | %s | RM%.2f | %s | %s",
                eventId, category, amount, description, date);
    }
}