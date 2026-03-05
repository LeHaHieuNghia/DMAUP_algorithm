
package com.dmaup.model;

import java.util.ArrayList;
import java.util.List;

public class Transaction {
    private int transactionId;
    private List<UtilityItem> items;
    private double transactionUtility;
    
    public Transaction(int transactionId) {
        this.transactionId = transactionId;
        this.items = new ArrayList<>();
        this.transactionUtility = 0.0;
    }
    
    public void addItem(UtilityItem item) {
        this.items.add(item);
        calculateTransactionUtility();
    }
    
    public void addItem(String itemName, int quantity, double profit) {
        UtilityItem item = new UtilityItem(itemName, quantity, profit);
        addItem(item);
    }
    
    private void calculateTransactionUtility() {
        transactionUtility = 0.0;
        for (UtilityItem item : items) {
            transactionUtility += item.getUtility();
        }
    }
    
    public int getTransactionId() {
        return transactionId;
    }
    
    public List<UtilityItem> getItems() {
        return items;
    }
    
    public double getTransactionUtility() {
        return transactionUtility;
    }
    
    public int getItemCount() {
        return items.size();
    }
    
    public boolean containsItem(String itemName) {
        return items.stream().anyMatch(item -> item.getItemName().equals(itemName));
    }
    
    @Override
    public String toString() {
        return String.format("T%d: %d items, TU=%.2f", 
                           transactionId, items.size(), transactionUtility);
    }
}