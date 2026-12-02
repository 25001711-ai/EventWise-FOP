package model;


public class Event {
   
    private String eventId;
    private String eventName; //tukar
    private double allocatedBudget;
    private String eventDate;
    
    // Array to store all income and expense transactions
    private Transaction[] transactions;
    // Keeps track of the amount of transactions stored
    private int transactionCount;
    
    // Constructor - initializes the info when event object is created
    public Event(String eventId, String eventName,
            double allocatedBudget, String eventDate) {
        
        this.eventId = eventId;
        this.eventName = eventName;
        this.allocatedBudget= allocatedBudget;
        this.eventDate = eventDate;
        this.transactions = new Transaction[10];
        this.transactionCount = 0;
    }
    
    // Getters - allows other classes to access event info
    public String getEventId() {return eventId;}
    public String getEventName() {return eventName;}
    public double getAllocatedBudget() {return allocatedBudget;}
    public String getEventDate() {return eventDate;}
    public int getTransactionCount() {return transactionCount;}
    
    // Checks if index is valid
    public Transaction getTransaction(int index){
        if (index < 0 || index >= transactionCount) {
            return null;
        }
        return transactions[index];
    }
    
    // Adds new transaction into array
    public void addTransaction(Transaction t) {
        if (transactionCount == transactions.length) {   // Checks if array is full
            resize();                                    // Increases size if full
        }
        transactions[transactionCount] = t;              // Stores new transaction at available position
        transactionCount++;                              // Increases transaction counter by 1
    }
    
    // Creates new array with double capacity if original array is full
    private void resize() {
        Transaction[] bigger = new Transaction[transactions.length*2];
        for (int i = 0; i < transactionCount; i++) {     // Copies previous array elements into new array
        bigger[i] = transactions[i];
    }
        transactions = bigger;                           // Replaces old array with new array
    }
    
    // Budget calculation (Budget Summary)
    public double getTotalIncome() {
        double total = 0;
        for (int i = 0; i< transactionCount; i++) {      // Loops through all stored transactions to check for income
            if (transactions[i].getType().equals("INCOME")) {
                total += transactions[i].getAmount();    // Adds income to total
            }
        }
        return total;
    }
    
    public double getTotalExpenses() {
        double total = 0;
        for (int i = 0; i < transactionCount; i++) {     // Loops through all stored transactions to check for expense
            if (transactions[i].getType().equals("EXPENSE")) {
                total += transactions[i].getAmount();    // Adds expense to total
            }
        }
        return total;
    }
    
    // Total available funds = allocated budget + income
    public double getTotalAvailableFunds() {
        return allocatedBudget + getTotalIncome();
    }
            
    // Remaining balance = total available funds - expenses
    public double getRemainingBalance() {
        return getTotalAvailableFunds() - getTotalExpenses();
    }
    
    // Converts event info into one String
    public String toFileString() {
        return "EVENT," + eventId + "," + eventName + ","
                + allocatedBudget + "," + eventDate;
    }
}
