package util;

import model.FinancialGoal;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Lớp DAO (Data Access Object) cho việc quản lý các mục tiêu tài chính (FinancialGoal).
 * Cung cấp các phương thức để tương tác với bảng 'financial_goals' trong CSDL.
 */
public class FinancialGoalDAO {

    /**
     * Thêm một mục tiêu tài chính mới vào cơ sở dữ liệu.
     * @param goal Đối tượng FinancialGoal chứa thông tin cần thêm.
     * @return true nếu thêm thành công, false nếu thất bại.
     */
    public static boolean insertGoal(FinancialGoal goal) {
        String sql = "INSERT INTO financial_goals (username, goal_type, title, target_amount, start_date, end_date, related_category_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, goal.getUsername());
            pstmt.setString(2, goal.getGoalType());
            pstmt.setString(3, goal.getTitle());
            pstmt.setDouble(4, goal.getTargetAmount());
            pstmt.setDate(5, Date.valueOf(goal.getStartDate()));
            pstmt.setDate(6, Date.valueOf(goal.getEndDate()));
            
            if (goal.getRelatedCategoryId() != null) {
                pstmt.setInt(7, goal.getRelatedCategoryId());
            } else {
                pstmt.setNull(7, Types.INTEGER);
            }

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        System.out.println("FinancialGoal inserted successfully with ID: " + generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error inserting financial goal: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Cập nhật thông tin của một mục tiêu tài chính đã có.
     * @param goal Đối tượng FinancialGoal chứa thông tin đã cập nhật.
     * @return true nếu cập nhật thành công, false nếu thất bại.
     */
    public static boolean updateGoal(FinancialGoal goal) {
        String sql = "UPDATE financial_goals SET title = ?, target_amount = ?, start_date = ?, end_date = ?, related_category_id = ? WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, goal.getTitle());
            pstmt.setDouble(2, goal.getTargetAmount());
            pstmt.setDate(3, Date.valueOf(goal.getStartDate()));
            pstmt.setDate(4, Date.valueOf(goal.getEndDate()));
            if (goal.getRelatedCategoryId() != null) {
                pstmt.setInt(5, goal.getRelatedCategoryId());
            } else {
                pstmt.setNull(5, Types.INTEGER);
            }
            pstmt.setInt(6, goal.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating financial goal: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Cập nhật tiến độ hiện tại và trạng thái hoàn thành của một mục tiêu.
     * @param goalId ID của mục tiêu cần cập nhật.
     * @param currentAmount Số tiền hiện tại đã đạt được.
     * @param isCompleted Trạng thái hoàn thành (true/false).
     * @return true nếu cập nhật thành công, false nếu thất bại.
     */
    public static boolean updateGoalProgress(int goalId, double currentAmount, boolean isCompleted) {
        String sql = "UPDATE financial_goals SET current_amount = ?, is_completed = ? WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setDouble(1, currentAmount);
            pstmt.setInt(2, isCompleted ? 1 : 0);
            pstmt.setInt(3, goalId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating goal progress: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Xóa một mục tiêu tài chính khỏi cơ sở dữ liệu.
     * @param goalId ID của mục tiêu cần xóa.
     * @return true nếu xóa thành công, false nếu thất bại.
     */
    public static boolean deleteGoal(int goalId) {
        String sql = "DELETE FROM financial_goals WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, goalId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting financial goal: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Lấy danh sách các mục tiêu đang hoạt động (chưa hoàn thành và chưa hết hạn) của một người dùng.
     * @param username Tên người dùng.
     * @return Một danh sách các đối tượng FinancialGoal.
     */
    public static List<FinancialGoal> getActiveGoals(String username) {
        List<FinancialGoal> goals = new ArrayList<>();
        String sql = "SELECT * FROM financial_goals WHERE username = ? AND is_completed = 0 AND end_date >= ? ORDER BY end_date ASC";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setDate(2, Date.valueOf(LocalDate.now())); // Chỉ lấy mục tiêu còn hạn
            
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    goals.add(mapResultSetToGoal(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading active goals: " + e.getMessage());
            e.printStackTrace();
        }
        return goals;
    }

    /**
     * Lấy một mục tiêu cụ thể bằng ID.
     * @param goalId ID của mục tiêu.
     * @return Đối tượng FinancialGoal nếu tìm thấy, ngược lại trả về null.
     */
    public static FinancialGoal getGoalById(int goalId) {
        String sql = "SELECT * FROM financial_goals WHERE id = ?";
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, goalId);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToGoal(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting goal by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Phương thức helper để chuyển đổi một dòng ResultSet thành một đối tượng FinancialGoal.
     * @param rs ResultSet đang trỏ đến một dòng dữ liệu.
     * @return Một đối tượng FinancialGoal.
     * @throws SQLException nếu có lỗi khi đọc dữ liệu.
     */
    private static FinancialGoal mapResultSetToGoal(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String username = rs.getString("username");
        String goalType = rs.getString("goal_type");
        String title = rs.getString("title");
        double targetAmount = rs.getDouble("target_amount");
        double currentAmount = rs.getDouble("current_amount");
        LocalDate startDate = rs.getDate("start_date").toLocalDate();
        LocalDate endDate = rs.getDate("end_date").toLocalDate();
        int categoryIdInt = rs.getInt("related_category_id");
        Integer relatedCategoryId = rs.wasNull() ? null : categoryIdInt;
        boolean isCompleted = rs.getInt("is_completed") == 1;

        // Tạo đối tượng FinancialGoal từ dữ liệu đọc được bằng constructor đầy đủ
        return new FinancialGoal(id, username, goalType, title, targetAmount, currentAmount, startDate, endDate, relatedCategoryId, isCompleted);
    }
}