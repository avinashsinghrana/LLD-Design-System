package com.vendingmachine.state;

import com.vendingmachine.machine.VendingMachine;
import com.vendingmachine.models.Item;

public class DispenseState implements State {
    @Override
    public void insertMoney(VendingMachine machine, int amount) {
        System.out.println("Please wait, dispensing item.");
    }

    @Override
    public void selectItem(VendingMachine machine, Item item) {
        System.out.println("Already dispensing an item. Please wait.");
    }

    @Override
    public void dispenseItem(VendingMachine machine, Item item) {
        System.out.println("Dispensing " + item.getName());
        machine.getInventory().removeItem(item);
        machine.deductBalance(item.getPrice());
        
        if (machine.getCurrentBalance() > 0) {
            System.out.println("Returning change: " + machine.getCurrentBalance());
            machine.resetBalance();
        }
        
        machine.setState(new IdleState());
    }

    @Override
    public void cancelTransaction(VendingMachine machine) {
        System.out.println("Cannot cancel transaction while dispensing.");
    }
}
