package util;

import model.ChatMessage;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ChatMessageDAO {
    
    // Create chat_messages table if not exists
    public static void createChatMessagesTable() {
        String sql = """
            CREATE TABLE IF NOT EXISTS chat_messages (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL,
                message TEXT NOT NULL,
                message_type TEXT NOT NULL CHECK (message_type IN ('USER', 'BOT')),
                created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (username) REFERENCES users(username)
            )
        """;
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement()) {
            
            stmt.execute(sql);
            System.out.println("Chat messages table created successfully");
            
        } catch (SQLException e) {
            System.err.println("Error creating chat messages table: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Insert a new chat message
    public static boolean insertChatMessage(ChatMessage chatMessage) {
        String sql = """
            INSERT INTO chat_messages (username, message, message_type, created_at)
            VALUES (?, ?, ?, ?)
        """;
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, chatMessage.getUsername());
            pstmt.setString(2, chatMessage.getMessage());
            pstmt.setString(3, chatMessage.getMessageType());
            pstmt.setTimestamp(4, Timestamp.valueOf(chatMessage.getCreatedAt()));
            
            int affectedRows = pstmt.executeUpdate();
            
            if (affectedRows > 0) {
                ResultSet generatedKeys = pstmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    chatMessage.setId(generatedKeys.getInt(1));
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error inserting chat message: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    // Get all chat messages for a specific user within the last 24 hours
    public static List<ChatMessage> getChatMessagesForUser(String username) {
        String sql = """
            SELECT id, username, message, message_type, created_at
            FROM chat_messages
            WHERE username = ? AND created_at >= datetime('now', '-1 day')
            ORDER BY created_at ASC
        """;
        
        List<ChatMessage> messages = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                ChatMessage message = new ChatMessage(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("message"),
                    rs.getString("message_type"),
                    rs.getTimestamp("created_at").toLocalDateTime()
                );
                messages.add(message);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting chat messages for user: " + e.getMessage());
            e.printStackTrace();
        }
        
        return messages;
    }
    
    // Get recent chat messages for a user (last N messages)
    public static List<ChatMessage> getRecentChatMessages(String username, int limit) {
        String sql = """
            SELECT id, username, message, message_type, created_at
            FROM chat_messages
            WHERE username = ? AND created_at >= datetime('now', '-1 day')
            ORDER BY created_at DESC
            LIMIT ?
        """;
        
        List<ChatMessage> messages = new ArrayList<>();
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setInt(2, limit);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                ChatMessage message = new ChatMessage(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("message"),
                    rs.getString("message_type"),
                    rs.getTimestamp("created_at").toLocalDateTime()
                );
                messages.add(message);
            }
            
            // Reverse to get chronological order
            java.util.Collections.reverse(messages);
            
        } catch (SQLException e) {
            System.err.println("Error getting recent chat messages: " + e.getMessage());
            e.printStackTrace();
        }
        
        return messages;
    }
    
    // Delete old chat messages (older than 24 hours)
    public static int deleteOldChatMessages() {
        String sql = "DELETE FROM chat_messages WHERE created_at < datetime('now', '-1 day')";
        
        try (Connection conn = DatabaseUtil.getConnection();
             Statement stmt = conn.createStatement()) {
            
            int deletedRows = stmt.executeUpdate(sql);
            System.out.println("Deleted " + deletedRows + " old chat messages");
            return deletedRows;
            
        } catch (SQLException e) {
            System.err.println("Error deleting old chat messages: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 0;
    }
    
    // Delete all chat messages for a specific user
    public static boolean deleteChatMessagesForUser(String username) {
        String sql = "DELETE FROM chat_messages WHERE username = ?";
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            int affectedRows = pstmt.executeUpdate();
            
            System.out.println("Deleted " + affectedRows + " chat messages for user: " + username);
            return affectedRows > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting chat messages for user: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    // Get chat message count for a user
    public static int getChatMessageCount(String username) {
        String sql = """
            SELECT COUNT(*) as count
            FROM chat_messages
            WHERE username = ? AND created_at >= datetime('now', '-1 day')
        """;
        
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("count");
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting chat message count: " + e.getMessage());
            e.printStackTrace();
        }
        
        return 0;
    }
    
    // Check if user has any chat history
    public static boolean hasExistingChatHistory(String username) {
        return getChatMessageCount(username) > 0;
    }
} 