package util;

import model.Expense;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ExpenseDAO {
    
    public static boolean insertExpense(Expense expense) {
        String sql = "INSERT INTO expenses (category_id, amount, description, created_at, username) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, expense.getCategoryId());
            pstmt.setDouble(2, expense.getAmount());
            pstmt.setString(3, expense.getDescription());
            pstmt.setTimestamp(4, Timestamp.valueOf(expense.getCreatedAt()));
            
            // Get username from expense object or current logged in user
            String username = expense.getUsername();
            if (username == null) {
                username = controller.loginController.loggedInUsername;
            }
            pstmt.setString(5, username);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        System.out.println("Expense inserted successfully for user '" + username + "' with ID: " + generatedKeys.getInt(1));
                    }
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error inserting expense: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    public static boolean updateExpense(Expense expense, String username) {
        String sql = "UPDATE expenses SET category_id = ?, amount = ?, description = ? WHERE id = ? AND username = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, expense.getCategoryId());
            pstmt.setDouble(2, expense.getAmount());
            pstmt.setString(3, expense.getDescription());
            pstmt.setInt(4, expense.getId());
            pstmt.setString(5, username);
            
            int affectedRows = pstmt.executeUpdate();
            
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating expense: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    public static boolean deleteExpense(int expenseId, String username) {
        Expense expenseToDelete = getExpenseById(expenseId, username);
        if (expenseToDelete == null) {
            System.err.println("Không tìm thấy chi tiêu với ID: " + expenseId + " của người dùng '" + username + "' để xóa.");
            return false;
        }
        int categoryId = expenseToDelete.getCategoryId();

        String sql = "DELETE FROM expenses WHERE id = ? AND username = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, expenseId);
            pstmt.setString(2, username);
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                System.out.println("Expense deleted successfully with ID: " + expenseId);
                double newTotalSpent = getTotalSpentByCategoryId(categoryId, username);
                boolean updateSuccess = CategoryDAO.updateCategorySpentAmount(categoryId, newTotalSpent, username);
                
                if (updateSuccess) {
                    System.out.println("Đã cập nhật lại tổng chi cho danh mục ID " + categoryId + " thành: " + newTotalSpent);
                } else {
                    System.err.println("Lỗi: Không thể cập nhật tổng chi cho danh mục ID: " + categoryId);
                }
                return true;
            } else {
                System.err.println("Không có dòng nào bị xóa, có thể chi tiêu ID " + expenseId + " không tồn tại.");
                return false;
            }
            
        } catch (SQLException e) {
            System.err.println("Error deleting expense: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    public static List<Expense> getExpensesByCategoryId(int categoryId, String username) {
        List<Expense> expenses = new ArrayList<>();
        String sql = "SELECT id, category_id, amount, description, created_at, username FROM expenses WHERE category_id = ? AND username = ? ORDER BY created_at DESC";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, categoryId);
            pstmt.setString(2, username);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    expenses.add(mapResultSetToExpense(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error loading expenses for category " + categoryId + " for user '" + username + "': " + e.getMessage());
            e.printStackTrace();
        }
        
        return expenses;
    }
    
    public static List<Expense> getAllExpenses(String username) {
        List<Expense> expenses = new ArrayList<>();
        String sql = "SELECT id, category_id, amount, description, created_at, username FROM expenses WHERE username = ? ORDER BY created_at DESC";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                   expenses.add(mapResultSetToExpense(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error loading all expenses for user '" + username + "': " + e.getMessage());
            e.printStackTrace();
        }
        
        return expenses;
    }
    
    // ADDED: Overloaded method for backward compatibility
    public static List<Expense> getAllExpenses() {
        String username = controller.loginController.loggedInUsername;
        if (username == null) {
            System.err.println("No logged in user for expenses retrieval");
            return new ArrayList<>();
        }
        return getAllExpenses(username);
    }
    
    public static Expense getExpenseById(int expenseId, String username) {
        String sql = "SELECT id, category_id, amount, description, created_at, username FROM expenses WHERE id = ? AND username = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, expenseId);
            pstmt.setString(2, username);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToExpense(rs);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error loading expense by ID: " + e.getMessage());
            e.printStackTrace();
        }
        
        return null;
    }
    
    public static double getTotalSpentByCategoryId(int categoryId, String username) {
        String sql = "SELECT SUM(amount) as total FROM expenses WHERE category_id = ? AND username = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, categoryId);
            pstmt.setString(2, username);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("total");
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error calculating total spent for category " + categoryId + " for user '" + username + "': " + e.getMessage());
            e.printStackTrace();
        }
        
        return 0.0;
    }
    
    public static boolean deleteExpensesByCategoryId(int categoryId, String username) {
        String sql = "DELETE FROM expenses WHERE category_id = ? AND username = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, categoryId);
            pstmt.setString(2, username);
            
            int affectedRows = pstmt.executeUpdate();
            
            System.out.println("Deleted " + affectedRows + " expenses for category ID: " + categoryId + " for user '" + username + "'");
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting expenses for category " + categoryId + " for user '" + username + "': " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }

    public static List<Expense> getExpensesByDateRange(String username, LocalDateTime start, LocalDateTime end) {
        List<Expense> expenses = new ArrayList<>();
        String sql = "SELECT * FROM expenses WHERE username = ? AND created_at >= ? AND created_at <= ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setTimestamp(2, Timestamp.valueOf(start));
            pstmt.setTimestamp(3, Timestamp.valueOf(end));
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    expenses.add(mapResultSetToExpense(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading expenses for date range for user '" + username + "': " + e.getMessage());
            e.printStackTrace();
        }
        
        return expenses;
    }
    
    // ADDED: Overloaded method for backward compatibility
    public static List<Expense> getExpensesByDateRange(LocalDateTime start, LocalDateTime end) {
        String username = controller.loginController.loggedInUsername;
        if (username == null) {
            System.err.println("No logged in user for date range expenses retrieval");
            return new ArrayList<>();
        }
        return getExpensesByDateRange(username, start, end);
    }

    private static Expense mapResultSetToExpense(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int categoryId = rs.getInt("category_id");
        double amount = rs.getDouble("amount");
        String description = rs.getString("description");
        Timestamp timestamp = rs.getTimestamp("created_at");
        LocalDateTime createdAt = timestamp.toLocalDateTime();
        String username = rs.getString("username");
        
        return new Expense(id, categoryId, amount, description, createdAt, username);
    }
}