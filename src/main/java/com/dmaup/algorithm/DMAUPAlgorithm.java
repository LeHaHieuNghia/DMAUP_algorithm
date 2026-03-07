package com.dmaup.algorithm;

import com.dmaup.model.*;
import com.dmaup.utils.PerformanceTimer;
import java.util.*;
import java.util.stream.Collectors;

public class DMAUPAlgorithm {
    
    private List<Transaction> transactions;
    private double minUtilityThreshold;
    private double minAverageUtility;     // ⭐ THÊM MỚI - Ngưỡng AU tối thiểu
    private double discountFactor;
    private PerformanceTimer timer;
    private Map<String, Double> itemUtilities;
    
    // ⭐ Constructor cũ - giữ lại cho tương thích
    public DMAUPAlgorithm(List<Transaction> transactions, 
                         double minUtilityThreshold, 
                         double discountFactor) {
        this.transactions = transactions;
        this.minUtilityThreshold = minUtilityThreshold;
        this.minAverageUtility = 0.0;  // Không lọc theo AU
        this.discountFactor = discountFactor;
        this.timer = new PerformanceTimer();
        this.itemUtilities = new HashMap<>();
    }
    
    // ⭐ Constructor MỚI - với minAU
    public DMAUPAlgorithm(List<Transaction> transactions, 
                         double minUtilityThreshold,
                         double minAverageUtility,
                         double discountFactor) {
        this.transactions = transactions;
        this.minUtilityThreshold = minUtilityThreshold;
        this.minAverageUtility = minAverageUtility;  // ⭐ LỌC THEO AU
        this.discountFactor = discountFactor;
        this.timer = new PerformanceTimer();
        this.itemUtilities = new HashMap<>();
    }
    
    public DMAUPResult mine() {
        timer.start("DMAUP Total Execution");
        
        // ⭐ Tạo result với minAU
        DMAUPResult result = new DMAUPResult(minUtilityThreshold, minAverageUtility, discountFactor);
        
        double totalUtility = calculateTotalUtility();
        result.setTotalUtility(totalUtility);
        result.setTotalTransactions(transactions.size());
        
        System.out.println("\n🔍 BẮT ĐẦU KHAI THÁC PATTERNS...");
        System.out.printf("   📌 Min Utility Threshold: %.2f%n", minUtilityThreshold);
        System.out.printf("   📌 Min Average Utility (AU): %.2f%n", minAverageUtility);  // ⭐ HIỂN THỊ
        
        timer.start("Calculate TWU");
        calculateTransactionWeightedUtility();
        timer.stop("Calculate TWU");
        
        timer.start("Prune Items");
        List<String> frequentItems = pruneInfrequentItems();
        System.out.printf("   ✓ Tìm thấy %d items có TWU ≥ threshold%n", frequentItems.size());
        timer.stop("Prune Items");
        
        timer.start("Generate 1-Patterns");
        List<Pattern> patterns = generate1Patterns(frequentItems);
        System.out.printf("   ✓ Tạo %d patterns 1-itemset%n", patterns.size());
        timer.stop("Generate 1-Patterns");
        
        timer.start("Apply Discount Factor");
        List<Pattern> discountedPatterns = applyDiscountFactor(patterns);
        System.out.printf("   ✓ Sau discount: %d patterns%n", discountedPatterns.size());
        timer.stop("Apply Discount Factor");
        
        // ⭐ LỌC THEO AU
        timer.start("Filter by AU");
        List<Pattern> filteredByAU = filterByAverageUtility(discountedPatterns);
        System.out.printf("   ✓ Sau lọc AU ≥ %.2f: %d high-utility patterns%n", 
                         minAverageUtility, filteredByAU.size());
        timer.stop("Filter by AU");
        
        timer.start("Extend Patterns");
        List<Pattern> allHighUtilityPatterns = new ArrayList<>(filteredByAU);
        List<Pattern> currentPatterns = filteredByAU;
        
        int k = 2;
        while (!currentPatterns.isEmpty() && k <= 5) {
            System.out.printf("\n   🔄 Mining %d-itemset patterns...%n", k);
            
            List<Pattern> kPatterns = generateKPatterns(currentPatterns, k);
            if (kPatterns.isEmpty()) {
                break;
            }
            
            List<Pattern> discountedKPatterns = applyDiscountFactor(kPatterns);
            
            // ⭐ LỌC THEO AU CHO K-PATTERNS
            List<Pattern> filteredKPatterns = filterByAverageUtility(discountedKPatterns);
            
            System.out.printf("      ✓ Tìm thấy %d high-utility %d-patterns (AU ≥ %.2f)%n", 
                            filteredKPatterns.size(), k, minAverageUtility);
            
            allHighUtilityPatterns.addAll(filteredKPatterns);
            currentPatterns = filteredKPatterns;
            k++;
        }
        timer.stop("Extend Patterns");
        
        timer.start("Sort Results");
        // ⭐ SẮP XẾP THEO AU THAY VÌ UTILITY
        Collections.sort(allHighUtilityPatterns, (p1, p2) -> 
            Double.compare(p2.getAverageUtility(), p1.getAverageUtility()));
        timer.stop("Sort Results");
        
        result.setHighUtilityPatterns(allHighUtilityPatterns);
        
        timer.stop("DMAUP Total Execution");
        result.setExecutionTimeMs((long) timer.getDurationMs("DMAUP Total Execution"));
        
        System.out.println("\n✅ HOÀN THÀNH KHAI THÁC!");
        
        return result;
    }
    
