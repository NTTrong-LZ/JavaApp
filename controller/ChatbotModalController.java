package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import model.ChatMessage;
import util.ChatMessageDAO;
import util.ChatMessageScheduler;
import util.ModernAlert;
import util.NetworkUtil;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;
import javafx.concurrent.Worker;

public class ChatbotModalController {
    
    @FXML private AnchorPane chatbotModalContainer;
    @FXML private Button closeChatbotBtn;
    @FXML private ScrollPane chatScrollPane;
    @FXML private VBox chatMessagesContainer;
    @FXML private TextField chatInputField;
    @FXML private Button sendMessageBtn;
    @FXML private Button suggestion1Btn;
    @FXML private Button suggestion2Btn;
    
    private mainController parentController;
    private String currentUsername;
    
    // Sample responses for the chatbot
    private final List<String> botResponses = Arrays.asList(
        "Tôi là trợ lý AI chuyên về quản lý tài chính cá nhân!",
        "Tôi có thể giúp bạn lập kế hoạch chi tiêu, tiết kiệm và đầu tư hiệu quả.",
        "Bạn có muốn biết cách tối ưu hóa ngân sách hàng tháng không?",
        "Một số mẹo tiết kiệm: ghi chép chi tiêu, so sánh giá cả, tránh mua sắm impulsive...",
        "Tôi luôn sẵn sàng hỗ trợ bạn quản lý tài chính 24/7!",
        "Có điều gì khác về tài chính tôi có thể giúp bạn không?"
    );
    
    // Gemini API Key (bảo mật: nên để ở config, demo hardcode)
    private static final String GEMINI_API_KEY = "AIzaSyBZfdiVK31R456B5SC-qmU22hPIeyMpm3Q";
    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=" + GEMINI_API_KEY;

    // Context for Gemini (app info, author, purpose, etc.)
    private static final String SYSTEM_PROMPT =
            "Bạn là trợ lý AI Gemini tích hợp vào ứng dụng quản lý tài chính cá nhân. " +
            "Ứng dụng này được phát triển bởi Nguyễn Thanh Trọng - Lớp CT06PM - MSSV 2205CT0013. " +
            "Mục đích: hỗ trợ học tập, làm đồ án, báo cáo môn học. " +
            "Bạn cần trả lời thân thiện, chi tiết, giải thích rõ ràng về các tính năng, mục đích, tác giả, hướng dẫn sử dụng, và các câu hỏi liên quan đến tài chính cá nhân, lập ngân sách, tiết kiệm, đầu tư, v.v. " +
            "Nếu người dùng hỏi về tác giả, mục đích, hoặc app, hãy trả lời đúng thông tin trên. " +
            "Bạn có thể sử dụng ví dụ, markdown, bảng, và nhận diện các mẫu regex như số liệu, ngày tháng, tên tính năng, v.v.";
    
    @FXML
    public void initialize() {
        // Initialize event handlers
        setupEventHandlers();
        
        // Auto-scroll to bottom when new messages are added
        setupAutoScroll();
        
        // Focus on input field
        Platform.runLater(() -> chatInputField.requestFocus());
    }
    
    public void initializeChat(String username) {
        if (username == null || username.trim().isEmpty()) {
            System.err.println("Cannot initialize chat with null or empty username");
            return;
        }
        
        this.currentUsername = username.trim();
        System.out.println("Initializing chat for user: " + this.currentUsername);
        
        try {
            // Ensure chat messages table exists
            ChatMessageDAO.createChatMessagesTable();
            
            // Load existing chat history for this specific user
            loadChatHistory();
            
            // Clean up old messages for all users (maintenance)
            performMaintenanceCleanup();
            
            // Start cleanup scheduler if not already running
            startCleanupSchedulerIfNeeded();
            
            // Log chat session start
            logChatSessionStart();
            
        } catch (Exception e) {
            System.err.println("Error initializing chat for user " + username + ": " + e.getMessage());
            e.printStackTrace();
            
            // Show fallback welcome message if database fails
            showFallbackWelcomeMessage();
        }
    }
    
