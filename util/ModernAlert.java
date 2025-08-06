package util;

import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import java.util.ArrayList;
import java.util.List;

public class ModernAlert {
    
    public enum AlertType {
        INFO("modern-alert-info", "INFO_CIRCLE"),
        SUCCESS("modern-alert-success", "CHECK_CIRCLE"),
        WARNING("modern-alert-warning", "EXCLAMATION_TRIANGLE"),
        ERROR("modern-alert-error", "TIMES_CIRCLE");
        
        private final String styleClass;
        private final String iconName;
        
        AlertType(String styleClass, String iconName) {
            this.styleClass = styleClass;
            this.iconName = iconName;
        }
        
        public String getStyleClass() { return styleClass; }
        public String getIconName() { return iconName; }
    }
    
    private static AnchorPane alertContainer;
    private static List<HBox> activeAlerts = new ArrayList<>();
    private static final double ALERT_HEIGHT = 80.0; // Height including spacing
    
    public static void setAlertContainer(AnchorPane container) {
        alertContainer = container;
        activeAlerts.clear();
    }
    
    public static void showAlert(AlertType type, String title, String message) {
        showAlert(type, title, message, 5000); // 5 seconds default
    }
    
    public static void showAlert(AlertType type, String title, String message, int durationMs) {
        if (alertContainer == null) {
            System.err.println("Alert container not set! Call ModernAlert.setAlertContainer() first.");
            return;
        }
        
        Platform.runLater(() -> {
            // Create alert box
            HBox alertBox = createAlertBox(type, title, message);
            
            // Calculate stacked position (for multiple alerts)
            double topOffset = 20.0 + (activeAlerts.size() * ALERT_HEIGHT);
            
            // Position at top-left corner
            AnchorPane.setTopAnchor(alertBox, topOffset);
            AnchorPane.setLeftAnchor(alertBox, 20.0);
            
            // Add to active alerts list and container
            activeAlerts.add(alertBox);
            alertBox.setViewOrder(-activeAlerts.size());
            alertContainer.getChildren().add(alertBox);
            
            // Slide in animation
            showSlideInAnimation(alertBox);
            
            // Auto dismiss after duration
            Timeline dismissTimeline = new Timeline(
                new KeyFrame(Duration.millis(durationMs), e -> dismissAlert(alertBox))
            );
            dismissTimeline.play();
        });
    }
    
    private static HBox createAlertBox(AlertType type, String title, String message) {
        HBox alertBox = new HBox();
        alertBox.getStyleClass().addAll("modern-alert", type.getStyleClass());
        alertBox.setAlignment(Pos.CENTER_LEFT);
        alertBox.setSpacing(12);
        alertBox.setPadding(new Insets(16, 20, 16, 16));
        alertBox.setMaxWidth(400);
        alertBox.setMinWidth(300);
        
        // Icon
        FontAwesomeIcon icon = new FontAwesomeIcon();
        icon.setGlyphName(type.getIconName());
        icon.setSize("1.5em");
        
        // Text content
        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("modern-alert-title");
        
        Label messageLabel = new Label(message);
        messageLabel.getStyleClass().add("modern-alert-message");
        messageLabel.setWrapText(true);
        
        // Stack title and message vertically if message exists
        javafx.scene.layout.VBox textContainer = new javafx.scene.layout.VBox();
        textContainer.setAlignment(Pos.CENTER_LEFT);
        textContainer.setSpacing(2);
        
        if (message != null && !message.trim().isEmpty() && !message.equals(title)) {
            textContainer.getChildren().addAll(titleLabel, messageLabel);
        } else {
            textContainer.getChildren().add(titleLabel);
        }
        
        HBox.setHgrow(textContainer, javafx.scene.layout.Priority.ALWAYS);
        
        // Close button
        Button closeButton = new Button();
        FontAwesomeIcon closeIcon = new FontAwesomeIcon();
        closeIcon.setGlyphName("TIMES");
        closeIcon.setSize("1.0em");
        closeButton.setGraphic(closeIcon);
        closeButton.getStyleClass().add("modern-alert-close-btn");
        closeButton.setOnAction(e -> dismissAlert(alertBox));
        
        alertBox.getChildren().addAll(icon, textContainer, closeButton);
        
        return alertBox;
    }
    
