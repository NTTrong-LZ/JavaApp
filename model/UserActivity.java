package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class UserActivity {
    private long id;
    private String username;
    private String activityType;
    private String activityDescription;
    private String activityData; // JSON or additional data
    private LocalDateTime timestamp;
    private String ipAddress;
    private String deviceInfo;
    
    // Constructors
    public UserActivity() {
        this.timestamp = LocalDateTime.now();
    }
    
    public UserActivity(String username, String activityType, String activityDescription) {
        this();
        this.username = username;
        this.activityType = activityType;
        this.activityDescription = activityDescription;
    }
    
    public UserActivity(String username, String activityType, String activityDescription, String activityData) {
        this(username, activityType, activityDescription);
        this.activityData = activityData;
    }
    
    // Getters and Setters
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getActivityType() {
        return activityType;
    }
    
    public void setActivityType(String activityType) {
        this.activityType = activityType;
    }
    
    public String getActivityDescription() {
        return activityDescription;
    }
    
    public void setActivityDescription(String activityDescription) {
        this.activityDescription = activityDescription;
    }
    
    public String getActivityData() {
        return activityData;
    }
    
    public void setActivityData(String activityData) {
        this.activityData = activityData;
    }
    
    public LocalDateTime getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getIpAddress() {
        return ipAddress;
    }
    
    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }
    
    public String getDeviceInfo() {
        return deviceInfo;
    }
    
    public void setDeviceInfo(String deviceInfo) {
        this.deviceInfo = deviceInfo;
    }
    
    // Utility methods
    public String getFormattedTimestamp() {
        if (timestamp != null) {
            return timestamp.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        }
        return "";
    }
    
    public String getFormattedDate() {
        if (timestamp != null) {
            return timestamp.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        }
        return "";
    }
    
    public String getFormattedTime() {
        if (timestamp != null) {
            return timestamp.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        }
        return "";
    }
    
    @Override
    public String toString() {
        return String.format("UserActivity{id=%d, username='%s', type='%s', description='%s', timestamp=%s}", 
                           id, username, activityType, activityDescription, getFormattedTimestamp());
    }
    
    // Activity Type Constants
    public static class ActivityType {
        public static final String LOGIN = "LOGIN";
        public static final String LOGOUT = "LOGOUT";
        public static final String CREATE_CATEGORY = "CREATE_CATEGORY";
        public static final String EDIT_CATEGORY = "EDIT_CATEGORY";
        public static final String DELETE_CATEGORY = "DELETE_CATEGORY";
        public static final String ADD_EXPENSE = "ADD_EXPENSE";
        public static final String EDIT_EXPENSE = "EDIT_EXPENSE";
        public static final String DELETE_EXPENSE = "DELETE_EXPENSE";
        public static final String UPDATE_ACCOUNT = "UPDATE_ACCOUNT";
        public static final String CHANGE_PASSWORD = "CHANGE_PASSWORD";
        public static final String THEME_CHANGE = "THEME_CHANGE";
        public static final String VIEW_STATISTICS = "VIEW_STATISTICS";
        public static final String EXPORT_DATA = "EXPORT_DATA";
        public static final String IMPORT_DATA = "IMPORT_DATA";
        public static final String USE_CHATBOT = "USE_CHATBOT";
        public static final String VIEW_CATEGORY_DETAIL = "VIEW_CATEGORY_DETAIL";
        public static final String NAVIGATE_PANE = "NAVIGATE_PANE";
        public static final String REFRESH_DATA = "REFRESH_DATA";
        public static final String ADD_INCOME = "ADD_INCOME";
        public static final String SETTINGS_ACCESS = "SETTINGS_ACCESS";
    }
} 