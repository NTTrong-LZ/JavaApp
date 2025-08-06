package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.scene.layout.HBox;
import javafx.scene.layout.AnchorPane;
import javafx.scene.image.Image;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import util.*;
import util.ModernAlert;

public class registerController {

    @FXML
    private TextField txtUsername;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private PasswordField txtConfirmPassword;

    @FXML
    private Button btnRegister;

    @FXML
    private Hyperlink loginLink;

    @FXML
    private Button closeBtn;

    @FXML
    private HBox error_username;

    @FXML
    private HBox error_password;

    @FXML
    private HBox error_confirm;

    @FXML
    private AnchorPane alertContainer;

    @FXML
    public void initialize() {
        // Initialize ModernAlert container
        if (alertContainer != null) {
            ModernAlert.setAlertContainer(alertContainer);
        }
        
        btnRegister.setOnAction(e -> handleRegister());
        txtUsername.setOnAction(e -> handleRegister());
        txtPassword.setOnAction(e -> handleRegister());
        txtConfirmPassword.setOnAction(e -> handleRegister());
        
        if (closeBtn != null) {
            closeBtn.setOnAction(e -> handleClose());
        }
        if (loginLink != null) {
            loginLink.setOnAction(e -> goToLoginPage());
        }

    }

    private void handleRegister() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();
        String confirmPassword = txtConfirmPassword.getText();

        // Reset error states
        hideAllErrors();

        // Validation
        boolean hasError = false;

        if (username.isEmpty()) {
            showError(error_username);
            ModernAlert.showError("Lỗi tên đăng nhập", "Tên đăng nhập không được để trống");
            hasError = true;
        } else if (username.length() < 3) {
            showError(error_username);
            ModernAlert.showError("Lỗi tên đăng nhập", "Tên đăng nhập phải có ít nhất 3 ký tự");
            hasError = true;
        }

        if (password.isEmpty()) {
            showError(error_password);
            ModernAlert.showError("Lỗi mật khẩu", "Mật khẩu không được để trống");
            hasError = true;
        } else if (password.length() < 6) {
            showError(error_password);
            ModernAlert.showError("Lỗi mật khẩu", "Mật khẩu phải có ít nhất 6 ký tự");
            hasError = true;
        }

        if (confirmPassword.isEmpty() || !password.equals(confirmPassword)) {
            showError(error_confirm);
            ModernAlert.showError("Lỗi xác nhận", "Mật khẩu xác nhận không khớp với mật khẩu đã nhập");
            hasError = true;
        }

        if (hasError) {
            return;
        }

        try (Connection conn = util.DatabaseUtil.getConnection()) {
            if (conn == null) {
                ModernAlert.showError("Lỗi kết nối", "Không thể kết nối đến cơ sở dữ liệu");
                return;
            }

            // Check if username already exists
            String checkSql = "SELECT COUNT(*) FROM users WHERE username = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setString(1, username);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                ModernAlert.showError("Tên đăng nhập đã tồn tại", "Tên đăng nhập đã được sử dụng. Vui lòng chọn tên đăng nhập khác.");
                showError(error_username);
                return;
            }

            // Insert new user
            String insertSql = "INSERT INTO users (username, password) VALUES (?, ?)";
            PreparedStatement insertStmt = conn.prepareStatement(insertSql);
            insertStmt.setString(1, username);
            insertStmt.setString(2, password); // In production, hash the password
            insertStmt.executeUpdate();

            ModernAlert.showSuccess("Đăng ký thành công", "Tài khoản đã được tạo thành công! Bạn có thể đăng nhập ngay bây giờ.");
            
            // Delay a bit to show success message before transitioning
            javafx.animation.Timeline timeline = new javafx.animation.Timeline(
                new javafx.animation.KeyFrame(javafx.util.Duration.millis(2000), e -> goToLoginPage())
            );
            timeline.play();
            
        } catch (Exception e) {
            System.err.println("Registration error: " + e.getMessage());
            e.printStackTrace();
            ModernAlert.showError("Lỗi hệ thống", "Đăng ký thất bại: " + e.getMessage());
        }
    }

    private void hideAllErrors() {
        if (error_username != null) error_username.setVisible(false);
        if (error_password != null) error_password.setVisible(false);
        if (error_confirm != null) error_confirm.setVisible(false);
    }

    private void showError(HBox errorBox) {
        if (errorBox != null) {
            errorBox.setVisible(true);
        }
    }

    private void goToLoginPage() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/loginPage.fxml"));
            Stage stage = new Stage();
            // Set application icon
            try {
                Image icon = new Image(getClass().getResourceAsStream("/assets/img/logo.png"));
                stage.getIcons().add(icon);
            } catch (Exception e) {
                System.err.println("Could not load login stage icon: " + e.getMessage());
            }
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("FinanceFlow - Đăng nhập");
            stage.initStyle(StageStyle.UNDECORATED);
            stage.centerOnScreen();
            stage.show();

            // Close current window
            Stage currentStage = (Stage) btnRegister.getScene().getWindow();
            currentStage.close();
            
        } catch (Exception e) {
            System.err.println("Error navigating to login page: " + e.getMessage());
            e.printStackTrace();
            ModernAlert.showError("Lỗi điều hướng", "Không thể chuyển đến trang đăng nhập: " + e.getMessage());
        }
    }

    private void handleClose() {
        try {
            Stage stage = (Stage) closeBtn.getScene().getWindow();
            stage.close();
            System.exit(0);
        } catch (Exception e) {
            System.err.println("Error closing application: " + e.getMessage());
            System.exit(0);
        }
    }
}
