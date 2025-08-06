package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class DatabaseUtil {
    private static final String DB_URL = "jdbc:sqlite:database.db"; // Tên file DB sẽ tạo cùng thư mục chạy
    // private static final String DB_URL = "jdbc:sqlite:" + System.getProperty("user.home") + "/financeflow_database.db";

    public static synchronized Connection getConnection() {
        try {
            Class.forName("org.sqlite.JDBC");
            return DriverManager.getConnection(DB_URL);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void createTables() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            if (conn != null) {
                Statement stmt = conn.createStatement();
                
                // First, perform database migration for existing users
                performDatabaseMigration(stmt);
                
                // Create users table
                String usersTable = "CREATE TABLE IF NOT EXISTS users (" +
                                   "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                   "username TEXT NOT NULL UNIQUE," +
                                   "password TEXT NOT NULL)";
                stmt.execute(usersTable);
                
                // CHANGED: Added 'username' column
                String categoriesTable = "CREATE TABLE IF NOT EXISTS categories (" +
                                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                        "name TEXT NOT NULL," +
                                        "budget_amount REAL NOT NULL," +
                                        "spent_amount REAL DEFAULT 0," +
                                        "color TEXT NOT NULL," +
                                        "username TEXT NOT NULL," + // ADDED
                                        "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                                        "updated_at DATETIME DEFAULT CURRENT_TIMESTAMP)";
                stmt.execute(categoriesTable);
                
                // CHANGED: Added 'username' column
                String expensesTable = "CREATE TABLE IF NOT EXISTS expenses (" +
                                      "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                      "category_id INTEGER NOT NULL," +
                                      "amount REAL NOT NULL," +
                                      "description TEXT," +
                                      "username TEXT NOT NULL," + // ADDED
                                      "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                                      "FOREIGN KEY (category_id) REFERENCES categories (id) ON DELETE CASCADE)";
                stmt.execute(expensesTable);
                
                // Create chat_messages table
                String chatMessagesTable = "CREATE TABLE IF NOT EXISTS chat_messages (" +
                                          "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                          "username TEXT NOT NULL," +
                                          "message TEXT NOT NULL," +
                                          "message_type TEXT NOT NULL CHECK (message_type IN ('USER', 'BOT'))," +
                                          "created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP," +
                                          "FOREIGN KEY (username) REFERENCES users(username))";
                stmt.execute(chatMessagesTable);
                
                // Create user_profiles table
                String userProfilesTable = "CREATE TABLE IF NOT EXISTS user_profiles (" +
                                          "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                          "username TEXT UNIQUE NOT NULL," +
                                          "display_name TEXT DEFAULT 'User'," +
                                          "created_date DATETIME DEFAULT CURRENT_TIMESTAMP," +
                                          "last_login DATETIME DEFAULT CURRENT_TIMESTAMP," +
                                          "total_logins INTEGER DEFAULT 1," +
                                          "monthly_income REAL DEFAULT 0.0," +
                                          "account_description TEXT," +
                                          "efficiency_score REAL DEFAULT 0.0," +
                                          "total_expenses REAL DEFAULT 0.0," +
                                          "total_income REAL DEFAULT 0.0," +
                                          "savings_amount REAL DEFAULT 0.0," +
                                          "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                                          "updated_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                                          "FOREIGN KEY (username) REFERENCES users(username))";
                stmt.execute(userProfilesTable);
                
                // Create income table for additional income sources
                String incomeTable = "CREATE TABLE IF NOT EXISTS income (" +
                                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                    "username TEXT NOT NULL," +
                                    "name TEXT NOT NULL," +
                                    "type TEXT NOT NULL CHECK (type IN ('Hàng tháng', 'Hàng tuần', 'Một lần'))," +
                                    "amount REAL NOT NULL," +
                                    "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                                    "updated_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                                    "FOREIGN KEY (username) REFERENCES users(username) ON DELETE CASCADE)";
                stmt.execute(incomeTable);
                
                // Create user_activities table for activity logging
                String userActivitiesTable = "CREATE TABLE IF NOT EXISTS user_activities (" +
                                           "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                           "username TEXT NOT NULL," +
                                           "activity_type TEXT NOT NULL," +
                                           "activity_description TEXT," +
                                           "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                                           "FOREIGN KEY (username) REFERENCES users(username))";
                stmt.execute(userActivitiesTable);
                
                System.out.println("Database tables created successfully");

                // Thêm lệnh tạo bảng này vào phương thức createTables()
                stmt.execute("""
                    CREATE TABLE IF NOT EXISTS financial_goals (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT NOT NULL,
                    goal_type TEXT NOT NULL CHECK (goal_type IN ('SAVING', 'SPENDING_LIMIT')),
                    title TEXT NOT NULL,
                    target_amount REAL NOT NULL,
                    current_amount REAL DEFAULT 0.0,
                    start_date DATETIME NOT NULL,
                    end_date DATETIME NOT NULL,
                    related_category_id INTEGER, -- Dùng cho mục tiêu giới hạn chi tiêu
                    is_completed INTEGER DEFAULT 0,
                    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
                    )
                """);
                System.out.println("Financial goals table created successfully");

                // Create monthly_trends table for storing monthly trends
                String monthlyTrendsTable = "CREATE TABLE IF NOT EXISTS monthly_trends (" +
                                           "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                           "username TEXT NOT NULL," +
                                           "month INTEGER NOT NULL," +
                                           "year INTEGER NOT NULL," +
                                           "total_income REAL DEFAULT 0.0," +
                                           "total_expenses REAL DEFAULT 0.0," +
                                           "savings_amount REAL DEFAULT 0.0," +
                                           "created_at DATETIME DEFAULT CURRENT_TIMESTAMP," +
                                           "FOREIGN KEY (username) REFERENCES users(username))";
                stmt.execute(monthlyTrendsTable);
                
                System.out.println("Monthly trends table created successfully");
            } else {
                System.err.println("Failed to establish database connection.");
            }
        } catch (Exception e) {
            System.err.println("Error creating database tables: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Legacy method for backward compatibility
    public static void createTable() {
        createTables();
    }
    
    /**
     * Perform database migration to add username column to existing tables
     */
    private static void performDatabaseMigration(Statement stmt) {
        try {
            System.out.println("Checking for database migration needs...");
            
            // Check if categories table exists and has username column
            try {
                stmt.executeQuery("SELECT username FROM categories LIMIT 1");
                System.out.println("Categories table already has username column");
            } catch (Exception e) {
                System.out.println("Adding username column to categories table...");
                try {
                    // Add username column to categories table
                    stmt.execute("ALTER TABLE categories ADD COLUMN username TEXT");
                    
                    // Set default username for existing categories (if any)
                    stmt.execute("UPDATE categories SET username = 'default_user' WHERE username IS NULL");
                    
                    System.out.println("✓ Added username column to categories table");
                } catch (Exception migrationError) {
                    System.err.println("Error adding username column to categories: " + migrationError.getMessage());
                    // If ALTER TABLE fails, it might be because table doesn't exist yet - that's ok
                }
            }
            
            // Check if expenses table exists and has username column
            try {
                stmt.executeQuery("SELECT username FROM expenses LIMIT 1");
                System.out.println("Expenses table already has username column");
            } catch (Exception e) {
                System.out.println("Adding username column to expenses table...");
                try {
                    // Add username column to expenses table
                    stmt.execute("ALTER TABLE expenses ADD COLUMN username TEXT");
                    
                    // Set default username for existing expenses (if any)
                    stmt.execute("UPDATE expenses SET username = 'default_user' WHERE username IS NULL");
                    
                    System.out.println("✓ Added username column to expenses table");
                } catch (Exception migrationError) {
                    System.err.println("Error adding username column to expenses: " + migrationError.getMessage());
                    // If ALTER TABLE fails, it might be because table doesn't exist yet - that's ok
                }
            }
            
            System.out.println("✓ Database migration completed");
            
        } catch (Exception e) {
            System.err.println("Error during database migration: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Public method to force database migration - useful for troubleshooting
     */
    public static void forceDatabaseMigration() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            if (conn != null) {
                Statement stmt = conn.createStatement();
                performDatabaseMigration(stmt);
                System.out.println("✓ Force migration completed successfully");
            } else {
                System.err.println("✗ Failed to establish database connection for migration");
            }
        } catch (Exception e) {
            System.err.println("✗ Error during force migration: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Initialize database with sample data for demonstration purposes
     * This method creates the database tables and populates them with sample data
     */
    public static void initializeWithSampleData() {
        try {
            System.out.println("=== INITIALIZING DATABASE WITH SAMPLE DATA ===");
            
            // First create all tables
            createTables();
            System.out.println("✓ Database tables created");
            
            // Then initialize sample data
            DatabaseSampleDataInitializer.initializeSampleData();
            System.out.println("✓ Sample data initialized");
            
            System.out.println("✅ DATABASE INITIALIZATION WITH SAMPLE DATA COMPLETED");
            System.out.println("You can now login with:");
            System.out.println("  - Username: demo_user, Password: 123456");
            System.out.println("  - Username: john_doe, Password: password");
            System.out.println("  - Username: jane_smith, Password: mypass123");
            System.out.println("  - Username: test_admin, Password: admin123");
            
        } catch (Exception e) {
            System.err.println("❌ Error initializing database with sample data: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Check if database has been initialized with sample data
     */
    public static boolean hasSampleData() {
        return DatabaseSampleDataInitializer.hasSampleData();
    }
}