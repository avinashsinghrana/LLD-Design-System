package com.vendingmachine.state;

import com.vendingmachine.machine.VendingMachine;
import com.vendingmachine.models.Item;

public class HasMoneyState implements State {
    @Override
    public void insertMoney(VendingMachine machine, int amount) {
        System.out.println("Inserted additional: " + amount);
        machine.addBalance(amount);
    }

    @Override
    public void selectItem(VendingMachine machine, Item item) {
        if (!machine.getInventory().hasItem(item)) {
            System.out.println("Item out of stock: " + item.getName());
            return;
        }

        if (machine.getCurrentBalance() >= item.getPrice()) {
            System.out.println("Item selected: " + item.getName());
            machine.setState(new DispenseState());
            machine.dispenseItem(item);
        } else {
            System.out.println("Insufficient balance. Item costs " + item.getPrice() + ", but you have " + machine.getCurrentBalance());
        }
    }

    @Override
    public void dispenseItem(VendingMachine machine, Item item) {
        System.out.println("Please select an item first.");
    }

    @Override
    public void cancelTransaction(VendingMachine machine) {
        System.out.println("Transaction cancelled. Returning " + machine.getCurrentBalance());
        machine.resetBalance();
        machine.setState(new IdleState());
    }
}
