package util;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.effect.GaussianBlur;
import javafx.util.Duration;

/**
 * Animation Helper for smooth theme transitions and UI effects
 */
public class AnimationHelper {
    
    // Animation durations
    private static final Duration FAST_DURATION = Duration.millis(200);
    private static final Duration MEDIUM_DURATION = Duration.millis(400);
    private static final Duration SLOW_DURATION = Duration.millis(600);
    
    /**
     * Creates a smooth fade transition with blur effect
     */
    public static Timeline createSmoothFade(Node node, double fromOpacity, double toOpacity, 
                                          Duration duration, Runnable onFinished) {
        // Create blur effect for smoother transition
        GaussianBlur blur = new GaussianBlur(0);
        node.setEffect(blur);
        
        Timeline timeline = new Timeline();
        
        // Opacity animation
        KeyValue opacityStart = new KeyValue(node.opacityProperty(), fromOpacity, Interpolator.EASE_BOTH);
        KeyValue opacityEnd = new KeyValue(node.opacityProperty(), toOpacity, Interpolator.EASE_BOTH);
        
        // Blur animation for extra smoothness
        KeyValue blurStart = new KeyValue(blur.radiusProperty(), 0, Interpolator.EASE_BOTH);
        KeyValue blurMid = new KeyValue(blur.radiusProperty(), 3, Interpolator.EASE_BOTH);
        KeyValue blurEnd = new KeyValue(blur.radiusProperty(), 0, Interpolator.EASE_BOTH);
        
        KeyFrame startFrame = new KeyFrame(Duration.ZERO, opacityStart, blurStart);
        KeyFrame midFrame = new KeyFrame(duration.divide(2), blurMid);
        KeyFrame endFrame = new KeyFrame(duration, opacityEnd, blurEnd);
        
        timeline.getKeyFrames().addAll(startFrame, midFrame, endFrame);
        
        if (onFinished != null) {
            timeline.setOnFinished(e -> {
                node.setEffect(null); // Remove blur effect
                onFinished.run();
            });
        } else {
            timeline.setOnFinished(e -> node.setEffect(null));
        }
        
        return timeline;
    }
    
    /**
     * Creates a wave-like transition effect for theme changes
     */
    public static SequentialTransition createWaveTransition(Node node, Runnable onMidpoint) {
        // First wave - fade out with slight scale down
        FadeTransition fadeOut = new FadeTransition(MEDIUM_DURATION, node);
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.4);
        fadeOut.setInterpolator(Interpolator.EASE_IN);
        
        ScaleTransition scaleDown = new ScaleTransition(MEDIUM_DURATION, node);
        scaleDown.setFromX(1.0);
        scaleDown.setFromY(1.0);
        scaleDown.setToX(0.95);
        scaleDown.setToY(0.95);
        scaleDown.setInterpolator(Interpolator.EASE_IN);
        
        ParallelTransition waveOut = new ParallelTransition(fadeOut, scaleDown);
        
        // Second wave - fade in with scale back up
        FadeTransition fadeIn = new FadeTransition(MEDIUM_DURATION, node);
        fadeIn.setFromValue(0.4);
        fadeIn.setToValue(1.0);
        fadeIn.setInterpolator(Interpolator.EASE_OUT);
        
        ScaleTransition scaleUp = new ScaleTransition(MEDIUM_DURATION, node);
        scaleUp.setFromX(0.95);
        scaleUp.setFromY(0.95);
        scaleUp.setToX(1.0);
        scaleUp.setToY(1.0);
        scaleUp.setInterpolator(Interpolator.EASE_OUT);
        
        ParallelTransition waveIn = new ParallelTransition(fadeIn, scaleUp);
        
        SequentialTransition sequence = new SequentialTransition(waveOut, waveIn);
        
        // Execute midpoint action (theme change) between waves
        waveOut.setOnFinished(e -> {
            if (onMidpoint != null) {
                onMidpoint.run();
            }
        });
        