    private static void showSlideInAnimation(HBox alertBox) {
        // Start from left (off-screen) and slightly scaled down
        alertBox.setTranslateX(-450);
        alertBox.setOpacity(0);
        alertBox.setScaleX(0.9);
        alertBox.setScaleY(0.9);
        
        // Slide in animation
        TranslateTransition slideIn = new TranslateTransition(Duration.millis(400), alertBox);
        slideIn.setFromX(-450);
        slideIn.setToX(0);
        slideIn.setInterpolator(javafx.animation.Interpolator.EASE_OUT);
        
        // Fade in animation
        FadeTransition fadeIn = new FadeTransition(Duration.millis(400), alertBox);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        
        // Scale up animation for a bouncy effect
        javafx.animation.ScaleTransition scaleIn = new javafx.animation.ScaleTransition(Duration.millis(400), alertBox);
        scaleIn.setFromX(0.9);
        scaleIn.setFromY(0.9);
        scaleIn.setToX(1.0);
        scaleIn.setToY(1.0);
        scaleIn.setInterpolator(javafx.animation.Interpolator.EASE_BOTH);
        
        javafx.animation.ParallelTransition showAnimation = new javafx.animation.ParallelTransition(slideIn, fadeIn, scaleIn);
        showAnimation.play();
    }
    
    private static void dismissAlert(HBox alertBox) {
        // Slide out animation
        TranslateTransition slideOut = new TranslateTransition(Duration.millis(300), alertBox);
        slideOut.setFromX(0);
        slideOut.setToX(-450);
        slideOut.setInterpolator(javafx.animation.Interpolator.EASE_IN);
        
        // Fade out animation
        FadeTransition fadeOut = new FadeTransition(Duration.millis(300), alertBox);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        
        // Scale down animation
        javafx.animation.ScaleTransition scaleOut = new javafx.animation.ScaleTransition(Duration.millis(300), alertBox);
        scaleOut.setFromX(1.0);
        scaleOut.setFromY(1.0);
        scaleOut.setToX(0.8);
        scaleOut.setToY(0.8);
        
        javafx.animation.ParallelTransition hideAnimation = new javafx.animation.ParallelTransition(slideOut, fadeOut, scaleOut);
        hideAnimation.setOnFinished(e -> {
            if (alertContainer != null) {
                alertContainer.getChildren().remove(alertBox);
                activeAlerts.remove(alertBox);
                // Update positions of remaining alerts
                updateAlertPositions();
            }
        });
        hideAnimation.play();
    }
    
    private static void updateAlertPositions() {
        for (int i = 0; i < activeAlerts.size(); i++) {
            HBox alert = activeAlerts.get(i);
            double newTopOffset = 20.0 + (i * ALERT_HEIGHT);
            double currentTopOffset = AnchorPane.getTopAnchor(alert);
            
            // Only animate if position actually changed
            if (Math.abs(currentTopOffset - newTopOffset) > 1.0) {
                animateAlertToPosition(alert, newTopOffset);
            }
        }
    }
    
    private static void animateAlertToPosition(HBox alert, double newTopOffset) {
        double currentTop = AnchorPane.getTopAnchor(alert);
        
        // Create timeline to smoothly move the alert to new position
        Timeline moveAnimation = new Timeline();
        moveAnimation.getKeyFrames().add(
            new KeyFrame(Duration.millis(250), e -> {
                AnchorPane.setTopAnchor(alert, newTopOffset);
            })
        );
        
        // Add smooth transition using translate first, then update anchor
        TranslateTransition moveTransition = new TranslateTransition(Duration.millis(250), alert);
        moveTransition.setFromY(0);
        moveTransition.setToY(newTopOffset - currentTop);
        moveTransition.setInterpolator(javafx.animation.Interpolator.EASE_BOTH);
        
        moveTransition.setOnFinished(e -> {
            // Update the actual anchor pane position and reset translate
            AnchorPane.setTopAnchor(alert, newTopOffset);
            alert.setTranslateY(0);
        });
        
        moveTransition.play();
    }
    
    // Convenience methods
    public static void showInfo(String title, String message) {
        showAlert(AlertType.INFO, title, message);
    }
    
    public static void showSuccess(String title, String message) {
        showAlert(AlertType.SUCCESS, title, message);
    }
    
    public static void showWarning(String title, String message) {
        showAlert(AlertType.WARNING, title, message);
    }
    
    public static void showError(String title, String message) {
        showAlert(AlertType.ERROR, title, message);
    }
    
    public static void showInfo(String message) {
        showAlert(AlertType.INFO, "Thông báo", message);
    }
    
    public static void showSuccess(String message) {
        showAlert(AlertType.SUCCESS, "Thành công", message);
    }
    
    public static void showWarning(String message) {
        showAlert(AlertType.WARNING, "Cảnh báo", message);
    }
    
    public static void showError(String message) {
        showAlert(AlertType.ERROR, "Lỗi", message);
    }
} 