package model;


public abstract class Transaction {
    
    // Fields (store information)
    protected String eventId;
    protected String category;
    protected double amount;
    protected String description;
    protected String date;
    
    public Transaction(String eventId, String category,
            double amount, String description, String date) {
        
        // Constructors (assigns values to fields)
        this.eventId = eventId;
        this.category = category;
        this.amount = amount;
        this.description = description;
        this.date = date;
    }
    
    // Getters (allows other classes to read values)
    public String getEventId() {return eventId;}
    public String getCategory() {return category;}
    public double getAmount() {return amount;}
    public String getDescription() {return description;}
    public String getDate() {return date;}
    
    // Abstract methods
    public abstract String getType();
    public abstract double getSignedAmount(); //+ for income, - for expense
    
    // Method (converts transaction info into one string)
    public String toFileString() {
        return getType() + "," + eventId + "," + category + ","
                + amount + "," + description + "," + date;
        
    }
}



