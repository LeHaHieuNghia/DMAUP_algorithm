package com.dmaup.gui;

import com.dmaup.algorithm.DMAUPAlgorithm;
import com.dmaup.model.*;
import com.dmaup.utils.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.io.File;
import java.util.List;

public class MainFrame extends JFrame {
    
    private JTabbedPane tabbedPane;
    
    // Tab 1
    private JRadioButton rbAutoGenerate;
    private JRadioButton rbFromExcel;
    private JTextField tfNumTransactions;
    private JTextField tfAvgItems;
    private JTextField tfExcelPath;
    private JButton btnBrowse;
    private JTextArea taDataPreview;
    
    // Tab 2
    private JTextField tfMinUtility;
    private JTextField tfDiscountFactor;
    private JButton btnRun;
    private JProgressBar progressBar;
    private JTextArea taLog;
    
    // Tab 3
    private JTable tableResults;
    private DefaultTableModel tableModel;
    private JTextArea taSummary;
    private JButton btnExportCSV;
    private JButton btnExportReport;
    
    private List<Transaction> transactions;
    private DMAUPResult result;
    
    public MainFrame() {
        initComponents();
        setLocationRelativeTo(null);
    }
    
    private void initComponents() {
        setTitle("DMAUP - Discounted Moving Average Utility Pattern Mining");
        setSize(1100, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        mainPanel.add(createHeaderPanel(), BorderLayout.NORTH);
        
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("📁 Nhập Dữ Liệu", createDataInputTab());
        tabbedPane.addTab("⚙️ Cấu Hình & Chạy", createConfigTab());
        tabbedPane.addTab("📊 Kết Quả", createResultsTab());
        
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        mainPanel.add(createFooterPanel(), BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(41, 128, 185));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JLabel titleLabel = new JLabel("DMAUP - High-Utility Pattern Mining");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.WHITE);
        
        JLabel subtitleLabel = new JLabel("Discounted Moving Average Utility Pattern Algorithm");
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(236, 240, 241));
        
        JPanel textPanel = new JPanel(new GridLayout(2, 1, 0, 5));
        textPanel.setOpaque(false);
        textPanel.add(titleLabel);
        textPanel.add(subtitleLabel);
        
        panel.add(textPanel, BorderLayout.WEST);
        
