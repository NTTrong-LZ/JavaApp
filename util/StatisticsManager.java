package util;

import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.application.Platform;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.io.*;
import java.sql.*;
import controller.loginController;
import model.Expense;

public class StatisticsManager {
    
    public static class ExpenseCategory {
        public String name;
        public double amount;
        public double percentage;
        public String color;
        
        public ExpenseCategory(String name, double amount, double percentage, String color) {
            this.name = name;
            this.amount = amount;
            this.percentage = percentage;
            this.color = color;
        }
    }
    
    public static class MonthlyTrend {
        public String month;
        public double income;
        public double expense;
        public double saving;
        
        public MonthlyTrend(String month, double income, double expense) {
            this.month = month;
            this.income = income;
            this.expense = expense;
            this.saving = income - expense;
        }
    }
    
    public static class StatisticsSummary {
        public double totalIncome;
        public double totalExpense;
        public double totalSaving;
        public double savingRate;
        public double incomeChange;
        public double expenseChange;
        public double savingChange;
        public double rateChange;
        
        public List<ExpenseCategory> categories;
        public List<MonthlyTrend> trends;
        public List<Insight> insights;
        
        public StatisticsSummary() {
            this.categories = new ArrayList<>();
            this.trends = new ArrayList<>();
            this.insights = new ArrayList<>();
        }
    }
    
    // Calculate comprehensive statistics
    public static StatisticsSummary calculateStatistics(String timePeriod) {
        StatisticsSummary summary = new StatisticsSummary();
        
        try {
            // Calculate basic metrics
            calculateBasicMetrics(summary, timePeriod);
            
            // Calculate expense categories
            calculateExpenseCategories(summary, timePeriod);
            
            // Calculate monthly trends
            calculateMonthlyTrends(summary);
            
            // Generate insights
            generateInsights(summary);
            
        } catch (Exception e) {
            System.err.println("Error calculating statistics: " + e.getMessage());
            e.printStackTrace();
        }
        
        return summary;
    }
    
    private static void calculateBasicMetrics(StatisticsSummary summary, String timePeriod) {
        System.out.println("=== CALCULATING BASIC METRICS FOR: " + timePeriod + " ===");
        
        String username = loginController.loggedInUsername;
        if (username == null || username.trim().isEmpty()) {
            System.err.println("No logged in user for statistics calculation");
            setFallbackMetrics(summary);
            return;
        }
        
        try {
            // Get date range for the selected period
            DateRange dateRange = getDateRangeForPeriod(timePeriod);
            System.out.println("Date range: " + dateRange.startDate + " to " + dateRange.endDate);
            
            // Calculate current period metrics
            summary.totalIncome = calculateTotalIncome(username, dateRange);
            summary.totalExpense = calculateTotalExpense(username, dateRange);
            
            System.out.println("Current period - Income: " + summary.totalIncome + ", Expense: " + summary.totalExpense);
            
            // Calculate previous period for comparison
            DateRange previousDateRange = getPreviousDateRange(timePeriod);
            double previousIncome = calculateTotalIncome(username, previousDateRange);
            double previousExpense = calculateTotalExpense(username, previousDateRange);
            
            System.out.println("Previous period - Income: " + previousIncome + ", Expense: " + previousExpense);
            
            // Calculate percentage changes
            summary.incomeChange = calculatePercentageChange(previousIncome, summary.totalIncome);
            summary.expenseChange = calculatePercentageChange(previousExpense, summary.totalExpense);
            
            // Calculate derived metrics
            summary.totalSaving = summary.totalIncome - summary.totalExpense;
            summary.savingRate = summary.totalIncome > 0 ? (summary.totalSaving / summary.totalIncome) * 100 : 0;
            
            double previousSaving = previousIncome - previousExpense;
            summary.savingChange = calculatePercentageChange(previousSaving, summary.totalSaving);
            summary.rateChange = summary.savingChange * 0.7; // Weighted calculation
            
            System.out.println("Calculated metrics - Saving: " + summary.totalSaving + ", Rate: " + summary.savingRate + "%");
            
        } catch (Exception e) {
            System.err.println("Error calculating basic metrics: " + e.getMessage());
            e.printStackTrace();
            setFallbackMetrics(summary);
        }
    }
    
    private static void setFallbackMetrics(StatisticsSummary summary) {
        summary.totalIncome = 0;
        summary.totalExpense = 0;
        summary.totalSaving = 0;
        summary.savingRate = 0;
        summary.incomeChange = 0;
        summary.expenseChange = 0;
        summary.savingChange = 0;
        summary.rateChange = 0;
    }
    
    private static class DateRange {
        LocalDate startDate;
        LocalDate endDate;
        
        DateRange(LocalDate startDate, LocalDate endDate) {
            this.startDate = startDate;
            this.endDate = endDate;
        }
    }
    
