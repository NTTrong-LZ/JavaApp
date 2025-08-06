package util;

import model.Income;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class IncomeDAO {
    
    // Create income table if not exists
    public static void createIncomeTable() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = """
                CREATE TABLE IF NOT EXISTS income (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT NOT NULL,
                    name TEXT NOT NULL,
                    type TEXT NOT NULL CHECK (type IN ('Hàng tháng', 'Hàng tuần', 'Một lần')),
                    amount REAL NOT NULL,
                    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                    FOREIGN KEY (username) REFERENCES users(username) ON DELETE CASCADE
                )
            """;
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.execute();
            System.out.println("Income table created successfully");
        } catch (SQLException e) {
            System.err.println("Error creating income table: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Insert new income
    public static boolean insertIncome(Income income) {
        String sql = "INSERT INTO income (username, name, type, amount, created_at) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, income.getUsername());
            pstmt.setString(2, income.getName());
            pstmt.setString(3, income.getType());
            pstmt.setDouble(4, income.getAmount());
            pstmt.setTimestamp(5, Timestamp.valueOf(income.getCreatedAt()));
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        System.out.println("Income inserted successfully with ID: " + generatedKeys.getInt(1));
                    }
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error inserting income: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    // Update existing income
    public static boolean updateIncome(Income income) {
        String sql = "UPDATE income SET name = ?, type = ?, amount = ?, updated_at = ? WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, income.getName());
            pstmt.setString(2, income.getType());
            pstmt.setDouble(3, income.getAmount());
            pstmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
            pstmt.setInt(5, income.getId());
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("Income updated successfully: " + income.getId());
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error updating income: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    // Delete income
    public static boolean deleteIncome(int incomeId) {
        String sql = "DELETE FROM income WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, incomeId);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("Income deleted successfully with ID: " + incomeId);
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error deleting income: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    // Get all income for a specific user
    public static List<Income> getIncomesByUsername(String username) {
        List<Income> incomes = new ArrayList<>();
        String sql = "SELECT id, username, name, type, amount, created_at FROM income WHERE username = ? ORDER BY created_at DESC";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String user = rs.getString("username");
                    String name = rs.getString("name");
                    String type = rs.getString("type");
                    double amount = rs.getDouble("amount");
                    Timestamp timestamp = rs.getTimestamp("created_at");
                    LocalDateTime createdAt = timestamp.toLocalDateTime();
                    
                    Income income = new Income(id, user, name, type, amount, createdAt);
                    incomes.add(income);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error loading incomes for user " + username + ": " + e.getMessage());
            e.printStackTrace();
        }
        
        return incomes;
    }
    
    // Get all income (for admin or general purposes)
    public static List<Income> getAllIncome() {
        List<Income> incomes = new ArrayList<>();
        String sql = "SELECT id, username, name, type, amount, created_at FROM income ORDER BY created_at DESC";
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                int id = rs.getInt("id");
                String username = rs.getString("username");
                String name = rs.getString("name");
                String type = rs.getString("type");
                double amount = rs.getDouble("amount");
                Timestamp timestamp = rs.getTimestamp("created_at");
                LocalDateTime createdAt = timestamp.toLocalDateTime();
                
                Income income = new Income(id, username, name, type, amount, createdAt);
                incomes.add(income);
            }
            
        } catch (SQLException e) {
            System.err.println("Error loading all incomes: " + e.getMessage());
            e.printStackTrace();
        }
        
        return incomes;
    }
    
    // Get income by ID
    public static Income getIncomeById(int incomeId) {
        String sql = "SELECT id, username, name, type, amount, created_at FROM income WHERE id = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, incomeId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("id");
                    String username = rs.getString("username");
                    String name = rs.getString("name");
                    String type = rs.getString("type");
                    double amount = rs.getDouble("amount");
                    Timestamp timestamp = rs.getTimestamp("created_at");
                    LocalDateTime createdAt = timestamp.toLocalDateTime();
                    
                    return new Income(id, username, name, type, amount, createdAt);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error loading income by ID: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    // Calculate total additional income for a user (monthly equivalent)
    public static double getTotalAdditionalIncomeMonthly(String username) {
        String sql = "SELECT name, type, amount FROM income WHERE username = ?";
        double totalMonthly = 0.0;
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String type = rs.getString("type");
                    double amount = rs.getDouble("amount");
                    
                    // Convert to monthly equivalent
                    switch (type) {
                        case "Hàng tháng":
                            totalMonthly += amount;
                            break;
                        case "Hàng tuần":
                            totalMonthly += amount * 4.33; // Average weeks per month
                            break;
                        case "Một lần":
                            totalMonthly += amount / 12; // Spread over 12 months
                            break;
                    }
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error calculating total additional income: " + e.getMessage());
            e.printStackTrace();
        }
        
        return totalMonthly;
    }
    
    // Calculate total raw income for a user (not converted to monthly)
    public static double getTotalAdditionalIncomeRaw(String username) {
        String sql = "SELECT SUM(amount) as total FROM income WHERE username = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error calculating total raw income: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 0.0;
    }
    
    // Get income statistics for a user
    public static IncomeStatistics getIncomeStatistics(String username) {
        IncomeStatistics stats = new IncomeStatistics();
        String sql = "SELECT type, COUNT(*) as count, SUM(amount) as total FROM income WHERE username = ? GROUP BY type";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String type = rs.getString("type");
                    int count = rs.getInt("count");
                    double total = rs.getDouble("total");
                    
                    switch (type) {
                        case "Hàng tháng":
                            stats.monthlyCount = count;
                            stats.monthlyTotal = total;
                            break;
                        case "Hàng tuần":
                            stats.weeklyCount = count;
                            stats.weeklyTotal = total;
                            break;
                        case "Một lần":
                            stats.oneTimeCount = count;
                            stats.oneTimeTotal = total;
                            break;
                    }
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting income statistics: " + e.getMessage());
            e.printStackTrace();
        }
        
        return stats;
    }
    
    // Delete all income for a user (for account deletion)
    public static boolean deleteIncomeByUsername(String username) {
        String sql = "DELETE FROM income WHERE username = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("Deleted " + affectedRows + " incomes for user: " + username);
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error deleting incomes for user " + username + ": " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    // Inner class for income statistics
    public static class IncomeStatistics {
        public int monthlyCount = 0;
        public double monthlyTotal = 0.0;
        public int weeklyCount = 0;
        public double weeklyTotal = 0.0;
        public int oneTimeCount = 0;
        public double oneTimeTotal = 0.0;
        
        public int getTotalCount() {
            return monthlyCount + weeklyCount + oneTimeCount;
        }
        
        public double getTotalAmount() {
            return monthlyTotal + weeklyTotal + oneTimeTotal;
        }
        
        public double getMonthlyEquivalentTotal() {
            return monthlyTotal + (weeklyTotal * 4.33) + (oneTimeTotal / 12);
        }
        
        @Override
        public String toString() {
            return String.format("IncomeStats{monthly: %d (%.0f), weekly: %d (%.0f), oneTime: %d (%.0f)}", 
                               monthlyCount, monthlyTotal, weeklyCount, weeklyTotal, oneTimeCount, oneTimeTotal);
        }
    }

    public static List<Income> getIncomesByUsernameAndDateRange(String username, LocalDateTime start, LocalDateTime end) {
    List<Income> incomes = new ArrayList<>();
        // Lấy các khoản thu nhập của người dùng có ngày tạo trong khoảng [start, end]
        String sql = "SELECT * FROM income WHERE username = ? AND created_at >= ? AND created_at <= ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setTimestamp(2, Timestamp.valueOf(start));
            pstmt.setTimestamp(3, Timestamp.valueOf(end));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String user = rs.getString("username");
                    String name = rs.getString("name");
                    String type = rs.getString("type");
                    double amount = rs.getDouble("amount");
                    LocalDateTime createdAt = rs.getTimestamp("created_at").toLocalDateTime();
                    
                    incomes.add(new Income(id, user, name, type, amount, createdAt));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading incomes for user " + username + " in date range: " + e.getMessage());
            e.printStackTrace();
        }
        
        return incomes;
    }
} 