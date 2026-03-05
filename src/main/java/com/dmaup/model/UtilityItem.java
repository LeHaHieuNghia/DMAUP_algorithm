/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.dmaup.model;

public class UtilityItem {
    private String itemName;
    private int quantity;
    private double profit;
    private double utility;
    
    public UtilityItem(String itemName, int quantity, double profit) {
        this.itemName = itemName;
        this.quantity = quantity;
        this.profit = profit;
        this.utility = quantity * profit;
    }
    
    public String getItemName() {
        return itemName;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public double getProfit() {
        return profit;
    }
    
    public double getUtility() {
        return utility;
    }
    
    @Override
    public String toString() {
        return String.format("%s(q=%d, p=%.2f, u=%.2f)", 
                           itemName, quantity, profit, utility);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        UtilityItem other = (UtilityItem) obj;
        return itemName.equals(other.itemName);
    }
    
    @Override
    public int hashCode() {
        return itemName.hashCode();
    }
}