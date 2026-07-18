package com.vendingmachine.services;

import com.vendingmachine.machine.VendingMachine;
import com.vendingmachine.models.Item;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;

@Service
public class VendingMachineService {
    private final VendingMachine vendingMachine;

    public VendingMachineService(VendingMachine vendingMachine) {
        this.vendingMachine = vendingMachine;
    }

    @PostConstruct
    public void init() {
        Item coke = new Item("1", "Coke", 25);
        Item pepsi = new Item("2", "Pepsi", 35);
        vendingMachine.getInventory().addItem(coke, 5);
        vendingMachine.getInventory().addItem(pepsi, 2);
    }
    
    public void processDemoPurchase() {
        System.out.println("--- Starting Vending Machine Demo ---");
        Item coke = new Item("1", "Coke", 25);
        
        vendingMachine.insertMoney(10);
        vendingMachine.insertMoney(20);
        vendingMachine.selectItem(coke);
    }
}