    /**
     * ⭐ PHƯƠNG THỨC MỚI: Lọc patterns theo Average Utility
     */
    private List<Pattern> filterByAverageUtility(List<Pattern> patterns) {
        if (minAverageUtility <= 0) {
            return patterns;  // Không lọc nếu minAU = 0
        }
        
        return patterns.stream()
                .filter(pattern -> pattern.getAverageUtility() >= minAverageUtility)
                .collect(Collectors.toList());
    }
    
    private double calculateTotalUtility() {
        return transactions.stream()
                .mapToDouble(Transaction::getTransactionUtility)
                .sum();
    }
    
    private void calculateTransactionWeightedUtility() {
        itemUtilities.clear();
        
        for (Transaction transaction : transactions) {
            double tu = transaction.getTransactionUtility();
            
            for (UtilityItem item : transaction.getItems()) {
                String itemName = item.getItemName();
                itemUtilities.put(itemName, 
                    itemUtilities.getOrDefault(itemName, 0.0) + tu);
            }
        }
    }
    
    private List<String> pruneInfrequentItems() {
        return itemUtilities.entrySet().stream()
                .filter(entry -> entry.getValue() >= minUtilityThreshold)
                .map(Map.Entry::getKey)
                .sorted()
                .collect(Collectors.toList());
    }
    
    private List<Pattern> generate1Patterns(List<String> frequentItems) {
        List<Pattern> patterns = new ArrayList<>();
        
        for (String item : frequentItems) {
            Pattern pattern = new Pattern(item);
            
            for (int i = 0; i < transactions.size(); i++) {
                Transaction transaction = transactions.get(i);
                
                if (transaction.containsItem(item)) {
                    double itemUtility = transaction.getItems().stream()
                            .filter(ui -> ui.getItemName().equals(item))
                            .mapToDouble(UtilityItem::getUtility)
                            .sum();
                    
                    pattern.addOccurrence(i, itemUtility);
                }
            }
            
            patterns.add(pattern);
        }
        
        return patterns;
    }
    
    private List<Pattern> applyDiscountFactor(List<Pattern> patterns) {
        List<Pattern> result = new ArrayList<>();
        
        for (Pattern pattern : patterns) {
            double discountedUtility = 0.0;
            List<Integer> occurrences = pattern.getOccurrences();
            
            for (int i = 0; i < occurrences.size(); i++) {
                int transactionId = occurrences.get(i);
                
                double utility = calculatePatternUtility(pattern, transactionId);
                double discount = Math.pow(discountFactor, i);
                discountedUtility += utility * discount;
            }
            
            if (discountedUtility >= minUtilityThreshold) {
                Pattern discountedPattern = new Pattern(pattern.getItems());
                for (Integer transId : occurrences) {
                    double utility = calculatePatternUtility(pattern, transId);
                    discountedPattern.addOccurrence(transId, utility);
                }
                
                result.add(discountedPattern);
            }
        }
        
        return result;
    }
    
    private double calculatePatternUtility(Pattern pattern, int transactionId) {
        Transaction transaction = transactions.get(transactionId);
        double utility = 0.0;
        
        for (String itemName : pattern.getItems()) {
            for (UtilityItem item : transaction.getItems()) {
                if (item.getItemName().equals(itemName)) {
                    utility += item.getUtility();
                    break;
                }
            }
        }
        
        return utility;
    }
    
    private List<Pattern> generateKPatterns(List<Pattern> previousPatterns, int k) {
        List<Pattern> kPatterns = new ArrayList<>();
        
        for (int i = 0; i < previousPatterns.size(); i++) {
            for (int j = i + 1; j < previousPatterns.size(); j++) {
                Pattern p1 = previousPatterns.get(i);
                Pattern p2 = previousPatterns.get(j);
                
                if (canJoin(p1, p2, k - 1)) {
                    Pattern newPattern = joinPatterns(p1, p2);
                    
                    for (int t = 0; t < transactions.size(); t++) {
                        if (transactionContainsPattern(transactions.get(t), newPattern)) {
                            double utility = calculatePatternUtility(newPattern, t);
                            newPattern.addOccurrence(t, utility);
                        }
                    }
                    
                    if (newPattern.getSupport() > 0) {
                        kPatterns.add(newPattern);
                    }
                }
            }
        }
        
        return kPatterns;
    }
    
    private boolean canJoin(Pattern p1, Pattern p2, int k) {
        List<String> items1 = p1.getItems();
        List<String> items2 = p2.getItems();
        
        if (items1.size() != k || items2.size() != k) {
            return false;
        }
        
        for (int i = 0; i < k - 1; i++) {
            if (!items1.get(i).equals(items2.get(i))) {
                return false;
            }
        }
        
        return !items1.get(k - 1).equals(items2.get(k - 1));
    }
    
    private Pattern joinPatterns(Pattern p1, Pattern p2) {
        List<String> newItems = new ArrayList<>(p1.getItems());
        String lastItem = p2.getItems().get(p2.getItems().size() - 1);
        newItems.add(lastItem);
        Collections.sort(newItems);
        
        return new Pattern(newItems);
    }
    
    private boolean transactionContainsPattern(Transaction transaction, Pattern pattern) {
        for (String itemName : pattern.getItems()) {
            if (!transaction.containsItem(itemName)) {
                return false;
            }
        }
        return true;
    }
    
    public PerformanceTimer getTimer() {
        return timer;
    }
}