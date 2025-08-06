package util;

// THÊM MỚI: Import lớp mainController để có thể sử dụng
import controller.mainController; 

import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.scene.image.Image;

public class PreloadManager {
    private static PreloadManager instance;
    private Stage preloadedMainStage;
    private Scene preloadedMainScene;
    private mainController preloadedMainController;
    private Parent preloadedMainRoot;
    
    private void setStageIcon(Stage stage) {
        try {
            Image icon = new Image(getClass().getResourceAsStream("/assets/img/logo.png"));
            stage.getIcons().add(icon);
        } catch (Exception e) {
            System.err.println("Could not load stage icon: " + e.getMessage());
        }
    }

    private PreloadManager() {}

    public static synchronized PreloadManager getInstance() {
        if (instance == null) {
            instance = new PreloadManager();
        }
        return instance;
    }

    /**
     * Tải FXML và controller, nhưng chưa tạo Scene.
     * @return a mainController instance.
     * @throws Exception if loading fails.
     */
    public mainController preloadAndGetController() throws Exception {
        if (preloadedMainController == null) {
            System.out.println("Preloading main page FXML and controller...");
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/mainPage.fxml"));
            preloadedMainRoot = loader.load();
            preloadedMainController = loader.getController();
            System.out.println("Main page FXML and controller preloaded successfully.");
        }
        return preloadedMainController;
    }

    /**
     * Chuẩn bị Scene hoàn chỉnh với CSS và layout.
     * Đây là chìa khóa để khắc phục lỗi "chớp" giao diện.
     * @return The fully prepared Scene object.
     */
    public Scene prepareAndGetScene() {
        if (preloadedMainScene == null && preloadedMainRoot != null) {
            System.out.println("Preparing main scene with styles...");
            preloadedMainScene = new Scene(preloadedMainRoot);

            try {
                // Áp dụng các file CSS cần thiết
                String lightThemeCSS = getClass().getResource("/assets/main-light-theme-fixed.css").toExternalForm();
                String homeDashboardCSS = getClass().getResource("/assets/home-dashboard-styles.css").toExternalForm();
                String validationCSS = getClass().getResource("/assets/account-validation-styles.css").toExternalForm();
                
                preloadedMainScene.getStylesheets().addAll(lightThemeCSS, homeDashboardCSS, validationCSS);
                
                // Bắt buộc JavaFX phải tính toán và áp dụng CSS ngay lập tức
                preloadedMainRoot.applyCss();
                preloadedMainRoot.layout();
                System.out.println("Main scene prepared and styled successfully.");

            } catch (Exception e) {
                System.err.println("Failed to apply CSS during scene preparation: " + e.getMessage());
            }
        }
        return preloadedMainScene;
    }

    /**
     * Hiển thị cửa sổ chính đã được chuẩn bị sẵn.
     */
    public void showMainPage() {
        if (preloadedMainScene != null) {
            Platform.runLater(() -> {
                if (preloadedMainStage == null) {
                    preloadedMainStage = new Stage(StageStyle.UNDECORATED);
                    setStageIcon(preloadedMainStage); // Đặt biểu tượng cho cửa sổ trước khi thiết lập các thuộc tính khác
                    preloadedMainStage.setTitle("FinanceFlow - Quản lý tài chính cá nhân");
                    addDragFunctionality(preloadedMainRoot, preloadedMainStage);
                }
                preloadedMainStage.setScene(preloadedMainScene);
                preloadedMainStage.centerOnScreen();
                preloadedMainStage.show();
                System.out.println("Main page shown.");
            });
        } else {
            System.err.println("Cannot show main page, scene was not prepared.");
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
        
        root.setOnMouseReleased(event -> stage.setOpacity(1.0));
    }
    
    public mainController getMainController() {
        return this.preloadedMainController;
    }
    
    // public void cleanup() {
    //     preloadedMainStage = null;
    //     preloadedMainRoot = null;
    //     preloadedMainScene = null;
        
    //     // Dọn dẹp cả controller
    //     preloadedMainController = null;
        
    //     isMainPagePreloaded = false;
    // }
}