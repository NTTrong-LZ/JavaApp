package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

public class ChatMessage {
    private int id;
    private String username;
    private String message;
    private String messageType; // "USER" or "BOT"
    private LocalDateTime createdAt;
    
    // Constants for message types
    public static final String USER_MESSAGE = "USER";
    public static final String BOT_MESSAGE = "BOT";
    
    // Constructors
    public ChatMessage() {
        this.createdAt = LocalDateTime.now();
    }
    
    public ChatMessage(String username, String message, String messageType) {
        this.username = username;
        this.message = message;
        this.messageType = messageType;
        this.createdAt = LocalDateTime.now();
    }
    
    public ChatMessage(int id, String username, String message, String messageType, LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.message = message;
        this.messageType = messageType;
        this.createdAt = createdAt;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public String getMessageType() {
        return messageType;
    }
    
    public void setMessageType(String messageType) {
        this.messageType = messageType;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    // Utility methods
    public String getFormattedTime() {
        if (createdAt == null) return "";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        return createdAt.format(formatter);
    }
    
    public String getFormattedDateTime() {
        if (createdAt == null) return "";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
        return createdAt.format(formatter);
    }
    
    public String getFormattedDate() {
        if (createdAt == null) return "";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return createdAt.format(formatter);
    }
    
    public boolean isUserMessage() {
        return USER_MESSAGE.equals(messageType);
    }
    
    public boolean isBotMessage() {
        return BOT_MESSAGE.equals(messageType);
    }
    
    // Validation methods
    public boolean isValid() {
        return username != null && !username.trim().isEmpty() &&
               message != null && !message.trim().isEmpty() &&
               (USER_MESSAGE.equals(messageType) || BOT_MESSAGE.equals(messageType)) &&
               createdAt != null;
    }
    
    public boolean isMessageTooLong() {
        return message != null && message.length() > 1000;
    }
    
    public boolean isOlderThan(int hours) {
        if (createdAt == null) return true;
        return createdAt.isBefore(LocalDateTime.now().minusHours(hours));
    }
    
    @Override
    public String toString() {
        return "ChatMessage{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", message='" + (message != null && message.length() > 50 ? 
                    message.substring(0, 50) + "..." : message) + '\'' +
                ", messageType='" + messageType + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        ChatMessage that = (ChatMessage) obj;
        return id == that.id &&
               Objects.equals(username, that.username) &&
               Objects.equals(message, that.message) &&
               Objects.equals(messageType, that.messageType) &&
               Objects.equals(createdAt, that.createdAt);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, username, message, messageType, createdAt);
    }
} 