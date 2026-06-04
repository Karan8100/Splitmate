package src.splitwise.strategies;
import src.splitwise.entities.Split;
import java.util.List;

public interface SplitStrategy {
    // Takes the total amount, the users involved, and any specific values (like exact amounts or percentages)
    List<Split> calculateSplits(double totalAmount, List<String> members, List<Double> values);
}
