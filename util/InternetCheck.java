package util;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.HttpURLConnection;
import java.net.URL;

public class InternetCheck extends Application {
    @Override
    public void start(Stage primaryStage) {
        Label statusLabel = new Label("Nhấn để kiểm tra kết nối Internet...");
        Button checkButton = new Button("Kiểm tra Internet");
        checkButton.setOnAction(e -> {
            statusLabel.setText("Đang kiểm tra...");
            new Thread(() -> {
                String result = checkInternet();
                javafx.application.Platform.runLater(() -> statusLabel.setText(result));
            }).start();
        });
        VBox root = new VBox(20, statusLabel, checkButton);
        root.setAlignment(Pos.CENTER);
        Scene scene = new Scene(root, 350, 180);
        primaryStage.setTitle("Kiểm tra kết nối Internet - JavaFX");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private String checkInternet() {
        try {
            URL url = new URL("https://www.google.com");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(3000);
            conn.connect();
            if (conn.getResponseCode() == 200) {
                return "✅ Kết nối Internet thành công!";
            } else {
                return "❌ Không thể kết nối Internet. Mã lỗi: " + conn.getResponseCode();
            }
        } catch (Exception e) {
            return "❌ Không có Internet hoặc bị chặn: " + e.getMessage();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
} 