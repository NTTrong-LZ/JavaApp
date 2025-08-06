package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * Utility class to initialize database with sample data for demonstration purposes
 * This helps developers test the application with realistic data
 */
public class DatabaseSampleDataInitializer {
    
    private static final Random random = new Random();
    
    /**
     * Initialize the database with sample data including users, categories, expenses, and income
     */
    public static void initializeSampleData() {
        try {
            System.out.println("=== INITIALIZING SAMPLE DATA ===");
            
            // First ensure all tables are created
            DatabaseUtil.createTables();
            
            // Create sample users
            createSampleUsers();
            
            // Create sample categories for each user
            createSampleCategories();
            
            // Create sample expenses
            createSampleExpenses();
            
            // Create sample income sources
            createSampleIncomes();
            
            // Create sample financial goals
            createSampleFinancialGoals();
            
            // Create sample chat messages
            createSampleChatMessages();
            
            // Update user profiles with calculated data
            updateUserProfilesWithData();
            
            System.out.println("✅ SAMPLE DATA INITIALIZATION COMPLETED");
            
        } catch (Exception e) {
            System.err.println("❌ Error initializing sample data: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Create sample users for testing
     */
    private static void createSampleUsers() throws SQLException {
        System.out.println("Creating sample users...");
        
        String[][] sampleUsers = {
            {"demo_user", "123456"},
            {"john_doe", "password"},
            {"jane_smith", "mypass123"},
            {"test_admin", "admin123"}
        };
        
        try (Connection conn = DatabaseUtil.getConnection()) {
            String checkSql = "SELECT COUNT(*) FROM users WHERE username = ?";
            String insertSql = "INSERT OR IGNORE INTO users (username, password) VALUES (?, ?)";
            
            for (String[] user : sampleUsers) {
                // Check if user already exists
                PreparedStatement checkStmt = conn.prepareStatement(checkSql);
                checkStmt.setString(1, user[0]);
                ResultSet rs = checkStmt.executeQuery();
                
                if (rs.next() && rs.getInt(1) == 0) {
                    // User doesn't exist, create it
                    PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                    insertStmt.setString(1, user[0]);
                    insertStmt.setString(2, user[1]);
                    insertStmt.executeUpdate();
                    
                    // Initialize user profile
                    UserAccountDAO.initializeUserProfile(user[0]);
                    
                    System.out.println("✓ Created user: " + user[0]);
                } else {
                    System.out.println("→ User already exists: " + user[0]);
                }
            }
        }
    }
    
    /**
     * Create sample categories for each user
     */
    private static void createSampleCategories() throws SQLException {
        System.out.println("Creating sample categories...");
        
        String[] categoryNames = {
            "Ăn uống", "Giao thông", "Mua sắm", "Giải trí", 
            "Y tế", "Giáo dục", "Tiết kiệm", "Hóa đơn", 
            "Du lịch", "Thể thao", "Công nghệ", "Quần áo"
        };
        
        String[] colors = {
            "#FF6B6B", "#4ECDC4", "#45B7D1", "#96CEB4", 
            "#FFEAA7", "#DDA0DD", "#98D8C8", "#F7DC6F",
            "#BB8FCE", "#85C1E9", "#F8C471", "#82E0AA"
        };
        
        try (Connection conn = DatabaseUtil.getConnection()) {
            // Get all users
            String getUsersSql = "SELECT username FROM users";
            PreparedStatement getUsersStmt = conn.prepareStatement(getUsersSql);
            ResultSet usersRs = getUsersStmt.executeQuery();
            
            String insertCategorySql = "INSERT OR IGNORE INTO categories (name, budget_amount, spent_amount, color, username) VALUES (?, ?, ?, ?, ?)";
            
            while (usersRs.next()) {
                String username = usersRs.getString("username");
                
                // Create 6-8 random categories for each user
                int numCategories = 6 + random.nextInt(3);
                List<String> shuffledNames = Arrays.asList(categoryNames);
                java.util.Collections.shuffle(shuffledNames);
                
                for (int i = 0; i < numCategories; i++) {
                    PreparedStatement insertStmt = conn.prepareStatement(insertCategorySql);
                    insertStmt.setString(1, shuffledNames.get(i));
                    insertStmt.setDouble(2, 1000000 + random.nextDouble() * 4000000); // 1M - 5M VND budget
                    insertStmt.setDouble(3, 0.0); // Will be updated when expenses are added
                    insertStmt.setString(4, colors[i % colors.length]);
                    insertStmt.setString(5, username);
                    insertStmt.executeUpdate();
                }
                
                System.out.println("✓ Created " + numCategories + " categories for user: " + username);
            }
        }
    }
    
    /**
     * Create sample expenses for each category
     */
    private static void createSampleExpenses() throws SQLException {
        System.out.println("Creating sample expenses...");
        
        String[] expenseDescriptions = {
            "Cà phê sáng", "Ăn trưa", "Xăng xe", "Đi chợ", "Xem phim", 
            "Mua sách", "Khám bệnh", "Ăn tối", "Taxi", "Mua quần áo",
            "Tiền điện", "Tiền nước", "Internet", "Gym", "Cắt tóc",
            "Mua đồ gia dụng", "Sửa xe", "Mua thuốc", "Đổ xăng", "Pizza"
        };
        
        try (Connection conn = DatabaseUtil.getConnection()) {
            // Get all categories
            String getCategoriesSql = "SELECT id, username, name FROM categories";
            PreparedStatement getCategoriesStmt = conn.prepareStatement(getCategoriesSql);
            ResultSet categoriesRs = getCategoriesStmt.executeQuery();
            
            String insertExpenseSql = "INSERT INTO expenses (category_id, amount, description, username, created_at) VALUES (?, ?, ?, ?, ?)";
            String updateCategorySql = "UPDATE categories SET spent_amount = spent_amount + ? WHERE id = ?";
            
            while (categoriesRs.next()) {
                int categoryId = categoriesRs.getInt("id");
                String username = categoriesRs.getString("username");
                String categoryName = categoriesRs.getString("name");
                
                // Create 5-15 expenses for each category over the last 30 days
                int numExpenses = 5 + random.nextInt(11);
                
                for (int i = 0; i < numExpenses; i++) {
                    double amount = getRandomExpenseAmount(categoryName);
                    String description = expenseDescriptions[random.nextInt(expenseDescriptions.length)];
                    
                    // Random date within last 30 days
                    LocalDateTime createdAt = LocalDateTime.now().minusDays(random.nextInt(30));
                    
                    // Insert expense
                    PreparedStatement insertStmt = conn.prepareStatement(insertExpenseSql);
                    insertStmt.setInt(1, categoryId);
                    insertStmt.setDouble(2, amount);
                    insertStmt.setString(3, description);
                    insertStmt.setString(4, username);
                    insertStmt.setTimestamp(5, java.sql.Timestamp.valueOf(createdAt));
                    insertStmt.executeUpdate();
                    
                    // Update category spent amount
                    PreparedStatement updateStmt = conn.prepareStatement(updateCategorySql);
                    updateStmt.setDouble(1, amount);
                    updateStmt.setInt(2, categoryId);
                    updateStmt.executeUpdate();
                }
                
                System.out.println("✓ Created " + numExpenses + " expenses for category: " + categoryName);
            }
        }
    }
    
    /**
     * Get random expense amount based on category type
     */
    private static double getRandomExpenseAmount(String categoryName) {
        switch (categoryName.toLowerCase()) {
            case "ăn uống":
                return 30000 + random.nextDouble() * 170000; // 30K - 200K
            case "giao thông":
                return 20000 + random.nextDouble() * 180000; // 20K - 200K
            case "mua sắm":
                return 100000 + random.nextDouble() * 900000; // 100K - 1M
            case "giải trí":
                return 50000 + random.nextDouble() * 450000; // 50K - 500K
            case "y tế":
                return 100000 + random.nextDouble() * 1400000; // 100K - 1.5M
            case "giáo dục":
                return 200000 + random.nextDouble() * 2800000; // 200K - 3M
            case "tiết kiệm":
                return 500000 + random.nextDouble() * 4500000; // 500K - 5M
            case "hóa đơn":
                return 300000 + random.nextDouble() * 1700000; // 300K - 2M
            case "du lịch":
                return 500000 + random.nextDouble() * 4500000; // 500K - 5M
            case "thể thao":
                return 100000 + random.nextDouble() * 400000; // 100K - 500K
            case "công nghệ":
                return 200000 + random.nextDouble() * 2800000; // 200K - 3M
            case "quần áo":
                return 300000 + random.nextDouble() * 1700000; // 300K - 2M
            default:
                return 50000 + random.nextDouble() * 450000; // 50K - 500K
        }
    }
    
    /**
     * Create sample income sources for each user
     */
    private static void createSampleIncomes() throws SQLException {
        System.out.println("Creating sample income sources...");
        
        String[][] incomeTypes = {
            {"Lương chính", "Hàng tháng"},
            {"Freelance", "Hàng tuần"},
            {"Bán hàng online", "Một lần"},
            {"Đầu tư", "Hàng tháng"},
            {"Thưởng", "Một lần"},
            {"Part-time", "Hàng tuần"},
            {"Cho thuê", "Hàng tháng"}
        };
        
        try (Connection conn = DatabaseUtil.getConnection()) {
            String getUsersSql = "SELECT username FROM users";
            PreparedStatement getUsersStmt = conn.prepareStatement(getUsersSql);
            ResultSet usersRs = getUsersStmt.executeQuery();
            
            String insertIncomeSql = "INSERT OR IGNORE INTO income (username, name, type, amount, created_at) VALUES (?, ?, ?, ?, ?)";
            
            while (usersRs.next()) {
                String username = usersRs.getString("username");
                
                // Create 2-4 income sources for each user
                int numIncomes = 2 + random.nextInt(3);
                
                for (int i = 0; i < numIncomes; i++) {
                    String[] incomeType = incomeTypes[random.nextInt(incomeTypes.length)];
                    double amount = getRandomIncomeAmount(incomeType[1]);
                    
                    LocalDateTime createdAt = LocalDateTime.now().minusDays(random.nextInt(60));
                    
                    PreparedStatement insertStmt = conn.prepareStatement(insertIncomeSql);
                    insertStmt.setString(1, username);
                    insertStmt.setString(2, incomeType[0]);
                    insertStmt.setString(3, incomeType[1]);
                    insertStmt.setDouble(4, amount);
                    insertStmt.setTimestamp(5, java.sql.Timestamp.valueOf(createdAt));
                    insertStmt.executeUpdate();
                }
                
                System.out.println("✓ Created " + numIncomes + " income sources for user: " + username);
            }
        }
    }
    
    /**
     * Get random income amount based on type
     */
    private static double getRandomIncomeAmount(String type) {
        switch (type) {
            case "Hàng tháng":
                return 8000000 + random.nextDouble() * 22000000; // 8M - 30M monthly
            case "Hàng tuần":
                return 1000000 + random.nextDouble() * 4000000; // 1M - 5M weekly
            case "Một lần":
                return 500000 + random.nextDouble() * 9500000; // 500K - 10M one-time
            default:
                return 5000000 + random.nextDouble() * 15000000; // 5M - 20M default
        }
    }
    
    /**
     * Create sample financial goals
     */
    private static void createSampleFinancialGoals() throws SQLException {
        System.out.println("Creating sample financial goals...");
        
        String[] savingGoals = {
            "Mua laptop mới", "Đi du lịch", "Tiết kiệm mua nhà", "Quỹ khẩn cấp",
            "Mua xe máy", "Học thêm khóa học", "Đầu tư", "Tiệc cưới"
        };
        
        try (Connection conn = DatabaseUtil.getConnection()) {
            String getUsersSql = "SELECT username FROM users";
            PreparedStatement getUsersStmt = conn.prepareStatement(getUsersSql);
            ResultSet usersRs = getUsersStmt.executeQuery();
            
            String insertGoalSql = """
                INSERT OR IGNORE INTO financial_goals 
                (username, goal_type, title, target_amount, current_amount, start_date, end_date, is_completed) 
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
            
            while (usersRs.next()) {
                String username = usersRs.getString("username");
                
                // Create 1-3 financial goals for each user
                int numGoals = 1 + random.nextInt(3);
                
                for (int i = 0; i < numGoals; i++) {
                    String title = savingGoals[random.nextInt(savingGoals.length)];
                    double targetAmount = 5000000 + random.nextDouble() * 45000000; // 5M - 50M
                    double currentAmount = targetAmount * random.nextDouble() * 0.7; // 0-70% completed
                    
                    LocalDateTime startDate = LocalDateTime.now().minusDays(random.nextInt(60));
                    LocalDateTime endDate = startDate.plusDays(180 + random.nextInt(365)); // 6 months to 1.5 years
                    
                    PreparedStatement insertStmt = conn.prepareStatement(insertGoalSql);
                    insertStmt.setString(1, username);
                    insertStmt.setString(2, "SAVING");
                    insertStmt.setString(3, title);
                    insertStmt.setDouble(4, targetAmount);
                    insertStmt.setDouble(5, currentAmount);
                    insertStmt.setTimestamp(6, java.sql.Timestamp.valueOf(startDate));
                    insertStmt.setTimestamp(7, java.sql.Timestamp.valueOf(endDate));
                    insertStmt.setInt(8, currentAmount >= targetAmount ? 1 : 0);
                    insertStmt.executeUpdate();
                }
                
                System.out.println("✓ Created " + numGoals + " financial goals for user: " + username);
            }
        }
    }
    
    /**
     * Create sample chat messages
     */
    private static void createSampleChatMessages() throws SQLException {
        System.out.println("Creating sample chat messages...");
        
        String[] userMessages = {
            "Xin chào!", "Tôi muốn xem báo cáo chi tiêu", "Làm sao để tiết kiệm tiền?",
            "Tháng này tôi chi tiêu bao nhiêu?", "Giúp tôi lập kế hoạch tài chính"
        };
        
        String[] botReplies = {
            "Xin chào! Tôi có thể giúp gì cho bạn?", 
            "Đây là báo cáo chi tiêu của bạn...",
            "Dưới đây là một số mẹo tiết kiệm tiền hiệu quả...",
            "Tháng này bạn đã chi tiêu tổng cộng...",
            "Tôi sẽ giúp bạn lập kế hoạch tài chính phù hợp..."
        };
        
        try (Connection conn = DatabaseUtil.getConnection()) {
            String getUsersSql = "SELECT username FROM users";
            PreparedStatement getUsersStmt = conn.prepareStatement(getUsersSql);
            ResultSet usersRs = getUsersStmt.executeQuery();
            
            String insertMessageSql = "INSERT INTO chat_messages (username, message, message_type, created_at) VALUES (?, ?, ?, ?)";
            
            while (usersRs.next()) {
                String username = usersRs.getString("username");
                
                // Create 3-7 chat message pairs for each user
                int numConversations = 3 + random.nextInt(5);
                
                for (int i = 0; i < numConversations; i++) {
                    LocalDateTime messageTime = LocalDateTime.now().minusDays(random.nextInt(30));
                    
                    // User message
                    PreparedStatement userStmt = conn.prepareStatement(insertMessageSql);
                    userStmt.setString(1, username);
                    userStmt.setString(2, userMessages[random.nextInt(userMessages.length)]);
                    userStmt.setString(3, "USER");
                    userStmt.setTimestamp(4, java.sql.Timestamp.valueOf(messageTime));
                    userStmt.executeUpdate();
                    
                    // Bot reply (a few seconds later)
                    PreparedStatement botStmt = conn.prepareStatement(insertMessageSql);
                    botStmt.setString(1, username);
                    botStmt.setString(2, botReplies[random.nextInt(botReplies.length)]);
                    botStmt.setString(3, "BOT");
                    botStmt.setTimestamp(4, java.sql.Timestamp.valueOf(messageTime.plusSeconds(5)));
                    botStmt.executeUpdate();
                }
                
                System.out.println("✓ Created " + (numConversations * 2) + " chat messages for user: " + username);
            }
        }
    }
    
    /**
     * Update user profiles with calculated data based on expenses and income
     */
    private static void updateUserProfilesWithData() throws SQLException {
        System.out.println("Updating user profiles with calculated data...");
        
        try (Connection conn = DatabaseUtil.getConnection()) {
            String getUsersSql = "SELECT username FROM users";
            PreparedStatement getUsersStmt = conn.prepareStatement(getUsersSql);
            ResultSet usersRs = getUsersStmt.executeQuery();
            
            while (usersRs.next()) {
                String username = usersRs.getString("username");
                
                // Calculate total expenses
                String expensesSql = "SELECT COALESCE(SUM(amount), 0) as total_expenses FROM expenses WHERE username = ?";
                PreparedStatement expensesStmt = conn.prepareStatement(expensesSql);
                expensesStmt.setString(1, username);
                ResultSet expensesRs = expensesStmt.executeQuery();
                double totalExpenses = 0;
                if (expensesRs.next()) {
                    totalExpenses = expensesRs.getDouble("total_expenses");
                }
                
                // Calculate total income
                String incomeSql = "SELECT COALESCE(SUM(amount), 0) as total_income FROM income WHERE username = ?";
                PreparedStatement incomeStmt = conn.prepareStatement(incomeSql);
                incomeStmt.setString(1, username);
                ResultSet incomeRs = incomeStmt.executeQuery();
                double totalIncome = 0;
                if (incomeRs.next()) {
                    totalIncome = incomeRs.getDouble("total_income");
                }
                
                // Calculate monthly income (average)
                double monthlyIncome = totalIncome > 0 ? totalIncome * 0.7 : 12000000 + random.nextDouble() * 18000000; // Random if no income data
                
                // Calculate savings
                double savings = Math.max(0, totalIncome - totalExpenses);
                
                // Calculate efficiency score
                double efficiencyScore = totalIncome > 0 ? Math.min(100, (savings / totalIncome) * 100) : 50;
                
                // Update user profile
                String updateSql = """
                    UPDATE user_profiles 
                    SET monthly_income = ?, total_expenses = ?, total_income = ?, 
                        savings_amount = ?, efficiency_score = ?, 
                        account_description = ?, updated_at = ?
                    WHERE username = ?
                """;
                
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setDouble(1, monthlyIncome);
                updateStmt.setDouble(2, totalExpenses);
                updateStmt.setDouble(3, totalIncome);
                updateStmt.setDouble(4, savings);
                updateStmt.setDouble(5, efficiencyScore);
                updateStmt.setString(6, "Tài khoản demo với dữ liệu mẫu");
                updateStmt.setTimestamp(7, java.sql.Timestamp.valueOf(LocalDateTime.now()));
                updateStmt.setString(8, username);
                updateStmt.executeUpdate();
                
                System.out.println("✓ Updated profile for user: " + username + 
                    " (Income: " + String.format("%,.0f", totalIncome) + 
                    ", Expenses: " + String.format("%,.0f", totalExpenses) + 
                    ", Efficiency: " + String.format("%.1f", efficiencyScore) + "%)");
            }
        }
    }
    
    /**
     * Check if sample data already exists
     */
    public static boolean hasSampleData() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String checkSql = "SELECT COUNT(*) FROM users WHERE username = 'demo_user'";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            ResultSet rs = checkStmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking for sample data: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Clean all sample data (useful for testing)
     */
    public static void cleanSampleData() {
        try {
            System.out.println("=== CLEANING SAMPLE DATA ===");
            
            try (Connection conn = DatabaseUtil.getConnection()) {
                // Delete in reverse order of dependencies
                String[] deleteSqls = {
                    "DELETE FROM user_activities WHERE username IN ('demo_user', 'john_doe', 'jane_smith', 'test_admin')",
                    "DELETE FROM chat_messages WHERE username IN ('demo_user', 'john_doe', 'jane_smith', 'test_admin')",
                    "DELETE FROM financial_goals WHERE username IN ('demo_user', 'john_doe', 'jane_smith', 'test_admin')",
                    "DELETE FROM income WHERE username IN ('demo_user', 'john_doe', 'jane_smith', 'test_admin')",
                    "DELETE FROM expenses WHERE username IN ('demo_user', 'john_doe', 'jane_smith', 'test_admin')",
                    "DELETE FROM categories WHERE username IN ('demo_user', 'john_doe', 'jane_smith', 'test_admin')",
                    "DELETE FROM user_profiles WHERE username IN ('demo_user', 'john_doe', 'jane_smith', 'test_admin')",
                    "DELETE FROM users WHERE username IN ('demo_user', 'john_doe', 'jane_smith', 'test_admin')"
                };
                
                for (String deleteSql : deleteSqls) {
                    PreparedStatement deleteStmt = conn.prepareStatement(deleteSql);
                    int deleted = deleteStmt.executeUpdate();
                    System.out.println("✓ Deleted " + deleted + " records");
                }
            }
            
            System.out.println("✅ SAMPLE DATA CLEANED");
            
        } catch (Exception e) {
            System.err.println("❌ Error cleaning sample data: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Main method for testing
     */
    public static void main(String[] args) {
        if (args.length > 0 && "clean".equals(args[0])) {
            cleanSampleData();
        } else {
            if (hasSampleData()) {
                System.out.println("Sample data already exists. Use 'clean' argument to remove it first.");
            } else {
                initializeSampleData();
            }
        }
    }
}
