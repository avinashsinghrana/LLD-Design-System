package com.vendingmachine.state;

import com.vendingmachine.machine.VendingMachine;
import com.vendingmachine.models.Item;

public class IdleState implements State {
    @Override
    public void insertMoney(VendingMachine machine, int amount) {
        System.out.println("Inserted: " + amount);
        machine.addBalance(amount);
        machine.setState(new HasMoneyState());
    }

    @Override
    public void selectItem(VendingMachine machine, Item item) {
        System.out.println("Please insert money first.");
    }

    @Override
    public void dispenseItem(VendingMachine machine, Item item) {
        System.out.println("Please insert money and select an item first.");
    }

    @Override
    public void cancelTransaction(VendingMachine machine) {
        System.out.println("No transaction in progress.");
    }
}
