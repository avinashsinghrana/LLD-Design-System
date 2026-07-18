package com.splitwise.model;

import com.splitwise.model.split.PercentSplit;
import com.splitwise.model.split.Split;
import java.util.List;

public class PercentExpense extends Expense {
    public PercentExpense(String id, double amount, User paidBy, List<Split> splits, ExpenseMetadata metadata) {
        super(id, amount, paidBy, splits, metadata);
    }

    @Override
    public boolean validate() {
        for (Split split : getSplits()) {
            if (!(split instanceof PercentSplit)) {
                return false;
            }
        }
        double totalPercent = 0;
        for (Split split : getSplits()) {
            PercentSplit percentSplit = (PercentSplit) split;
            totalPercent += percentSplit.getPercent();
        }
        return Math.abs(totalPercent - 100.0) < 0.001;
    }
}