    private static DateRange getDateRangeForPeriod(String timePeriod) {
        LocalDate now = LocalDate.now();
        
        switch (timePeriod) {
            case "Tháng này":
                return new DateRange(
                    now.with(TemporalAdjusters.firstDayOfMonth()),
                    now.with(TemporalAdjusters.lastDayOfMonth())
                );
            case "3 tháng":
                return new DateRange(
                    now.minusMonths(2).with(TemporalAdjusters.firstDayOfMonth()),
                    now.with(TemporalAdjusters.lastDayOfMonth())
                );
            case "6 tháng":
                return new DateRange(
                    now.minusMonths(5).with(TemporalAdjusters.firstDayOfMonth()),
                    now.with(TemporalAdjusters.lastDayOfMonth())
                );
            case "Năm nay":
                return new DateRange(
                    now.with(TemporalAdjusters.firstDayOfYear()),
                    now.with(TemporalAdjusters.lastDayOfYear())
                );
            default:
                return new DateRange(
                    now.with(TemporalAdjusters.firstDayOfMonth()),
                    now.with(TemporalAdjusters.lastDayOfMonth())
                );
        }
    }
    
    private static DateRange getPreviousDateRange(String timePeriod) {
        LocalDate now = LocalDate.now();
        
        switch (timePeriod) {
            case "Tháng này":
                LocalDate lastMonth = now.minusMonths(1);
                return new DateRange(
                    lastMonth.with(TemporalAdjusters.firstDayOfMonth()),
                    lastMonth.with(TemporalAdjusters.lastDayOfMonth())
                );
            case "3 tháng":
                return new DateRange(
                    now.minusMonths(5).with(TemporalAdjusters.firstDayOfMonth()),
                    now.minusMonths(3).with(TemporalAdjusters.lastDayOfMonth())
                );
            case "6 tháng":
                return new DateRange(
                    now.minusMonths(11).with(TemporalAdjusters.firstDayOfMonth()),
                    now.minusMonths(6).with(TemporalAdjusters.lastDayOfMonth())
                );
            case "Năm nay":
                LocalDate lastYear = now.minusYears(1);
                return new DateRange(
                    lastYear.with(TemporalAdjusters.firstDayOfYear()),
                    lastYear.with(TemporalAdjusters.lastDayOfYear())
                );
            default:
                LocalDate previousMonth = now.minusMonths(1);
                return new DateRange(
                    previousMonth.with(TemporalAdjusters.firstDayOfMonth()),
                    previousMonth.with(TemporalAdjusters.lastDayOfMonth())
                );
        }
    }
    
    private static double calculateTotalIncome(String username, DateRange dateRange) {
        double totalIncome = 0;
        
        // Lấy thu nhập chính của người dùng
        UserAccountDAO.UserProfileData profile = UserAccountDAO.getUserProfile(username);
        if (profile != null && profile.monthlyIncome > 0) {
            // Chỉ tính thu nhập chính cho tháng hiện tại hoặc các tháng trong tương lai của báo cáo
            if (!dateRange.endDate.isBefore(LocalDate.now().withDayOfMonth(1))) {
                totalIncome += profile.monthlyIncome;
            }
        }

        // Lấy các khoản thu nhập phụ trong khoảng thời gian
        LocalDateTime start = dateRange.startDate.atStartOfDay();
        LocalDateTime end = dateRange.endDate.atTime(23, 59, 59);
        List<model.Income> incomes = IncomeDAO.getIncomesByUsernameAndDateRange(username, start, end);
        
        for (model.Income income : incomes) {
            totalIncome += income.getAmount();
        }
        
        return totalIncome;
    }

    
    private static double calculateTotalExpense(String username, DateRange dateRange) {
        double totalExpense = 0;
        LocalDateTime start = dateRange.startDate.atStartOfDay();
        LocalDateTime end = dateRange.endDate.atTime(23, 59, 59);
        
        // Use correct method with username
        List<Expense> expenses = ExpenseDAO.getExpensesByDateRange(username, start, end);
        
        for (Expense expense : expenses) {
            totalExpense += expense.getAmount();
        }
        
        return totalExpense;
    }
    
    private static double calculatePercentageChange(double previousValue, double currentValue) {
        if (previousValue == 0) {
            return currentValue > 0 ? 100 : 0;
        }
        return ((currentValue - previousValue) / previousValue) * 100;
    }
    
    private static void calculateExpenseCategories(StatisticsSummary summary, String timePeriod) {
        System.out.println("=== CALCULATING EXPENSE CATEGORIES ===");
        
        String username = loginController.loggedInUsername;
        if (username == null || username.trim().isEmpty()) {
            System.err.println("No logged in user for category calculation");
            return;
        }
        
        try {
            DateRange dateRange = getDateRangeForPeriod(timePeriod);
            
            // Get actual expense categories from database
            Map<String, Double> categoryExpenses = calculateRealExpenseCategories(dateRange);
            double totalExpense = summary.totalExpense;
            
            // Color palette for categories
            String[] colors = {"#ef4444", "#3b82f6", "#8b5cf6", "#f59e0b", "#10b981", "#f97316", "#6366f1", "#64748b"};
            int colorIndex = 0;
            
            if (totalExpense > 0) {
                // Sort categories by amount (highest first)
                List<Map.Entry<String, Double>> sortedCategories = new ArrayList<>(categoryExpenses.entrySet());
                sortedCategories.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
                
                for (Map.Entry<String, Double> entry : sortedCategories) {
                    String categoryName = entry.getKey();
                    double amount = entry.getValue();
                    double percentage = (amount / totalExpense) * 100;
                    String color = colors[colorIndex % colors.length];
                    
                    summary.categories.add(new ExpenseCategory(categoryName, amount, percentage, color));
                    colorIndex++;
                    
                    System.out.println("Category: " + categoryName + " - " + amount + " (" + String.format("%.1f", percentage) + "%)");
                }
            }
            
            // If no categories found, add a default message
            if (summary.categories.isEmpty()) {
                summary.categories.add(new ExpenseCategory("Chưa có dữ liệu", 0, 0, "#64748b"));
                System.out.println("No expense categories found for the selected period");
            }
            
        } catch (Exception e) {
            System.err.println("Error calculating expense categories: " + e.getMessage());
            e.printStackTrace();
            // Add fallback category
            summary.categories.add(new ExpenseCategory("Lỗi dữ liệu", 0, 0, "#ef4444"));
        }
    }
    
