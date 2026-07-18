package com.splitwise.model;

import com.splitwise.model.split.ExactSplit;
import com.splitwise.model.split.Split;
import java.util.List;

public class ExactExpense extends Expense {
    public ExactExpense(String id, double amount, User paidBy, List<Split> splits, ExpenseMetadata metadata) {
        super(id, amount, paidBy, splits, metadata);
    }

    @Override
    public boolean validate() {
        for (Split split : getSplits()) {
            if (!(split instanceof ExactSplit)) {
                return false;
            }
        }
        double totalAmount = 0;
        for (Split split : getSplits()) {
            totalAmount += split.getAmount();
        }
        return Math.abs(totalAmount - getAmount()) < 0.001; // handling floating point precision
    }
}
