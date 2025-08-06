package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import util.AccountManager;
import util.UserAccountDAO;
import util.ModernAlert;
import controller.loginController;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public class SettingController {
    
    @FXML private Button themeToggleBtn;
    @FXML private FontAwesomeIcon themeToggleIcon;
    @FXML private Button closeBtn;
    
    // Account Management FXML elements
    @FXML private Label accountDisplayNameLabel;
    @FXML private Label accountCreatedLabel;
    @FXML private Label accountDaysActiveLabel;
    @FXML private Label accountEfficiencyScoreLabel;
    @FXML private Button editNameBtn;
    
    private Stage settingStage;
    private mainController parentController;
    
    @FXML
    public void initialize() {
        System.out.println("SettingController initialization started");
        
        // Thiết lập sự kiện cho nút toggle theme
        if (themeToggleBtn != null) {
            themeToggleBtn.setOnAction(e -> handleThemeToggle());
        }
        
        // Thiết lập sự kiện cho nút chỉnh sửa tên
        if (editNameBtn != null) {
            editNameBtn.setOnAction(e -> handleEditAccountName());
        }
        
        // Cập nhật trạng thái của nút theme dựa trên preference hiện tại
        updateThemeToggleButton();
        
        // Load account information
        loadAccountInformation();
        
        System.out.println("SettingController initialization completed");
    }
    
    public void setParentController(mainController parentController) {
        this.parentController = parentController;
        // Update button when parent controller is set
        Platform.runLater(() -> updateThemeToggleButton());
    }
    
    public void setStage(Stage stage) {
        this.settingStage = stage;
    }
    
    @FXML
    private void handleThemeToggle() {
        // Gọi method toggle theme từ main controller
        if (parentController != null) {
            parentController.handleThemeToggleFromSetting();
        }
        
        // Cập nhật button sau khi toggle
        Platform.runLater(() -> updateThemeToggleButton());
    }
    
    @FXML
    private void handleEditAccountName() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Chỉnh sửa tên tài khoản");
        dialog.setHeaderText("Nhập tên hiển thị mới:");
        dialog.setContentText("Tên:");
        
        // Lấy tên hiện tại để hiển thị trong dialog
        String currentName = accountDisplayNameLabel.getText();
        if (!"User".equals(currentName)) {
            dialog.getEditor().setText(currentName);
        }
        
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(name -> {
            if (name.trim().isEmpty()) {
                ModernAlert.showWarning("Lỗi", "Tên tài khoản không được để trống!");
                return;
            }
            
            if (name.trim().length() > 50) {
                ModernAlert.showWarning("Lỗi", "Tên tài khoản không được quá 50 ký tự!");
                return;
            }
            
            // Cập nhật tên trong database
            if (updateAccountName(name.trim())) {
                accountDisplayNameLabel.setText(name.trim());
                ModernAlert.showSuccess("Thành công", "Tên tài khoản đã được cập nhật!");
                
                // Refresh parent controller if available
                if (parentController != null) {
                    parentController.refreshAccountInformation();
                }
            } else {
                ModernAlert.showError("Lỗi", "Không thể cập nhật tên tài khoản!");
            }
        });
    }
    
    private boolean updateAccountName(String newName) {
        try {
            String username = loginController.loggedInUsername;
            if (username == null) return false;
            
            UserAccountDAO.UserProfileData profile = UserAccountDAO.getUserProfile(username);
            if (profile != null) {
                profile.displayName = newName;
                return UserAccountDAO.updateUserProfile(profile);
            }
        } catch (Exception e) {
            System.err.println("Error updating account name: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    private void loadAccountInformation() {
        try {
            String username = loginController.loggedInUsername;
            if (username == null) {
                setDefaultAccountInfo();
                return;
            }
            
            // Initialize profile if not exists
            UserAccountDAO.initializeUserProfile(username);
            
            UserAccountDAO.UserProfileData profile = UserAccountDAO.getUserProfile(username);
            if (profile != null) {
                updateAccountDisplay(profile);
            } else {
                setDefaultAccountInfo();
            }
            
        } catch (Exception e) {
            System.err.println("Error loading account information: " + e.getMessage());
            e.printStackTrace();
            setDefaultAccountInfo();
        }
    }
    
    private void updateAccountDisplay(UserAccountDAO.UserProfileData profile) {
        Platform.runLater(() -> {
            try {
                // Tên tài khoản - mặc định là "User" nếu chưa có
                String displayName = (profile.displayName != null && !profile.displayName.trim().isEmpty()) 
                    ? profile.displayName : "User";
                if (accountDisplayNameLabel != null) {
                    accountDisplayNameLabel.setText(displayName);
                }
                
                // Ngày tạo tài khoản
                if (accountCreatedLabel != null && profile.createdDate != null) {
                    String formattedDate = profile.createdDate.format(
                        DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                    accountCreatedLabel.setText(formattedDate);
                }
                
            } catch (Exception e) {
                System.err.println("Error updating account display: " + e.getMessage());
                setDefaultAccountInfo();
            }
        });
    }
    
    private void setDefaultAccountInfo() {
        Platform.runLater(() -> {
            if (accountDisplayNameLabel != null) {
                accountDisplayNameLabel.setText("User");
            }
            if (accountCreatedLabel != null) {
                String today = java.time.LocalDate.now().format(
                    DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                accountCreatedLabel.setText(today);
            }
            if (accountDaysActiveLabel != null) {
                accountDaysActiveLabel.setText("0 ngày");
            }
            if (accountEfficiencyScoreLabel != null) {
                accountEfficiencyScoreLabel.setText("Chưa đánh giá");
            }
        });
    }
    
    @FXML
    private void handleClose() {
        if (settingStage != null) {
            settingStage.close();
        }
    }
    
    private void updateThemeToggleButton() {
        // Lấy theme preference hiện tại
        boolean isDarkTheme = AccountManager.getThemePreference();
        
        if (themeToggleBtn != null && themeToggleIcon != null) {
            if (isDarkTheme) {
                themeToggleIcon.setGlyphName("SUN_ALT");
            } else {
                themeToggleIcon.setGlyphName("MOON_ALT");
            }
        }
    }
    
    // Method để refresh account information khi được gọi từ bên ngoài
    public void refreshAccountInformation() {
        loadAccountInformation();
    }
} 