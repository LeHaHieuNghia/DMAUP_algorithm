package com.dmaup.model;

import java.util.ArrayList;
import java.util.List;

public class Pattern implements Comparable<Pattern> {
    private List<String> items;
    private double utility;
    private int support;
    private List<Integer> occurrences;
    
    public Pattern(List<String> items) {
        this.items = new ArrayList<>(items);
        this.utility = 0.0;
        this.support = 0;
        this.occurrences = new ArrayList<>();
    }
    
    public Pattern(String singleItem) {
        this.items = new ArrayList<>();
        this.items.add(singleItem);
        this.utility = 0.0;
        this.support = 0;
        this.occurrences = new ArrayList<>();
    }
    
    public void addOccurrence(int transactionId, double utilityValue) {
        occurrences.add(transactionId);
        utility += utilityValue;
        support++;
    }
    
    public List<String> getItems() {
        return items;
    }
    
    public double getUtility() {
        return utility;
    }
    
    public int getSupport() {
        return support;
    }
    
    public List<Integer> getOccurrences() {
        return occurrences;
    }
    
    public String getPatternString() {
        return "{" + String.join(", ", items) + "}";
    }
    
    public int getSize() {
        return items.size();
    }
    
    /**
     * ⭐ CẬP NHẬT: Tính Average Utility (AU)
     * AU = Total Utility / Size (số lượng items trong pattern)
     */
    public double getAverageUtility() {
        if (items.size() == 0) {
            return 0.0;
        }
        return utility / items.size();
    }
    
    @Override
    public String toString() {
        return String.format("%s: utility=%.2f, support=%d, size=%d, AU=%.2f", 
                           getPatternString(), utility, support, items.size(), getAverageUtility());
    }
    
    @Override
    public int compareTo(Pattern other) {
        return Double.compare(other.utility, this.utility);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Pattern other = (Pattern) obj;
        return items.equals(other.items);
    }
    
    @Override
    public int hashCode() {
        return items.hashCode();
    }
}