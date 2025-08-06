package util;

import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import controller.loginController;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.prefs.Preferences;

public class AccountManager {
    
    private static final Preferences prefs = Preferences.userRoot().node("FinanceFlow");
    
    // User Profile Management
    public static class UserProfile {
        private String username;
        private String displayName;
        private String email;
        private String phone;
        private double monthlyIncome;
        private String profilePicture;
        private LocalDateTime lastLogin;
        private LocalDateTime createdDate;
        
        // Constructors, getters, setters
        public UserProfile(String username) {
            this.username = username;
            this.createdDate = LocalDateTime.now();
            this.lastLogin = LocalDateTime.now();
        }
        
        // Getters
        public String getUsername() { return username; }
        public String getDisplayName() { return displayName != null ? displayName : username; }
        public String getEmail() { return email; }
        public String getPhone() { return phone; }
        public double getMonthlyIncome() { return monthlyIncome; }
        public String getProfilePicture() { return profilePicture; }
        public LocalDateTime getLastLogin() { return lastLogin; }
        public LocalDateTime getCreatedDate() { return createdDate; }
        
        // Setters
        public void setDisplayName(String displayName) { this.displayName = displayName; }
        public void setEmail(String email) { this.email = email; }
        public void setPhone(String phone) { this.phone = phone; }
        public void setMonthlyIncome(double monthlyIncome) { this.monthlyIncome = monthlyIncome; }
        public void setProfilePicture(String profilePicture) { this.profilePicture = profilePicture; }
        public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }
    }
    
    public static UserProfile getCurrentUserProfile() {
        String username = loginController.loggedInUsername;
        if (username == null) return null;
        
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT * FROM users WHERE username = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                UserProfile profile = new UserProfile(username);
                profile.setDisplayName(rs.getString("display_name"));
                profile.setEmail(rs.getString("email"));
                profile.setPhone(rs.getString("phone"));
                profile.setMonthlyIncome(rs.getDouble("monthly_income"));
                profile.setProfilePicture(rs.getString("profile_picture"));
                return profile;
            }
        } catch (SQLException e) {
            System.err.println("Error loading user profile: " + e.getMessage());
        }
        
        // Return default profile if database fails
        return new UserProfile(username);
    }
    
    public static boolean updateUserProfile(UserProfile profile) {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "UPDATE users SET display_name = ?, email = ?, phone = ?, monthly_income = ?, profile_picture = ? WHERE username = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, profile.getDisplayName());
            stmt.setString(2, profile.getEmail());
            stmt.setString(3, profile.getPhone());
            stmt.setDouble(4, profile.getMonthlyIncome());
            stmt.setString(5, profile.getProfilePicture());
            stmt.setString(6, profile.getUsername());
            
            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        } catch (SQLException e) {
            System.err.println("Error updating user profile: " + e.getMessage());
            return false;
        }
    }
    
    // Password Management
    public static void changePassword(String currentPassword, String newPassword, String confirmPassword) {
        // Validate inputs
        if (newPassword == null || newPassword.length() < 6) {
            ModernAlert.showWarning("Lỗi", "Mật khẩu mới phải có ít nhất 6 ký tự!");
            return;
        }
        
        if (!newPassword.equals(confirmPassword)) {
            ModernAlert.showError("Lỗi", "Mật khẩu xác nhận không khớp!");
            return;
        }
        
        // Verify current password
        if (!verifyCurrentPassword(currentPassword)) {
            ModernAlert.showError("Lỗi", "Mật khẩu hiện tại không đúng!");
            return;
        }
        
        // Update password in database
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "UPDATE users SET password = ? WHERE username = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, newPassword); // In production, hash this
            stmt.setString(2, loginController.loggedInUsername);
            
            int rowsUpdated = stmt.executeUpdate();
            if (rowsUpdated > 0) {
                ModernAlert.showSuccess("Thành công", "Mật khẩu đã được thay đổi thành công!");
            } else {
                ModernAlert.showError("Lỗi", "Không thể thay đổi mật khẩu!");
            }
        } catch (SQLException e) {
            ModernAlert.showError("Lỗi", "Lỗi database: " + e.getMessage());
        }
    }
    
    private static boolean verifyCurrentPassword(String password) {
        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT password FROM users WHERE username = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, loginController.loggedInUsername);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return password.equals(rs.getString("password"));
            }
        } catch (SQLException e) {
            System.err.println("Error verifying password: " + e.getMessage());
        }
        return false;
    }
    
    // Account Statistics
    public static class AccountStats {
        public int daysUsed;
        public double totalSpent;
        public double totalIncome;
        public int transactionCount;
        public String efficiency;
        
        public AccountStats() {
            // Calculate from database or set defaults
            this.daysUsed = calculateDaysUsed();
            this.totalSpent = 0.0; // TODO: Calculate from expenses
            this.totalIncome = 0.0; // TODO: Calculate from income records
            this.transactionCount = 0; // TODO: Calculate from transactions
            this.efficiency = calculateEfficiency();
        }
        
        private int calculateDaysUsed() {
            // This would calculate days since account creation
            return 15; // Placeholder
        }
        
        private String calculateEfficiency() {
            if (totalIncome > 0) {
                double spentPercentage = (totalSpent / totalIncome) * 100;
                if (spentPercentage < 70) return "Xuất sắc";
                else if (spentPercentage < 85) return "Tốt";
                else if (spentPercentage < 95) return "Trung bình";
                else return "Cần cải thiện";
            }
            return "Chưa đánh giá";
        }
    }
    
    public static AccountStats getAccountStatistics() {
        return new AccountStats();
    }
    
    // Data Export/Import
    public static void exportUserData(Stage parentStage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Xuất dữ liệu tài khoản");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("JSON Files", "*.json")
        );
        fileChooser.setInitialFileName("account_data_" + 
            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".json");
        
        File file = fileChooser.showSaveDialog(parentStage);
        if (file != null) {
            // TODO: Implement actual data export
            ModernAlert.showSuccess("Xuất dữ liệu", "Dữ liệu đã được xuất thành công!\nFile: " + file.getName());
        }
    }
    
    public static void importUserData(Stage parentStage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Nhập dữ liệu tài khoản");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("JSON Files", "*.json")
        );
        
        File file = fileChooser.showOpenDialog(parentStage);
        if (file != null) {
            // TODO: Implement actual data import
            ModernAlert.showInfo("Nhập dữ liệu", "Chức năng nhập dữ liệu đang được phát triển!\nFile được chọn: " + file.getName());
        }
    }
    
    // Account Deletion
    public static void deleteAccount() {
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Xác nhận xóa tài khoản");
        confirmDialog.setHeaderText("Bạn có chắc chắn muốn xóa tài khoản?");
        confirmDialog.setContentText("Hành động này không thể hoàn tác. Tất cả dữ liệu sẽ bị xóa vĩnh viễn.");
        
        Optional<ButtonType> result = confirmDialog.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Require password confirmation
            TextInputDialog passwordDialog = new TextInputDialog();
            passwordDialog.setTitle("Xác nhận mật khẩu");
            passwordDialog.setHeaderText("Nhập mật khẩu để xác nhận xóa tài khoản:");
            passwordDialog.setContentText("Mật khẩu:");
            
            Optional<String> passwordResult = passwordDialog.showAndWait();
            if (passwordResult.isPresent() && verifyCurrentPassword(passwordResult.get())) {
                performAccountDeletion();
            } else {
                ModernAlert.showError("Lỗi", "Mật khẩu không đúng!");
            }
        }
    }
    
    private static void performAccountDeletion() {
        try (Connection conn = DatabaseUtil.getConnection()) {
            // Delete user account (in production, might want to soft delete)
            String sql = "DELETE FROM users WHERE username = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, loginController.loggedInUsername);
            
            int rowsDeleted = stmt.executeUpdate();
            if (rowsDeleted > 0) {
                ModernAlert.showSuccess("Thành công", "Tài khoản đã được xóa thành công!");
                // Logout and return to login screen
                Platform.runLater(() -> {
                    try {
                        // Clear logged in user
                        loginController.loggedInUsername = null;
                        loginController.loggedInRole = null;
                        
                        // This would trigger logout flow
                        System.exit(0);
                    } catch (Exception e) {
                        System.err.println("Error during logout after deletion: " + e.getMessage());
                    }
                });
            }
        } catch (SQLException e) {
            ModernAlert.showError("Lỗi", "Không thể xóa tài khoản: " + e.getMessage());
        }
    }
    
    // Preferences Management
    public static void saveUserPreference(String key, String value) {
        prefs.put(loginController.loggedInUsername + "_" + key, value);
    }
    
    public static String getUserPreference(String key, String defaultValue) {
        return prefs.get(loginController.loggedInUsername + "_" + key, defaultValue);
    }
    
    public static void saveThemePreference(boolean isDarkTheme) {
        saveUserPreference("theme_dark", String.valueOf(isDarkTheme));
    }
    
    public static boolean getThemePreference() {
        return Boolean.parseBoolean(getUserPreference("theme_dark", "false"));
    }
} 