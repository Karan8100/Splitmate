package src.splitwise.entities;

//This is a very simple object just to hold who owes what for a specific bill.

public class Split {
  private final String userId;
  private final double amountOwed;
  
  
  public Split(String userId, double amountOwed){
     this.userId = userId;
     this.amountOwed = amountOwed;


    
  }
   public String getUserId() { return userId; }
    public double getAmountOwed() { return amountOwed; }
}

