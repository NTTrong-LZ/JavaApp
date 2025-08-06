package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;

public class UserAccountDAO {
    
    // Create user_profiles table if not exists
    public static void createUserProfilesTable() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = """
                CREATE TABLE IF NOT EXISTS user_profiles (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT UNIQUE NOT NULL,
                    display_name TEXT DEFAULT 'User',
                    created_date DATETIME DEFAULT CURRENT_TIMESTAMP,
                    last_login DATETIME DEFAULT CURRENT_TIMESTAMP,
                    total_logins INTEGER DEFAULT 1,
                    monthly_income REAL DEFAULT 0.0,
                    account_description TEXT,
                    efficiency_score REAL DEFAULT 0.0,
                    total_expenses REAL DEFAULT 0.0,
                    total_income REAL DEFAULT 0.0,
                    savings_amount REAL DEFAULT 0.0,
                    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP
                )
            """;
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.execute();
            System.out.println("User profiles table created successfully");
        } catch (SQLException e) {
            System.err.println("Error creating user_profiles table: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Initialize user profile when user first logs in
    public static void initializeUserProfile(String username) {
        try (Connection conn = DatabaseUtil.getConnection()) {
            // Check if profile exists
            String checkSql = "SELECT COUNT(*) FROM user_profiles WHERE username = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, username);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next() && rs.getInt(1) == 0) {
                // Create new profile
                String insertSql = """
                    INSERT INTO user_profiles (username, display_name, created_date, last_login) 
                    VALUES (?, ?, ?, ?)
                """;
                
                PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                insertStmt.setString(1, username);
                insertStmt.setString(2, "User"); // Default name
                insertStmt.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
                insertStmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
                
                insertStmt.executeUpdate();
                System.out.println("User profile initialized for: " + username);
            } else {
                // Update last login
                // updateLastLogin(username);
            }
        } catch (SQLException e) {
            System.err.println("Error initializing user profile: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Update last login time and increment total logins
    public static void updateLastLogin(String username) {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = """
                UPDATE user_profiles 
                SET last_login = ?, total_logins = total_logins + 1, updated_at = ?
                WHERE username = ?
            """;
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setString(3, username);
            
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error updating last login: " + e.getMessage());
        }
    }
    
    // Get user profile data
    public static UserProfileData getUserProfile(String username) {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT * FROM user_profiles WHERE username = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                UserProfileData profile = new UserProfileData();
                profile.username = rs.getString("username");
                profile.displayName = rs.getString("display_name");
                profile.createdDate = rs.getTimestamp("created_date").toLocalDateTime();
                profile.lastLogin = rs.getTimestamp("last_login").toLocalDateTime();
                profile.totalLogins = rs.getInt("total_logins");
                profile.monthlyIncome = rs.getDouble("monthly_income");
                profile.accountDescription = rs.getString("account_description");
                profile.efficiencyScore = rs.getDouble("efficiency_score");
                profile.totalExpenses = rs.getDouble("total_expenses");
                profile.totalIncome = rs.getDouble("total_income");
                profile.savingsAmount = rs.getDouble("savings_amount");
                
                return profile;
            }
        } catch (SQLException e) {
            System.err.println("Error getting user profile: " + e.getMessage());
        }
        
        return null;
    }
    
    // Update user profile
    public static boolean updateUserProfile(UserProfileData profile) {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = """
                UPDATE user_profiles 
                SET display_name = ?, monthly_income = ?, account_description = ?, 
                    efficiency_score = ?, total_expenses = ?, total_income = ?, 
                    savings_amount = ?, updated_at = ?
                WHERE username = ?
            """;
            
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, profile.displayName);
            stmt.setDouble(2, profile.monthlyIncome);
            stmt.setString(3, profile.accountDescription);
            stmt.setDouble(4, profile.efficiencyScore);
            stmt.setDouble(5, profile.totalExpenses);
            stmt.setDouble(6, profile.totalIncome);
            stmt.setDouble(7, profile.savingsAmount);
            stmt.setTimestamp(8, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setString(9, profile.username);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating user profile: " + e.getMessage());
            return false;
        }
    }
    
    // Calculate days used since account creation using Vietnam timezone
    public static int calculateDaysUsed(String username) {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT created_date FROM user_profiles WHERE username = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                LocalDateTime createdDate = rs.getTimestamp("created_date").toLocalDateTime();
                
                // Convert to Vietnam timezone (UTC+7)
                ZoneId vietnamZone = ZoneId.of("Asia/Ho_Chi_Minh");
                ZonedDateTime createdZoned = createdDate.atZone(ZoneId.systemDefault()).withZoneSameInstant(vietnamZone);
                ZonedDateTime nowVietnam = ZonedDateTime.now(vietnamZone);
                
                // Calculate days between with proper timezone handling
                long daysBetween = ChronoUnit.DAYS.between(createdZoned.toLocalDate(), nowVietnam.toLocalDate());
                
                return Math.max(0, (int) daysBetween);
            }
        } catch (SQLException e) {
            System.err.println("Error calculating days used: " + e.getMessage());
        }
        
        return 0;
    }
    
    // Calculate efficiency score based on spending vs income
    public static String calculateEfficiency(String username) {
        try (Connection conn = DatabaseUtil.getConnection()) {
            // Get user's total expenses from all expenses table
            double totalExpenses = 0;
            String expensesSql = "SELECT SUM(amount) as total FROM expenses";
            PreparedStatement expensesStmt = conn.prepareStatement(expensesSql);
            ResultSet expensesRs = expensesStmt.executeQuery();
            
            if (expensesRs.next()) {
                totalExpenses = expensesRs.getDouble("total");
            }
            
            // Get monthly income
            double monthlyIncome = 0;
            String sql = "SELECT monthly_income FROM user_profiles WHERE username = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                monthlyIncome = rs.getDouble("monthly_income");
            }
            
            if (monthlyIncome > 0) {
                double spentPercentage = (totalExpenses / monthlyIncome) * 100;
                
                if (spentPercentage <= 50) return "Xuất sắc";
                else if (spentPercentage <= 70) return "Tốt";
                else if (spentPercentage <= 85) return "Trung bình";
                else if (spentPercentage <= 100) return "Cần cải thiện";
                else return "Vượt ngân sách";
            }
        } catch (SQLException e) {
            System.err.println("Error calculating efficiency: " + e.getMessage());
        }
        
        return "Chưa đánh giá";
    }
    
    // Data class to hold user profile information
    public static class UserProfileData {
        public String username;
        public String displayName;
        public LocalDateTime createdDate;
        public LocalDateTime lastLogin;
        public int totalLogins;
        public double monthlyIncome;
        public String accountDescription;
        public double efficiencyScore;
        public double totalExpenses;
        public double totalIncome;
        public double savingsAmount;
        
        public String getFormattedCreatedDate() {
            return createdDate.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        }
        
        public String getFormattedDaysUsed() {
            int days = (int) ChronoUnit.DAYS.between(createdDate, LocalDateTime.now());
            return days + " ngày";
        }
        
        public String getFormattedIncome() {
            return String.format("%,.0f VNĐ", monthlyIncome);
        }
    }

    public static boolean updateBasicProfileInfo(String username, String displayName, double monthlyIncome, String description) {
    try (Connection conn = DatabaseUtil.getConnection()) {
        String sql = """
            UPDATE user_profiles 
            SET display_name = ?, monthly_income = ?, account_description = ?, updated_at = ?
            WHERE username = ?
        """;

        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, displayName);
        stmt.setDouble(2, monthlyIncome);
        stmt.setString(3, description);
        stmt.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now()));
        stmt.setString(5, username);

        int rowsAffected = stmt.executeUpdate();
        return rowsAffected > 0;
    } catch (SQLException e) {
        System.err.println("Error updating basic user profile info: " + e.getMessage());
        return false;
    }
}
} 