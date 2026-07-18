# Vending Machine - Low Level Design (LLD)

This project demonstrates a Low-Level Design (LLD) of a Vending Machine using **Java Spring Boot**. It extensively employs the **State Design Pattern** to manage the machine's complex operational transitions.

## 1. Architecture & Design Patterns

### State Design Pattern
The core engine of this Vending Machine uses the **State Design Pattern**. 
A vending machine naturally transitions between distinct states during its operation. Using `if-else` blocks for state management leads to tightly coupled and fragile code. By using the State Pattern, we encapsulate state-specific behavior into individual classes.

We have defining the following elements:
- **`State` (Interface)**: Declares all the operations a Vending Machine can perform (`insertMoney`, `selectItem`, `dispenseItem`, `cancelTransaction`).
- **`VendingMachine` (Context)**: Maintains a reference to the current `State` object and delegates actions to it. It also holds shared data like `Inventory` and `currentBalance`.

**Concrete States:**
1. **`IdleState`**: The machine starts here. It accepts money. It rejects item selection and dispense requests. Once money is inserted, it transitions the Context to `HasMoneyState`.
2. **`HasMoneyState`**: Money has been inserted. The user can add more money, cancel the transaction, or select an item. If an item is selected and balance is sufficient, it transitions to `DispenseState`.
3. **`DispenseState`**: The machine has committed to a transaction. It rejects new money, item selection, or cancellation. It handles inventory deduction, change calculation, and immediately transitions back to `IdleState`.

### Why the State Pattern?
- **Open/Closed Principle**: We can easily add new states (e.g., `MaintenanceState`, `OutOfOrderState`) without modifying existing code.
- **Single Responsibility Principle**: Each state class handles logic specific only to its state.

## 2. Code Walkthrough

1. **Models (`com.vendingmachine.models`)**:
   - `Item.java`: Represents a product (id, name, price).
   - `Inventory.java`: Wraps a `HashMap` to manage the stock of `Item` instances.

2. **State Pattern Implementation (`com.vendingmachine.state`)**:
   - Defines the `State` interface.
   - `IdleState`, `HasMoneyState`, and `DispenseState` implement specific behaviors for the respective states.
   - For example, in `IdleState`, calling `selectItem()` prints an error, but in `HasMoneyState`, it checks inventory and transitions to `DispenseState`.

3. **Machine/Context (`com.vendingmachine.machine.VendingMachine`)**:
   - The main context object. It tracks `currentBalance`, the `Inventory`, and dynamically swaps its `currentState`.
   - Exposed methods (`insertMoney`, `selectItem`, etc.) immediately delegate to `currentState.action(this, ...)`.

4. **Service & Application (`com.vendingmachine.services`)**:
   - `VendingMachineService` represents an application-level wrapper, often used by Controllers in Spring Boot. It handles initialization and could be used to expose REST API boundaries.

## 3. How to Expand
- Connect the `VendingMachineService` to Spring `@RestController` to build web endpoints (e.g., `POST /vending/insert-money`, `POST /vending/select-item`).
- Implement database persistence for `Inventory` instead of in-memory Maps.
- Add `Coin` and `Note` enums to track specific denominations rather than flat integers.
