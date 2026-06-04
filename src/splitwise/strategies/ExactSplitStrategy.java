package src.splitwise.strategies;

import java.util.ArrayList;
import java.util.List;

import src.splitwise.entities.Split;
import src.splitwise.strategies.*;

public class ExactSplitStrategy implements SplitStrategy {
    @Override
    public List<Split> calculateSplits(double totalAmount, List<String> members, List<Double> values){
        double sum = 0;
        for (double val : values) {
            sum += val;
        }

        // Using a small margin (0.01) for floating-point math inaccuracies
        if (Math.abs(sum - totalAmount) > 0.01) {
            throw new IllegalArgumentException("❌ Error: Exact amounts do not sum up to the total bill amount!");
        }

        List<Split> splits = new ArrayList<>();
        for (int i = 0; i < members.size(); i++) {
            splits.add(new Split(members.get(i), values.get(i)));
        }
        return splits;
    }
}
