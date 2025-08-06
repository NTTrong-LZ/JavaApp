package util;

/**
 * Test application to initialize database with sample data
 * Run this class to set up the database for development/testing
 */
public class DatabaseInitializationTest {
    
    /**
     * Test user profiles functionality
     */
    private static void testUserProfiles() {
        try {
            // Test getting a sample user profile
            UserAccountDAO.UserProfileData profile = UserAccountDAO.getUserProfile("demo_user");
            if (profile != null) {
                System.out.println("✓ User profile test successful");
                System.out.println("  - Display Name: " + profile.displayName);
                System.out.println("  - Monthly Income: " + String.format("%,.0f VNĐ", profile.monthlyIncome));
                System.out.println("  - Total Expenses: " + String.format("%,.0f VNĐ", profile.totalExpenses));
                System.out.println("  - Efficiency Score: " + String.format("%.1f%%", profile.efficiencyScore));
            } else {
                System.err.println("✗ User profile test failed - no profile found");
            }
        } catch (Exception e) {
            System.err.println("✗ User profile test failed: " + e.getMessage());
        }
    }
    
    /**
     * Test categories functionality
     */
    private static void testCategories() {
        try {
            java.util.List<model.Category> categories = CategoryDAO.getAllCategories();
            if (!categories.isEmpty()) {
                System.out.println("✓ Categories test successful - found " + categories.size() + " categories");
                // Show first 3 categories
                for (int i = 0; i < Math.min(3, categories.size()); i++) {
                    model.Category cat = categories.get(i);
                    System.out.println("  - " + cat.getName() + ": " + 
                        String.format("%,.0f/%,.0f VNĐ", cat.getSpentAmount(), cat.getBudgetAmount()));
                }
            } else {
                System.err.println("✗ Categories test failed - no categories found");
            }
        } catch (Exception e) {
            System.err.println("✗ Categories test failed: " + e.getMessage());
        }
    }
    
    /**
     * Test expenses functionality  
     */
    private static void testExpenses() {
        try {
            java.util.List<model.Expense> expenses = ExpenseDAO.getAllExpenses();
            if (!expenses.isEmpty()) {
                System.out.println("✓ Expenses test successful - found " + expenses.size() + " expenses");
                double totalExpenses = expenses.stream().mapToDouble(model.Expense::getAmount).sum();
                System.out.println("  - Total expenses: " + String.format("%,.0f VNĐ", totalExpenses));
            } else {
                System.err.println("✗ Expenses test failed - no expenses found");
            }
        } catch (Exception e) {
            System.err.println("✗ Expenses test failed: " + e.getMessage());
        }
    }
    
    /**
     * Clean and recreate sample data
     */
    private static void cleanAndRecreate() {
        try {
            System.out.println("=== CLEANING AND RECREATING SAMPLE DATA ===");
            
            // Clean existing sample data
            DatabaseSampleDataInitializer.cleanSampleData();
            System.out.println("✓ Existing sample data cleaned");
            
            // Recreate sample data
            DatabaseSampleDataInitializer.initializeSampleData();
            System.out.println("✓ New sample data created");
            
            System.out.println("✅ SAMPLE DATA RECREATION COMPLETED");
            
        } catch (Exception e) {
            System.err.println("❌ Error during sample data recreation: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Print help information
     */
    private static void printHelp() {
        System.out.println("DatabaseInitializationTest - Database setup utility");
        System.out.println("");
        System.out.println("Usage:");
        System.out.println("  java util.DatabaseInitializationTest        - Run initialization test");
        System.out.println("  java util.DatabaseInitializationTest clean  - Clean and recreate sample data");
        System.out.println("  java util.DatabaseInitializationTest test   - Run initialization test");
        System.out.println("  java util.DatabaseInitializationTest help   - Show this help");
        System.out.println("");
        System.out.println("This utility helps set up the database with sample data for development and testing.");
    }
    
    /**
     * Main method with command line arguments
     */
    public static void main(String[] args) {
        if (args.length > 0) {
            switch (args[0].toLowerCase()) {
                case "clean":
                    cleanAndRecreate();
                    break;
                case "test":
                    // Run normal test - fall through to default case
                case "help":
                    printHelp();
                    return;
                default:
                    if (!"test".equals(args[0].toLowerCase())) {
                        System.err.println("Unknown argument: " + args[0]);
                        printHelp();
                        return;
                    }
                    break;
            }
        }
        
        // Run normal initialization test
        System.out.println("=== DATABASE INITIALIZATION TEST ===");
        
        try {
            // Test basic database connection
            System.out.println("1. Testing database connection...");
            try (java.sql.Connection conn = DatabaseUtil.getConnection()) {
                if (conn != null) {
                    System.out.println("✓ Database connection successful");
                } else {
                    System.err.println("✗ Database connection failed");
                    return;
                }
            }
            
            // Create tables
            System.out.println("\n2. Creating database tables...");
            DatabaseUtil.createTables();
            System.out.println("✓ Database tables created successfully");
            
            // Check if sample data exists
            System.out.println("\n3. Checking for existing sample data...");
            if (DatabaseSampleDataInitializer.hasSampleData()) {
                System.out.println("→ Sample data already exists");
                
                // Ask user if they want to recreate
                System.out.println("\nOptions:");
                System.out.println("- To clean and recreate sample data, run: java util.DatabaseInitializationTest clean");
                System.out.println("- To keep existing data, just run the application");
                
            } else {
                System.out.println("→ No sample data found, creating...");
                
                // Initialize sample data
                System.out.println("\n4. Initializing sample data...");
                DatabaseSampleDataInitializer.initializeSampleData();
                System.out.println("✓ Sample data created successfully");
                
                // Display login credentials
                System.out.println("\n5. Sample login credentials:");
                System.out.println("  🔑 Username: demo_user     | Password: 123456");
                System.out.println("  🔑 Username: john_doe      | Password: password");
                System.out.println("  🔑 Username: jane_smith    | Password: mypass123");
                System.out.println("  🔑 Username: test_admin    | Password: admin123");
            }
            
            // Test user profiles table
            System.out.println("\n6. Testing user profiles...");
            testUserProfiles();
            
            // Test categories table
            System.out.println("\n7. Testing categories...");
            testCategories();
            
            // Test expenses table
            System.out.println("\n8. Testing expenses...");
            testExpenses();
            
            System.out.println("\n✅ DATABASE INITIALIZATION TEST COMPLETED SUCCESSFULLY!");
            System.out.println("The application is ready to run with sample data.");
            
        } catch (Exception e) {
            System.err.println("\n❌ ERROR during database initialization: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
