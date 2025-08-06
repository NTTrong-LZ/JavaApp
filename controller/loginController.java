package controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.geometry.Pos;
import javafx.stage.Modality;
import javafx.stage.StageStyle;
import javafx.concurrent.Task;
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

import java.util.ArrayList;

import javafx.stage.StageStyle;
import javafx.concurrent.Task;
import javafx.animation.FadeTransition;
import javafx.util.Duration;
import javafx.application.Platform;

import java.util.concurrent.CompletableFuture;

public class loginController {
    private void setStageIcon(Stage stage) {
        try {
            Image icon = new Image(getClass().getResourceAsStream("/assets/img/logo.png"));
            stage.getIcons().add(icon);
        } catch (Exception e) {
            System.err.println("Could not load stage icon: " + e.getMessage());
        }
    }

    @FXML
    private TextField txtUsername;
    @FXML
    private PasswordField txtPassword;
    @FXML
    private HBox error_UserName;
    @FXML
    private HBox error_password;
    @FXML
    private Button btnLogin;
    @FXML
    private Hyperlink registerLink;
    @FXML
    private Button closeBtn;

    // Danh sách người dùng giả lập
    public static String loggedInRole;
    public static String loggedInUsername;
    private static boolean databaseInitialized = false;

    @FXML
    public void initialize() {
        if (!databaseInitialized) {
            initializeDatabase();
            databaseInitialized = true;
        }
        btnLogin.setOnAction(e -> handleLogin());
        txtUsername.setOnAction(e -> handleLogin());
        txtPassword.setOnAction(e -> handleLogin());
        registerLink.setOnAction(e -> goToRegisterPage());
        closeBtn.setOnAction(e -> handleClose());
    }

    /**
     * Initialize database and create sample data if needed
     */
    private void initializeDatabase() {
        try {
            System.out.println("=== DATABASE INITIALIZATION STARTED ===");
            
            // Create database tables first
            DatabaseUtil.createTables();
            System.out.println("✓ Database tables created");
            
            // Check if we need to initialize sample data
            if (!DatabaseUtil.hasSampleData()) {
                System.out.println("No sample data found. Creating sample data...");
                DatabaseSampleDataInitializer.initializeSampleData();
                System.out.println("✓ Sample data created successfully");
                System.out.println("Sample login credentials:");
                System.out.println("  - Username: demo_user, Password: 123456");
                System.out.println("  - Username: john_doe, Password: password");
                System.out.println("  - Username: jane_smith, Password: mypass123");
                System.out.println("  - Username: test_admin, Password: admin123");
            } else {
                System.out.println("✓ Sample data already exists");
            }
            
            System.out.println("✅ DATABASE INITIALIZATION COMPLETED");
            
        } catch (Exception e) {
            System.err.println("❌ Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();

        error_UserName.setVisible(false);
        error_password.setVisible(false);

        if (username.isEmpty() || password.isEmpty()) {
            if (username.isEmpty()) error_UserName.setVisible(true);
            if (password.isEmpty()) error_password.setVisible(true);
            return;
        }

        try (Connection conn = DatabaseUtil.getConnection()) {
            String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                util.ActivityLogger.initialize();
                loggedInUsername = username;
                showLoadingAndLoadMainPage(username);
            } else {
                showAlert("Đăng nhập thất bại", "Thông tin đăng nhập không chính xác.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Lỗi", "Có lỗi xảy ra: " + e.getMessage());
        }
    }

    private void showLoadingAndLoadMainPage(String username) {
        Stage loadingStage = new Stage(StageStyle.TRANSPARENT);
        setStageIcon(loadingStage);
        loadingStage.initModality(Modality.APPLICATION_MODAL);
        loadingStage.initOwner(btnLogin.getScene().getWindow());

        ProgressIndicator progressIndicator = new ProgressIndicator();
        Label loadingLabel = new Label("Đang chuẩn bị...");
        loadingLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");
        VBox loadingLayout = new VBox(20, progressIndicator, loadingLabel);
        loadingLayout.setAlignment(Pos.CENTER);
        loadingLayout.setStyle("-fx-background-color: rgba(0, 0, 0, 0.7); -fx-padding: 30; -fx-background-radius: 10;");

        Scene loadingScene = new Scene(loadingLayout);
        loadingScene.setFill(Color.TRANSPARENT);
        loadingStage.setScene(loadingScene);
        
        Task<Void> loadingTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                updateMessage("Đang xác thực phiên...");
                UserAccountDAO.updateLastLogin(username);
                Thread.sleep(200);

                updateMessage("Đang tải tài nguyên...");
                mainController controller = PreloadManager.getInstance().preloadAndGetController();
                Thread.sleep(300);

                if (controller != null) {
                    updateMessage("Đang thiết lập dữ liệu...");
                    CompletableFuture<Void> setupFuture = new CompletableFuture<>();
                    Platform.runLater(() -> {
                        try {
                            controller.setupAfterLogin(username);
                            PreloadManager.getInstance().prepareAndGetScene();
                            setupFuture.complete(null);
                        } catch (Exception e) {
                            setupFuture.completeExceptionally(e);
                        }
                    });
                    setupFuture.get();
                } else {
                    throw new IllegalStateException("Không thể khởi tạo giao diện chính.");
                }
                
                updateMessage("Hoàn tất!");
                Thread.sleep(200);
                return null;
            }
        };
        
        loadingLabel.textProperty().bind(loadingTask.messageProperty());

        loadingTask.setOnSucceeded(e -> {
            loadingStage.close();
            goToMainPage();
        });

        loadingTask.setOnFailed(e -> {
            loadingStage.close();
            showAlert("Lỗi", "Có lỗi xảy ra khi tải dữ liệu: " + loadingTask.getException().getMessage());
            loadingTask.getException().printStackTrace();
        });

        new Thread(loadingTask).start();
        loadingStage.show();
    }

    private void goToMainPage() {
        try {
            Stage loginStage = (Stage) btnLogin.getScene().getWindow();
            loginStage.close();
            PreloadManager.getInstance().showMainPage();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Lỗi", "Không thể chuyển đến trang chính: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // private void goToMainPage() {
    //     try {
    //         Stage loginStage = (Stage) btnLogin.getScene().getWindow();
    //         loginStage.close();
    //         PreloadManager.getInstance().showMainPage();
    //     } catch (Exception e) {
    //         e.printStackTrace();
    //         showAlert("Lỗi", "Không thể chuyển đến trang chính: " + e.getMessage());
    //     }
    // }

    private void goToRegisterPage() {
        try {
            registerLink.getScene().getWindow().hide();
            // Chuyển đến trang đăng ký (registerPage.fxml)
            showStage.showWindows("/view/registerPage.fxml");
        } catch (Exception e) {
            System.err.println("Error navigating to register page: " + e.getMessage());
            e.printStackTrace();
            showAlert("Lỗi", "Không thể chuyển đến trang đăng ký: " + e.getMessage());
        }
    }

    private void handleClose() {
        // Đóng ứng dụng
        Stage stage = (Stage) closeBtn.getScene().getWindow();
        stage.close();
    }
}
