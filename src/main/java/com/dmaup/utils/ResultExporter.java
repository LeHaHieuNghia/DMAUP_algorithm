package com.dmaup.utils;

import com.dmaup.model.DMAUPResult;
import com.dmaup.model.Pattern;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class ResultExporter {
    
    /**
     * Xuất kết quả ra file CSV với AU = Utility / Size
     */
    public static void exportToCSV(DMAUPResult result, String filename) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            // Header với cột AU
            writer.println("PatternID,Pattern,Utility,Support,Size,AverageUtility(AU=U/Size)");
            
            int id = 1;
            for (Pattern pattern : result.getHighUtilityPatterns()) {
                writer.printf("%d,\"%s\",%.2f,%d,%d,%.2f%n",
                    id++,
                    pattern.getPatternString(),
                    pattern.getUtility(),
                    pattern.getSupport(),
                    pattern.getSize(),
                    pattern.getAverageUtility());
            }
        }
        
        System.out.println("✅ Đã xuất kết quả ra file: " + filename);
    }
    
    /**
     * Xuất báo cáo chi tiết với AU = Utility / Size
     */
    public static void exportDetailedReport(DMAUPResult result, String filename) 
            throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("═══════════════════════════════════════════════════════════");
            writer.println("        BÁO CÁO KẾT QUẢ THUẬT TOÁN DMAUP");
            writer.println("═══════════════════════════════════════════════════════════");
            writer.println();
            
            writer.println("THÔNG TIN CHUNG:");
            writer.printf("  - Tổng số transactions: %d%n", result.getTotalTransactions());
            writer.printf("  - Tổng utility: %.2f%n", result.getTotalUtility());
            writer.printf("  - Min utility threshold: %.2f%n", result.getMinUtilityThreshold());
            writer.printf("  - Discount factor: %.2f%n", result.getDiscountFactor());
            writer.printf("  - Số patterns tìm được: %d%n", result.getPatternCount());
            writer.printf("  - Thời gian thực thi: %d ms%n", result.getExecutionTimeMs());
            writer.println();
            
            writer.println("CHÚ THÍCH:");
            writer.println("  AU (Average Utility) = Total Utility / Size");
            writer.println("  - Size: Số lượng items trong pattern");
            writer.println("  - Support: Số lần pattern xuất hiện");
            writer.println();
            
            writer.println("CHI TIẾT CÁC HIGH-UTILITY PATTERNS:");
            writer.println("─".repeat(80));
            writer.printf("%-5s %-20s %-12s %-8s %-6s %-15s%n", 
                         "Rank", "Pattern", "Utility", "Support", "Size", "AU (U/Size)");
            writer.println("─".repeat(80));
            
            int rank = 1;
            for (Pattern pattern : result.getHighUtilityPatterns()) {
                writer.printf("%-5d %-20s %-12.2f %-8d %-6d %-15.2f%n", 
                             rank++,
                             pattern.getPatternString(),
                             pattern.getUtility(),
                             pattern.getSupport(),
                             pattern.getSize(),
                             pattern.getAverageUtility());
            }
            
            writer.println();
            writer.println("PHÂN TÍCH THỐNG KÊ:");
            writer.println("─".repeat(80));
            
            // Tính các thống kê về AU
            double totalAU = result.getHighUtilityPatterns().stream()
                    .mapToDouble(Pattern::getAverageUtility)
                    .sum();
            double avgAU = result.getPatternCount() > 0 ? 
                          totalAU / result.getPatternCount() : 0.0;
            double maxAU = result.getHighUtilityPatterns().stream()
                    .mapToDouble(Pattern::getAverageUtility)
                    .max()
                    .orElse(0.0);
            double minAU = result.getHighUtilityPatterns().stream()
                    .mapToDouble(Pattern::getAverageUtility)
                    .min()
                    .orElse(0.0);
            
            writer.printf("  - Average Utility (AU) trung bình của tất cả patterns: %.2f%n", avgAU);
            writer.printf("  - AU cao nhất: %.2f%n", maxAU);
            writer.printf("  - AU thấp nhất: %.2f%n", minAU);
            writer.println();
            
            // Phân tích theo size
            writer.println("PHÂN TÍCH THEO SIZE:");
            writer.println("─".repeat(80));
            
            for (int size = 1; size <= 5; size++) {
                final int currentSize = size;
                long count = result.getHighUtilityPatterns().stream()
                        .filter(p -> p.getSize() == currentSize)
                        .count();
                
                if (count > 0) {
                    double avgAUforSize = result.getHighUtilityPatterns().stream()
                            .filter(p -> p.getSize() == currentSize)
                            .mapToDouble(Pattern::getAverageUtility)
                            .average()
                            .orElse(0.0);
                    
                    writer.printf("  - Size %d: %d patterns, AU trung bình = %.2f%n", 
                                 size, count, avgAUforSize);
                }
            }
            
            writer.println();
            writer.println("OCCURRENCES CHI TIẾT:");
            writer.println("─".repeat(80));
            rank = 1;
            for (Pattern pattern : result.getHighUtilityPatterns()) {
                writer.printf("%d. %s%n", rank++, pattern.getPatternString());
                writer.printf("   Total Utility: %.2f | Support: %d | Size: %d | AU: %.2f%n", 
                             pattern.getUtility(), 
                             pattern.getSupport(),
                             pattern.getSize(),
                             pattern.getAverageUtility());
                writer.printf("   Occurrences: %s%n", pattern.getOccurrences());
                writer.println();
            }
        }
        
        System.out.println("✅ Đã xuất báo cáo chi tiết ra file: " + filename);
    }
}