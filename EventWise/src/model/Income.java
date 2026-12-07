package model;

public class Income extends Transaction {

    public Income(String eventId, String category,
            double amount, String description, String date) {
        super(eventId, category, amount, description, date);
    }

    @Override
    public String getType() { return "INCOME"; }

    @Override
    public double getSignedAmount() { return amount; }

    @Override
    public String toString() {
        return String.format("[INCOME ] %s | %s | RM%.2f | %s | %s",
                eventId, category, amount, description, date);
    }
}