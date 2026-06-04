package src.splitwise.entities;

import java.util.UUID;

public class Expense {
    private String expenseId;
    private String description;
    private final double amount;
    private final String paidByUserId;
    private final String groupId; // NEW: Group ID

    public Expense(String description,double amount, String paidByUser,String groupId){
        this.expenseId = UUID.randomUUID().toString();
        this.description = description;
        this.amount = amount;
        this.paidByUserId = paidByUser;
        this.groupId = groupId;

    }

     public Expense(String expenseId, String description,double amount, String paidByUser,String groupId){
        this.expenseId = expenseId;
        this.description = description;
        this.amount = amount;
        this.paidByUserId = paidByUser;
        this.groupId = groupId;
        
    }

    public String getId() { return expenseId; }
    public String getDescription() { return description; }
    public double getAmount() { return amount; }
    public String getPaidByUserId() { return paidByUserId; }
    public String getGroupId() { return groupId; } // NEW GETTER
}