        return sequence;
    }
    
    /**
     * Creates a smooth slide transition
     */
    public static TranslateTransition createSlideTransition(Node node, double fromX, double toX, 
                                                           Duration duration) {
        TranslateTransition slide = new TranslateTransition(duration, node);
        slide.setFromX(fromX);
        slide.setToX(toX);
        slide.setInterpolator(Interpolator.EASE_BOTH);
        return slide;
    }
    
    /**
     * Creates a bounce effect for buttons
     */
    public static ScaleTransition createBounceEffect(Node node) {
        ScaleTransition bounce = new ScaleTransition(Duration.millis(150), node);
        bounce.setFromX(1.0);
        bounce.setFromY(1.0);
        bounce.setToX(1.1);
        bounce.setToY(1.1);
        bounce.setAutoReverse(true);
        bounce.setCycleCount(2);
        bounce.setInterpolator(Interpolator.EASE_BOTH);
        return bounce;
    }
    
    /**
     * Creates a glow pulse effect
     */
    public static Timeline createPulseEffect(Node node, Duration duration) {
        Timeline pulse = new Timeline();
        
        KeyValue scaleXStart = new KeyValue(node.scaleXProperty(), 1.0, Interpolator.EASE_BOTH);
        KeyValue scaleYStart = new KeyValue(node.scaleYProperty(), 1.0, Interpolator.EASE_BOTH);
        KeyValue scaleXMid = new KeyValue(node.scaleXProperty(), 1.05, Interpolator.EASE_BOTH);
        KeyValue scaleYMid = new KeyValue(node.scaleYProperty(), 1.05, Interpolator.EASE_BOTH);
        KeyValue scaleXEnd = new KeyValue(node.scaleXProperty(), 1.0, Interpolator.EASE_BOTH);
        KeyValue scaleYEnd = new KeyValue(node.scaleYProperty(), 1.0, Interpolator.EASE_BOTH);
        
        KeyFrame startFrame = new KeyFrame(Duration.ZERO, scaleXStart, scaleYStart);
        KeyFrame midFrame = new KeyFrame(duration.divide(2), scaleXMid, scaleYMid);
        KeyFrame endFrame = new KeyFrame(duration, scaleXEnd, scaleYEnd);
        
        pulse.getKeyFrames().addAll(startFrame, midFrame, endFrame);
        pulse.setCycleCount(Timeline.INDEFINITE);
        pulse.setAutoReverse(false);
        
        return pulse;
    }
    
    /**
     * Creates a smooth rotation animation
     */
    public static RotateTransition createSmoothRotation(Node node, double angle, Duration duration) {
        RotateTransition rotate = new RotateTransition(duration, node);
        rotate.setByAngle(angle);
        rotate.setInterpolator(Interpolator.EASE_BOTH);
        return rotate;
    }
    
    /**
     * Creates a shake animation for error states
     */
    public static TranslateTransition createShakeAnimation(Node node) {
        TranslateTransition shake = new TranslateTransition(Duration.millis(50), node);
        shake.setFromX(0);
        shake.setToX(10);
        shake.setCycleCount(6);
        shake.setAutoReverse(true);
        shake.setInterpolator(Interpolator.LINEAR);
        
        shake.setOnFinished(e -> node.setTranslateX(0));
        
        return shake;
    }
    
    /**
     * Creates a complex theme transition with multiple effects
     */
    public static void executeComplexThemeTransition(Node rootNode, Runnable themeChangeAction, 
                                                   Runnable onComplete) {
        // Stage 1: Fade out with blur
        Timeline fadeOutWithBlur = createSmoothFade(rootNode, 1.0, 0.3, MEDIUM_DURATION, null);
        
        // Stage 2: Apply theme change
        fadeOutWithBlur.setOnFinished(e1 -> {
            if (themeChangeAction != null) {
                themeChangeAction.run();
            }
            
            // Stage 3: Fade back in
            Timeline fadeIn = createSmoothFade(rootNode, 0.3, 1.0, MEDIUM_DURATION, onComplete);
            fadeIn.play();
        });
        
        fadeOutWithBlur.play();
    }
} 