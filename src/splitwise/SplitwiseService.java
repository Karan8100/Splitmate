package src.splitwise;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


import src.splitwise.dao.ExpenseDao;
import src.splitwise.entities.Transaction;

public class SplitwiseService {
    private final ExpenseDao expenseDao = new ExpenseDao();

    public List<Transaction> simplifyDebts(){
        // 1. Get the net balances from our database
        Map<String, Double> netBalances = expenseDao.getNetBalances();

        // 2. Separate into Creditors (Get money) and Debtors (Pay money)
        List<Map.Entry<String, Double>> creditors = new ArrayList<>();
        List<Map.Entry<String, Double>> debtors = new ArrayList<>();


        for (Map.Entry<String, Double> entry : netBalances.entrySet()) {
            if (entry.getValue() > 0.01) { // Positive balance
                creditors.add(entry);
            } else if (entry.getValue() < -0.01) { // Negative balance
                debtors.add(entry);
            }
        }

        // 3. Sort them (Biggest creditors and biggest debtors first)
        creditors.sort(Map.Entry.<String, Double>comparingByValue().reversed());
        debtors.sort(Map.Entry.comparingByValue()); // Most negative first

        List<Transaction> transactions = new ArrayList<>();
        int i = 0, j = 0;

        // 4. The Greedy Algorithm!
        while (i < creditors.size() && j < debtors.size()) {
            Map.Entry<String, Double> creditor = creditors.get(i);
            Map.Entry<String, Double> debtor = debtors.get(j);

            // How much can we settle right now? (Min of what creditor is owed vs what debtor owes)
            double settleAmount = Math.min(creditor.getValue(), Math.abs(debtor.getValue()));

            // Create the transaction instruction
            transactions.add(new Transaction(debtor.getKey(), creditor.getKey(), settleAmount));

            // Update balances
            creditor.setValue(creditor.getValue() - settleAmount);
            debtor.setValue(debtor.getValue() + settleAmount);

            // Move to the next person if they are fully settled
            if (Math.abs(creditor.getValue()) < 0.01) i++;
            if (Math.abs(debtor.getValue()) < 0.01) j++;
        }

        return transactions;


    }

    public boolean canDeleteUser(String userId){
        Map<String,Double> netBalances = expenseDao.getNetBalances();
        Double balance = netBalances.getOrDefault(userId, 0.0);

        if(Math.abs(balance)>0.01){
            System.out.println("❌ Cannot delete user. They have unsettled balances.");
            return false;
        }
        return true;
    }

}
