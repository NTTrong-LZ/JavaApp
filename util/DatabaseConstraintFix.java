package util;

/**
 * Fix database constraints for username columns
 */
public class DatabaseConstraintFix {
    
    public static void main(String[] args) {
        System.out.println("=== DATABASE CONSTRAINT FIX ===");
        
        try (java.sql.Connection conn = DatabaseUtil.getConnection()) {
            if (conn != null) {
                java.sql.Statement stmt = conn.createStatement();
                
                // Update null usernames to default value
                System.out.println("1. Fixing null username values...");
                int categoriesUpdated = stmt.executeUpdate("UPDATE categories SET username = 'default_user' WHERE username IS NULL");
                int expensesUpdated = stmt.executeUpdate("UPDATE expenses SET username = 'default_user' WHERE username IS NULL");
                
                System.out.println("✓ Updated " + categoriesUpdated + " categories with null username");
                System.out.println("✓ Updated " + expensesUpdated + " expenses with null username");
                
                // Test inserting a category
                System.out.println("\n2. Testing category insertion...");
                String testUsername = "test_user";
                System.out.println("Using test username: " + testUsername);
                
                // Test category insertion
                try {
                    String insertSql = "INSERT INTO categories (name, budget_amount, spent_amount, color, username) VALUES (?, ?, ?, ?, ?)";
                    java.sql.PreparedStatement pstmt = conn.prepareStatement(insertSql);
                    pstmt.setString(1, "Test Category");
                    pstmt.setDouble(2, 1000000.0);
                    pstmt.setDouble(3, 0.0);
                    pstmt.setString(4, "#ff0000");
                    pstmt.setString(5, testUsername);
                    
                    int result = pstmt.executeUpdate();
                    if (result > 0) {
                        System.out.println("✓ Test category insertion successful");
                        
                        // Clean up test data
                        stmt.executeUpdate("DELETE FROM categories WHERE name = 'Test Category' AND username = '" + testUsername + "'");
                        System.out.println("✓ Test data cleaned up");
                    } else {
                        System.err.println("✗ Test category insertion failed");
                    }
                    
                } catch (Exception e) {
                    System.err.println("✗ Test category insertion error: " + e.getMessage());
                }
                
                System.out.println("\n✅ DATABASE CONSTRAINT FIX COMPLETED!");
                
            } else {
                System.err.println("✗ Failed to establish database connection");
            }
            
        } catch (Exception e) {
            System.err.println("❌ CONSTRAINT FIX FAILED: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
