package util;

/**
 * Test class to run database migration
 * Run this if you're experiencing database schema issues
 */
public class DatabaseMigrationTest {
    
    public static void main(String[] args) {
        System.out.println("=== DATABASE MIGRATION TEST ===");
        
        try {
            // Force database migration
            System.out.println("1. Running force database migration...");
            DatabaseUtil.forceDatabaseMigration();
            
            // Test database connection
            System.out.println("\n2. Testing database connection...");
            try (java.sql.Connection conn = DatabaseUtil.getConnection()) {
                if (conn != null) {
                    System.out.println("✓ Database connection successful");
                    
                    // Test table structure
                    System.out.println("\n3. Testing table structures...");
                    testTableStructure(conn);
                    
                } else {
                    System.err.println("✗ Database connection failed");
                }
            }
            
            // Recreate tables to ensure they have correct structure
            System.out.println("\n4. Recreating tables with correct structure...");
            DatabaseUtil.createTables();
            
            System.out.println("\n✅ MIGRATION COMPLETED SUCCESSFULLY!");
            System.out.println("You can now run your application.");
            
        } catch (Exception e) {
            System.err.println("❌ MIGRATION FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void testTableStructure(java.sql.Connection conn) {
        try {
            java.sql.Statement stmt = conn.createStatement();
            
            // Test categories table
            try {
                java.sql.ResultSet rs = stmt.executeQuery("PRAGMA table_info(categories)");
                System.out.println("Categories table columns:");
                boolean hasUsername = false;
                while (rs.next()) {
                    String columnName = rs.getString("name");
                    String columnType = rs.getString("type");
                    System.out.println("  - " + columnName + " (" + columnType + ")");
                    if ("username".equals(columnName)) {
                        hasUsername = true;
                    }
                }
                System.out.println("  Username column exists: " + (hasUsername ? "✓" : "✗"));
            } catch (Exception e) {
                System.err.println("Error checking categories table: " + e.getMessage());
            }
            
            // Test expenses table
            try {
                java.sql.ResultSet rs = stmt.executeQuery("PRAGMA table_info(expenses)");
                System.out.println("\nExpenses table columns:");
                boolean hasUsername = false;
                while (rs.next()) {
                    String columnName = rs.getString("name");
                    String columnType = rs.getString("type");
                    System.out.println("  - " + columnName + " (" + columnType + ")");
                    if ("username".equals(columnName)) {
                        hasUsername = true;
                    }
                }
                System.out.println("  Username column exists: " + (hasUsername ? "✓" : "✗"));
            } catch (Exception e) {
                System.err.println("Error checking expenses table: " + e.getMessage());
            }
            
        } catch (Exception e) {
            System.err.println("Error testing table structure: " + e.getMessage());
        }
    }
}
