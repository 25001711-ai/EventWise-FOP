package model;


public class Event {
   
    private String eventId;
    private String eventName; //tukar
    private double allocatedBudget;
    private String eventDate;
    
    private Transaction[] transactions;
    private int transactionCount;
    
    public Event(String eventId, String eventName,
            double allocatedBudget, String eventDate) {
        
        this.eventId = eventId;
        this.eventName = eventName;
        this.allocatedBudget= allocatedBudget;
        this.eventDate = eventDate;
        this.transactions = new Transaction[10];
        this.transactionCount = 0;
    }
    
    public String getEventId() {return eventId;}
    public String getEventName() {return eventName;}
    public double getAllocatedBudget() {return allocatedBudget;}
    public String getEventDate() {return eventDate;}
    public int getTransactionCount() {return transactionCount;}
    
    public Transaction getTransaction(int index){
        if (index < 0 || index >= transactionCount) {
            return null;
        }
        return transactions[index];
    }
    
    public void addTransaction(Transaction t) {
        if (transactionCount == transactions.length) {
            resize();
        }
        transactions[transactionCount] = t;
        transactionCount++;
    }
    
    private void resize() {
        Transaction[] bigger = new Transaction[transactions.length*2];
        for (int i = 0; i < transactionCount; i++) {
        bigger[i] = transactions[i];
    }
        transactions = bigger;
    }
    
    // Budget calculation (Budget Summary)
    public double getTotalIncome() {
        double total = 0;
        for (int i = 0; i< transactionCount; i++) {
            if (transactions[i].getType().equals("INCOME")) {
                total += transactions[i].getAmount();
            }
        }
        return total;
    }
    
    public double getTotalExpenses() {
        double total = 0;
        for (int i = 0; i < transactionCount; i++) {
            if (transactions[i].getType().equals("EXPENSE")) {
                total += transactions[i].getAmount();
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
    
    public String toFileString() {
        return "EVENT," + eventId + "," + eventName + ","
                + allocatedBudget + "," + eventDate;
    }
}
