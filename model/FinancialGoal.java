package model;

import java.time.LocalDate;

public class FinancialGoal {
    private int id;
    private String username;
    private String goalType; // "SAVING" or "SPENDING_LIMIT"
    private String title;
    private double targetAmount;
    private double currentAmount;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer relatedCategoryId; // Dùng Integer để cho phép giá trị NULL
    private boolean isCompleted;

    /**
     * Constructor để tạo một mục tiêu mới (chưa có trong CSDL).
     */
    public FinancialGoal(String username, String goalType, String title, double targetAmount, LocalDate startDate, LocalDate endDate, Integer relatedCategoryId) {
        this.username = username;
        this.goalType = goalType;
        this.title = title;
        this.targetAmount = targetAmount;
        this.startDate = startDate;
        this.endDate = endDate;
        this.relatedCategoryId = relatedCategoryId;
        this.currentAmount = 0.0;
        this.isCompleted = false;
    }

    /**
     * Constructor đầy đủ để tải một mục tiêu từ CSDL.
     * FinancialGoalDAO sẽ sử dụng constructor này.
     */
    public FinancialGoal(int id, String username, String goalType, String title, double targetAmount, double currentAmount, LocalDate startDate, LocalDate endDate, Integer relatedCategoryId, boolean isCompleted) {
        this.id = id;
        this.username = username;
        this.goalType = goalType;
        this.title = title;
        this.targetAmount = targetAmount;
        this.currentAmount = currentAmount;
        this.startDate = startDate;
        this.endDate = endDate;
        this.relatedCategoryId = relatedCategoryId;
        this.isCompleted = isCompleted;
    }

    // --- GETTERS ---
    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getGoalType() { return goalType; }
    public String getTitle() { return title; }
    public double getTargetAmount() { return targetAmount; }
    public double getCurrentAmount() { return currentAmount; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public Integer getRelatedCategoryId() { return relatedCategoryId; }
    public boolean isCompleted() { return isCompleted; }

    // --- SETTERS ---
    public void setId(int id) { this.id = id; }
    public void setUsername(String username) { this.username = username; }
    public void setGoalType(String goalType) { this.goalType = goalType; }
    public void setTitle(String title) { this.title = title; }
    public void setTargetAmount(double targetAmount) { this.targetAmount = targetAmount; }
    public void setCurrentAmount(double currentAmount) { this.currentAmount = currentAmount; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public void setRelatedCategoryId(Integer relatedCategoryId) { this.relatedCategoryId = relatedCategoryId; }
    public void setCompleted(boolean completed) { isCompleted = completed; }


    // --- Phương thức tiện ích ---
    public double getProgressPercentage() {
        if (targetAmount <= 0) return 0;
        double progress = (currentAmount / targetAmount) * 100;
        // Với mục tiêu giới hạn chi tiêu, tiến độ vượt 100% vẫn hiển thị đúng
        if ("SPENDING_LIMIT".equals(goalType)) {
            return progress;
        }
        return Math.min(progress, 100.0); // Không vượt quá 100% cho mục tiêu tiết kiệm
    }

    public String getFormattedTargetAmount() {
        return String.format("%,.0f VNĐ", targetAmount);
    }

    public String getFormattedCurrentAmount() {
        return String.format("%,.0f VNĐ", currentAmount);
    }
}