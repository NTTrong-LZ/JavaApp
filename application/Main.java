package application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.application.Platform;
import javafx.scene.image.Image;

public class Main extends Application {
    private double x = 0;
    private double y = 0;

    private void setStageIcon(Stage stage) {
        try {
            Image icon = new Image(getClass().getResourceAsStream("/assets/img/logo.png"));
            stage.getIcons().add(icon);
        } catch (Exception e) {
            System.err.println("Could not load stage icon: " + e.getMessage());
        }
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            setStageIcon(primaryStage);

            System.out.println("=== STARTING FINANCEFLOW APPLICATION ===");
            System.out.println("JavaFX Version: " + System.getProperty("javafx.version"));
            System.out.println("Java Version: " + System.getProperty("java.version"));
            
            // Check if we should show loading screen or go direct to login
            String skipLoading = System.getProperty("skip.loading");
            System.out.println("Skip loading property: " + skipLoading);
            
            if ("true".equals(skipLoading)) {
                System.out.println("Skipping loading screen, going directly to login...");
                showLoginScreen(primaryStage);
                return;
            }
            
            // Show loading screen
            System.out.println("Showing loading screen...");
            showLoadingScreen();
            
        } catch (Exception e) {
            System.err.println("Error starting application: " + e.getMessage());
            e.printStackTrace();
            
            // Show a simple alert if possible
            try {
                javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
                alert.setTitle("Application Error");
                alert.setHeaderText("Unable to start application");
                alert.setContentText("Error: " + e.getMessage());
                alert.showAndWait();
            } catch (Exception alertError) {
                System.err.println("Could not show error alert: " + alertError.getMessage());
            }
            
            Platform.exit();
        }
    }
    
    private void showLoadingScreen() {
        try {
            System.out.println("=== LOADING SCREEN INITIALIZATION ===");
            
            // Check if FXML file exists
            if (getClass().getResource("/view/loadingPage.fxml") == null) {
                System.err.println("ERROR: loadingPage.fxml not found!");
                showLoginScreen(new Stage());
                return;
            }
            
            // Load loading FXML
            System.out.println("Loading FXML file: /view/loadingPage.fxml");
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/loadingPage.fxml"));
            Parent loadingRoot = loader.load();
            System.out.println("Loading FXML loaded successfully");
            
            // Get loading controller
            controller.loadingController loadingController = loader.getController();
            if (loadingController == null) {
                System.err.println("ERROR: Loading controller is null!");
                showLoginScreen(new Stage());
                return;
            }
            System.out.println("Loading controller obtained successfully");
            
            // Create loading scene with CSS
            Scene loadingScene = new Scene(loadingRoot);
            System.out.println("Loading scene created");
            
            // Apply CSS styling
            try {
                if (getClass().getResource("/assets/loading-styles.css") == null) {
                    System.err.println("WARNING: loading-styles.css not found!");
                } else {
                    String loadingCSS = getClass().getResource("/assets/loading-styles.css").toExternalForm();
                    loadingScene.getStylesheets().add(loadingCSS);
                    System.out.println("Loading CSS applied: " + loadingCSS);
                }
            } catch (Exception cssError) {
                System.err.println("Could not load loading CSS: " + cssError.getMessage());
                cssError.printStackTrace();
            }
            
            // Create loading stage
            Stage loadingStage = new Stage();
            
            setStageIcon(loadingStage);

            loadingStage.setScene(loadingScene);
            loadingStage.setTitle("FinanceFlow - Loading...");
            loadingStage.initStyle(StageStyle.UNDECORATED);
            loadingStage.centerOnScreen();
            
            // Set stage reference in controller
            loadingController.setStage(loadingStage);
            System.out.println("Loading stage configured");
            
            // Show loading screen
            loadingStage.show();
            System.out.println("=== LOADING SCREEN DISPLAYED SUCCESSFULLY ===");
            
        } catch (Exception e) {
            System.err.println("=== ERROR SHOWING LOADING SCREEN ===");
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
            
            // Fallback to login screen if loading screen fails
            System.out.println("Falling back to login screen...");
            showLoginScreen(new Stage());
        }
    }
    
    private void showLoginScreen(Stage primaryStage) {
        try {
            System.out.println("Loading login screen...");
            
            // Ensure this is a new stage if not already configured
            if (primaryStage.getScene() == null) {
                setStageIcon(primaryStage);
            }
            
            // Load login FXML file
            String fxmlPath = "/view/loginPage.fxml";
            System.out.println("Loading FXML from: " + fxmlPath);
            
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            if (loader.getLocation() == null) {
                System.err.println("FXML file not found: " + fxmlPath);
                Platform.exit();
                return;
            }
            
            Parent root = loader.load();
            System.out.println("Login FXML loaded successfully");

            Scene scene = new Scene(root);
            primaryStage.setScene(scene);
            primaryStage.setTitle("FinanceFlow - Đăng nhập");

            // Ẩn title bar
            primaryStage.initStyle(StageStyle.UNDECORATED);

            // Drag and drop window
            root.setOnMousePressed(event -> {
                x = event.getSceneX();
                y = event.getSceneY();
            });

            root.setOnMouseDragged(event -> {
                primaryStage.setX(event.getScreenX() - x);
                primaryStage.setY(event.getScreenY() - y);
                primaryStage.setOpacity(0.8);
            });

            root.setOnMouseReleased(event -> {
                primaryStage.setOpacity(1.0);
            });

            // Đặt vị trí cửa sổ ở giữa màn hình
            primaryStage.centerOnScreen();
            
            System.out.println("Showing login window...");
            primaryStage.show();
            System.out.println("Login window shown successfully");
            
        } catch (Exception e) {
            System.err.println("Error showing login screen: " + e.getMessage());
            e.printStackTrace();
            Platform.exit();
        }
    }

    public static void main(String[] args) {
        try {
            System.out.println("Java version: " + System.getProperty("java.version"));
            System.out.println("JavaFX version: " + System.getProperty("javafx.version"));
            System.out.println("OS: " + System.getProperty("os.name"));
            
            launch(args);
        } catch (Exception e) {
            System.err.println("Failed to launch application: " + e.getMessage());
            e.printStackTrace();
        }
    }
}