    private void loadChatHistory() {
        if (currentUsername == null || currentUsername.trim().isEmpty()) {
            System.err.println("Cannot load chat history: username is null or empty");
            showFallbackWelcomeMessage();
            return;
        }
        
        try {
            // Clear existing messages first
            chatMessagesContainer.getChildren().clear();
            System.out.println("Loading chat history for user: " + currentUsername);
            
            // Load chat history from database (only for current user)
            List<ChatMessage> chatHistory = ChatMessageDAO.getChatMessagesForUser(currentUsername);
            System.out.println("Found " + chatHistory.size() + " messages for user: " + currentUsername);
            
            // Validate loaded messages
            List<ChatMessage> validMessages = new ArrayList<>();
            for (ChatMessage message : chatHistory) {
                if (message != null && message.isValid() && currentUsername.equals(message.getUsername())) {
                    validMessages.add(message);
                } else {
                    System.err.println("Invalid or corrupted message found: " + message);
                }
            }
            
            // If no valid chat history, show welcome message and suggestions
            if (validMessages.isEmpty()) {
                System.out.println("No valid chat history found for user: " + currentUsername + ". Showing welcome message.");
                showWelcomeMessage();
                showSuggestionButtons();
            } else {
                System.out.println("Displaying " + validMessages.size() + " valid messages for user: " + currentUsername);
                
                // Display existing chat history in chronological order
                for (ChatMessage message : validMessages) {
                    try {
                        if (message.isUserMessage()) {
                            addUserMessageToUI(message.getMessage(), message.getFormattedTime());
                        } else if (message.isBotMessage()) {
                            addBotMessageToUI(message.getMessage(), message.getFormattedTime());
                        }
                    } catch (Exception e) {
                        System.err.println("Error displaying message: " + e.getMessage());
                    }
                }
                
                // Auto-scroll to bottom to show latest messages
                Platform.runLater(() -> {
                    if (chatScrollPane != null) {
                        chatScrollPane.setVvalue(1.0);
                    }
                });
            }
            
        } catch (Exception e) {
            System.err.println("Error loading chat history for user " + currentUsername + ": " + e.getMessage());
            e.printStackTrace();
            showFallbackWelcomeMessage();
        }
    }
    
    private void showWelcomeMessage() {
        String welcomeMessage = "Xin chào! Tôi là Trợ Lý AI chuyên về quản lý tài chính cá nhân. " +
                "Tôi có thể giúp bạn với việc lập ngân sách, tiết kiệm và tư vấn tài chính. " +
                "Bạn có câu hỏi gì về tài chính không? 💰";
        addBotMessageToUI(welcomeMessage, getCurrentTime());
    }
    
    private void showSuggestionButtons() {
        // Add suggestion buttons after welcome message
        HBox suggestionsContainer = new HBox();
        suggestionsContainer.setSpacing(10.0);
        suggestionsContainer.setAlignment(Pos.CENTER_LEFT);
        suggestionsContainer.getStyleClass().add("quick-suggestions");
        
        Button suggestion1 = new Button("Làm sao để tiết kiệm?");
        suggestion1.getStyleClass().add("suggestion-button");
        suggestion1.setOnAction(e -> sendSuggestion("Làm sao để tiết kiệm?"));
        
        Button suggestion2 = new Button("Lập ngân sách thế nào?");
        suggestion2.getStyleClass().add("suggestion-button");
        suggestion2.setOnAction(e -> sendSuggestion("Lập ngân sách thế nào?"));
        
        suggestionsContainer.getChildren().addAll(suggestion1, suggestion2);
        chatMessagesContainer.getChildren().add(suggestionsContainer);
    }
    
