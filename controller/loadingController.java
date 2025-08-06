package controller;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;
import util.PreloadManager;

public class loadingController {
    
    @FXML private AnchorPane loadingPane;
    @FXML private ProgressBar progressBar;
    @FXML private Label loadingText;
    @FXML private Label progressPercent;
    
    private Stage loadingStage;
    
    @FXML
    public void initialize() {
        System.out.println("Loading controller initialized");
        
        // Apply CSS explicitly to ensure styling works
        applyLoadingStyles();
        
        // Initialize progress bar
        initializeProgressBar();
        
        // Start loading process
        startLoadingProcess();
    }
    
    private void applyLoadingStyles() {
        try {
            String cssPath = getClass().getResource("/assets/loading-styles.css").toExternalForm();
            if (loadingPane != null && loadingPane.getScene() != null) {
                loadingPane.getScene().getStylesheets().add(cssPath);
                System.out.println("Loading CSS applied successfully: " + cssPath);
            } else {
                // Try again after scene is available
                Platform.runLater(() -> {
                    if (loadingPane != null && loadingPane.getScene() != null) {
                        loadingPane.getScene().getStylesheets().add(cssPath);
                        System.out.println("Loading CSS applied (delayed): " + cssPath);
                    }
                });
            }
        } catch (Exception e) {
            System.err.println("Error applying loading CSS: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void initializeProgressBar() {
        if (progressBar != null) {
            progressBar.setProgress(0.0);
        }
        if (progressPercent != null) {
            progressPercent.setText("0%");
        }
        if (loadingText != null) {
            loadingText.setText("LOADING...");
        }
    }
    
    public void setStage(Stage stage) {
        this.loadingStage = stage;
    }
    
    private void startLoadingProcess() {
        Task<Void> loadingTask = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                // Simulate loading steps with progress updates
                
                // Step 1: Initialize components
                updateProgress(0.1, 1.0);
                updateProgressPercent(10);
                Thread.sleep(400);
                
                // Step 2: Load resources
                updateProgress(0.25, 1.0);
                updateProgressPercent(25);
                Thread.sleep(500);
                
                // Step 3: Preload main page with CSS
                updateProgress(0.45, 1.0);
                updateProgressPercent(45);
                
                // Preload main page in background
                Platform.runLater(() -> {
                    try {
                        // PreloadManager.getInstance().preloadMainPage();
                    } catch (Exception e) {
                        System.err.println("Error preloading main page: " + e.getMessage());
                    }
                });
                
                Thread.sleep(600);
                
                // Step 4: Initialize database connections
                updateProgress(0.65, 1.0);
                updateProgressPercent(65);
                Thread.sleep(400);
                
                // Step 5: Final preparations
                updateProgress(0.85, 1.0);
                updateProgressPercent(85);
                Thread.sleep(300);
                
                // Step 6: Complete
                updateProgress(1.0, 1.0);
                updateProgressPercent(100);
                Thread.sleep(500);
                
                return null;
            }
            
            @Override
            protected void succeeded() {
                Platform.runLater(() -> {
                    loadMainApplication();
                });
            }
            
            @Override
            protected void failed() {
                Platform.runLater(() -> {
                    System.err.println("Loading failed: " + getException().getMessage());
                    getException().printStackTrace();
                    loadMainApplication(); // Still try to load main app
                });
            }
        };
        
        // Bind progress to progress bar
        if (progressBar != null) {
            progressBar.progressProperty().bind(loadingTask.progressProperty());
        }
        
        // Start loading task
        Thread loadingThread = new Thread(loadingTask);
        loadingThread.setDaemon(true);
        loadingThread.start();
    }
    
    private void loadMainApplication() {
        try {
            System.out.println("Loading login application...");
            
            // Load login FXML (not mainPage directly)
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/loginPage.fxml"));
            Parent loginRoot = loader.load();
            
            // Create login scene
            Scene loginScene = new Scene(loginRoot);
            
            // Create login stage
            Stage loginStage = new Stage();
            // Set icon before other properties
            try {
                Image icon = new Image(getClass().getResourceAsStream("/assets/img/logo.png"));
                loginStage.getIcons().add(icon);
            } catch (Exception e) {
                System.err.println("Could not load login stage icon: " + e.getMessage());
            }
            loginStage.setScene(loginScene);
            loginStage.setTitle("FinanceFlow - Đăng nhập");
            loginStage.initStyle(StageStyle.UNDECORATED);
            
            // Add drag functionality
            addDragFunctionality(loginRoot, loginStage);
            
            // Center on screen
            loginStage.centerOnScreen();
            
            System.out.println("Login stage prepared successfully");
            
            // Smooth transition from loading to login
            Platform.runLater(() -> {
                // Fade out loading screen
                FadeTransition fadeOut = new FadeTransition(Duration.millis(800), loadingPane);
                fadeOut.setFromValue(1.0);
                fadeOut.setToValue(0.0);
                fadeOut.setOnFinished(e -> {
                    System.out.println("Loading fadeOut completed, showing login...");
                    
                    // Close loading stage
                    if (loadingStage != null) {
                        loadingStage.close();
                        System.out.println("Loading stage closed");
                    }
                    
                    // Show login stage with fade in
                    loginStage.setOpacity(0.0);
                    loginStage.show();
                    System.out.println("Login stage shown");
                    
                    FadeTransition fadeIn = new FadeTransition(Duration.millis(800), loginRoot);
                    fadeIn.setFromValue(0.0);
                    fadeIn.setToValue(1.0);
                    fadeIn.setOnFinished(fadeEvent -> {
                        System.out.println("Login fadeIn completed");
                        loginStage.setOpacity(1.0);
                    });
                    fadeIn.play();
                });
                fadeOut.play();
            });
            
        } catch (Exception e) {
            System.err.println("Error loading login application: " + e.getMessage());
            e.printStackTrace();
            
            // Close loading stage anyway
            if (loadingStage != null) {
                loadingStage.close();
            }
            
            // Show error and exit
            Platform.runLater(() -> {
                try {
                    javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
                    alert.setTitle("Lỗi ứng dụng");
                    alert.setHeaderText("Không thể khởi động ứng dụng");
                    alert.setContentText("Lỗi: " + e.getMessage());
                    alert.showAndWait();
                } catch (Exception alertError) {
                    System.err.println("Could not show error alert: " + alertError.getMessage());
                }
                Platform.exit();
            });
        }
    }
    
    private void addDragFunctionality(Parent root, Stage stage) {
        final double[] xOffset = {0};
        final double[] yOffset = {0};
        
        root.setOnMousePressed(event -> {
            xOffset[0] = event.getSceneX();
            yOffset[0] = event.getSceneY();
        });
        
        root.setOnMouseDragged(event -> {
            stage.setX(event.getScreenX() - xOffset[0]);
            stage.setY(event.getScreenY() - yOffset[0]);
            stage.setOpacity(0.8);
        });
        
        root.setOnMouseReleased(event -> {
            stage.setOpacity(1.0);
        });
    }
    
    // Helper method for updating progress percentage
    private void updateProgressPercent(int percent) {
        Platform.runLater(() -> {
            if (progressPercent != null) {
                progressPercent.setText(percent + "%");
            }
        });
    }
}