package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DatabaseTest {
    
    public static void main(String[] args) {
        System.out.println("=== DATABASE CONNECTION TEST ===");
        testDatabaseConnection();
        System.out.println("\n=== USER PROFILES TABLE TEST ===");
        testUserProfilesTable();
        System.out.println("\n=== USER ACCOUNT DAO TEST ===");
        testUserAccountDAO();
    }
    
    public static void testDatabaseConnection() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            if (conn != null) {
                System.out.println("✓ Database connection successful");
                
                // Create all tables
                DatabaseUtil.createTables();
                System.out.println("✓ Database tables created");
                
                // Create user_profiles table specifically
                UserAccountDAO.createUserProfilesTable();
                System.out.println("✓ User profiles table created");
                
            } else {
                System.err.println("✗ Database connection failed");
            }
        } catch (Exception e) {
            System.err.println("✗ Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public static void testUserProfilesTable() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            // Test if user_profiles table exists and has correct structure
            String sql = "SELECT name FROM sqlite_master WHERE type='table' AND name='user_profiles'";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                System.out.println("✓ user_profiles table exists");
                
                // Test table structure
                String pragmaSql = "PRAGMA table_info(user_profiles)";
                PreparedStatement pragmaStmt = conn.prepareStatement(pragmaSql);
                ResultSet pragmaRs = pragmaStmt.executeQuery();
                
                System.out.println("Table structure:");
                while (pragmaRs.next()) {
                    String columnName = pragmaRs.getString("name");
                    String columnType = pragmaRs.getString("type");
                    System.out.println("  - " + columnName + " (" + columnType + ")");
                }
                
            } else {
                System.err.println("✗ user_profiles table does not exist");
            }
            
        } catch (SQLException e) {
            System.err.println("✗ Error testing user_profiles table: " + e.getMessage());
        }
    }
    
    public static void testUserAccountDAO() {
        try {
            String testUsername = "test_user_" + System.currentTimeMillis();
            
            // Test 1: Initialize user profile
            System.out.println("Testing initializeUserProfile...");
            UserAccountDAO.initializeUserProfile(testUsername);
            System.out.println("✓ User profile initialized");
            
            // Test 2: Get user profile
            System.out.println("Testing getUserProfile...");
            UserAccountDAO.UserProfileData profile = UserAccountDAO.getUserProfile(testUsername);
            if (profile != null) {
                System.out.println("✓ User profile retrieved:");
                System.out.println("  - Username: " + profile.username);
                System.out.println("  - Display Name: " + profile.displayName);
                System.out.println("  - Monthly Income: " + profile.monthlyIncome);
                System.out.println("  - Created Date: " + profile.getFormattedCreatedDate());
            } else {
                System.err.println("✗ Failed to retrieve user profile");
                return;
            }
            
            // Test 3: Update user profile
            System.out.println("Testing updateUserProfile...");
            profile.displayName = "Test User Updated";
            profile.monthlyIncome = 15000000;
            profile.accountDescription = "Test account description";
            
            boolean updateSuccess = UserAccountDAO.updateUserProfile(profile);
            if (updateSuccess) {
                System.out.println("✓ User profile updated successfully");
                
                // Verify update
                UserAccountDAO.UserProfileData updatedProfile = UserAccountDAO.getUserProfile(testUsername);
                if (updatedProfile != null) {
                    System.out.println("✓ Update verified:");
                    System.out.println("  - Display Name: " + updatedProfile.displayName);
                    System.out.println("  - Monthly Income: " + updatedProfile.monthlyIncome);
                    System.out.println("  - Description: " + updatedProfile.accountDescription);
                } else {
                    System.err.println("✗ Failed to verify update");
                }
            } else {
                System.err.println("✗ Failed to update user profile");
            }
            
            // Test 4: Calculate efficiency
            System.out.println("Testing calculateEfficiency...");
            String efficiency = UserAccountDAO.calculateEfficiency(testUsername);
            System.out.println("✓ Efficiency calculated: " + efficiency);
            
            // Test 5: Calculate days used
            System.out.println("Testing calculateDaysUsed...");
            int daysUsed = UserAccountDAO.calculateDaysUsed(testUsername);
            System.out.println("✓ Days used calculated: " + daysUsed);
            
            // Cleanup - Delete test user profile
            cleanupTestUser(testUsername);
            System.out.println("✓ Test cleanup completed");
            
        } catch (Exception e) {
            System.err.println("✗ Error testing UserAccountDAO: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void cleanupTestUser(String username) {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "DELETE FROM user_profiles WHERE username = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error cleaning up test user: " + e.getMessage());
        }
    }
} 