package src.splitwise.dao;

import src.splitwise.entities.*;
import src.splitwise.DatabaseConnection;
import java.util.Map;



import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;


public class ExpenseDao {
    public void createExpenseWithSplits(Expense expense, List<Split> splits){
      String expenseQuery = "INSERT INTO expenses (id, description, amount, paid_by_user_id, group_id) VALUES (?, ?, ?, ?, ?)";
      String splitQuery = "INSERT INTO expense_splits (expense_id,user_id,amount_owed) Values (?,?,?)";

      Connection conn = DatabaseConnection.getConnection();
      
      try{
        
        // 1. TURN OFF AUTO-COMMIT (Start Transaction)
            conn.setAutoCommit(false);

            try (PreparedStatement pstmt1 = conn.prepareStatement(expenseQuery)) {
    pstmt1.setString(1, expense.getId());
    pstmt1.setString(2, expense.getDescription());
    pstmt1.setDouble(3, expense.getAmount());
    pstmt1.setString(4, expense.getPaidByUserId());
    pstmt1.setString(5, expense.getGroupId()); // SETTING GROUP ID
    pstmt1.executeUpdate();
}

            try(PreparedStatement psmt2 = conn.prepareStatement(splitQuery)){
                for(Split split:splits){
                    psmt2.setString(1, expense.getId());
                    psmt2.setString(2, split.getUserId());
                    psmt2.setDouble(3, split.getAmountOwed());
                    // addBatch() is highly efficient for inserting multiple rows at once!
                    psmt2.addBatch();
                }

                psmt2.executeBatch();
            }

                // 4. IF EVERYTHING SUCCEEDS, COMMIT TO DATABASE!
            conn.commit();
            System.out.println("✅ Expense and Splits saved successfully: " + expense.getDescription());
            
      }catch(SQLException e){
        //if anything fails just roll back

        // 5. IF ANYTHING FAILS, ROLLBACK! (Undo any partial changes)
            try {
                System.err.println("❌ Error saving expense! Rolling back database...");
                conn.rollback(); 
            } catch (SQLException rollbackEx) {
                rollbackEx.printStackTrace();
            }
            e.printStackTrace();
      }finally {
            // 6. Turn auto-commit back on for future regular queries
            try {
                conn.setAutoCommit(true); 
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }

    public Map<String,Double> getNetBalances(){
        Map<String,Double> balances = new HashMap<>();
        Connection conn = DatabaseConnection.getConnection();

        String CreditQuery = "SELECT paid_by_user_id, SUM(amount) as total_paid FROM expenses GROUP BY paid_by_user_id";
        // 2. SUBTRACT what people OWE their share (Debit / - values)
        String debitQuery = "SELECT user_id, SUM(amount_owed) as total_owed FROM expense_splits GROUP BY user_id";

        try {
            // Process Credits
            try (PreparedStatement pstmt1 = conn.prepareStatement(CreditQuery);
                 java.sql.ResultSet rs1 = pstmt1.executeQuery()) {
                while (rs1.next()) {
                    balances.put(rs1.getString("paid_by_user_id"), rs1.getDouble("total_paid"));
                }
            }

            // Process Debits
            try (PreparedStatement pstmt2 = conn.prepareStatement(debitQuery);
                 java.sql.ResultSet rs2 = pstmt2.executeQuery()) {
                while (rs2.next()) {
                    String userId = rs2.getString("user_id");
                    double amountOwed = rs2.getDouble("total_owed");
                    
                    // If they already have a balance, subtract from it. Otherwise, put 0 - owed.
                    balances.put(userId, balances.getOrDefault(userId, 0.0) - amountOwed);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return balances;
    }
}


