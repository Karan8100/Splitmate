package src.splitwise.strategies;

import src.splitwise.entities.Split;
import java.util.ArrayList;
import java.util.List;

public class PercentageSplitStrategy implements SplitStrategy {
    @Override
    public List<Split> calculateSplits(double totalAmount, List<String> members, List<Double> values) {
        double sum = 0;
        for (double val : values) {
            sum += val;
        }

        if (Math.abs(sum - 100.0) > 0.01) {
            throw new IllegalArgumentException("❌ Error: Percentages must sum up to exactly 100!");
        }

        List<Split> splits = new ArrayList<>();
        for (int i = 0; i < members.size(); i++) {
            double calculatedAmount = (values.get(i) / 100.0) * totalAmount;
            splits.add(new Split(members.get(i), calculatedAmount));
        }
        return splits;
    }
}