package src.splitwise.entities;

public class Transaction {
    private final String debtorId;   // The person who needs to pay
    private final String creditorId; // The person who receives the money
    private final double amount;

    public Transaction(String debtorId, String creditorId, double amount) {
        this.debtorId = debtorId;
        this.creditorId = creditorId;
        this.amount = amount;
    }

    public String getDebtorId() { return debtorId; }
    public String getCreditorId() { return creditorId; }
    public double getAmount() { return amount; }
}
