package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import util.ModernAlert;
import util.ValidationUtil;
import util.CategoryDAO;
import model.Category;
import controller.loginController; // ADDED: Import loginController để lấy username

public class CategoryModalController {
    
    @FXML private TextField categoryNameField;
    @FXML private TextField budgetAmountField;
    @FXML private Button colorBtn1;
    @FXML private Button colorBtn2; 
    @FXML private Button colorBtn3;
    @FXML private Button colorBtn4;
    @FXML private Button colorBtn5;
    @FXML private Button cancelBtn;
    @FXML private Button saveBtn;
    
    private String selectedColor = "#3b82f6"; // Default blue
    private Category resultCategory = null;
    private mainController parentController;
    
    @FXML
    public void initialize() {
        // Add input validation
        ValidationUtil.setupCurrencyField(budgetAmountField);
        
        // Set default selected color
        selectColorButton(colorBtn1);
    }
    
    public void setParentController(mainController controller) {
        this.parentController = controller;
    }
    
    @FXML
    private void selectColor(javafx.event.ActionEvent event) {
        Button clickedButton = (Button) event.getSource();
        
        // Add selection to clicked button and set color
        if (clickedButton == colorBtn1) {
            selectColorButton(colorBtn1);
            selectedColor = "#3b82f6"; // Blue
        } else if (clickedButton == colorBtn2) {
            selectColorButton(colorBtn2);
            selectedColor = "#22c55e"; // Green
        } else if (clickedButton == colorBtn3) {
            selectColorButton(colorBtn3);
            selectedColor = "#f59e0b"; // Orange
        } else if (clickedButton == colorBtn4) {
            selectColorButton(colorBtn4);
            selectedColor = "#ef4444"; // Red
        } else if (clickedButton == colorBtn5) {
            selectColorButton(colorBtn5);
            selectedColor = "#8b5cf6"; // Purple
        }
    }
    
    private void selectColorButton(Button button) {
        // Remove selection from all
        colorBtn1.getStyleClass().removeAll("selected");
        colorBtn2.getStyleClass().removeAll("selected");
        colorBtn3.getStyleClass().removeAll("selected");
        colorBtn4.getStyleClass().removeAll("selected");
        colorBtn5.getStyleClass().removeAll("selected");
        
        // Add selection to specified button
        button.getStyleClass().add("selected");
    }
    
    @FXML
    private void handleSave() {
        System.out.println("=== CATEGORY MODAL SAVE STARTED ===");
        
        // Validate inputs
        String categoryName = categoryNameField.getText().trim();
        String budgetText = budgetAmountField.getText().trim();
        
        // CHANGED: Get the logged-in username with better error handling
        String username = loginController.loggedInUsername;
        System.out.println("Current logged in username: '" + username + "'");

        if (username == null || username.trim().isEmpty()) {
            System.err.println("ERROR: No logged in user found");
            ModernAlert.showError("Lỗi hệ thống", 
                "Không thể xác định người dùng đang đăng nhập.\n" +
                "Vui lòng đăng xuất và đăng nhập lại.\n\n" +
                "Debug info: loggedInUsername = " + username);
            return;
        }
        
        System.out.println("Username validation passed: " + username);
        
        if (categoryName.isEmpty()) {
            System.err.println("ERROR: Empty category name");
            ModernAlert.showWarning("Lỗi nhập liệu", "Vui lòng nhập tên danh mục");
            categoryNameField.requestFocus();
            return;
        }
        
        if (budgetText.isEmpty()) {
            System.err.println("ERROR: Empty budget amount");
            ModernAlert.showWarning("Lỗi nhập liệu", "Vui lòng nhập ngân sách dự định");
            budgetAmountField.requestFocus();
            return;
        }
        
        System.out.println("Input validation passed - Name: '" + categoryName + "', Budget: '" + budgetText + "'");
        
        try {
            double budgetAmount = Double.parseDouble(budgetText.replace(",", ""));
            if (budgetAmount <= 0) {
                System.err.println("ERROR: Invalid budget amount: " + budgetAmount);
                ModernAlert.showWarning("Lỗi nhập liệu", "Ngân sách phải lớn hơn 0");
                budgetAmountField.requestFocus();
                return;
            }
            
            System.out.println("Budget validation passed: " + budgetAmount);
            
            // CHANGED: Create new category with username
            System.out.println("Creating category object...");
            resultCategory = new Category(categoryName, budgetAmount, selectedColor, username);
            System.out.println("Category object created: " + categoryName + " for user: " + username);
            
            // CHANGED: Save to database with username
            System.out.println("Saving to database via CategoryDAO...");
            boolean saved = CategoryDAO.insertCategory(resultCategory, username);
            System.out.println("CategoryDAO.insertCategory result: " + saved);
            
            if (saved) {
                System.out.println("✓ Category saved successfully to database");
                
                // Notify parent to reload data from database
                if (parentController != null) {
                    System.out.println("Notifying parent controller to reload categories...");
                    parentController.loadCategoriesFromDatabase();
                } else {
                    System.err.println("WARNING: Parent controller is null");
                }
                
                ModernAlert.showSuccess("Thành công", "Đã thêm danh mục mới: " + categoryName);
                
                // Close the modal
                Stage stage = (Stage) saveBtn.getScene().getWindow();
                stage.close();
                
                System.out.println("✓ Category modal completed successfully");
            } else {
                System.err.println("✗ CategoryDAO.insertCategory returned false");
                ModernAlert.showError("Lỗi", "Không thể lưu danh mục vào cơ sở dữ liệu.\nVui lòng kiểm tra kết nối database.");
            }
            
        } catch (NumberFormatException e) {
            System.err.println("ERROR: Invalid number format: " + e.getMessage());
            ModernAlert.showError("Lỗi nhập liệu", "Vui lòng nhập số tiền hợp lệ");
            budgetAmountField.requestFocus();
        } catch (Exception e) {
            System.err.println("ERROR: Unexpected error during category save: " + e.getMessage());
            e.printStackTrace();
            ModernAlert.showError("Lỗi hệ thống", 
                "Có lỗi xảy ra khi lưu danh mục:\n" + e.getMessage() + 
                "\n\nVui lòng thử lại hoặc liên hệ hỗ trợ.");
        }
        
        System.out.println("=== CATEGORY MODAL SAVE COMPLETED ===");
    }
    
    @FXML
    private void handleCancel() {
        Stage stage = (Stage) cancelBtn.getScene().getWindow();
        stage.close();
    }
    
    public Category getResult() {
        return resultCategory;
    }
}