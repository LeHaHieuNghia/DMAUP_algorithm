/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.dmaup.utils;

import com.dmaup.model.Transaction;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExcelReader {
    
    public static List<Transaction> readTransactions(String filePath) throws IOException {
        Map<Integer, Transaction> transactionMap = new HashMap<>();
        
        FileInputStream fis = null;
        Workbook workbook = null;
        
        try {
            File file = new File(filePath);
            fis = new FileInputStream(file);
            
            if (filePath.endsWith(".xlsx")) {
                workbook = new XSSFWorkbook(fis);
            } else if (filePath.endsWith(".xls")) {
                workbook = new HSSFWorkbook(fis);
            } else {
                throw new IOException("File không phải định dạng Excel");
            }
            
            Sheet sheet = workbook.getSheetAt(0);
            
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;
                
                try {
                    int transactionId = (int) row.getCell(0).getNumericCellValue();
                    String itemName = row.getCell(1).getStringCellValue().trim();
                    int quantity = (int) row.getCell(2).getNumericCellValue();
                    double profit = row.getCell(3).getNumericCellValue();
                    
                    Transaction transaction = transactionMap.computeIfAbsent(
                        transactionId, Transaction::new);
                    
                    transaction.addItem(itemName, quantity, profit);
                    
                } catch (Exception e) {
                    System.err.println("⚠️ Lỗi đọc dòng " + i + ": " + e.getMessage());
                }
            }
            
        } finally {
            if (workbook != null) workbook.close();
            if (fis != null) fis.close();
        }
        
        return new ArrayList<>(transactionMap.values());
    }
    
    public static void createSampleTransactions(String outputPath) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Transactions");
        
        Row headerRow = sheet.createRow(0);
        headerRow.createCell(0).setCellValue("TransactionID");
        headerRow.createCell(1).setCellValue("Item");
        headerRow.createCell(2).setCellValue("Quantity");
        headerRow.createCell(3).setCellValue("Profit");
        
        String[][] sampleData = {
            {"1", "A", "2", "10"},
            {"1", "B", "3", "15"},
            {"1", "C", "1", "20"},
            {"2", "A", "1", "10"},
            {"2", "C", "2", "20"},
            {"2", "D", "1", "25"},
            {"3", "B", "2", "15"},
            {"3", "C", "3", "20"},
            {"3", "E", "1", "30"},
            {"4", "A", "3", "10"},
            {"4", "B", "1", "15"},
            {"4", "D", "2", "25"},
            {"5", "C", "2", "20"},
            {"5", "D", "1", "25"},
            {"5", "E", "2", "30"}
        };
        
        for (int i = 0; i < sampleData.length; i++) {
            Row row = sheet.createRow(i + 1);
            row.createCell(0).setCellValue(Integer.parseInt(sampleData[i][0]));
            row.createCell(1).setCellValue(sampleData[i][1]);
            row.createCell(2).setCellValue(Integer.parseInt(sampleData[i][2]));
            row.createCell(3).setCellValue(Double.parseDouble(sampleData[i][3]));
        }
        
        for (int i = 0; i < 4; i++) {
            sheet.autoSizeColumn(i);
        }
        
        try (FileOutputStream fos = new FileOutputStream(outputPath)) {
            workbook.write(fos);
        }
        workbook.close();
        
        System.out.println("✅ Đã tạo file Excel mẫu: " + outputPath);
    }
    
    public static void printExcelInfo(String filePath) throws IOException {
        FileInputStream fis = null;
        Workbook workbook = null;
        
        try {
            File file = new File(filePath);
            fis = new FileInputStream(file);
            
            if (filePath.endsWith(".xlsx")) {
                workbook = new XSSFWorkbook(fis);
            } else if (filePath.endsWith(".xls")) {
                workbook = new HSSFWorkbook(fis);
            }
            
            Sheet sheet = workbook.getSheetAt(0);
            
            System.out.println("\n📄 THÔNG TIN FILE EXCEL:");
            System.out.println("   File: " + file.getName());
            System.out.println("   Số dòng dữ liệu: " + sheet.getLastRowNum());
            
            Row headerRow = sheet.getRow(0);
            if (headerRow != null) {
                System.out.print("   Cột: ");
                for (Cell cell : headerRow) {
                    System.out.print(cell.getStringCellValue() + " | ");
                }
                System.out.println();
            }
            
        } finally {
            if (workbook != null) workbook.close();
            if (fis != null) fis.close();
        }
    }
}