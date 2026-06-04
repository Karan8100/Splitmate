package src.splitwise.strategies;
import src.splitwise.entities.Split;

import java.util.ArrayList;
import java.util.List;


public class EqualSplit implements SplitStrategy{
    @Override
    public  List<Split> calculateSplits(double totalAmount, List<String> members, List<Double> values){
        List<Split> splits = new ArrayList<>();
        double splitAmount = totalAmount / members.size();
        
        for (String uid : members) {
            splits.add(new Split(uid, splitAmount));
        }
        return splits;
    }

}
