package model;

import java.util.Objects;

public class Category {
    private int id; // ID sẽ được quản lý bởi CSDL
    private String name;
    private double budgetAmount;
    private double spentAmount;
    private String color;
    private String username; // ADDED: Trường để lưu người dùng sở hữu danh mục

    // REMOVED: Đã loại bỏ bộ đếm ID tĩnh để CSDL quản lý ID
    // private static int nextId = 1;
    
    // CHANGED: Constructor để tạo category mới, không còn tự gán ID
    // Cần có username để biết ai là người tạo
    public Category(String name, double budgetAmount, String color, String username) {
        this.name = name;
        this.budgetAmount = budgetAmount;
        this.spentAmount = 0.0;
        this.color = color;
        this.username = username;
    }
    
    // CHANGED: Constructor để tải category từ CSDL, bao gồm cả username
    public Category(int id, String name, double budgetAmount, double spentAmount, String color, String username) {
        this.id = id;
        this.name = name;
        this.budgetAmount = budgetAmount;
        this.spentAmount = spentAmount;
        this.color = color;
        this.username = username;
        // REMOVED: Không cần cập nhật nextId nữa
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    // ADDED: Setter cho ID, hữu ích khi lấy ID được tạo tự động từ CSDL trả về
    public void setId(int id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public double getBudgetAmount() {
        return budgetAmount;
    }
    
    public void setBudgetAmount(double budgetAmount) {
        this.budgetAmount = budgetAmount;
    }
    
    public double getSpentAmount() {
        return spentAmount;
    }
    
    public void setSpentAmount(double spentAmount) {
        this.spentAmount = spentAmount;
    }
    
    public void addSpent(double amount) {
        this.spentAmount += amount;
    }
    
    public String getColor() {
        return color;
    }
    
    public void setColor(String color) {
        this.color = color;
    }

    // ADDED: Getter và Setter cho username
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
    
    // Calculated properties (Không thay đổi)
    public double getRemainingAmount() {
        return budgetAmount - spentAmount;
    }
    
    public double getSpentPercentage() {
        if (budgetAmount <= 0) return 0; // Tránh chia cho 0
        double percentage = (spentAmount / budgetAmount) * 100;
        return Math.min(percentage, 100.0); // Không hiển thị quá 100%
    }
    
    public boolean isOverBudget() {
        return spentAmount > budgetAmount;
    }
    
    public String getFormattedBudget() {
        return String.format("%,.0f VNĐ", budgetAmount);
    }
    
    public String getFormattedSpent() {
        return String.format("%,.0f VNĐ", spentAmount);
    }
    
    public String getFormattedRemaining() {
        return String.format("%,.0f VNĐ", getRemainingAmount());
    }
    
    // CHANGED: Cập nhật toString để bao gồm cả username
    @Override
    public String toString() {
        return String.format("Category{id=%d, name='%s', budget=%.0f, spent=%.0f, color='%s', username='%s'}", 
                            id, name, budgetAmount, spentAmount, color, username);
    }
    
    // CHANGED: Cập nhật equals để so sánh cả id và username
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Category category = (Category) obj;
        return id == category.id && Objects.equals(username, category.username);
    }
    
    // CHANGED: Cập nhật hashCode để bao gồm cả id và username
    @Override
    public int hashCode() {
        return Objects.hash(id, username);
    }
}