package util;

import model.UserActivity;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UserActivityDAO {
    
    /**
     * Create user_activities table if it doesn't exist
     */
    public static void createUserActivitiesTable() {
        String sql = """
            CREATE TABLE IF NOT EXISTS user_activities (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL,
                activity_type TEXT NOT NULL,
                activity_description TEXT,
                activity_data TEXT,
                timestamp DATETIME DEFAULT CURRENT_TIMESTAMP,
                ip_address TEXT,
                device_info TEXT,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP
            )
        """;
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.execute(sql);
            
            // Create indexes for better performance
            String indexSql1 = "CREATE INDEX IF NOT EXISTS idx_user_activities_username ON user_activities(username)";
            String indexSql2 = "CREATE INDEX IF NOT EXISTS idx_user_activities_type ON user_activities(activity_type)";
            String indexSql3 = "CREATE INDEX IF NOT EXISTS idx_user_activities_timestamp ON user_activities(timestamp)";
            
            stmt.execute(indexSql1);
            stmt.execute(indexSql2);
            stmt.execute(indexSql3);
            
            System.out.println("✓ User activities table and indexes created successfully");
            
        } catch (SQLException e) {
            System.err.println("Error creating user_activities table: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Insert a new user activity
     */
    public static boolean insertActivity(UserActivity activity) {
        String sql = """
            INSERT INTO user_activities 
            (username, activity_type, activity_description, activity_data, timestamp, ip_address, device_info)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, activity.getUsername());
            pstmt.setString(2, activity.getActivityType());
            pstmt.setString(3, activity.getActivityDescription());
            pstmt.setString(4, activity.getActivityData());
            pstmt.setTimestamp(5, activity.getTimestamp() != null ? 
                Timestamp.valueOf(activity.getTimestamp()) : 
                Timestamp.valueOf(LocalDateTime.now()));
            pstmt.setString(6, activity.getIpAddress());
            pstmt.setString(7, activity.getDeviceInfo());
            
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Get generated ID
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        activity.setId(generatedKeys.getLong(1));
                    }
                }
                System.out.println("✓ Activity logged: " + activity.getActivityType() + " - " + activity.getActivityDescription());
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error inserting user activity: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Get all activities for a specific user
     */
    public static List<UserActivity> getUserActivities(String username) {
        return getUserActivities(username, 100); // Default limit of 100
    }
    
    /**
     * Get activities for a specific user with limit
     */
    public static List<UserActivity> getUserActivities(String username, int limit) {
        List<UserActivity> activities = new ArrayList<>();
        String sql = """
            SELECT * FROM user_activities 
            WHERE username = ? 
            ORDER BY timestamp DESC 
            LIMIT ?
        """;
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setInt(2, limit);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                UserActivity activity = new UserActivity();
                activity.setId(rs.getLong("id"));
                activity.setUsername(rs.getString("username"));
                activity.setActivityType(rs.getString("activity_type"));
                activity.setActivityDescription(rs.getString("activity_description"));
                activity.setActivityData(rs.getString("activity_data"));
                
                Timestamp timestamp = rs.getTimestamp("timestamp");
                if (timestamp != null) {
                    activity.setTimestamp(timestamp.toLocalDateTime());
                }
                
                activity.setIpAddress(rs.getString("ip_address"));
                activity.setDeviceInfo(rs.getString("device_info"));
                
                activities.add(activity);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting user activities: " + e.getMessage());
        }
        
        return activities;
    }
    
    /**
     * Get activities by type for a specific user
     */
    public static List<UserActivity> getUserActivitiesByType(String username, String activityType) {
        List<UserActivity> activities = new ArrayList<>();
        String sql = """
            SELECT * FROM user_activities 
            WHERE username = ? AND activity_type = ? 
            ORDER BY timestamp DESC 
            LIMIT 50
        """;
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, activityType);
            
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                UserActivity activity = new UserActivity();
                activity.setId(rs.getLong("id"));
                activity.setUsername(rs.getString("username"));
                activity.setActivityType(rs.getString("activity_type"));
                activity.setActivityDescription(rs.getString("activity_description"));
                activity.setActivityData(rs.getString("activity_data"));
                
                Timestamp timestamp = rs.getTimestamp("timestamp");
                if (timestamp != null) {
                    activity.setTimestamp(timestamp.toLocalDateTime());
                }
                
                activity.setIpAddress(rs.getString("ip_address"));
                activity.setDeviceInfo(rs.getString("device_info"));
                
                activities.add(activity);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting user activities by type: " + e.getMessage());
        }
        
        return activities;
    }
    
    /**
     * Get activity count for a user
     */
    public static int getActivityCount(String username) {
        String sql = "SELECT COUNT(*) as count FROM user_activities WHERE username = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count");
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting activity count: " + e.getMessage());
        }
        
        return 0;
    }
    
    /**
     * Get activity count by type for a user
     */
    public static int getActivityCountByType(String username, String activityType) {
        String sql = "SELECT COUNT(*) as count FROM user_activities WHERE username = ? AND activity_type = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, activityType);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count");
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting activity count by type: " + e.getMessage());
        }
        
        return 0;
    }
    
    /**
     * Get recent activities (last 24 hours)
     */
    public static List<UserActivity> getRecentActivities(String username) {
        List<UserActivity> activities = new ArrayList<>();
        String sql = """
            SELECT * FROM user_activities 
            WHERE username = ? AND timestamp >= datetime('now', '-1 day')
            ORDER BY timestamp DESC
        """;
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                UserActivity activity = new UserActivity();
                activity.setId(rs.getLong("id"));
                activity.setUsername(rs.getString("username"));
                activity.setActivityType(rs.getString("activity_type"));
                activity.setActivityDescription(rs.getString("activity_description"));
                activity.setActivityData(rs.getString("activity_data"));
                
                Timestamp timestamp = rs.getTimestamp("timestamp");
                if (timestamp != null) {
                    activity.setTimestamp(timestamp.toLocalDateTime());
                }
                
                activity.setIpAddress(rs.getString("ip_address"));
                activity.setDeviceInfo(rs.getString("device_info"));
                
                activities.add(activity);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting recent activities: " + e.getMessage());
        }
        
        return activities;
    }
    
    /**
     * Clean up old activities (older than specified days)
     */
    public static int cleanupOldActivities(int daysToKeep) {
        String sql = "DELETE FROM user_activities WHERE timestamp < datetime('now', '-' || ? || ' days')";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, daysToKeep);
            int rowsDeleted = pstmt.executeUpdate();
            
            if (rowsDeleted > 0) {
                System.out.println("✓ Cleaned up " + rowsDeleted + " old activities (older than " + daysToKeep + " days)");
            }
            
            return rowsDeleted;
            
        } catch (SQLException e) {
            System.err.println("Error cleaning up old activities: " + e.getMessage());
        }
        
        return 0;
    }
    
    /**
     * Delete all activities for a specific user
     */
    public static boolean deleteUserActivities(String username) {
        String sql = "DELETE FROM user_activities WHERE username = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            int rowsDeleted = pstmt.executeUpdate();
            
            System.out.println("✓ Deleted " + rowsDeleted + " activities for user: " + username);
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error deleting user activities: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Get activity statistics for a user
     */
    public static ActivityStatistics getActivityStatistics(String username) {
        ActivityStatistics stats = new ActivityStatistics();
        
        String sql = """
            SELECT 
                activity_type,
                COUNT(*) as count,
                MAX(timestamp) as last_activity
            FROM user_activities 
            WHERE username = ? 
            GROUP BY activity_type
            ORDER BY count DESC
        """;
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                String activityType = rs.getString("activity_type");
                int count = rs.getInt("count");
                Timestamp lastActivity = rs.getTimestamp("last_activity");
                
                stats.addActivityTypeCount(activityType, count);
                if (lastActivity != null) {
                    stats.setLastActivityTime(activityType, lastActivity.toLocalDateTime());
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting activity statistics: " + e.getMessage());
        }
        
        return stats;
    }
    
    /**
     * Activity statistics helper class
     */
    public static class ActivityStatistics {
        private java.util.Map<String, Integer> activityTypeCounts = new java.util.HashMap<>();
        private java.util.Map<String, LocalDateTime> lastActivityTimes = new java.util.HashMap<>();
        
        public void addActivityTypeCount(String activityType, int count) {
            activityTypeCounts.put(activityType, count);
        }
        
        public void setLastActivityTime(String activityType, LocalDateTime time) {
            lastActivityTimes.put(activityType, time);
        }
        
        public int getActivityCount(String activityType) {
            return activityTypeCounts.getOrDefault(activityType, 0);
        }
        
        public LocalDateTime getLastActivityTime(String activityType) {
            return lastActivityTimes.get(activityType);
        }
        
        public java.util.Map<String, Integer> getAllActivityCounts() {
            return new java.util.HashMap<>(activityTypeCounts);
        }
        
        public int getTotalActivities() {
            return activityTypeCounts.values().stream().mapToInt(Integer::intValue).sum();
        }
    }
} 