package com.splitwise.service;

import com.splitwise.model.Expense;
import com.splitwise.model.ExpenseMetadata;
import com.splitwise.model.ExpenseType;
import com.splitwise.model.User;
import com.splitwise.model.split.Split;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ExpenseManager {
    private final List<Expense> expenses;
    private final Map<String, User> userMap;
    // user1 -> (user2 -> amount) : user1 owes user2 amount
    private final Map<String, Map<String, Double>> balanceSheet;

    public ExpenseManager() {
        expenses = new ArrayList<>();
        userMap = new HashMap<>();
        balanceSheet = new HashMap<>();
    }

    public void addUser(User user) {
        userMap.put(user.getId(), user);
        balanceSheet.put(user.getId(), new HashMap<>());
    }

    public void addExpense(ExpenseType expenseType, double amount, String paidByUserId, List<Split> splits, ExpenseMetadata metadata) {
        User paidBy = userMap.get(paidByUserId);
        Expense expense = ExpenseFactory.createExpense(expenseType, UUID.randomUUID().toString(), amount, paidBy, splits, metadata);
        
        if (expense != null && expense.validate()) {
            expenses.add(expense);
            for (Split split : expense.getSplits()) {
                String paidTo = split.getUser().getId();
                if (paidTo.equals(paidByUserId)) continue;
                
                Map<String, Double> balances = balanceSheet.get(paidByUserId);
                if (!balances.containsKey(paidTo)) {
                    balances.put(paidTo, 0.0);
                }
                balances.put(paidTo, balances.get(paidTo) + split.getAmount());

                balances = balanceSheet.get(paidTo);
                if (!balances.containsKey(paidByUserId)) {
                    balances.put(paidByUserId, 0.0);
                }
                balances.put(paidByUserId, balances.get(paidByUserId) - split.getAmount());
            }
        } else {
            throw new IllegalArgumentException("Invalid expense or splits provided");
        }
    }

    public void showBalance(String userId) {
        boolean isEmpty = true;
        for (Map.Entry<String, Double> userBalance : balanceSheet.get(userId).entrySet()) {
            if (userBalance.getValue() != 0) {
                isEmpty = false;
                printBalance(userId, userBalance.getKey(), userBalance.getValue());
            }
        }

        if (isEmpty) {
            System.out.println("No balances");
        }
    }

    public void showBalances() {
        boolean isEmpty = true;
        for (Map.Entry<String, Map<String, Double>> allBalances : balanceSheet.entrySet()) {
            for (Map.Entry<String, Double> userBalance : allBalances.getValue().entrySet()) {
                if (userBalance.getValue() > 0) {
                    isEmpty = false;
                    printBalance(allBalances.getKey(), userBalance.getKey(), userBalance.getValue());
                }
            }
        }

        if (isEmpty) {
            System.out.println("No balances");
        }
    }

    private void printBalance(String user1, String user2, double amount) {
        String user1Name = userMap.get(user1).getName();
        String user2Name = userMap.get(user2).getName();
        if (amount < 0) {
            System.out.println(user1Name + " owes " + user2Name + ": " + Math.abs(amount));
        } else if (amount > 0) {
            System.out.println(user2Name + " owes " + user1Name + ": " + Math.abs(amount));
        }
    }
}
