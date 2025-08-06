package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Income {
    private int id;
    private String username;
    private String name;
    private String type; // "Hàng tháng", "Hàng tuần", "Một lần"
    private double amount;
    private LocalDateTime createdAt;
    
    // Static counter for auto-generating IDs
    private static int nextId = 1;
    
    // Constructor for new income
    public Income(String username, String name, String type, double amount) {
        this.id = nextId++;
        this.username = username;
        this.name = name;
        this.type = type;
        this.amount = amount;
        this.createdAt = LocalDateTime.now();
    }
    
    // Constructor for loading from database
    public Income(int id, String username, String name, String type, double amount, LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.name = name;
        this.type = type;
        this.amount = amount;
        this.createdAt = createdAt;
        
        // Update nextId to avoid conflicts
        if (id >= nextId) {
            nextId = id + 1;
        }
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public double getAmount() {
        return amount;
    }
    
    public void setAmount(double amount) {
        this.amount = amount;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    // Formatted methods for UI display
    public String getFormattedAmount() {
        return String.format("%,.0f VNĐ", amount);
    }
    
    public String getFormattedDate() {
        return createdAt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }
    
    public String getFormattedDateTime() {
        return createdAt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
    
    // Calculate monthly equivalent for different income types
    public double getMonthlyEquivalent() {
        switch (type) {
            case "Hàng tháng":
                return amount;
            case "Hàng tuần":
                return amount * 4.33; // Average weeks per month
            case "Một lần":
                return amount / 12; // Spread over 12 months
            default:
                return amount;
        }
    }
    
    public String getFormattedMonthlyEquivalent() {
        return String.format("%,.0f VNĐ/tháng", getMonthlyEquivalent());
    }
    
    // Status for UI
    public String getIncomeStatus() {
        if (amount >= 10000000) return "Cao";
        else if (amount >= 5000000) return "Trung bình";
        else if (amount >= 1000000) return "Thấp";
        else return "Rất thấp";
    }
    
    @Override
    public String toString() {
        return String.format("Income{id=%d, username='%s', name='%s', type='%s', amount=%.0f, createdAt=%s}", 
                            id, username, name, type, amount, createdAt);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Income income = (Income) obj;
        return id == income.id;
    }
    
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
} 