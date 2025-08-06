package util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

public class showStage {
    private static void setStageIcon(Stage stage) {
        try {
            Image icon = new Image(showStage.class.getResourceAsStream("/assets/img/logo.png"));
            stage.getIcons().add(icon);
        } catch (Exception e) {
            System.err.println("Could not load stage icon: " + e.getMessage());
        }
    }

    public static void showWindows(String path) {
        try {
            Parent root = FXMLLoader.load(showStage.class.getResource(path));
            Stage stage = new Stage();
            setStageIcon(stage);
            Scene scene = new Scene(root);

            stage.setScene(scene);
            stage.initStyle(StageStyle.UNDECORATED);
            stage.centerOnScreen();
            stage.show();
        } catch (Exception e) {
            System.err.println("Error loading window: " + path);
            e.printStackTrace();
        }
    }
}
