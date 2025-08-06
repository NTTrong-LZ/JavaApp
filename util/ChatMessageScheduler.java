package util;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ChatMessageScheduler {
    private static ScheduledExecutorService scheduler;
    private static boolean isStarted = false;
    
    // Start the scheduler to clean up old chat messages
    public static void startCleanupScheduler() {
        if (isStarted) {
            return; // Already started
        }
        
        scheduler = Executors.newScheduledThreadPool(1);
        
        // Schedule cleanup task to run every 6 hours
        scheduler.scheduleAtFixedRate(() -> {
            try {
                int deletedCount = ChatMessageDAO.deleteOldChatMessages();
                System.out.println("Chat cleanup: Deleted " + deletedCount + " old messages");
            } catch (Exception e) {
                System.err.println("Error during chat cleanup: " + e.getMessage());
            }
        }, 1, 6, TimeUnit.HOURS); // Start after 1 hour, then repeat every 6 hours
        
        isStarted = true;
        System.out.println("Chat message cleanup scheduler started");
    }
    
    // Stop the scheduler
    public static void stopCleanupScheduler() {
        if (scheduler != null && !scheduler.isShutdown()) {
            scheduler.shutdown();
            try {
                // Wait a while for existing tasks to terminate
                if (!scheduler.awaitTermination(60, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow(); // Cancel currently executing tasks
                    // Wait a while for tasks to respond to being cancelled
                    if (!scheduler.awaitTermination(60, TimeUnit.SECONDS)) {
                        System.err.println("Chat scheduler did not terminate");
                    }
                }
            } catch (InterruptedException ie) {
                // (Re-)Cancel if current thread also interrupted
                scheduler.shutdownNow();
                // Preserve interrupt status
                Thread.currentThread().interrupt();
            }
            isStarted = false;
            System.out.println("Chat message cleanup scheduler stopped");
        }
    }
    
    // Manual cleanup - can be called anytime
    public static void performManualCleanup() {
        try {
            int deletedCount = ChatMessageDAO.deleteOldChatMessages();
            System.out.println("Manual chat cleanup: Deleted " + deletedCount + " old messages");
        } catch (Exception e) {
            System.err.println("Error during manual chat cleanup: " + e.getMessage());
        }
    }
    
    // Check if scheduler is running
    public static boolean isRunning() {
        return isStarted && scheduler != null && !scheduler.isShutdown();
    }
} 