/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.dmaup.utils;

import com.dmaup.model.DMAUPResult;
import com.dmaup.model.Pattern;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class ResultExporter {
    
    public static void exportToCSV(DMAUPResult result, String filename) throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("PatternID,Pattern,Utility,Support,Size");
            
            int id = 1;
            for (Pattern pattern : result.getHighUtilityPatterns()) {
                writer.printf("%d,\"%s\",%.2f,%d,%d%n",
                    id++,
                    pattern.getPatternString(),
                    pattern.getUtility(),
                    pattern.getSupport(),
                    pattern.getSize());
            }
        }
        
        System.out.println("✅ Đã xuất kết quả ra file: " + filename);
    }
    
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
            
            writer.println("CHI TIẾT CÁC HIGH-UTILITY PATTERNS:");
            writer.println("─".repeat(60));
            
            int rank = 1;
            for (Pattern pattern : result.getHighUtilityPatterns()) {
                writer.printf("%d. %s%n", rank++, pattern);
                writer.printf("   Occurrences: %s%n", pattern.getOccurrences());
                writer.println();
            }
        }
        
        System.out.println("✅ Đã xuất báo cáo chi tiết ra file: " + filename);
    }
}