        return panel;
    }
    
    private JPanel createDataInputTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(52, 152, 219), 2),
            "Chọn Nguồn Dữ Liệu",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14),
            new Color(52, 152, 219)
        ));
        
        JPanel radioPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        radioPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        rbAutoGenerate = new JRadioButton("Tạo dữ liệu mẫu tự động");
        rbFromExcel = new JRadioButton("Đọc từ file Excel");
        rbAutoGenerate.setSelected(true);
        
        ButtonGroup bg = new ButtonGroup();
        bg.add(rbAutoGenerate);
        bg.add(rbFromExcel);
        
        rbAutoGenerate.setFont(new Font("Arial", Font.PLAIN, 13));
        rbFromExcel.setFont(new Font("Arial", Font.PLAIN, 13));
        
        radioPanel.add(rbAutoGenerate);
        radioPanel.add(rbFromExcel);
        
        topPanel.add(radioPanel, BorderLayout.NORTH);
        
        JPanel optionsPanel = new JPanel(new CardLayout());
        
        JPanel autoPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0; gbc.gridy = 0;
        autoPanel.add(new JLabel("Số lượng transactions:"), gbc);
        gbc.gridx = 1;
        tfNumTransactions = new JTextField("100", 10);
        autoPanel.add(tfNumTransactions, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        autoPanel.add(new JLabel("Số items trung bình:"), gbc);
        gbc.gridx = 1;
        tfAvgItems = new JTextField("4", 10);
        autoPanel.add(tfAvgItems, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        JButton btnGenerate = new JButton("🔄 Tạo Dữ Liệu");
        btnGenerate.setBackground(new Color(46, 204, 113));
        btnGenerate.setForeground(Color.WHITE);
        btnGenerate.setFocusPainted(false);
        btnGenerate.addActionListener(e -> generateData());
        autoPanel.add(btnGenerate, gbc);
        
        JPanel excelPanel = new JPanel(new GridBagLayout());
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0;
        excelPanel.add(new JLabel("Đường dẫn file Excel:"), gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 1.0;
        tfExcelPath = new JTextField(30);
        excelPanel.add(tfExcelPath, gbc);
        
        gbc.gridx = 1; gbc.gridy = 1; gbc.weightx = 0;
        btnBrowse = new JButton("📂 Chọn File");
        btnBrowse.addActionListener(e -> browseExcelFile());
        excelPanel.add(btnBrowse, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        JButton btnLoadExcel = new JButton("📥 Load Dữ Liệu");
        btnLoadExcel.setBackground(new Color(52, 152, 219));
        btnLoadExcel.setForeground(Color.WHITE);
        btnLoadExcel.setFocusPainted(false);
        btnLoadExcel.addActionListener(e -> loadExcelData());
        excelPanel.add(btnLoadExcel, gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        JButton btnCreateSample = new JButton("📝 Tạo File Mẫu");
        btnCreateSample.addActionListener(e -> createSampleExcel());
        excelPanel.add(btnCreateSample, gbc);
        
        optionsPanel.add(autoPanel, "AUTO");
        optionsPanel.add(excelPanel, "EXCEL");
        
        rbAutoGenerate.addActionListener(e -> {
            CardLayout cl = (CardLayout) optionsPanel.getLayout();
            cl.show(optionsPanel, "AUTO");
        });
        
        rbFromExcel.addActionListener(e -> {
            CardLayout cl = (CardLayout) optionsPanel.getLayout();
            cl.show(optionsPanel, "EXCEL");
        });
        
        topPanel.add(optionsPanel, BorderLayout.CENTER);
        
        JPanel previewPanel = new JPanel(new BorderLayout());
        previewPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(52, 152, 219), 2),
            "Xem Trước Dữ Liệu",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14),
            new Color(52, 152, 219)
        ));
        
        taDataPreview = new JTextArea(10, 50);
        taDataPreview.setEditable(false);
        taDataPreview.setFont(new Font("Consolas", Font.PLAIN, 12));
        JScrollPane scrollPreview = new JScrollPane(taDataPreview);
        previewPanel.add(scrollPreview, BorderLayout.CENTER);
        
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(previewPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private JPanel createConfigTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JPanel configPanel = new JPanel(new GridBagLayout());
        configPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(155, 89, 182), 2),
            "Tham Số Thuật Toán DMAUP",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14),
            new Color(155, 89, 182)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel lblMinUtility = new JLabel("Min Utility Threshold:");
        lblMinUtility.setFont(new Font("Arial", Font.PLAIN, 13));
        configPanel.add(lblMinUtility, gbc);
        
        gbc.gridx = 1;
        tfMinUtility = new JTextField("50", 15);
        tfMinUtility.setFont(new Font("Arial", Font.PLAIN, 13));
        configPanel.add(tfMinUtility, gbc);
        
        gbc.gridx = 2;
        JLabel lblMinUtilityDesc = new JLabel("(Ngưỡng utility tối thiểu)");
        lblMinUtilityDesc.setFont(new Font("Arial", Font.ITALIC, 11));
        lblMinUtilityDesc.setForeground(Color.GRAY);
        configPanel.add(lblMinUtilityDesc, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lblDiscount = new JLabel("Discount Factor (α):");
        lblDiscount.setFont(new Font("Arial", Font.PLAIN, 13));
        configPanel.add(lblDiscount, gbc);
        
        gbc.gridx = 1;
        tfDiscountFactor = new JTextField("0.9", 15);
        tfDiscountFactor.setFont(new Font("Arial", Font.PLAIN, 13));
        configPanel.add(tfDiscountFactor, gbc);
        
        gbc.gridx = 2;
        JLabel lblDiscountDesc = new JLabel("(0 < α ≤ 1, khuyến nghị: 0.8-0.95)");
        lblDiscountDesc.setFont(new Font("Arial", Font.ITALIC, 11));
        lblDiscountDesc.setForeground(Color.GRAY);
        configPanel.add(lblDiscountDesc, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        btnRun = new JButton("🚀 CHẠY THUẬT TOÁN DMAUP");
        btnRun.setFont(new Font("Arial", Font.BOLD, 16));
        btnRun.setBackground(new Color(231, 76, 60));
        btnRun.setForeground(Color.WHITE);
        btnRun.setFocusPainted(false);
        btnRun.setPreferredSize(new Dimension(300, 50));
        btnRun.addActionListener(e -> runDMAUP());
        configPanel.add(btnRun, gbc);
        
        gbc.gridy = 3;
        progressBar = new JProgressBar();
        progressBar.setStringPainted(true);
        progressBar.setVisible(false);
        configPanel.add(progressBar, gbc);
        
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(155, 89, 182), 2),
            "Log Thực Thi",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14),
            new Color(155, 89, 182)
        ));
        
        taLog = new JTextArea(15, 50);
        taLog.setEditable(false);
        taLog.setFont(new Font("Consolas", Font.PLAIN, 12));
        JScrollPane scrollLog = new JScrollPane(taLog);
        logPanel.add(scrollLog, BorderLayout.CENTER);
        
        panel.add(configPanel, BorderLayout.NORTH);
        panel.add(logPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    /**
     * ⭐ CẬP NHẬT: Thêm tooltip và chú thích cho cột AU
     */
    private JPanel createResultsTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        JPanel summaryPanel = new JPanel(new BorderLayout());
        summaryPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(39, 174, 96), 2),
            "Tóm Tắt Kết Quả",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14),
            new Color(39, 174, 96)
        ));
        
        taSummary = new JTextArea(6, 50);
        taSummary.setEditable(false);
        taSummary.setFont(new Font("Consolas", Font.PLAIN, 12));
        taSummary.setBackground(new Color(236, 240, 241));
        JScrollPane scrollSummary = new JScrollPane(taSummary);
        summaryPanel.add(scrollSummary, BorderLayout.CENTER);
        
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(39, 174, 96), 2),
            "High-Utility Patterns (AU = Utility / Size)",  // ⭐ CẬP NHẬT TIÊU ĐỀ
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 14),
            new Color(39, 174, 96)
        ));
        
        // ⭐ CẬP NHẬT: Header cột AU với tooltip
        String[] columns = {"#", "Pattern", "Utility", "Support", "Size", "AU (U/Size)"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        tableResults = new JTable(tableModel);
        tableResults.setFont(new Font("Arial", Font.PLAIN, 12));
        tableResults.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tableResults.getTableHeader().setBackground(new Color(39, 174, 96));
        tableResults.getTableHeader().setForeground(Color.WHITE);
        tableResults.setRowHeight(25);
        
        // ⭐ THÊM: Tooltip cho header
        tableResults.getTableHeader().setToolTipText(
            "<html>" +
            "<b>AU (Average Utility)</b> = Total Utility / Size<br>" +
            "- Size: Số lượng items trong pattern<br>" +
            "- Support: Số lần pattern xuất hiện<br>" +
            "- Utility: Tổng giá trị utility" +
            "</html>"
        );
        
        // Thiết lập độ rộng cột
        tableResults.getColumnModel().getColumn(0).setPreferredWidth(40);   // #
        tableResults.getColumnModel().getColumn(1).setPreferredWidth(180);  // Pattern
        tableResults.getColumnModel().getColumn(2).setPreferredWidth(100);  // Utility
        tableResults.getColumnModel().getColumn(3).setPreferredWidth(80);   // Support
        tableResults.getColumnModel().getColumn(4).setPreferredWidth(60);   // Size
        tableResults.getColumnModel().getColumn(5).setPreferredWidth(120);  // AU
        
        // Căn giữa các cột số
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tableResults.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tableResults.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        tableResults.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        
        // Căn phải các cột số thực
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        tableResults.getColumnModel().getColumn(2).setCellRenderer(rightRenderer);
        tableResults.getColumnModel().getColumn(5).setCellRenderer(rightRenderer);
        
        JScrollPane scrollTable = new JScrollPane(tableResults);
        tablePanel.add(scrollTable, BorderLayout.CENTER);
        
        // ⭐ THÊM: Panel chú thích
        JPanel notePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel noteLabel = new JLabel("💡 Chú thích: AU (Average Utility) = Total Utility / Size (số items trong pattern)");
        noteLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        noteLabel.setForeground(new Color(52, 73, 94));
        notePanel.add(noteLabel);
        tablePanel.add(notePanel, BorderLayout.SOUTH);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        btnExportCSV = new JButton("📄 Xuất CSV");
        btnExportCSV.setFont(new Font("Arial", Font.PLAIN, 13));
        btnExportCSV.setBackground(new Color(52, 152, 219));
        btnExportCSV.setForeground(Color.WHITE);
        btnExportCSV.setFocusPainted(false);
        btnExportCSV.addActionListener(e -> exportCSV());
        
        btnExportReport = new JButton("📋 Xuất Báo Cáo");
        btnExportReport.setFont(new Font("Arial", Font.PLAIN, 13));
        btnExportReport.setBackground(new Color(52, 152, 219));
        btnExportReport.setForeground(Color.WHITE);
        btnExportReport.setFocusPainted(false);
        btnExportReport.addActionListener(e -> exportReport());
        
        buttonPanel.add(btnExportCSV);
        buttonPanel.add(btnExportReport);
        
        panel.add(summaryPanel, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JPanel createFooterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panel.setBackground(new Color(236, 240, 241));
        
        JLabel footerLabel = new JLabel("© 2024 DMAUP Analysis Tool - Apache NetBeans Version");
        footerLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        footerLabel.setForeground(Color.GRAY);
        
        panel.add(footerLabel);
        
        return panel;
    }
    
    // Event handlers (giữ nguyên từ code trước)
    private void generateData() {
        try {
            int numTrans = Integer.parseInt(tfNumTransactions.getText().trim());
            int avgItems = Integer.parseInt(tfAvgItems.getText().trim());
            
            if (numTrans < 1 || numTrans > 10000) {
                showError("Số lượng transactions phải từ 1 đến 10000!");
                return;
            }
            
            if (avgItems < 1 || avgItems > 10) {
                showError("Số items trung bình phải từ 1 đến 10!");
                return;
            }
            
            transactions = DataGenerator.generateTransactions(numTrans, avgItems);
            
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("✅ Đã tạo %d transactions\n", transactions.size()));
            sb.append(String.format("Tổng utility: %.2f\n", 
                transactions.stream().mapToDouble(Transaction::getTransactionUtility).sum()));
            sb.append("\nMẫu 10 transactions đầu tiên:\n");
            sb.append("─".repeat(60)).append("\n");
            
            for (int i = 0; i < Math.min(10, transactions.size()); i++) {
                sb.append(String.format("%d. %s\n", i + 1, transactions.get(i)));
            }
            
            taDataPreview.setText(sb.toString());
            
            showSuccess("Đã tạo dữ liệu thành công!");
            tabbedPane.setSelectedIndex(1);
            
        } catch (NumberFormatException ex) {
            showError("Vui lòng nhập số hợp lệ!");
        }
    }
    
    private void browseExcelFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
            public boolean accept(File f) {
                return f.isDirectory() || f.getName().toLowerCase().endsWith(".xlsx") 
                       || f.getName().toLowerCase().endsWith(".xls");
            }
            public String getDescription() {
                return "Excel Files (*.xlsx, *.xls)";
            }
        });
        
        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            tfExcelPath.setText(fileChooser.getSelectedFile().getAbsolutePath());
        }
    }
    
    private void loadExcelData() {
        String filePath = tfExcelPath.getText().trim();
        
        if (filePath.isEmpty()) {
            showError("Vui lòng chọn file Excel!");
            return;
        }
        
        File file = new File(filePath);
        if (!file.exists()) {
            showError("File không tồn tại: " + filePath);
            return;
        }
        
        try {
            transactions = ExcelReader.readTransactions(filePath);
            
            StringBuilder sb = new StringBuilder();
            sb.append(String.format("✅ Đã load %d transactions từ file\n", transactions.size()));
            sb.append(String.format("File: %s\n", file.getName()));
            sb.append(String.format("Tổng utility: %.2f\n", 
                transactions.stream().mapToDouble(Transaction::getTransactionUtility).sum()));
            sb.append("\nMẫu 10 transactions đầu tiên:\n");
            sb.append("─".repeat(60)).append("\n");
            
            for (int i = 0; i < Math.min(10, transactions.size()); i++) {
                sb.append(String.format("%d. %s\n", i + 1, transactions.get(i)));
            }
            
            taDataPreview.setText(sb.toString());
            
            showSuccess("Đã load dữ liệu thành công!");
            tabbedPane.setSelectedIndex(1);
            
        } catch (Exception ex) {
            showError("Lỗi khi đọc file Excel: " + ex.getMessage());
            ex.printStackTrace();
        }
    }
    
    private void createSampleExcel() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File("sample_transactions.xlsx"));
        
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try {
                String path = fileChooser.getSelectedFile().getAbsolutePath();
                if (!path.endsWith(".xlsx")) {
                    path += ".xlsx";
                }
                
                ExcelReader.createSampleTransactions(path);
                showSuccess("Đã tạo file Excel mẫu tại: " + path);
                
            } catch (Exception ex) {
                showError("Lỗi khi tạo file: " + ex.getMessage());
            }
        }
    }
    
    private void runDMAUP() {
        if (transactions == null || transactions.isEmpty()) {
            showError("Vui lòng load dữ liệu trước!");
            tabbedPane.setSelectedIndex(0);
            return;
        }
        
        try {
            double minUtility = Double.parseDouble(tfMinUtility.getText().trim());
            double discountFactor = Double.parseDouble(tfDiscountFactor.getText().trim());
            
            if (discountFactor <= 0 || discountFactor > 1) {
                showError("Discount factor phải trong khoảng (0, 1]!");
                return;
            }
            
            btnRun.setEnabled(false);
            progressBar.setVisible(true);
            progressBar.setIndeterminate(true);
            taLog.setText("");
            
            SwingWorker<DMAUPResult, String> worker = new SwingWorker<DMAUPResult, String>() {
                @Override
                protected DMAUPResult doInBackground() throws Exception {
                    publish("🔍 Bắt đầu khai thác patterns...\n");
                    
                    DMAUPAlgorithm dmaup = new DMAUPAlgorithm(transactions, minUtility, discountFactor);
                    
                    java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                    java.io.PrintStream ps = new java.io.PrintStream(baos);
                    java.io.PrintStream old = System.out;
                    System.setOut(ps);
                    
                    DMAUPResult result = dmaup.mine();
                    
                    System.out.flush();
                    System.setOut(old);
                    publish(baos.toString());
                    
                    return result;
                }
                
                @Override
                protected void process(List<String> chunks) {
                    for (String msg : chunks) {
                        taLog.append(msg);
                    }
                    taLog.setCaretPosition(taLog.getDocument().getLength());
                }
                
                @Override
                protected void done() {
                    try {
                        result = get();
                        displayResults();
                        showSuccess("Hoàn thành! Tìm thấy " + result.getPatternCount() + " patterns.");
                        tabbedPane.setSelectedIndex(2);
                    } catch (Exception ex) {
                        showError("Lỗi khi chạy thuật toán: " + ex.getMessage());
                        ex.printStackTrace();
                    } finally {
                        btnRun.setEnabled(true);
                        progressBar.setVisible(false);
                    }
                }
            };
            
            worker.execute();
            
        } catch (NumberFormatException ex) {
            showError("Vui lòng nhập số hợp lệ!");
        }
    }
    
    /**
     * ⭐ Hiển thị kết quả với công thức AU = Utility / Size
     */
    private void displayResults() {
        if (result == null) return;
        
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("📊 Tổng số transactions: %d\n", result.getTotalTransactions()));
        sb.append(String.format("💰 Tổng utility: %.2f\n", result.getTotalUtility()));
        sb.append(String.format("📈 Min utility threshold: %.2f\n", result.getMinUtilityThreshold()));
        sb.append(String.format("🔻 Discount factor: %.2f\n", result.getDiscountFactor()));
        sb.append(String.format("✅ Số patterns tìm được: %d\n", result.getPatternCount()));
        sb.append(String.format("⏱️ Thời gian thực thi: %d ms", result.getExecutionTimeMs()));
        
        taSummary.setText(sb.toString());
        
        tableModel.setRowCount(0);
        int rank = 1;
        for (Pattern pattern : result.getHighUtilityPatterns()) {
            tableModel.addRow(new Object[]{
                rank++,
                pattern.getPatternString(),
                String.format("%.2f", pattern.getUtility()),
                pattern.getSupport(),
                pattern.getSize(),
                String.format("%.2f", pattern.getAverageUtility())  // AU = Utility / Size
            });
        }
    }
    
    private void exportCSV() {
        if (result == null) {
            showError("Chưa có kết quả để xuất!");
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File("dmaup_results.csv"));
        
        int choice = fileChooser.showSaveDialog(this);
        if (choice == JFileChooser.APPROVE_OPTION) {
            try {
                String path = fileChooser.getSelectedFile().getAbsolutePath();
                if (!path.endsWith(".csv")) {
                    path += ".csv";
                }
                
                ResultExporter.exportToCSV(result, path);
                showSuccess("Đã xuất CSV thành công!");
                
            } catch (Exception ex) {
                showError("Lỗi khi xuất CSV: " + ex.getMessage());
            }
        }
    }
    
    private void exportReport() {
        if (result == null) {
            showError("Chưa có kết quả để xuất!");
            return;
        }
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new File("dmaup_report.txt"));
        
        int choice = fileChooser.showSaveDialog(this);
        if (choice == JFileChooser.APPROVE_OPTION) {
            try {
                String path = fileChooser.getSelectedFile().getAbsolutePath();
                if (!path.endsWith(".txt")) {
                    path += ".txt";
                }
                
                ResultExporter.exportDetailedReport(result, path);
                showSuccess("Đã xuất báo cáo thành công!");
                
            } catch (Exception ex) {
                showError("Lỗi khi xuất báo cáo: " + ex.getMessage());
            }
        }
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }
    
    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Thành công", JOptionPane.INFORMATION_MESSAGE);
    }
    
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}