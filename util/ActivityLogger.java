package util;

import model.UserActivity;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ActivityLogger {
    
    // Thread pool for asynchronous activity logging
    private static ExecutorService loggerExecutor;
    
    // Current username cache for convenience
    private static String currentUsername = null;

        public static void initialize() {
        // Nếu executor chưa có hoặc đã bị tắt, hãy tạo một cái mới.
        if (loggerExecutor == null || loggerExecutor.isTerminated()) {
            System.out.println("ActivityLogger: Initializing or Re-initializing ExecutorService...");
            loggerExecutor = Executors.newSingleThreadExecutor(r -> {
                Thread thread = new Thread(r, "ActivityLogger");
                thread.setDaemon(true);
                return thread;
            });
        }
    }
    
    /**
     * Set the current logged-in username
     */
    public static void setCurrentUsername(String username) {
        currentUsername = username;
        if (username != null) {
            System.out.println("ActivityLogger: Current user set to " + username);
        }
    }
    
    /**
     * Get the current logged-in username
     */
    public static String getCurrentUsername() {
        return currentUsername;
    }
    
    /**
     * Log an activity synchronously
     */
    public static void logActivity(String username, String activityType, String description) {
        logActivity(username, activityType, description, null);
    }
    
    /**
     * Log an activity with additional data synchronously
     */
    public static void logActivity(String username, String activityType, String description, String additionalData) {
        try {
            if (username == null || username.trim().isEmpty()) {
                System.err.println("ActivityLogger: Cannot log activity - username is null or empty");
                return;
            }
            
            UserActivity activity = new UserActivity(username, activityType, description, additionalData);
            
            // Get system information
            activity.setDeviceInfo(getDeviceInfo());
            activity.setIpAddress("127.0.0.1"); // Local application
            
            UserActivityDAO.insertActivity(activity);
            
        } catch (Exception e) {
            System.err.println("ActivityLogger: Error logging activity: " + e.getMessage());
        }
    }
    
    /**
     * Log an activity asynchronously (non-blocking)
     */
    public static CompletableFuture<Void> logActivityAsync(String username, String activityType, String description) {
        return logActivityAsync(username, activityType, description, null);
    }
    
    /**
     * Log an activity with additional data asynchronously (non-blocking)
     */
    public static CompletableFuture<Void> logActivityAsync(String username, String activityType, String description, String additionalData) {
        if (loggerExecutor == null || loggerExecutor.isTerminated()) {
            initialize();
        }
        return CompletableFuture.runAsync(() -> {
            logActivity(username, activityType, description, additionalData);
        }, loggerExecutor);
    }
    
    /**
     * Log activity for current user (convenience method)
     */
    public static void logCurrentUserActivity(String activityType, String description) {
        if (currentUsername != null) {
            logActivityAsync(currentUsername, activityType, description);
        } else {
            System.err.println("ActivityLogger: Cannot log activity - no current user set");
        }
    }
    
    /**
     * Log activity for current user with additional data (convenience method)
     */
    public static void logCurrentUserActivity(String activityType, String description, String additionalData) {
        if (currentUsername != null) {
            logActivityAsync(currentUsername, activityType, description, additionalData);
        } else {
            System.err.println("ActivityLogger: Cannot log activity - no current user set");
        }
    }
    
    // ============= CONVENIENCE METHODS FOR COMMON ACTIVITIES =============
    
    /**
     * Log login activity
     */
    public static void logLogin(String username) {
        logActivityAsync(username, UserActivity.ActivityType.LOGIN, "Người dùng đăng nhập vào hệ thống");
        setCurrentUsername(username);
    }
    
    /**
     * Log logout activity
     */
    public static void logLogout(String username) {
        logActivity(username, UserActivity.ActivityType.LOGOUT, "Người dùng đăng xuất khỏi hệ thống");
        setCurrentUsername(null);
    }
    
    /**
     * Log category creation
     */
    public static void logCategoryCreation(String categoryName, double budget) {
        String description = String.format("Tạo danh mục mới: %s với ngân sách %,.0f VNĐ", categoryName, budget);
        String data = String.format("{\"category_name\":\"%s\",\"budget\":%.2f}", categoryName, budget);
        logCurrentUserActivity(UserActivity.ActivityType.CREATE_CATEGORY, description, data);
    }
    
    /**
     * Log category editing
     */
    public static void logCategoryEdit(String categoryName, String changes) {
        String description = String.format("Chỉnh sửa danh mục: %s", categoryName);
        logCurrentUserActivity(UserActivity.ActivityType.EDIT_CATEGORY, description, changes);
    }
    
    /**
     * Log category deletion
     */
    public static void logCategoryDeletion(String categoryName) {
        String description = String.format("Xóa danh mục: %s", categoryName);
        logCurrentUserActivity(UserActivity.ActivityType.DELETE_CATEGORY, description);
    }
    
    /**
     * Log expense addition
     */
    public static void logExpenseAdded(String categoryName, double amount, String description) {
        String logDescription = String.format("Thêm khoản chi %,.0f VNĐ vào danh mục: %s", amount, categoryName);
        String data = String.format("{\"category\":\"%s\",\"amount\":%.2f,\"description\":\"%s\"}", 
                                   categoryName, amount, description);
        logCurrentUserActivity(UserActivity.ActivityType.ADD_EXPENSE, logDescription, data);
    }
    
    /**
     * Log expense editing
     */
    public static void logExpenseEdit(String categoryName, double amount) {
        String description = String.format("Chỉnh sửa khoản chi %,.0f VNĐ trong danh mục: %s", amount, categoryName);
        logCurrentUserActivity(UserActivity.ActivityType.EDIT_EXPENSE, description);
    }
    
    /**
     * Log expense deletion
     */
    public static void logExpenseDeleted(String categoryName, double amount) {
        String description = String.format("Xóa khoản chi %,.0f VNĐ từ danh mục: %s", amount, categoryName);
        logCurrentUserActivity(UserActivity.ActivityType.DELETE_EXPENSE, description);
    }
    
    /**
     * Log account information update
     */
    public static void logAccountUpdate(String changes) {
        String description = "Cập nhật thông tin tài khoản";
        logCurrentUserActivity(UserActivity.ActivityType.UPDATE_ACCOUNT, description, changes);
    }
    
    /**
     * Log password change
     */
    public static void logPasswordChange() {
        String description = "Thay đổi mật khẩu tài khoản";
        logCurrentUserActivity(UserActivity.ActivityType.CHANGE_PASSWORD, description);
    }
    
    /**
     * Log theme change
     */
    public static void logThemeChange(boolean isDarkTheme) {
        String themeName = isDarkTheme ? "Giao diện tối" : "Giao diện sáng";
        String description = String.format("Chuyển đổi sang: %s", themeName);
        String data = String.format("{\"theme\":\"%s\"}", isDarkTheme ? "dark" : "light");
        logCurrentUserActivity(UserActivity.ActivityType.THEME_CHANGE, description, data);
    }
    
    /**
     * Log statistics viewing
     */
    public static void logStatisticsView(String timePeriod) {
        String description = String.format("Xem thống kê cho kỳ: %s", timePeriod);
        String data = String.format("{\"time_period\":\"%s\"}", timePeriod);
        logCurrentUserActivity(UserActivity.ActivityType.VIEW_STATISTICS, description, data);
    }
    
    /**
     * Log data export
     */
    public static void logDataExport(String exportType) {
        String description = String.format("Xuất dữ liệu: %s", exportType);
        logCurrentUserActivity(UserActivity.ActivityType.EXPORT_DATA, description, exportType);
    }
    
    /**
     * Log data import
     */
    public static void logDataImport(String importType) {
        String description = String.format("Nhập dữ liệu: %s", importType);
        logCurrentUserActivity(UserActivity.ActivityType.IMPORT_DATA, description, importType);
    }
    
    /**
     * Log chatbot usage
     */
    public static void logChatbotUsage(String messageType) {
        String description = "Sử dụng trợ lý AI";
        logCurrentUserActivity(UserActivity.ActivityType.USE_CHATBOT, description, messageType);
    }
    
    /**
     * Log category detail viewing
     */
    public static void logCategoryDetailView(String categoryName) {
        String description = String.format("Xem chi tiết danh mục: %s", categoryName);
        logCurrentUserActivity(UserActivity.ActivityType.VIEW_CATEGORY_DETAIL, description);
    }
    
    /**
     * Log navigation between panes
     */
    public static void logPaneNavigation(String paneName) {
        String description = String.format("Chuyển đến trang: %s", paneName);
        logCurrentUserActivity(UserActivity.ActivityType.NAVIGATE_PANE, description);
    }
    
    /**
     * Log income addition
     */
    public static void logIncomeAdded(String incomeName, double amount, String type) {
        String description = String.format("Thêm thu nhập: %s - %,.0f VNĐ (%s)", incomeName, amount, type);
        String data = String.format("{\"income_name\":\"%s\",\"amount\":%.2f,\"type\":\"%s\"}", 
                                   incomeName, amount, type);
        logCurrentUserActivity(UserActivity.ActivityType.ADD_INCOME, description, data);
    }
    
    /**
     * Log settings access
     */
    public static void logSettingsAccess() {
        String description = "Truy cập trang cài đặt";
        logCurrentUserActivity(UserActivity.ActivityType.SETTINGS_ACCESS, description);
    }
    
    /**
     * Log data refresh
     */
    public static void logDataRefresh(String dataType) {
        String description = String.format("Làm mới dữ liệu: %s", dataType);
        logCurrentUserActivity(UserActivity.ActivityType.REFRESH_DATA, description);
    }
    
    // ============= UTILITY METHODS =============
    
    /**
     * Get device information
     */
    private static String getDeviceInfo() {
        try {
            String os = System.getProperty("os.name");
            String version = System.getProperty("os.version");
            String arch = System.getProperty("os.arch");
            String javaVersion = System.getProperty("java.version");
            
            return String.format("OS: %s %s (%s), Java: %s", os, version, arch, javaVersion);
            
        } catch (Exception e) {
            return "Unknown Device";
        }
    }
    
    /**
     * Shutdown the logger executor (call this when application exits)
     */
    public static void shutdown() {
        if (loggerExecutor != null && !loggerExecutor.isShutdown()) {
            System.out.println("ActivityLogger: Shutting down ExecutorService...");
            // Ghi lại hoạt động đăng xuất một cách đồng bộ trước khi tắt
            if (currentUsername != null) {
                logLogout(currentUsername);
            }
            
            loggerExecutor.shutdown();
            try {
                // Chờ một chút để các tác vụ hoàn thành
                if (!loggerExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                    loggerExecutor.shutdownNow();
                }
            } catch (InterruptedException e) {
                loggerExecutor.shutdownNow();
            }
        }
        System.out.println("ActivityLogger: Shutdown completed.");
    }
    
    /**
     * Get activity statistics for current user
     */
    public static UserActivityDAO.ActivityStatistics getCurrentUserActivityStatistics() {
        if (currentUsername != null) {
            return UserActivityDAO.getActivityStatistics(currentUsername);
        }
        return new UserActivityDAO.ActivityStatistics();
    }
    
    /**
     * Clean up old activities (keep last 30 days by default)
     */
    public static void cleanupOldActivities() {
        cleanupOldActivities(30);
    }
    
    /**
     * Clean up old activities with custom retention period
     */
    public static void cleanupOldActivities(int daysToKeep) {
        CompletableFuture.runAsync(() -> {
            UserActivityDAO.cleanupOldActivities(daysToKeep);
        }, loggerExecutor);
    }
} 