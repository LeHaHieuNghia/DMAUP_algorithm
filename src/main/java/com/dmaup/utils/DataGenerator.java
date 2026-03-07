/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.dmaup.utils;

import com.dmaup.model.Transaction;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DataGenerator {
    
    private static final String[] ITEMS = {"coffee", "tea", "milk", "chocolate", "snack", "juice", "coldbrew", "milkshake"};
    private static final double[] PROFITS = {10, 15, 20, 25, 30, 35, 40, 45};
    
    public static List<Transaction> generateTransactions(int numTransactions, 
                                                        int avgItemsPerTransaction) {
        List<Transaction> transactions = new ArrayList<>();
        Random random = new Random(42);
        
        for (int i = 0; i < numTransactions; i++) {
            Transaction transaction = new Transaction(i + 1);
            
            int numItems = Math.max(1, avgItemsPerTransaction + random.nextInt(3) - 1);
            
            for (int j = 0; j < numItems; j++) {
                int itemIndex = random.nextInt(ITEMS.length);
                String itemName = ITEMS[itemIndex];
                int quantity = random.nextInt(5) + 1;
                double profit = PROFITS[itemIndex];
                
                transaction.addItem(itemName, quantity, profit);
            }
            
            transactions.add(transaction);
        }
        
        return transactions;
    }
    
    public static void printTransactionsSummary(List<Transaction> transactions) {
        System.out.println("\n📊 THÔNG TIN TRANSACTIONS:");
        System.out.println("   Tổng số transactions: " + transactions.size());
        
        double totalUtility = transactions.stream()
                .mapToDouble(Transaction::getTransactionUtility)
                .sum();
        System.out.printf("   Tổng utility: %.2f%n", totalUtility);
        
        double avgUtility = totalUtility / transactions.size();
        System.out.printf("   Utility trung bình: %.2f%n", avgUtility);
        
        int totalItems = transactions.stream()
                .mapToInt(Transaction::getItemCount)
                .sum();
        System.out.printf("   Tổng số items: %d%n", totalItems);
        System.out.printf("   Items trung bình/transaction: %.1f%n", 
                        (double) totalItems / transactions.size());
        
        System.out.println("\n📋 5 transactions đầu tiên:");
        for (int i = 0; i < Math.min(5, transactions.size()); i++) {
            System.out.println("   " + transactions.get(i));
        }
    }
}