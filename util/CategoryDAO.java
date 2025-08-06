package util;

import model.Category;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {
    
    // CHANGED: Added 'username' parameter and updated SQL to include username
    public static boolean insertCategory(Category category, String username) {
        String sql = "INSERT INTO categories (name, budget_amount, spent_amount, color, username) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, category.getName());
            pstmt.setDouble(2, category.getBudgetAmount());
            pstmt.setDouble(3, 0.0); // Initial spent amount should be 0
            pstmt.setString(4, category.getColor());
            pstmt.setString(5, username); // Set the username for the new category
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        System.out.println("Category inserted successfully for user '" + username + "' with ID: " + generatedKeys.getInt(1));
                    }
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error inserting category: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    // ADDED: Overloaded method for backward compatibility
    public static boolean insertCategory(Category category) {
        // Get current logged in user
        String username = controller.loginController.loggedInUsername;
        if (username == null || username.trim().isEmpty()) {
            System.err.println("No logged in user for category insertion");
            return false;
        }
        return insertCategory(category, username);
    }
    
    // CHANGED: Added 'username' parameter to the WHERE clause for security
    public static boolean updateCategory(Category category, String username) {
        String sql = "UPDATE categories SET name = ?, budget_amount = ?, color = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ? AND username = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, category.getName());
            pstmt.setDouble(2, category.getBudgetAmount());
            pstmt.setString(3, category.getColor());
            pstmt.setInt(4, category.getId());
            pstmt.setString(5, username); // Ensure user can only update their own category
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("Category updated successfully: " + category.getName());
                return true;
            } else {
                System.out.println("No category found to update for this user or no changes made.");
            }
            
        } catch (SQLException e) {
            System.err.println("Error updating category: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    // CHANGED: Added 'username' parameter to ensure user deletes their own category
    public static boolean deleteCategory(int categoryId, String username) {
        // IMPORTANT: ExpenseDAO.deleteExpensesByCategoryId must also be updated to accept a username
        boolean expensesDeleted = ExpenseDAO.deleteExpensesByCategoryId(categoryId, username);

        if (expensesDeleted) {
            System.out.println("Đã xóa các chi tiêu liên quan đến danh mục ID: " + categoryId + " cho người dùng " + username);
        } else {
            System.out.println("Không có chi tiêu nào để xóa cho danh mục ID: " + categoryId);
        }

        String sql = "DELETE FROM categories WHERE id = ? AND username = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, categoryId);
            pstmt.setString(2, username); // Add username to the WHERE clause
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("Category deleted successfully with ID: " + categoryId);
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error deleting category: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    // CHANGED: Added 'username' parameter to fetch categories for a specific user
    public static List<Category> getAllCategories(String username) {
        List<Category> categories = new ArrayList<>();
        String sql = "SELECT id, name, budget_amount, spent_amount, color FROM categories WHERE username = ? ORDER BY created_at DESC";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    double budgetAmount = rs.getDouble("budget_amount");
                    double spentAmount = rs.getDouble("spent_amount");
                    String color = rs.getString("color");
                    
                    Category category = new Category(id, name, budgetAmount, spentAmount, color, username);
                    categories.add(category);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error loading categories for user '" + username + "': " + e.getMessage());
            e.printStackTrace();
        }
        
        return categories;
    }
    
    // ADDED: Overloaded method for backward compatibility
    public static List<Category> getAllCategories() {
        String username = controller.loginController.loggedInUsername;
        if (username == null) {
            System.err.println("No logged in user for categories retrieval");
            return new ArrayList<>();
        }
        return getAllCategories(username);
    }

    // CHANGED: Added 'username' parameter to get top categories for a specific user
    public static List<Category> getTopCategoriesByBudget(String username, int limit) {
        List<Category> categories = new ArrayList<>();
        String sql = "SELECT * FROM categories WHERE username = ? ORDER BY budget_amount DESC LIMIT ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setInt(2, limit);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    double budgetAmount = rs.getDouble("budget_amount");
                    double spentAmount = rs.getDouble("spent_amount");
                    String color = rs.getString("color");
                    
                    Category category = new Category(id, name, budgetAmount, spentAmount, color, username);
                    categories.add(category);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error loading top categories by budget for user '" + username + "': " + e.getMessage());
            e.printStackTrace();
        }
        
        return categories;
    }
    
    // CHANGED: Added 'username' parameter to ensure user gets their own category
    public static Category getCategoryById(int categoryId, String username) {
        String sql = "SELECT id, name, budget_amount, spent_amount, color FROM categories WHERE id = ? AND username = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, categoryId);
            pstmt.setString(2, username);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    double budgetAmount = rs.getDouble("budget_amount");
                    double spentAmount = rs.getDouble("spent_amount");
                    String color = rs.getString("color");
                    
                    return new Category(id, name, budgetAmount, spentAmount, color, username);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error loading category by ID: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    // CHANGED: Added 'username' parameter for security
    public static boolean updateCategorySpentAmount(int categoryId, double newSpentAmount, String username) {
        String sql = "UPDATE categories SET spent_amount = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ? AND username = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDouble(1, newSpentAmount);
            pstmt.setInt(2, categoryId);
            pstmt.setString(3, username);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error updating category spent amount: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
}