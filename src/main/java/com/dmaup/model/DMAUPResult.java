/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.dmaup.model;

import java.util.ArrayList;
import java.util.List;

public class DMAUPResult {
    private List<Pattern> highUtilityPatterns;
    private double minUtilityThreshold;
    private double discountFactor;
    private int totalTransactions;
    private double totalUtility;
    private long executionTimeMs;
    
    public DMAUPResult(double minUtilityThreshold, double discountFactor) {
        this.highUtilityPatterns = new ArrayList<>();
        this.minUtilityThreshold = minUtilityThreshold;
        this.discountFactor = discountFactor;
        this.totalTransactions = 0;
        this.totalUtility = 0.0;
        this.executionTimeMs = 0;
    }
    
    public void addPattern(Pattern pattern) {
        highUtilityPatterns.add(pattern);
    }
    
    public void setHighUtilityPatterns(List<Pattern> patterns) {
        this.highUtilityPatterns = new ArrayList<>(patterns);
    }
    
    public List<Pattern> getHighUtilityPatterns() {
        return highUtilityPatterns;
    }
    
    public double getMinUtilityThreshold() {
        return minUtilityThreshold;
    }
    
    public double getDiscountFactor() {
        return discountFactor;
    }
    
    public int getTotalTransactions() {
        return totalTransactions;
    }
    
    public void setTotalTransactions(int totalTransactions) {
        this.totalTransactions = totalTransactions;
    }
    
    public double getTotalUtility() {
        return totalUtility;
    }
    
    public void setTotalUtility(double totalUtility) {
        this.totalUtility = totalUtility;
    }
    
    public long getExecutionTimeMs() {
        return executionTimeMs;
    }
    
    public void setExecutionTimeMs(long executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }
    
    public int getPatternCount() {
        return highUtilityPatterns.size();
    }
    
    public void printSummary() {
        System.out.println("\n╔═══════════════════════════════════════════════════════════╗");
        System.out.println("║           KẾT QUẢ THUẬT TOÁN DMAUP                    ║");
        System.out.println("╚═══════════════════════════════════════════════════════════╝");
        System.out.printf("\n📊 THỐNG KÊ TỔNG QUAN:%n");
        System.out.printf("   - Tổng số transactions: %d%n", totalTransactions);
        System.out.printf("   - Tổng utility: %.2f%n", totalUtility);
        System.out.printf("   - Min utility threshold: %.2f%n", minUtilityThreshold);
        System.out.printf("   - Discount factor: %.2f%n", discountFactor);
        System.out.printf("   - Số patterns tìm được: %d%n", highUtilityPatterns.size());
        System.out.printf("   - Thời gian thực thi: %d ms%n", executionTimeMs);
        
        System.out.println("\n🔝 TOP 10 HIGH-UTILITY PATTERNS:");
        int count = 0;
        for (Pattern pattern : highUtilityPatterns) {
            if (count >= 10) break;
            System.out.printf("   %d. %s%n", ++count, pattern);
        }
    }
}