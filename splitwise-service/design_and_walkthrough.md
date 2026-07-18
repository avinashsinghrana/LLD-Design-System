# Splitwise LLD - Design & Walkthrough

## Overview
This project implements the Low-Level Design (LLD) for a Splitwise-like application using Java and Spring Boot. It supports adding users, creating expenses, handling different split types (Exact, Equal, Percent), and tracking balances between users.

## Architecture & Domain Models
The architecture revolves around a core domain model encompassing `User`, `Expense`, and `Split`.

### Domain Models
- **User**: Represents an individual in the system with properties like id, name, email, and phone.
- **Split**: An abstract class representing how much a specific user owes in a given transaction. Extended by:
  - `EqualSplit`: Inherits from `Split` but denotes the split is equal.
  - `ExactSplit`: Allows defining an exact amount the user owes.
  - `PercentSplit`: Allows defining the percentage of the total amount the user owes.
- **Expense**: An abstract class containing expense details (amount, paidBy, splits). Extended by:
  - `EqualExpense`: Validates that all splits are `EqualSplit`.
  - `ExactExpense`: Validates that the sum of amounts in `ExactSplit` equals the total amount.
  - `PercentExpense`: Validates that the sum of percentages in `PercentSplit` equals 100%.

## Design Patterns Used

1. **Strategy / Factory Pattern**: 
   We implemented an `ExpenseFactory` that acts as a factory to create different types of expenses (`EXACT`, `EQUAL`, `PERCENT`). While doing so, it also encapsulates the strategy for calculating split amounts. For instance, in the case of `PERCENT`, it calculates the amount each user owes based on the percentage. For `EQUAL`, it divides the amount equally and adjusts the first split to handle floating-point remainders.
   
2. **Template Method Pattern (Implicit via Abstract Class)**:
   The `Expense` abstract class declares an abstract `validate()` method. Each concrete expense (`EqualExpense`, `ExactExpense`, `PercentExpense`) implements its own validation logic. The manager calls `validate()` without needing to know the specific type of expense.

3. **Facade / Service Pattern**:
   The `ExpenseManager` acts as a facade hiding the complexity of creating expenses, tracking balances, and calculating net amounts. It maintains an in-memory balance sheet (a Map of Maps) to record how much one user owes another.

## Walkthrough

### 1. Adding Users
Users are added via the `ExpenseManager.addUser(User user)` method, which initializes them in an internal `userMap` and sets up an empty balance map for them in the `balanceSheet`.

### 2. Creating an Expense
When `addExpense` is called on the `ExpenseManager`, it delegates the object creation to the `ExpenseFactory`.
- The factory determines the type of expense.
- It computes the final monetary amounts for each `Split` (if it's `PERCENT` or `EQUAL`).
- It instantiates the respective `Expense` subclass.

### 3. Validating an Expense
Before recording the expense, `ExpenseManager` calls `expense.validate()`. If it fails (e.g., percentages don't add up to 100), an `IllegalArgumentException` is thrown.

### 4. Updating the Balance Sheet
The `balanceSheet` is a structure `Map<String, Map<String, Double>>` representing `user1 -> (user2 -> amount)`. 
- If `amount > 0`, it means `user1` has to receive `amount` from `user2`.
- If `amount < 0`, it means `user1` owes `amount` to `user2`.

For every split in the validated expense, the manager updates the balances for the payer and the payee correspondingly.

### 5. Displaying Balances
The methods `showBalance(userId)` and `showBalances()` iterate over the `balanceSheet`. They skip `0` balances and neatly format positive/negative balances into readable "UserX owes UserY: Amount" strings.

## Extensibility
Because of the abstraction on `Expense` and `Split`, adding a new type of split (like "Shares" or "Ratio") is as simple as creating new `Split` and `Expense` subclasses, and adding an entry in the `ExpenseFactory`. No existing logic in `ExpenseManager` needs to change, adhering strictly to the Open-Closed Principle (SOLID).