    private void setupEventHandlers() {
        // Close button
        if (closeChatbotBtn != null) {
            closeChatbotBtn.setOnAction(e -> closeModal());
        }
        
        // Send button
        if (sendMessageBtn != null) {
            sendMessageBtn.setOnAction(e -> sendMessage());
        }
        
        // Enter key in input field
        if (chatInputField != null) {
            chatInputField.setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.ENTER) {
                    sendMessage();
                }
            });
        }
        
        // Suggestion buttons
        if (suggestion1Btn != null) {
            suggestion1Btn.setOnAction(e -> sendSuggestion("Làm sao để tiết kiệm?"));
        }
        
        if (suggestion2Btn != null) {
            suggestion2Btn.setOnAction(e -> sendSuggestion("Lập ngân sách thế nào?"));
        }
    }
    
    private void setupAutoScroll() {
        // Auto-scroll to bottom when messages are added
        if (chatMessagesContainer != null) {
            chatMessagesContainer.heightProperty().addListener((obs, oldVal, newVal) -> {
                Platform.runLater(() -> {
                    if (chatScrollPane != null) {
                        chatScrollPane.setVvalue(1.0);
                    }
                });
            });
        }
    }
    
    private void sendMessage() {
        String messageText = chatInputField.getText().trim();
        if (!isValidChatInput(messageText)) {
            if (messageText.length() > 1000) {
                ModernAlert.showWarning("Thông báo", "Tin nhắn quá dài. Vui lòng nhập tin nhắn ngắn hơn 1000 ký tự.");
            }
            return;
        }
        saveUserMessage(messageText);
        addUserMessage(messageText);
        chatInputField.clear();
        handleBotResponseAsync(messageText);
    }
    
    private void sendSuggestion(String suggestionText) {
        saveUserMessage(suggestionText);
        addUserMessage(suggestionText);
        hideSuggestionButtons();
        handleBotResponseAsync(suggestionText);
    }
    
    private void handleBotResponseAsync(String userMessage) {
        String msg = userMessage.toLowerCase();
        if (Pattern.compile("(ai tạo|tác giả|người làm|ai viết|author|creator)").matcher(msg).find()) {
            String response = "Ứng dụng này được phát triển bởi Nguyễn Thanh Trọng - Lớp CT06PM - MSSV 2205CT0013 cho mục đích học tập, đồ án và báo cáo.";
            saveBotMessage(response);
            addBotMessageToUI(response, getCurrentTime());
            return;
        }
        if (Pattern.compile("(mục đích|dùng để làm gì|purpose|đồ án|báo cáo)").matcher(msg).find()) {
            String response = "Ứng dụng dùng để quản lý tài chính cá nhân, hỗ trợ học tập, làm đồ án, báo cáo môn học tại CT06PM.";
            saveBotMessage(response);
            addBotMessageToUI(response, getCurrentTime());
            return;
        }
        // Kiểm tra Internet trước khi gọi Gemini API
        if (!NetworkUtil.hasInternet()) {
            String errorResponse = "Không có kết nối Internet. Vui lòng kiểm tra mạng và thử lại!";
            saveBotMessage(errorResponse);
            addBotMessageToUI(errorResponse, getCurrentTime());
            return;
        }
        callGeminiAPI(userMessage).thenAccept(response -> {
            Platform.runLater(() -> {
                saveBotMessage(response);
                addBotMessageToUI(response, getCurrentTime());
            });
        }).exceptionally(throwable -> {
            Platform.runLater(() -> {
                String errorResponse = "Xin lỗi, tôi đang gặp sự cố kết nối với AI. Vui lòng thử lại sau.";
                saveBotMessage(errorResponse);
                addBotMessageToUI(errorResponse, getCurrentTime());
            });
            return null;
        });
    }
    
    private void addUserMessage(String messageText) {
        try {
            VBox messageGroup = new VBox();
            messageGroup.setAlignment(Pos.CENTER_RIGHT);
            messageGroup.setSpacing(8.0);
            messageGroup.getStyleClass().add("message-group");
            messageGroup.getStyleClass().add("user-message-group");
            
            // Message container
            HBox messageContainer = new HBox();
            messageContainer.setAlignment(Pos.CENTER_RIGHT);
            messageContainer.setSpacing(8.0);
            
            VBox userMessageContainer = new VBox();
            userMessageContainer.getStyleClass().add("user-message-container");
            userMessageContainer.setSpacing(8.0);
            
            Label messageLabel = new Label(messageText);
            messageLabel.getStyleClass().add("user-message-text");
            messageLabel.setWrapText(true);
            messageLabel.setMaxWidth(650.0);
            
            userMessageContainer.getChildren().add(messageLabel);
            messageContainer.getChildren().add(userMessageContainer);
            
            // Time label
            Label timeLabel = new Label(getCurrentTime());
            timeLabel.getStyleClass().add("message-time");
            
            messageGroup.getChildren().addAll(messageContainer, timeLabel);
            chatMessagesContainer.getChildren().add(messageGroup);
            
        } catch (Exception e) {
            System.err.println("Error adding user message: " + e.getMessage());
        }
    }
    
    private void addBotResponse(String userMessage) {
        try {
            VBox messageGroup = new VBox();
            messageGroup.setAlignment(Pos.CENTER_LEFT);
            messageGroup.setSpacing(8.0);
            messageGroup.getStyleClass().add("message-group");
            messageGroup.getStyleClass().add("bot-message-group");
            
            // Message container
            HBox messageContainer = new HBox();
            messageContainer.setAlignment(Pos.CENTER_LEFT);
            messageContainer.setSpacing(8.0);
            
            // Bot avatar
            Circle botAvatar = new Circle();
            botAvatar.setRadius(15.0);
            botAvatar.setFill(javafx.scene.paint.Color.web("#4A90E2"));
            botAvatar.getStyleClass().add("message-avatar");
            
            // Bot message
            VBox botMessageContainer = new VBox();
            botMessageContainer.getStyleClass().add("bot-message-container");
            botMessageContainer.setSpacing(8.0);
            
            String responseText = generateBotResponse(userMessage);
            Label responseLabel = new Label(responseText);
            responseLabel.getStyleClass().add("bot-message-text");
            responseLabel.setWrapText(true);
            responseLabel.setMaxWidth(650.0);
            
            botMessageContainer.getChildren().add(responseLabel);
            messageContainer.getChildren().addAll(botAvatar, botMessageContainer);
            
            // Time label
            Label timeLabel = new Label(getCurrentTime());
            timeLabel.getStyleClass().add("message-time");
            
            messageGroup.getChildren().addAll(messageContainer, timeLabel);
            chatMessagesContainer.getChildren().add(messageGroup);
            
        } catch (Exception e) {
            System.err.println("Error adding bot response: " + e.getMessage());
        }
    }
    
    private String generateBotResponse(String userMessage) {
        // Ưu tiên nhận diện nhanh các câu hỏi đặc biệt bằng regex
        String msg = userMessage.toLowerCase();
        if (Pattern.compile("(ai tạo|tác giả|người làm|ai viết|author|creator)").matcher(msg).find()) {
            return "Ứng dụng này được phát triển bởi Nguyễn Thanh Trọng - Lớp CT06PM - MSSV 2205CT0013 cho mục đích học tập, đồ án và báo cáo.";
        }
        if (Pattern.compile("(mục đích|dùng để làm gì|purpose|đồ án|báo cáo)").matcher(msg).find()) {
            return "Ứng dụng dùng để quản lý tài chính cá nhân, hỗ trợ học tập, làm đồ án, báo cáo môn học tại CT06PM.";
        }
        // Gọi Gemini API cho mọi câu hỏi khác
        try {
            return callGeminiAPI(userMessage).get(); // Blocking for simplicity (can refactor to async)
        } catch (Exception e) {
            return "Xin lỗi, tôi đang gặp sự cố kết nối với AI. Vui lòng thử lại sau.";
        }
    }
    
    // Hàm gọi Gemini API (bất đồng bộ, trả về CompletableFuture<String>)
    private CompletableFuture<String> callGeminiAPI(String userMessage) {
        HttpClient client = HttpClient.newHttpClient();
        String prompt = SYSTEM_PROMPT + "\n\nNgữ cảnh hội thoại: " + userMessage;
        String json = "{\"contents\":[{\"role\":\"user\",\"parts\":[{\"text\":\"" + escapeJson(prompt) + "\"}]}]}";
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(GEMINI_API_URL))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8))
                .build();
        return client.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                .thenApply(response -> parseGeminiResponse(response.body()));
    }

    // Parse Gemini API response bằng org.json
    private String parseGeminiResponse(String responseBody) {
        try {
            JSONObject obj = new JSONObject(responseBody);
            if (obj.has("candidates")) {
                JSONArray candidates = obj.getJSONArray("candidates");
                if (candidates.length() > 0) {
                    JSONObject first = candidates.getJSONObject(0);
                    if (first.has("content")) {
                        JSONObject content = first.getJSONObject("content");
                        if (content.has("parts")) {
                            JSONArray parts = content.getJSONArray("parts");
                            if (parts.length() > 0) {
                                JSONObject part = parts.getJSONObject(0);
                                if (part.has("text")) {
                                    return part.getString("text").replaceAll("\\n", "\n");
                                }
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Gemini API JSON parse error: " + e.getMessage());
            System.err.println("Gemini API Response Body: " + responseBody);
        }
        return "Xin lỗi, tôi không hiểu câu hỏi hoặc không nhận được phản hồi từ AI.";
    }

    // Escape JSON string
    private String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }
    
    private void hideSuggestionButtons() {
        // Remove suggestion buttons from UI
        if (chatMessagesContainer != null) {
            chatMessagesContainer.getChildren().removeIf(node -> 
                node.getStyleClass().contains("quick-suggestions"));
        }
    }
    
    private String getCurrentTime() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        return now.format(formatter);
    }
    
    private void closeModal() {
        try {
            // Log chat session end
            logChatSessionEnd();
            
            // Optional: Perform final cleanup
            performSessionCleanup();
            
            Stage stage = (Stage) closeChatbotBtn.getScene().getWindow();
            stage.close();
            
        } catch (Exception e) {
            System.err.println("Error closing chatbot modal: " + e.getMessage());
        }
    }
    
    private void logChatSessionEnd() {
        try {
            System.out.println("Chat session ended for user: " + currentUsername + " at " + getCurrentTime());
            
            // Optional: Save session end time to database for analytics
            if (currentUsername != null) {
                int messageCount = ChatMessageDAO.getChatMessageCount(currentUsername);
                System.out.println("Session summary - User: " + currentUsername + ", Messages: " + messageCount);
            }
            
        } catch (Exception e) {
            System.err.println("Error logging chat session end: " + e.getMessage());
        }
    }
    
    private void performSessionCleanup() {
        try {
            // Clear current username
            currentUsername = null;
            
            // Clear UI messages if needed
            if (chatMessagesContainer != null) {
                // Optional: Clear messages for security
                // chatMessagesContainer.getChildren().clear();
            }
            
            System.out.println("Chat session cleanup completed");
            
        } catch (Exception e) {
            System.err.println("Error during session cleanup: " + e.getMessage());
        }
    }
    
    public void setParentController(mainController parentController) {
        this.parentController = parentController;
    }
    
    // Additional utility methods for chat management
    
    /**
     * Clear all chat history for current user
     */
    public void clearChatHistory() {
        if (currentUsername == null) return;
        
        try {
            boolean success = ChatMessageDAO.deleteChatMessagesForUser(currentUsername);
            if (success) {
                // Clear UI
                chatMessagesContainer.getChildren().clear();
                
                // Show welcome message again
                showWelcomeMessage();
                showSuggestionButtons();
                
                System.out.println("Chat history cleared for user: " + currentUsername);
            } else {
                System.err.println("Failed to clear chat history for user: " + currentUsername);
            }
        } catch (Exception e) {
            System.err.println("Error clearing chat history: " + e.getMessage());
        }
    }
    
    /**
     * Get current user's chat statistics
     */
    public String getChatStatistics() {
        if (currentUsername == null) return "No user logged in";
        
        try {
            int messageCount = ChatMessageDAO.getChatMessageCount(currentUsername);
            boolean hasHistory = ChatMessageDAO.hasExistingChatHistory(currentUsername);
            
            return String.format("User: %s, Messages: %d, Has History: %s", 
                    currentUsername, messageCount, hasHistory);
                    
        } catch (Exception e) {
            System.err.println("Error getting chat statistics: " + e.getMessage());
            return "Error retrieving statistics";
        }
    }
    
    /**
     * Check if current user has chat isolation (security method)
     */
    private boolean validateUserIsolation(String username) {
        return currentUsername != null && 
               currentUsername.equals(username) && 
               !currentUsername.trim().isEmpty();
    }
    
    /**
     * Safe method to get current username
     */
    public String getCurrentUsername() {
        return currentUsername != null ? currentUsername.trim() : null;
    }
    
    // Database methods with improved error handling and validation
    private void saveUserMessage(String message) {
        if (currentUsername == null || message == null || message.trim().isEmpty()) {
            System.err.println("Invalid user message data - username: " + currentUsername + ", message: " + message);
            return;
        }
        
        try {
            ChatMessage chatMessage = new ChatMessage(currentUsername, message.trim(), ChatMessage.USER_MESSAGE);
            
            // Validate message before saving
            if (!chatMessage.isValid()) {
                System.err.println("Invalid chat message: " + chatMessage);
                return;
            }
            
            if (chatMessage.isMessageTooLong()) {
                System.err.println("Message too long for user: " + currentUsername);
                return;
            }
            
            boolean success = ChatMessageDAO.insertChatMessage(chatMessage);
            if (!success) {
                System.err.println("Failed to save user message to database for user: " + currentUsername);
            } else {
                System.out.println("User message saved successfully for: " + currentUsername);
            }
            
        } catch (Exception e) {
            System.err.println("Error saving user message: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void saveBotMessage(String message) {
        if (currentUsername == null || message == null || message.trim().isEmpty()) {
            System.err.println("Invalid bot message data - username: " + currentUsername + ", message: " + message);
            return;
        }
        
        try {
            ChatMessage chatMessage = new ChatMessage(currentUsername, message.trim(), ChatMessage.BOT_MESSAGE);
            
            // Validate message before saving
            if (!chatMessage.isValid()) {
                System.err.println("Invalid bot chat message: " + chatMessage);
                return;
            }
            
            if (chatMessage.isMessageTooLong()) {
                System.err.println("Bot message too long for user: " + currentUsername);
                return;
            }
            
            boolean success = ChatMessageDAO.insertChatMessage(chatMessage);
            if (!success) {
                System.err.println("Failed to save bot message to database for user: " + currentUsername);
            } else {
                System.out.println("Bot message saved successfully for: " + currentUsername);
            }
            
        } catch (Exception e) {
            System.err.println("Error saving bot message: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Validate chat input
    private boolean isValidChatInput(String input) {
        return input != null && !input.trim().isEmpty() && input.length() <= 1000;
    }
    
    // Maintenance and utility methods
    private void performMaintenanceCleanup() {
        try {
            // Clean up old messages for all users (not just current user)
            int deletedCount = ChatMessageDAO.deleteOldChatMessages();
            if (deletedCount > 0) {
                System.out.println("Maintenance: Cleaned up " + deletedCount + " old messages");
            }
        } catch (Exception e) {
            System.err.println("Error during maintenance cleanup: " + e.getMessage());
        }
    }
    
    private void startCleanupSchedulerIfNeeded() {
        try {
            // Start the cleanup scheduler if it's not already running
            if (!ChatMessageScheduler.isRunning()) {
                ChatMessageScheduler.startCleanupScheduler();
                System.out.println("Cleanup scheduler started for chat maintenance");
            } else {
                System.out.println("Cleanup scheduler already running");
            }
        } catch (Exception e) {
            System.err.println("Error starting cleanup scheduler: " + e.getMessage());
        }
    }
    
    private void logChatSessionStart() {
        try {
            System.out.println("Chat session started for user: " + currentUsername + " at " + getCurrentTime());
            // Optional: Could save session start to database for analytics
        } catch (Exception e) {
            System.err.println("Error logging chat session start: " + e.getMessage());
        }
    }
    
    private void showFallbackWelcomeMessage() {
        try {
            // Clear any existing messages
            chatMessagesContainer.getChildren().clear();
            
            // Show a simple welcome message without database dependency
            String fallbackMessage = "Xin chào! Tôi là Trợ Lý AI. " +
                    "Hiện tại đang có sự cố kỹ thuật nhỏ nhưng tôi vẫn có thể hỗ trợ bạn!";
            addBotMessageToUI(fallbackMessage, getCurrentTime());
            
            // Show basic suggestion buttons
            showSuggestionButtons();
            
        } catch (Exception e) {
            System.err.println("Error showing fallback welcome message: " + e.getMessage());
        }
    }
    
    // UI methods for displaying messages with custom time
    private void addUserMessageToUI(String messageText, String timeText) {
        try {
            VBox messageGroup = new VBox();
            messageGroup.setAlignment(Pos.CENTER_RIGHT);
            messageGroup.setSpacing(8.0);
            messageGroup.getStyleClass().add("message-group");
            messageGroup.getStyleClass().add("user-message-group");
            
            // Message container
            HBox messageContainer = new HBox();
            messageContainer.setAlignment(Pos.CENTER_RIGHT);
            messageContainer.setSpacing(8.0);
            
            VBox userMessageContainer = new VBox();
            userMessageContainer.getStyleClass().add("user-message-container");
            userMessageContainer.setSpacing(8.0);
            
            Label messageLabel = new Label(messageText);
            messageLabel.getStyleClass().add("user-message-text");
            messageLabel.setWrapText(true);
            messageLabel.setMaxWidth(650.0);
            
            userMessageContainer.getChildren().add(messageLabel);
            messageContainer.getChildren().add(userMessageContainer);
            
            // Time label
            Label timeLabel = new Label(timeText);
            timeLabel.getStyleClass().add("message-time");
            
            messageGroup.getChildren().addAll(messageContainer, timeLabel);
            chatMessagesContainer.getChildren().add(messageGroup);
            
        } catch (Exception e) {
            System.err.println("Error adding user message to UI: " + e.getMessage());
        }
    }
    
    private void addBotMessageToUI(String messageText, String timeText) {
        try {
            VBox messageGroup = new VBox();
            messageGroup.setAlignment(Pos.CENTER_LEFT);
            messageGroup.setSpacing(8.0);
            messageGroup.getStyleClass().add("message-group");
            messageGroup.getStyleClass().add("bot-message-group");
            
            // Message container
            HBox messageContainer = new HBox();
            messageContainer.setAlignment(Pos.CENTER_LEFT);
            messageContainer.setSpacing(8.0);
            
            // Bot avatar
            Circle botAvatar = new Circle();
            botAvatar.setRadius(15.0);
            botAvatar.setFill(javafx.scene.paint.Color.web("#4A90E2"));
            botAvatar.getStyleClass().add("message-avatar");
            
            // Bot message container
            VBox botMessageContainer = new VBox();
            botMessageContainer.getStyleClass().add("bot-message-container");
            botMessageContainer.setSpacing(8.0);
            
            WebView webView = new WebView();
            webView.getEngine().setJavaScriptEnabled(true);
            webView.setContextMenuEnabled(false);
            webView.setStyle("-fx-background-color: transparent;");

            String htmlContent = markdownToHtml(messageText);
            
            boolean isDarkMode = false;
            if (chatbotModalContainer.getScene() != null) {
                isDarkMode = chatbotModalContainer.getScene().getStylesheets().stream()
                    .anyMatch(s -> s.endsWith("main-dark-theme.css"));
            }
            String css = getWebViewCSS(isDarkMode);
            String html = "<html><head><style>" + css + "</style></head><body>" + htmlContent + "</body></html>";
            
            webView.getEngine().loadContent(html);
            
            // Auto-adjust height
            webView.getEngine().getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
                if (newState == Worker.State.SUCCEEDED) {
                    Object heightObj = webView.getEngine().executeScript("document.body.scrollHeight");
                    double height = 0;
                    if (heightObj instanceof Integer) {
                        height = ((Integer) heightObj).doubleValue();
                    } else if (heightObj instanceof Double) {
                        height = (Double) heightObj;
                    }
                    // Giới hạn chiều cao tối đa và tối thiểu
                    double minHeight = 50;
                    double maxHeight = 400;
                    height = Math.max(minHeight, Math.min(height + 20, maxHeight));
                    webView.setPrefHeight(height);
                    webView.setMaxHeight(maxHeight);
                    webView.setPrefWidth(750);
                    webView.setMaxWidth(750);
                }
            });

            botMessageContainer.getChildren().add(webView);
            messageContainer.getChildren().addAll(botAvatar, botMessageContainer);
            
            // Time label
            Label timeLabel = new Label(timeText);
            timeLabel.getStyleClass().add("message-time");
            
            messageGroup.getChildren().addAll(messageContainer, timeLabel);
            chatMessagesContainer.getChildren().add(messageGroup);
            
        } catch (Exception e) {
            System.err.println("Error adding bot message to UI: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String getWebViewCSS(boolean isDarkMode) {
        if (isDarkMode) {
            return "body { background-color: transparent; color: #f3f4f6; font-family: 'Inter', 'Segoe UI', sans-serif; font-size: 13px; line-height: 1.6; margin: 12px 18px; } " +
                   "a { color: #60a5fa; } " +
                   "strong { font-weight: 700; } " +
                   "table { border-collapse: collapse; width: 100%; margin: 1em 0; } " +
                   "th, td { border: 1px solid #4b5563; padding: 8px; text-align: left; } " +
                   "th { background-color: #374151; } " +
                   "ul { padding-left: 20px; }";
        } else {
            return "body { background-color: transparent; color: #1e293b; font-family: 'Inter', 'Segoe UI', sans-serif; font-size: 13px; line-height: 1.6; margin: 12px 18px; } " +
                   "a { color: #2563eb; } " +
                   "strong { font-weight: 700; } " +
                   "table { border-collapse: collapse; width: 100%; margin: 1em 0; } " +
                   "th, td { border: 1px solid #e0e7eb; padding: 8px; text-align: left; } " +
                   "th { background-color: #f8fafc; } " +
                   "ul { padding-left: 20px; }";
        }
    }

    private String markdownToHtml(String markdown) {
        if (markdown == null || markdown.trim().isEmpty()) {
            return "";
        }
        
        StringBuilder html = new StringBuilder();
        String[] lines = markdown.split("\n");
        boolean inTable = false;

        for (String line : lines) {
            if (line.trim().startsWith("|") && line.trim().endsWith("|")) {
                if (!inTable) {
                    html.append("<table>\n");
                    inTable = true;
                }
                
                String tableLine = line.trim();
                // Header detection
                if (tableLine.contains("---")) {
                    html.append("<thead>\n<tr>\n");
                    String[] headers = tableLine.substring(1, tableLine.length() - 1).split("\\|");
                     for (String header : headers) {
                        html.append("<th>").append(header.trim()).append("</th>");
                    }
                    html.append("</tr>\n</thead>\n<tbody>\n");
                } else { // Body row
                    html.append("<tr>\n");
                    String[] cells = tableLine.substring(1, tableLine.length() - 1).split("\\|");
                    for (String cell : cells) {
                        html.append("<td>").append(processInlineMarkdown(cell.trim())).append("</td>");
                    }
                    html.append("</tr>\n");
                }
            } else {
                if (inTable) {
                    html.append("</tbody>\n</table>\n");
                    inTable = false;
                }
                html.append(processInlineMarkdown(line)).append("<br>");
            }
        }

        if (inTable) {
            html.append("</tbody>\n</table>\n");
        }

        return html.toString();
    }

    private String processInlineMarkdown(String text) {
        String processed = text;
        processed = processed.replaceAll("\\*\\*(.*?)\\*\\*", "<strong>$1</strong>");
        processed = processed.replaceAll("\\*(.*?)\\*", "<em>$1</em>");
        processed = processed.replaceAll("(?m)^### (.*)$", "<h3>$1</h3>");
        processed = processed.replaceAll("(?m)^## (.*)$", "<h2>$1</h2>");
        processed = processed.replaceAll("(?m)^# (.*)$", "<h1>$1</h1>");
        processed = processed.replaceAll("(?m)^- (.*)$", "<ul><li>$1</li></ul>");
        processed = processed.replaceAll("</ul>(\\s*?)<ul>", ""); // Merge lists
        return processed;
    }
} 