package com.vendingmachine.state;

import com.vendingmachine.machine.VendingMachine;
import com.vendingmachine.models.Item;

public interface State {
    void insertMoney(VendingMachine machine, int amount);
    void selectItem(VendingMachine machine, Item item);
    void dispenseItem(VendingMachine machine, Item item);
    void cancelTransaction(VendingMachine machine);
}
