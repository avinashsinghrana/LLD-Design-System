package com.vendingmachine.machine;

import com.vendingmachine.models.Inventory;
import com.vendingmachine.state.IdleState;
import com.vendingmachine.state.State;
import org.springframework.stereotype.Component;

@Component
public class VendingMachine {
    private State currentState;
    private Inventory inventory;
    private int currentBalance;

    public VendingMachine() {
        this.inventory = new Inventory();
        this.currentState = new IdleState();
        this.currentBalance = 0;
    }

    public void setState(State state) {
        this.currentState = state;
    }

    public State getCurrentState() {
        return currentState;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public int getCurrentBalance() {
        return currentBalance;
    }

    public void addBalance(int amount) {
        this.currentBalance += amount;
    }

    public void deductBalance(int amount) {
        this.currentBalance -= amount;
    }

    public void resetBalance() {
        this.currentBalance = 0;
    }

    // Delegate actions to current state
    public void insertMoney(int amount) {
        currentState.insertMoney(this, amount);
    }

    public void selectItem(com.vendingmachine.models.Item item) {
        currentState.selectItem(this, item);
    }

    public void dispenseItem(com.vendingmachine.models.Item item) {
        currentState.dispenseItem(this, item);
    }

    public void cancelTransaction() {
        currentState.cancelTransaction(this);
    }
}
