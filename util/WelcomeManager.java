package util;

import javafx.application.Platform;
import javafx.animation.FadeTransition;
import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.util.Duration;
import controller.loginController;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class WelcomeManager {
    
    public static void showWelcomeMessage(String username) {
        Platform.runLater(() -> {
            String timeBasedGreeting = getTimeBasedGreeting();
            String welcomeMessage = String.format("%s, %s!", timeBasedGreeting, username);
            
            // Show personalized welcome alert
            ModernAlert.showSuccess("Chào mừng", welcomeMessage + "\nBạn đã đăng nhập thành công vào hệ thống quản lý tài chính cá nhân.");
            
            // Schedule additional helpful tips after a delay
            Timeline tipsTimeline = new Timeline(
                new KeyFrame(Duration.seconds(3), e -> showQuickTips())
            );
            tipsTimeline.play();
        });
    }
    
    private static String getTimeBasedGreeting() {
        int hour = LocalDateTime.now().getHour();
        
        if (hour >= 5 && hour < 12) {
            return "Chào buổi sáng";
        } else if (hour >= 12 && hour < 18) {
            return "Chào buổi chiều";
        } else {
            return "Chào buổi tối";
        }
    }
    
    private static void showQuickTips() {
        String tips = "💡 Mẹo hữu ích:\n" +
                     "• Sử dụng nút TEST để thử nghiệm thông báo\n" +
                     "• Chuyển đổi giao diện sáng/tối ở góc phải\n" +
                     "• Quản lý tài khoản để cập nhật thông tin cá nhân";
        
        ModernAlert.showInfo("Mẹo sử dụng", tips);
    }
    
    public static String getWelcomeText(String username) {
        if (username == null || username.trim().isEmpty()) {
            return "Chào mừng bạn đến với FinanceFlow";
        }
        
        String timeGreeting = getTimeBasedGreeting();
        return String.format("%s, %s!", timeGreeting, username);
    }
    
    public static String getLastLoginInfo() {
        // This would typically come from database
        return "Lần đăng nhập cuối: " + 
               LocalDateTime.now().minusDays(1).format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
    
    public static void showFirstTimeUserGuide() {
        String guideMessage = "🎉 Chào mừng bạn lần đầu sử dụng FinanceFlow!\n\n" +
                             "Hướng dẫn nhanh:\n" +
                             "1. Cập nhật thông tin tài khoản\n" +
                             "2. Thiết lập thu nhập hàng tháng\n" +
                             "3. Bắt đầu theo dõi chi tiêu\n" +
                             "4. Xem báo cáo thống kê\n\n" +
                             "Hãy bắt đầu từ 'Quản lý tài khoản'!";
        
        ModernAlert.showInfo("Hướng dẫn", guideMessage);
    }
} 