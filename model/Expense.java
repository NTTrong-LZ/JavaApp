package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Expense {
    private int id;
    private int categoryId;
    private double amount;
    private String description;
    private LocalDateTime createdAt;
    private String username;
    
    // Static counter for auto-generating IDs
    private static int nextId = 1;
    
    // Constructor for new expense
    public Expense(int categoryId, double amount, String description, String username) {
        this.id = nextId++;
        this.categoryId = categoryId;
        this.amount = amount;
        this.description = description;
        this.createdAt = LocalDateTime.now();
        this.username = username;
    }
    
    // Constructor for new expense without username (backward compatibility)
    public Expense(int categoryId, double amount, String description) {
        this.id = nextId++;
        this.categoryId = categoryId;
        this.amount = amount;
        this.description = description;
        this.createdAt = LocalDateTime.now();
        this.username = null; // Will be set from current logged in user
    }
    
    // Constructor for loading from database
    public Expense(int id, int categoryId, double amount, String description, LocalDateTime createdAt, String username) {
        this.id = id;
        this.categoryId = categoryId;
        this.amount = amount;
        this.description = description;
        this.createdAt = createdAt;
        this.username = username;
        
        // Update nextId to avoid conflicts
        if (id >= nextId) {
            nextId = id + 1;
        }
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public int getCategoryId() {
        return categoryId;
    }
    
    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }
    
    public double getAmount() {
        return amount;
    }
    
    public void setAmount(double amount) {
        this.amount = amount;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    // Formatted methods
    public String getFormattedAmount() {
        return String.format("%,.0f VNĐ", amount);
    }
    
    public String getFormattedDate() {
        return createdAt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
    
    public String getFormattedDateTime() {
        return createdAt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
    
    @Override
    public String toString() {
        return String.format("Expense{id=%d, categoryId=%d, amount=%.0f, description='%s', createdAt=%s}", 
                            id, categoryId, amount, description, getFormattedDateTime());
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Expense expense = (Expense) obj;
        return id == expense.id;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}