    private static Map<String, Double> calculateRealExpenseCategories(DateRange dateRange) {
        Map<String, Double> categoryExpenses = new HashMap<>();
        String username = loginController.loggedInUsername;
        
        if (username == null) {
            return categoryExpenses;
        }
        
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = """
                SELECT c.name as category_name, SUM(e.amount) as total_amount
                FROM expenses e
                JOIN categories c ON e.category_id = c.id
                WHERE e.username = ? AND c.username = ?
                GROUP BY c.id, c.name
                ORDER BY total_amount DESC
            """;
            
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            pstmt.setString(2, username);
            
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String categoryName = rs.getString("category_name");
                double totalAmount = rs.getDouble("total_amount");
                categoryExpenses.put(categoryName, totalAmount);
                System.out.println("Category expense: " + categoryName + " = " + totalAmount);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting real expense categories: " + e.getMessage());
            e.printStackTrace();
        }
        
        return categoryExpenses;
    }
    
    private static void calculateMonthlyTrends(StatisticsSummary summary) {
        System.out.println("=== CALCULATING MONTHLY TRENDS (FIXED LOGIC) ===");
        
        String username = loginController.loggedInUsername;
        if (username == null || username.trim().isEmpty()) {
            System.err.println("No logged in user for trends calculation");
            return;
        }
        
        summary.trends.clear(); // Xóa trend cũ
        
        try {
            LocalDate now = LocalDate.now();
            
            // Tính toán cho 6 tháng gần nhất
            for (int i = 0; i < 6; i++) {
                LocalDate monthDate = now.minusMonths(i);
                DateRange monthRange = new DateRange(
                    monthDate.with(TemporalAdjusters.firstDayOfMonth()),
                    monthDate.with(TemporalAdjusters.lastDayOfMonth())
                );
                
                // Các hàm này giờ đã được sửa để tính theo tháng chính xác
                double monthlyIncome = calculateTotalIncome(username, monthRange);
                double monthlyExpense = calculateTotalExpense(username, monthRange);
                
                String monthLabel = "Tháng " + monthDate.getMonthValue() + "/" + monthDate.getYear();
                
                MonthlyTrend trend = new MonthlyTrend(monthLabel, monthlyIncome, monthlyExpense);
                summary.trends.add(trend);
                
                System.out.println(monthLabel + " - Income: " + monthlyIncome + ", Expense: " + monthlyExpense + ", Saving: " + trend.saving);
            }
            
            // Đảo ngược danh sách để hiển thị từ cũ nhất đến mới nhất
            Collections.reverse(summary.trends);
            
        } catch (Exception e) {
            System.err.println("Error calculating monthly trends: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void generateInsights(StatisticsSummary summary) {
        summary.insights = new ArrayList<>(); // Khởi tạo danh sách mới
        System.out.println("=== GENERATING INTELLIGENT INSIGHTS ===");

        try {
            // 1. Phân tích sức khỏe tài chính tổng quan
            if (summary.totalIncome > 0) {
                if (summary.totalSaving < 0) {
                    summary.insights.add(new Insight(Insight.InsightType.DANGER,
                        "Báo động! Bạn đã chi tiêu nhiều hơn thu nhập " + formatCurrency(Math.abs(summary.totalSaving)) + ".", "EXCLAMATION_TRIANGLE"));
                } else if (summary.savingRate >= 30) {
                    summary.insights.add(new Insight(Insight.InsightType.POSITIVE,
                        "Tuyệt vời! Tỷ lệ tiết kiệm của bạn là " + String.format("%.1f%%", summary.savingRate) + ", một con số rất tốt.", "THUMBS_UP"));
                } else if (summary.savingRate >= 15) {
                    summary.insights.add(new Insight(Insight.InsightType.POSITIVE,
                        "Bạn đang làm tốt với tỷ lệ tiết kiệm là " + String.format("%.1f%%", summary.savingRate) + ".", "CHECK_CIRCLE"));
                } else {
                    summary.insights.add(new Insight(Insight.InsightType.WARNING,
                        "Tỷ lệ tiết kiệm " + String.format("%.1f%%", summary.savingRate) + " là khá thấp. Hãy cố gắng tăng con số này.", "INFO_CIRCLE"));
                }
            }

            // 2. Phân tích danh mục chi tiêu lớn nhất
            if (!summary.categories.isEmpty() && summary.categories.get(0).amount > 0) {
                ExpenseCategory topCategory = summary.categories.get(0);
                if (topCategory.percentage > 40) {
                    summary.insights.add(new Insight(Insight.InsightType.WARNING,
                        "Khoản chi cho '" + topCategory.name + "' đang chiếm tới " + String.format("%.1f%%", topCategory.percentage) + " tổng chi tiêu.", "PIE_CHART"));
                }
            }
            
            // 3. Phân tích xu hướng tiết kiệm (dựa trên 3 tháng gần nhất)
            if (summary.trends.size() >= 3) {
                MonthlyTrend currentMonth = summary.trends.get(summary.trends.size() - 1);
                MonthlyTrend prevMonth = summary.trends.get(summary.trends.size() - 2);
                MonthlyTrend olderMonth = summary.trends.get(summary.trends.size() - 3);
                if (currentMonth.saving > prevMonth.saving && prevMonth.saving > olderMonth.saving) {
                    summary.insights.add(new Insight(Insight.InsightType.POSITIVE,
                        "Xu hướng tiết kiệm rất tích cực, tăng đều trong 3 tháng qua.", "LINE_CHART"));
                } else if (currentMonth.saving < prevMonth.saving && prevMonth.saving < olderMonth.saving) {
                    summary.insights.add(new Insight(Insight.InsightType.DANGER,
                        "Tiết kiệm đang giảm dần trong 3 tháng qua, cần xem xét lại.", "ARROW_DOWN"));
                }
            }

            // 4. Đưa ra gợi ý hành động
            if (summary.totalIncome > 0 && summary.savingRate < 20) {
                double neededSavings = summary.totalIncome * 0.20; // Mục tiêu tiết kiệm 20%
                double mustReduce = summary.totalExpense - (summary.totalIncome - neededSavings);
                if(mustReduce > 0) {
                    summary.insights.add(new Insight(Insight.InsightType.SUGGESTION,
                        "Gợi ý: Để đạt mục tiêu tiết kiệm 20%, bạn cần cắt giảm khoảng " + formatCurrency(mustReduce) + " chi tiêu.", "LIGHTBULB_ALT"));
                }
            }
            
            // Nếu không có nhận xét nào, thêm một thông báo mặc định
            if (summary.insights.isEmpty()) {
                summary.insights.add(new Insight(Insight.InsightType.SUGGESTION, "Hãy tiếp tục theo dõi chi tiêu để có những phân tích sâu sắc hơn.", "COMMENTS"));
            }

        } catch (Exception e) {
            System.err.println("Error generating insights: " + e.getMessage());
            summary.insights.add(new Insight(Insight.InsightType.DANGER, "Lỗi khi phân tích dữ liệu.", "EXCLAMATION_TRIANGLE"));
        }
    }
    
    // Format currency - Full display with smart scaling
    public static String formatCurrency(double amount) {
        return String.format("%,.0f VNĐ", amount);
    }
    
    // Format full currency
    public static String formatFullCurrency(double amount) {
        return String.format("%,.0f VNĐ", amount);
    }
    
    // Format percentage change
    public static String formatPercentageChange(double change) {
        String sign = change >= 0 ? "+" : "";
        return sign + String.format("%.1f%%", change);
    }
    
    // Export statistics report
    public static void exportReport(StatisticsSummary summary, Node parentNode) {
        Platform.runLater(() -> {
            try {
                FileChooser fileChooser = new FileChooser();
                fileChooser.setTitle("Xuất Báo Cáo Thống Kê");
                fileChooser.setInitialFileName("bao_cao_thong_ke_" + 
                    LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy_MM_dd")) + ".txt");
                
                FileChooser.ExtensionFilter txtFilter = 
                    new FileChooser.ExtensionFilter("Text Files", "*.txt");
                fileChooser.getExtensionFilters().add(txtFilter);
                
                Stage stage = (Stage) parentNode.getScene().getWindow();
                File file = fileChooser.showSaveDialog(stage);
                
                if (file != null) {
                    writeReportToFile(summary, file);
                    ModernAlert.showAlert(ModernAlert.AlertType.SUCCESS, 
                        "Xuất báo cáo thành công!", 
                        "Báo cáo đã được lưu tại: " + file.getAbsolutePath());
                }
            } catch (Exception e) {
                ModernAlert.showAlert(ModernAlert.AlertType.ERROR, 
                    "Lỗi xuất báo cáo!", 
                    "Không thể xuất báo cáo: " + e.getMessage());
            }
        });
    }
    
    private static void writeReportToFile(StatisticsSummary summary, File file) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file, 
                java.nio.charset.StandardCharsets.UTF_8))) {
            
            writer.write("BÁO CÁO THỐNG KÊ CHI TIÊU CÁ NHÂN\n");
            writer.write("=====================================\n\n");
            
            writer.write("Ngày tạo: " + LocalDate.now().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "\n\n");
            
            // Financial Summary
            writer.write("TỔNG QUAN TÀI CHÍNH:\n");
            writer.write("- Tổng thu nhập: " + formatFullCurrency(summary.totalIncome) + "\n");
            writer.write("- Tổng chi tiêu: " + formatFullCurrency(summary.totalExpense) + "\n");
            writer.write("- Tổng tiết kiệm: " + formatFullCurrency(summary.totalSaving) + "\n");
            writer.write("- Tỷ lệ tiết kiệm: " + String.format("%.1f%%", summary.savingRate) + "\n\n");
            
            // Category Breakdown
            writer.write("PHÂN TÍCH THEO DANH MỤC:\n");
            for (ExpenseCategory category : summary.categories) {
                writer.write("- " + category.name + ": " + 
                    formatFullCurrency(category.amount) + 
                    " (" + String.format("%.0f%%", category.percentage) + ")\n");
            }
            writer.write("\n");
            
            // Monthly Trends
            writer.write("XU HƯỚNG THEO THÁNG:\n");
            for (MonthlyTrend trend : summary.trends) {
                writer.write("- " + trend.month + ":\n");
                writer.write("  Thu nhập: " + formatFullCurrency(trend.income) + "\n");
                writer.write("  Chi tiêu: " + formatFullCurrency(trend.expense) + "\n");
                writer.write("  Tiết kiệm: " + formatFullCurrency(trend.saving) + "\n\n");
            }
            
            // Insights
            writer.write("NHẬN XÉT & GỢI Ý:\n");
            for (Insight insight : summary.insights) {
                writer.write("- " + insight.text + "\n");
            }
        }
    }
    
    // Get time period options
    public static List<String> getTimePeriodOptions() {
        return Arrays.asList("Tháng này", "3 tháng", "6 tháng", "Năm nay");
    }
    
    // ===============================================
    // FUTURE DATABASE INTEGRATION METHODS
    // ===============================================
    
    /**
     * TODO: Implement when expense management is completed
     * This method will automatically fetch real expense data from database
     */
    private static double calculateRealTotalExpense(String timePeriod) {
        // Database query implementation will go here
        // SELECT SUM(amount) FROM expenses WHERE date BETWEEN ? AND ?
        return 0.0; // Placeholder
    }
    
    /**
     * TODO: Implement when income management is completed  
     * This method will automatically fetch real income data from database
     */
    private static double calculateRealTotalIncome(String timePeriod) {
        // Database query implementation will go here
        // SELECT SUM(amount) FROM income WHERE date BETWEEN ? AND ?
        return 0.0; // Placeholder
    }
    
    /**
     * TODO: Implement when category management is completed
     * This method will automatically calculate real category breakdown
     */
    private static List<ExpenseCategory> calculateRealExpenseCategories(String timePeriod) {
        // Database query implementation will go here
        // SELECT category, SUM(amount) FROM expenses WHERE date BETWEEN ? AND ? GROUP BY category
        return new ArrayList<>(); // Placeholder
    }
    
    /**
     * TODO: Implement when full data tracking is completed
     * This method will automatically calculate monthly trends from real data
     */
    private static List<MonthlyTrend> calculateRealMonthlyTrends(String timePeriod) {
        // Database query implementation will go here
        // Complex queries to get monthly income/expense trends
        return new ArrayList<>(); // Placeholder
    }
    
    /**
     * TODO: Implement AI-powered insights
     * This method will generate smart insights based on spending patterns
     */
    private static List<String> generateSmartInsights(StatisticsSummary summary) {
        // Advanced analytics implementation will go here
        // Pattern recognition, spending anomalies, saving opportunities
        return new ArrayList<>(); // Placeholder
    }
    
    /**
     * Method to refresh statistics when other modules update data
     * Call this whenever expense/income data changes
     */
    public static void refreshStatisticsData() {
        System.out.println("=== REFRESHING STATISTICS DATA ===");
        Platform.runLater(() -> {
            try {
                // Notify statistics page to refresh
                // This can be called from mainController to update the UI
                System.out.println("Statistics data refresh requested");
            } catch (Exception e) {
                System.err.println("Error refreshing statistics: " + e.getMessage());
            }
        });
    }
    
    /**
     * Get current user statistics summary for a specific time period
     */
    public static StatisticsSummary getCurrentUserStatistics(String timePeriod) {
        System.out.println("=== GETTING CURRENT USER STATISTICS ===");
        
        if (loginController.loggedInUsername == null) {
            System.err.println("No user logged in for statistics");
            StatisticsSummary emptySummary = new StatisticsSummary();
            emptySummary.insights.add(new Insight(Insight.InsightType.DANGER, "❌ Cần đăng nhập để xem thống kê", "EXCLAMATION_TRIANGLE"));
            return emptySummary;
        }
        
        return calculateStatistics(timePeriod);
    }
    
    /**
     * Check if user has any financial data
     */
    public static boolean hasUserData(String username) {
        if (username == null || username.trim().isEmpty()) {
            return false;
        }
        
        try (Connection conn = DatabaseUtil.getConnection()) {
            // Check if user has any expenses
            String expensesSql = "SELECT COUNT(*) as count FROM expenses";
            PreparedStatement expensesStmt = conn.prepareStatement(expensesSql);
            ResultSet expensesRs = expensesStmt.executeQuery();
            
            if (expensesRs.next() && expensesRs.getInt("count") > 0) {
                return true;
            }
            
            // Check if user has any income records
            String incomeSql = "SELECT COUNT(*) as count FROM income WHERE username = ?";
            PreparedStatement incomeStmt = conn.prepareStatement(incomeSql);
            incomeStmt.setString(1, username);
            ResultSet incomeRs = incomeStmt.executeQuery();
            
            if (incomeRs.next() && incomeRs.getInt("count") > 0) {
                return true;
            }
            
            // Check if user has monthly income set
            UserAccountDAO.UserProfileData profile = UserAccountDAO.getUserProfile(username);
            if (profile != null && profile.monthlyIncome > 0) {
                return true;
            }
            
            // Check if user has any categories
            String categorySql = "SELECT COUNT(*) as count FROM categories";
            PreparedStatement categoryStmt = conn.prepareStatement(categorySql);
            ResultSet categoryRs = categoryStmt.executeQuery();
            
            if (categoryRs.next() && categoryRs.getInt("count") > 0) {
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error checking user data: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Get consistent financial summary that matches other panes
     * This ensures all panes use the same calculation logic
     */
    public static FinancialSummary getConsistentFinancialSummary(String username) {
        FinancialSummary summary = new FinancialSummary();
        
        if (username == null || username.trim().isEmpty()) {
            return summary;
        }
        
        try {
            // Get main monthly income (same as homePane and incomePane)
            UserAccountDAO.UserProfileData profileData = UserAccountDAO.getUserProfile(username);
            if (profileData != null) {
                summary.monthlyIncome = profileData.monthlyIncome;
            }
            
            // Get additional income (raw amount - same as homePane after fix)
            summary.additionalIncome = IncomeDAO.getTotalAdditionalIncomeRaw(username);
            
            // Calculate total income (same as homePane)
            summary.totalIncome = summary.monthlyIncome + summary.additionalIncome;
            
            // Calculate total expenses (same as homePane)
            summary.totalExpenses = calculateTotalExpensesConsistent();
            
            // Calculate remaining (same as homePane)
            summary.remainingAmount = summary.totalIncome - summary.totalExpenses;
            
            // Calculate saving rate
            summary.savingRate = summary.totalIncome > 0 ? 
                (summary.remainingAmount / summary.totalIncome) * 100 : 0;
                
        } catch (Exception e) {
            System.err.println("Error getting consistent financial summary: " + e.getMessage());
        }
        
        return summary;
    }
    
    /**
     * Calculate total expenses using same logic as mainController
     */
    private static double calculateTotalExpensesConsistent() {
        String username = loginController.loggedInUsername;
        if (username == null) {
            return 0.0;
        }
        
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT SUM(amount) as total FROM expenses WHERE username = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble("total");
            }
            
        } catch (SQLException e) {
            System.err.println("Error calculating consistent total expenses: " + e.getMessage());
        }
        
        return 0.0;
    }
    
    /**
     * Financial summary data class
     */
    public static class FinancialSummary {
        public double monthlyIncome = 0.0;
        public double additionalIncome = 0.0;
        public double totalIncome = 0.0;
        public double totalExpenses = 0.0;
        public double remainingAmount = 0.0;
        public double savingRate = 0.0;
        
        @Override
        public String toString() {
            return String.format("FinancialSummary{income=%.0f, expenses=%.0f, remaining=%.0f, rate=%.1f%%}", 
                totalIncome, totalExpenses, remainingAmount, savingRate);
        }
    }
    
    /**
     * Validate data consistency across all panes
     */
    public static boolean validateDataConsistency(String username) {
        try {
            System.out.println("=== VALIDATING DATA CONSISTENCY ===");
            
            // Get current period statistics
            StatisticsSummary currentStats = calculateStatistics("Tháng này");
            
            // Get financial summary from same logic as homePane
            FinancialSummary homePaneData = getConsistentFinancialSummary(username);
            
            // Compare values (allow small differences due to rounding)
            double incomeDiff = Math.abs(currentStats.totalIncome - homePaneData.totalIncome);
            double expenseDiff = Math.abs(currentStats.totalExpense - homePaneData.totalExpenses);
            
            boolean consistent = incomeDiff < 0.01 && expenseDiff < 0.01;
            
            System.out.println("Statistics: Income=" + currentStats.totalIncome + ", Expense=" + currentStats.totalExpense);
            System.out.println("HomePane:   Income=" + homePaneData.totalIncome + ", Expense=" + homePaneData.totalExpenses);
            System.out.println("Consistent: " + consistent);
            
            return consistent;
            
        } catch (Exception e) {
            System.err.println("Error validating data consistency: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Comprehensive test for statistics database integration
     */
    public static void testStatisticsIntegration() {
        try {
            System.out.println("=== STATISTICS INTEGRATION TEST ===");
            
            String testUser = loginController.loggedInUsername;
            if (testUser == null) {
                System.err.println("No logged in user for testing");
                return;
            }
            
            // Test 1: Data availability
            boolean hasData = hasUserData(testUser);
            System.out.println("1. User has data: " + hasData);
            
            // Test 2: Consistent calculations
            FinancialSummary financialSummary = getConsistentFinancialSummary(testUser);
            System.out.println("2. Consistent summary: " + financialSummary);
            
            // Test 3: Statistics calculation
            StatisticsSummary stats = calculateStatistics("Tháng này");
            System.out.println("3. Current month stats:");
            System.out.println("   - Income: " + formatCurrency(stats.totalIncome));
            System.out.println("   - Expense: " + formatCurrency(stats.totalExpense));
            System.out.println("   - Saving: " + formatCurrency(stats.totalSaving));
            System.out.println("   - Rate: " + String.format("%.1f%%", stats.savingRate));
            
            // Test 4: Category breakdown
            System.out.println("4. Categories (" + stats.categories.size() + "):");
            for (ExpenseCategory cat : stats.categories) {
                System.out.println("   - " + cat.name + ": " + 
                    String.format("%.1f%% (", cat.percentage) + formatCurrency(cat.amount) + ")");
            }
            
            // Test 5: Monthly trends
            System.out.println("5. Monthly trends (" + stats.trends.size() + "):");
            for (MonthlyTrend trend : stats.trends) {
                System.out.println("   - " + trend.month + ": " + 
                    formatCurrency(trend.income) + " | " + 
                    formatCurrency(trend.expense) + " | " + 
                    formatCurrency(trend.saving));
            }
            
            // Test 6: Insights
            System.out.println("6. Insights (" + stats.insights.size() + "):");
            for (Insight insight : stats.insights) {
                System.out.println("   - " + insight.text);
            }
            
            // Test 7: Data consistency validation
            boolean isConsistent = validateDataConsistency(testUser);
            System.out.println("7. Data consistency: " + (isConsistent ? "✓ PASS" : "✗ FAIL"));
            
            System.out.println("=== TEST COMPLETED ===");
            
        } catch (Exception e) {
            System.err.println("Error in statistics integration test: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Get statistics using same logic as mainController for consistency
     * This ensures statistics pane shows exact same data as home pane
     */
    public static StatisticsSummary getConsistentStatistics(String username) {
        StatisticsSummary summary = new StatisticsSummary();
        
        if (username == null || username.trim().isEmpty()) {
            System.err.println("No username provided for consistent statistics");
            return summary;
        }
        
        try {
            System.out.println("=== CALCULATING CONSISTENT STATISTICS ===");
            
            // Calculate income using same logic as mainController.loadFinancialSummary()
            UserAccountDAO.UserProfileData profileData = UserAccountDAO.getUserProfile(username);
            final double monthlyIncome;
            if (profileData != null) {
                monthlyIncome = profileData.monthlyIncome;
                System.out.println("Monthly income from profile: " + monthlyIncome);
            } else {
                monthlyIncome = 0;
            }
            
            // Get additional income (raw amount) - same as mainController after fix
            double additionalIncome = IncomeDAO.getTotalAdditionalIncomeRaw(username);
            System.out.println("Additional income (raw total): " + additionalIncome);
            
            // Calculate total income (main + additional) - same as mainController
            summary.totalIncome = monthlyIncome + additionalIncome;
            System.out.println("Total income calculated: " + summary.totalIncome);
            
            // Calculate total expenses using same logic as mainController.calculateTotalExpenses()
            List<Expense> allExpenses = ExpenseDAO.getAllExpenses(username);
            summary.totalExpense = 0;
            for (Expense expense : allExpenses) {
                summary.totalExpense += expense.getAmount();
            }
            System.out.println("Total expenses calculated: " + summary.totalExpense + " from " + allExpenses.size() + " expenses");
            
            // Calculate derived metrics
            summary.totalSaving = summary.totalIncome - summary.totalExpense;
            summary.savingRate = summary.totalIncome > 0 ? (summary.totalSaving / summary.totalIncome) * 100 : 0;
            
            System.out.println("Total saving calculated: " + summary.totalSaving);
            System.out.println("Saving rate calculated: " + summary.savingRate + "%");
            
            // For now, set change percentages to 0 (can be enhanced later)
            summary.incomeChange = 0;
            summary.expenseChange = 0;
            summary.savingChange = 0;
            summary.rateChange = 0;
            
            // Calculate expense categories using current expenses
            calculateConsistentExpenseCategories(summary);
            
            // Generate basic insights
            generateBasicInsights(summary);

            calculateMonthlyTrends(summary);
            
            System.out.println("✓ Consistent statistics calculated successfully");
            
        } catch (Exception e) {
            System.err.println("Error calculating consistent statistics: " + e.getMessage());
            e.printStackTrace();
            setFallbackMetrics(summary);
        }
        
        return summary;
    }
    
    /**
     * Calculate expense categories using current data for consistency
     */
    private static void calculateConsistentExpenseCategories(StatisticsSummary summary) {
        System.out.println("=== CALCULATING CONSISTENT EXPENSE CATEGORIES ===");
        
        try {
            String username = loginController.loggedInUsername;
            if (username == null) {
                System.err.println("No logged in user for category calculation");
                return;
            }
            
            Map<String, Double> categoryExpenses = new HashMap<>();
            
            try (Connection conn = DatabaseUtil.getConnection()) {
                String sql = """
                    SELECT c.name as category_name, SUM(e.amount) as total_amount
                    FROM expenses e
                    JOIN categories c ON e.category_id = c.id
                    WHERE e.username = ? AND c.username = ?
                    GROUP BY c.id, c.name
                    ORDER BY total_amount DESC
                """;
                
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, username);
                pstmt.setString(2, username);
                ResultSet rs = pstmt.executeQuery();
                
                while (rs.next()) {
                    String categoryName = rs.getString("category_name");
                    double totalAmount = rs.getDouble("total_amount");
                    categoryExpenses.put(categoryName, totalAmount);
                    System.out.println("Category: " + categoryName + " = " + totalAmount);
                }
            }
            
            double totalExpense = summary.totalExpense;
            
            // Color palette for categories
            String[] colors = {"#ef4444", "#3b82f6", "#8b5cf6", "#f59e0b", "#10b981", "#f97316", "#6366f1", "#64748b"};
            int colorIndex = 0;
            
            if (totalExpense > 0) {
                // Sort categories by amount (highest first)
                List<Map.Entry<String, Double>> sortedCategories = new ArrayList<>(categoryExpenses.entrySet());
                sortedCategories.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
                
                for (Map.Entry<String, Double> entry : sortedCategories) {
                    String categoryName = entry.getKey();
                    double amount = entry.getValue();
                    double percentage = (amount / totalExpense) * 100;
                    String color = colors[colorIndex % colors.length];
                    
                    summary.categories.add(new ExpenseCategory(categoryName, amount, percentage, color));
                    colorIndex++;
                    
                    System.out.println("Category: " + categoryName + " - " + amount + " (" + String.format("%.1f", percentage) + "%)");
                }
            }
            
            // If no categories found, add a default message
            if (summary.categories.isEmpty()) {
                summary.categories.add(new ExpenseCategory("Chưa có dữ liệu", 0, 0, "#64748b"));
                System.out.println("No expense categories found");
            }
            
        } catch (Exception e) {
            System.err.println("Error calculating consistent expense categories: " + e.getMessage());
            e.printStackTrace();
            // Add fallback category
            summary.categories.add(new ExpenseCategory("Lỗi dữ liệu", 0, 0, "#ef4444"));
        }
    }
    
    /**
     * Generate basic insights for the statistics
     */
    private static void generateBasicInsights(StatisticsSummary summary) {
        try {
            summary.insights.clear();
            
            if (summary.totalIncome > 0) {
                if (summary.savingRate > 20) {
                    summary.insights.add(new Insight(Insight.InsightType.POSITIVE, "Tuyệt vời! Bạn đã tiết kiệm được " + String.format("%.1f", summary.savingRate) + "% thu nhập.", "THUMBS_UP"));
                } else if (summary.savingRate > 10) {
                    summary.insights.add(new Insight(Insight.InsightType.POSITIVE, "Tốt! Bạn đang tiết kiệm " + String.format("%.1f", summary.savingRate) + "% thu nhập.", "CHECK_CIRCLE"));
                } else if (summary.savingRate > 0) {
                    summary.insights.add(new Insight(Insight.InsightType.SUGGESTION, "Bạn đang tiết kiệm " + String.format("%.1f", summary.savingRate) + "% thu nhập. Hãy cố gắng tiết kiệm nhiều hơn.", "INFO_CIRCLE"));
                } else {
                    summary.insights.add(new Insight(Insight.InsightType.DANGER, "Bạn đang chi tiêu nhiều hơn thu nhập. Hãy cân nhắc giảm chi tiêu.", "EXCLAMATION_TRIANGLE"));
                }
            } else {
                summary.insights.add(new Insight(Insight.InsightType.SUGGESTION, "Chưa có dữ liệu thu nhập để phân tích.", "INFO_CIRCLE"));
            }
            
            // Add expense insights
            if (!summary.categories.isEmpty() && summary.totalExpense > 0) {
                ExpenseCategory topCategory = summary.categories.get(0);
                if (topCategory.percentage > 40) {
                    summary.insights.add(new Insight(Insight.InsightType.WARNING, "Chi tiêu cho " + topCategory.name + " chiếm " + String.format("%.1f", topCategory.percentage) + "% tổng chi tiêu.", "PIE_CHART"));
                }
            }
            
            // Add saving suggestion
            if (summary.totalSaving < summary.totalIncome * 0.2) {
                summary.insights.add(new Insight(Insight.InsightType.SUGGESTION, "Gợi ý: Hãy thử tiết kiệm ít nhất 20% thu nhập mỗi tháng.", "LIGHTBULB_ALT"));
            }
            
        } catch (Exception e) {
            System.err.println("Error generating insights: " + e.getMessage());
            summary.insights.add(new Insight(Insight.InsightType.DANGER, "Không thể tạo nhận xét cho dữ liệu hiện tại.", "EXCLAMATION_TRIANGLE"));
        }
    }

    public static List<model.FinancialGoal> getFinancialGoalsWithProgress(String username) {
        List<model.FinancialGoal> goals = FinancialGoalDAO.getActiveGoals(username);

        for (model.FinancialGoal goal : goals) {
            LocalDate start = goal.getStartDate();
            LocalDate end = goal.getEndDate();
            
            if ("SAVING".equals(goal.getGoalType())) {
                // Mục tiêu tiết kiệm: Tính tổng thu - tổng chi trong kỳ
                DateRange range = new DateRange(start, end);
                double income = calculateTotalIncome(username, range); // Sử dụng hàm đã sửa ở phần trước
                double expense = calculateTotalExpense(username, range); // Sử dụng hàm đã sửa ở phần trước
                goal.setCurrentAmount(income - expense);

            } else if ("SPENDING_LIMIT".equals(goal.getGoalType())) {
                // Mục tiêu giới hạn chi tiêu: Tính tổng chi cho danh mục liên quan
                LocalDateTime startTime = start.atStartOfDay();
                LocalDateTime endTime = end.atTime(23, 59, 59);
                List<Expense> expenses = ExpenseDAO.getExpensesByDateRange(startTime, endTime);
                
                double spentInCategory = expenses.stream()
                    .filter(e -> e.getCategoryId() == goal.getRelatedCategoryId())
                    .mapToDouble(Expense::getAmount)
                    .sum();
                goal.setCurrentAmount(spentInCategory);
            }
        }
        return goals;
    }

    public static class Insight {
        public enum InsightType { POSITIVE, WARNING, SUGGESTION, DANGER }
        public InsightType type;
        public String text;
        public String iconName; // Tên icon từ FontAwesome, ví dụ: "THUMBS_UP"

        public Insight(InsightType type, String text, String iconName) {
            this.type = type;
            this.text = text;
            this.iconName = iconName;
        }
    }
}