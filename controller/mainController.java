package controller;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.geometry.Pos;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Modality;
import javafx.util.Duration;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.shape.Arc;
import java.util.Optional;
import util.AnimationHelper;
import util.ModernAlert;
import util.WelcomeManager;
import util.AccountManager;
import util.StatisticsManager;
import util.modalUtil;
import util.CategoryDAO;
import util.ExpenseDAO;
import util.IncomeDAO;
import util.DatabaseUtil;
import util.ChatMessageDAO;
import util.ChatMessageScheduler;
import util.UserAccountDAO;
import util.AccountSettingsManager;
import util.ActivityLogger;
import util.UserActivityDAO;
import model.Category;
import model.Expense;
import model.Income;
import model.UserActivity;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.cell.PropertyValueFactory;
import util.ValidationUtil;
import javafx.scene.image.Image;

@SuppressWarnings("unused")
public class mainController {

    // Top bar
    @FXML private AnchorPane mainDashboard;
    @FXML private Button mainCloseBtn;
    @FXML private Button mainMinimizeBtn;
    @FXML private Button mainLogoutBtn;
    @FXML private Button mainSettingBtn;
    @FXML private Label userNameLabel;
    @FXML private Label totalSpentLabel;
    @FXML private Label remainingLabel;
    @FXML private Label accountNameLabel;

    // Sidebar
    @FXML private Button slidebarHomeBtn;
    @FXML private Button slidebarAccountBtn;
    @FXML private Button slidebarPayBtn;
    @FXML private Button slidebarIncomeBtn;
    @FXML private Button slidebarStatisticsBtn;
    @FXML private Button slidebarInfoBtn;

    // Center panes - Changed to Node to support both AnchorPane and VBox
    @FXML private Node homePane;
    @FXML private Node accountPane;
    @FXML private Node payPane;
    @FXML private Node incomePane;
    @FXML private ScrollPane statisticsPane;

    // Form fields for different sections
    @FXML private TextArea accountDescriptionArea;
    @FXML private TextField accountNameField;
    @FXML private TextField accountIncomeField;
    @FXML private Button saveAccountBtn;
    @FXML private Button changePasswordBtn;
    @FXML private Button deleteAccountBtn;
    @FXML private Button exportDataBtn;
    
    // Account Info Labels
    @FXML private Label accountCreatedDateLabel;
    @FXML private Label accountDaysUsedLabel;
    @FXML private Label accountEfficiencyLabel;
    
    @FXML private TableView<Expense> expenseHistoryTable;
    
    @FXML private TableView<Income> incomeTable;
    @FXML private TextField incomeNameField;
    @FXML private ComboBox<String> incomeTypeCombo;
    @FXML private TextField incomeValueField;
    @FXML private Button saveIncomeBtn;
    @FXML private Button importExcelBtn;
    @FXML private Button deleteIncomeBtn;
    
    // Statistics form elements
    @FXML private ComboBox<String> timePeriodCombo;
    @FXML private Button refreshStatsBtn;
    @FXML private Button exportReportBtn;
    
    // Statistics metrics labels
    @FXML private Label totalIncomeValue;
    @FXML private Label totalExpenseValue;
    @FXML private Label totalSavingValue;
    @FXML private Label savingRateValue;
    @FXML private Label incomeChangeLabel;
    @FXML private Label expenseChangeLabel;
    @FXML private Label savingChangeLabel;
    @FXML private Label rateChangeLabel;
    
    // Category breakdown labels
    @FXML private VBox expenseBreakdownContainer;
    @FXML private VBox monthlyTrendContainer;
    @FXML private VBox financialGoalsContainer;
    @FXML private VBox insightsContainer;
    
    // Theme Management
    private boolean isDarkTheme = false;
    private Scene currentScene;
    
    // Category Management
    private List<Category> categories = new ArrayList<>();
    @FXML private VBox addCategoryBtn;
    @FXML private HBox categoryContainer; // Container for dynamic category display
    @FXML private VBox expenseStatusContainer; // Container for expense status list
    
    // Chatbot
    @FXML private Button chatbotBtn;

    @FXML private VBox payPaneExpenseSummaryContainer;

    @FXML private TableColumn<Expense, String> colExpenseCategory;
    @FXML private TableColumn<Expense, String> colExpenseDate;
    @FXML private TableColumn<Expense, String> colExpenseAmount;
    @FXML private TableColumn<Expense, String> colExpenseDescription;
    
    // Income Table Columns
    @FXML private TableColumn<Income, String> colIncomeName;
    @FXML private TableColumn<Income, String> colIncomeType;
    @FXML private TableColumn<Income, String> colIncomeAmount;

    @FXML
    public void initialize() {
        System.out.println("=== MAIN CONTROLLER INITIALIZATION STARTED ===");
        
        // Verify all UI elements are properly injected
        verifyUIElements();
        
        // Initialize database first to ensure data availability
        initializeDatabase();
        
        // Initialize activity logging system
        initializeActivityLogging();
        
        // Set user information (including default values) with error handling
        try {
            setUserInformation();
        } catch (Exception e) {
            System.err.println("Error in setUserInformation: " + e.getMessage());
            e.printStackTrace();
            // Set basic fallback information to ensure UI is not blank
            setBasicFallbackInformation();
        }
        
        // Top bar actions
        if (mainCloseBtn != null) mainCloseBtn.setOnAction(_e -> handleClose());
        if (mainMinimizeBtn != null) mainMinimizeBtn.setOnAction(_e -> handleMinimize());
        if (mainLogoutBtn != null) mainLogoutBtn.setOnAction(_e -> handleLogout());
        if (mainSettingBtn != null) mainSettingBtn.setOnAction(_e -> handleSetting());

        // Sidebar actions
        if (slidebarHomeBtn != null) slidebarHomeBtn.setOnAction(_e -> showPane(homePane));
        if (slidebarAccountBtn != null) slidebarAccountBtn.setOnAction(_e -> showPane(accountPane));
        if (slidebarPayBtn != null) slidebarPayBtn.setOnAction(_e -> {
            showPane(payPane);
            loadPayPaneData(); // Gọi phương thức tải dữ liệu khi chuyển pane
        });

        if (slidebarIncomeBtn != null) slidebarIncomeBtn.setOnAction(_e -> {
            showPane(incomePane);
            loadIncomeData(); // Load income data when switching to income pane
        });
        if (slidebarStatisticsBtn != null) slidebarStatisticsBtn.setOnAction(_e -> {
            showPane(statisticsPane);
            // **NEW: Auto-refresh statistics when switching to statistics pane**
            refreshStatisticsData();
        });
        if (slidebarInfoBtn != null) slidebarInfoBtn.setOnAction(_e -> handleInfo());

        // Initialize ModernAlert with the main dashboard container
        ModernAlert.setAlertContainer(mainDashboard);
        
        // Initialize form components
        initializeFormComponents();

        initializeStatisticsForm();
        
        // Setup real-time validation
        setupAccountFormValidation();
        
        // Initialize category management
        initializeCategoryManagement();
        
        // Initialize chatbot
        initializeChatbot();
        
        // Start chat message cleanup scheduler
        ChatMessageScheduler.startCleanupScheduler();
        
        // Initialize account settings manager
        AccountSettingsManager.initialize(this);
        
        // Load user theme preference
        loadUserPreferences();

        // Initialize theme (CSS should already be loaded from loading screen)
        initializeTheme();
        
        // Show welcome message
        showWelcomeMessage();
        
        // Test theme switching directly
        testThemeSwitching();
        
        // Mặc định hiển thị trang chủ
        showPane(homePane);
        
        System.out.println("=== MAIN CONTROLLER INITIALIZATION COMPLETED ===");

        configureExpenseHistoryTable();
        configureIncomeTable();
    }

    public void setupAfterLogin(String username) {
        System.out.println("=== CONFIGURING MAIN CONTROLLER FOR USER: " + username + " ===");
        try {
            // Cập nhật lại ActivityLogger với người dùng hiện tại
            ActivityLogger.setCurrentUsername(username);
            ActivityLogger.logLogin(username);

            // Tải và hiển thị tất cả thông tin của người dùng
            setUserInformation(); 

            // Tải các thông tin phụ thuộc người dùng khác
            loadCategoriesFromDatabase();
            loadIncomeData(); // Load income data
            loadStatisticsData();

        } catch (Exception e) {
            System.err.println("Error during post-login setup: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Verify that all critical UI elements are properly injected from FXML
    private void verifyUIElements() {
        System.out.println("Verifying UI element injection from FXML...");
        
        try {
            // Critical account pane elements
            boolean accountElementsOK = (accountNameLabel != null) && 
                                      (accountCreatedDateLabel != null) && 
                                      (accountDaysUsedLabel != null) && 
                                      (accountEfficiencyLabel != null) && 
                                      (accountDescriptionArea != null);
            
            // Critical top bar elements  
            boolean topBarElementsOK = (userNameLabel != null) && 
                                     (totalSpentLabel != null) && 
                                     (remainingLabel != null);
            
            // Critical pane elements
            boolean paneElementsOK = (homePane != null) && 
                                   (accountPane != null) && 
                                   (payPane != null) && 
                                   (incomePane != null) && 
                                   (statisticsPane != null);
            
            // Control elements
            boolean controlElementsOK = (mainCloseBtn != null) && 
                                       (mainMinimizeBtn != null) && 
                                       (mainLogoutBtn != null) && 
                                       (mainSettingBtn != null);
            
            if (accountElementsOK && topBarElementsOK && paneElementsOK && controlElementsOK) {
                System.out.println("✓ All critical UI elements are properly injected");
            } else {
                System.err.println("⚠ Some UI elements are missing:");
                if (!accountElementsOK) System.err.println("  - Account pane elements missing");
                if (!topBarElementsOK) System.err.println("  - Top bar elements missing");
                if (!paneElementsOK) System.err.println("  - Pane elements missing");
                if (!controlElementsOK) System.err.println("  - Control button elements missing");
            }
            
            // Log specific missing elements for debugging
            if (accountNameLabel == null) System.err.println("  ✗ accountNameLabel is null");
            if (accountCreatedDateLabel == null) System.err.println("  ✗ accountCreatedDateLabel is null");
            if (accountDaysUsedLabel == null) System.err.println("  ✗ accountDaysUsedLabel is null");
            if (accountEfficiencyLabel == null) System.err.println("  ✗ accountEfficiencyLabel is null");
            if (accountDescriptionArea == null) System.err.println("  ✗ accountDescriptionArea is null");
            if (userNameLabel == null) System.err.println("  ✗ userNameLabel is null");
            if (totalSpentLabel == null) System.err.println("  ✗ totalSpentLabel is null");
            if (remainingLabel == null) System.err.println("  ✗ remainingLabel is null");
            
        } catch (Exception e) {
            System.err.println("Error during UI verification: " + e.getMessage());
        }
    }
    
    // Set basic fallback information if main initialization fails
    private void setBasicFallbackInformation() {
        System.out.println("Setting basic fallback information...");
        
        try {
            Platform.runLater(() -> {
                // Set basic welcome message
                if (userNameLabel != null) {
                    userNameLabel.setText("Chào mừng bạn đến với FinanceFlow");
                }
                
                // Set basic account info
                if (accountNameLabel != null) {
                    accountNameLabel.setText("User");
                }
                
                // Set today's date as created date
                if (accountCreatedDateLabel != null) {
                    String today = java.time.LocalDateTime.now()
                        .format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                    accountCreatedDateLabel.setText(today);
                }
                
                // Set 0 days used for new account
                if (accountDaysUsedLabel != null) {
                    accountDaysUsedLabel.setText("0 ngày");
                }
                
                // Set efficiency as not evaluated
                if (accountEfficiencyLabel != null) {
                    accountEfficiencyLabel.setText("Chưa đánh giá");
                }
                
                // Set description area with prompt text
                if (accountDescriptionArea != null) {
                    accountDescriptionArea.setText("");
                    accountDescriptionArea.setPromptText("Thêm mô tả về tài khoản của bạn...");
                }
                
                // Set financial default values
                if (totalSpentLabel != null) {
                    totalSpentLabel.setText("0 VNĐ");
                }
                
                if (remainingLabel != null) {
                    remainingLabel.setText("0 VNĐ");
                    // Remove any color classes for neutral state
                    remainingLabel.getStyleClass().removeAll("negative-amount", "low-amount", "positive-amount");
                }
                
                System.out.println("✓ Basic fallback information set successfully");
            });
            
        } catch (Exception e) {
            System.err.println("Error setting basic fallback information: " + e.getMessage());
        }
    }

    private void initializeFormComponents() {
        if (saveAccountBtn != null) {
            saveAccountBtn.setOnAction(_e -> handleSaveAccount());
        }
        if (changePasswordBtn != null) {
            changePasswordBtn.setOnAction(_e -> handleChangePassword());
        }
        if(deleteAccountBtn != null) {
            deleteAccountBtn.setOnAction(_e -> handleDeleteAccount());
        }
        if (exportDataBtn != null) {
            exportDataBtn.setOnAction(_e -> AccountSettingsManager.exportUserDataEnhanced((Stage) exportDataBtn.getScene().getWindow()));
        }

        // Setup for income form
        if (saveIncomeBtn != null) {
            saveIncomeBtn.setOnAction(_e -> handleSaveIncome());
        }
        if (deleteIncomeBtn != null) {
            deleteIncomeBtn.setOnAction(_e -> handleDeleteIncome());
        }
        if (importExcelBtn != null) {
            importExcelBtn.setOnAction(_e -> AccountSettingsManager.importUserDataEnhanced((Stage) importExcelBtn.getScene().getWindow()));
        }
        if (incomeTypeCombo != null) {
            incomeTypeCombo.setItems(FXCollections.observableArrayList("Hàng tháng", "Hàng tuần", "Một lần"));
            incomeTypeCombo.setValue("Hàng tháng");
        }

        if (accountIncomeField != null) {
            ValidationUtil.setupCurrencyField(accountIncomeField);
        }
        if (incomeValueField != null) {
            ValidationUtil.setupCurrencyField(incomeValueField);
        }

        // Initialize table for expense history
        configureExpenseHistoryTable();
        // Initialize table for income list
        configureIncomeTable();
    }
    
    private void initializeStatisticsForm() {
        try {
            // Initialize time period combo box
            if (timePeriodCombo != null) {
                timePeriodCombo.getItems().addAll(StatisticsManager.getTimePeriodOptions());
                timePeriodCombo.setValue("Tháng này");
                timePeriodCombo.setOnAction(_e -> loadStatisticsData());
            }
            
            // Initialize statistics buttons
            if (refreshStatsBtn != null) {
                refreshStatsBtn.setOnAction(_e -> loadStatisticsData());
            }
            if (exportReportBtn != null) {
                exportReportBtn.setOnAction(_e -> handleExportStatistics());
            }
            
            // Load initial statistics data
            loadStatisticsData();
            
            // **NEW: Validate data consistency for debugging**
            validateDataConsistency();
            
        } catch (Exception e) {
            System.err.println("Error initializing statistics form: " + e.getMessage());
        }
    }

     private void loadPayPaneData() {
        System.out.println("Loading data for payPane...");
        try {
            populatePayPaneSummary();
            populateExpenseHistoryTable();
        } catch (Exception e) {
            System.err.println("Error loading payPane data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void configureExpenseHistoryTable() {
        // Cấu hình từng cột
        // Cột "Loại Chi Tiêu": Tra cứu tên danh mục động từ database
        colExpenseCategory.setCellValueFactory(cellData -> {
            try {
                int categoryId = cellData.getValue().getCategoryId();
                String username = loginController.loggedInUsername;
                
                if (username == null) {
                    return new SimpleStringProperty("Lỗi người dùng");
                }
                
                // Tra cứu tên danh mục động từ database
                Category category = CategoryDAO.getCategoryById(categoryId, username);
                String categoryName = (category != null) ? category.getName() : "Danh mục đã xóa";
                
                return new SimpleStringProperty(categoryName);
            } catch (Exception e) {
                System.err.println("Error getting category name for ID: " + cellData.getValue().getCategoryId() + " - " + e.getMessage());
                return new SimpleStringProperty("Lỗi dữ liệu");
            }
        });

        // Cột "Ngày": Sử dụng phương thức getFormattedDate() từ model Expense
        colExpenseDate.setCellValueFactory(new PropertyValueFactory<>("formattedDate"));

        // Cột "Số Tiền": Sử dụng phương thức getFormattedAmount() từ model Expense
        colExpenseAmount.setCellValueFactory(new PropertyValueFactory<>("formattedAmount"));

        // Cột "Ghi Chú": Lấy trực tiếp từ thuộc tính description
        colExpenseDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
    }


    private void populateExpenseHistoryTable() {
        if (expenseHistoryTable == null) {
            System.err.println("expenseHistoryTable is null. Check FXML file.");
            return;
        }

        // CHANGED: Get username to fetch user-specific expenses
        String username = loginController.loggedInUsername;
        if (username == null) {
            System.err.println("Cannot populate expense history table: No logged-in user.");
            expenseHistoryTable.setItems(FXCollections.observableArrayList());
            expenseHistoryTable.setPlaceholder(new Label("Lỗi: Không tìm thấy người dùng."));
            return;
        }
        
        // Lấy toàn bộ danh sách chi tiêu từ CSDL cho người dùng hiện tại
        List<Expense> expenseList = ExpenseDAO.getAllExpenses(username); // CHANGED
        
        // Chuyển đổi List sang ObservableList để TableView có thể sử dụng
        ObservableList<Expense> observableExpenseList = FXCollections.observableArrayList(expenseList);

        // Đổ dữ liệu vào bảng
        expenseHistoryTable.setItems(observableExpenseList);

        // Thêm một placeholder để hiển thị khi bảng trống
        expenseHistoryTable.setPlaceholder(new Label("Chưa có lịch sử chi tiêu nào."));

        System.out.println("Successfully populated expense history table with " + expenseList.size() + " items for user '" + username + "'.");
    }
    
    /**
     * Refresh expense history table - call this when category data changes
     */
    public void refreshExpenseHistoryTable() {
        try {
            // Only refresh if the payPane is currently visible and table exists
            if (expenseHistoryTable != null) {
                populateExpenseHistoryTable();
                System.out.println("✓ Expense history table refreshed");
            }
        } catch (Exception e) {
            System.err.println("Error refreshing expense history table: " + e.getMessage());
        }
    }

    private void configureIncomeTable() {
        if (incomeTable == null) {
            System.err.println("incomeTable is null. Check FXML file for fx:id.");
            return;
        }

        // Configure table columns if they exist
        if (colIncomeName != null) {
            colIncomeName.setCellValueFactory(new PropertyValueFactory<>("name"));
        }
        if (colIncomeType != null) {
            colIncomeType.setCellValueFactory(new PropertyValueFactory<>("type"));
        }
        if (colIncomeAmount != null) {
            colIncomeAmount.setCellValueFactory(new PropertyValueFactory<>("formattedAmount"));
        }
        
        // Configure row factory to apply special styling for main income
        incomeTable.setRowFactory(_tv -> {
            TableRow<Income> row = new TableRow<>();
            row.itemProperty().addListener((_obs, _oldIncome, newIncome) -> {
                if (newIncome != null) {
                    // Clear existing style classes
                    row.getStyleClass().removeAll("main-income-row", "additional-income-row");
                    
                    // Apply appropriate style class based on income type
                    if ("Thu nhập chính".equals(newIncome.getName())) {
                        row.getStyleClass().add("main-income-row");
                        row.setStyle("-fx-background-color: rgba(34, 197, 94, 0.1); -fx-border-color: #22c55e; -fx-border-width: 0 0 0 3px;");
                    } else {
                        row.getStyleClass().add("additional-income-row");
                        row.setStyle(""); // Reset to default
                    }
                } else {
                    // Clear style when item is null
                    row.getStyleClass().removeAll("main-income-row", "additional-income-row");
                    row.setStyle("");
                }
            });
            return row;
        });

        System.out.println("Income table configured successfully with row styling");
    }

    private void loadIncomeData() {
        String username = loginController.loggedInUsername;
        if (username == null) {
            System.err.println("No logged in user for loading income data");
            return;
        }

        try {
            populateIncomeTable(username);
        } catch (Exception e) {
            System.err.println("Error loading income data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void populateIncomeTable(String username) {
        if (incomeTable == null) {
            System.err.println("incomeTable is null. Check FXML file.");
            return;
        }

        try {
            // Create a combined list for all income sources
            List<Income> allIncomeList = new ArrayList<>();
            
            // 1. Add main income (monthly income from user profile) if exists
            UserAccountDAO.UserProfileData profileData = UserAccountDAO.getUserProfile(username);
            if (profileData != null && profileData.monthlyIncome > 0) {
                // Create a virtual Income object for main income
                Income mainIncome = new Income(
                    username, 
                    "Thu nhập chính", 
                    "Hàng tháng", 
                    profileData.monthlyIncome
                );
                // Set creation date to profile creation date
                mainIncome.setCreatedAt(profileData.createdDate);
                allIncomeList.add(mainIncome);
                System.out.println("Added main income: " + profileData.monthlyIncome + " VNĐ");
            }
            
            // 2. Add additional income sources from database
            List<Income> additionalIncomeList = IncomeDAO.getIncomesByUsername(username);
            allIncomeList.addAll(additionalIncomeList);
            System.out.println("Added " + additionalIncomeList.size() + " additional income sources");
            
            // 3. Sort by creation date (main income first, then others by date)
            allIncomeList.sort((income1, income2) -> {
                // Main income always comes first
                if (income1.getName().equals("Thu nhập chính") && !income2.getName().equals("Thu nhập chính")) {
                    return -1;
                } else if (!income1.getName().equals("Thu nhập chính") && income2.getName().equals("Thu nhập chính")) {
                    return 1;
                } else {
                    // For additional income, sort by creation date (newest first)
                    return income2.getCreatedAt().compareTo(income1.getCreatedAt());
                }
            });

            // Convert List to ObservableList for TableView
            ObservableList<Income> observableIncomeList = FXCollections.observableArrayList(allIncomeList);

            // Populate the table
            incomeTable.setItems(observableIncomeList);

            // Add placeholder for empty table
            if (allIncomeList.isEmpty()) {
                incomeTable.setPlaceholder(new Label("Chưa có nguồn thu nhập nào. Hãy thiết lập thu nhập trong 'Quản lý tài khoản'."));
            } else {
                incomeTable.setPlaceholder(new Label("Không có dữ liệu"));
            }

            // Calculate and display total
            double totalIncome = allIncomeList.stream().mapToDouble(Income::getAmount).sum();
            System.out.println("Successfully populated income table with " + allIncomeList.size() + " items. Total: " + String.format("%,.0f VNĐ", totalIncome));
            
        } catch (Exception e) {
            System.err.println("Error populating income table: " + e.getMessage());
            e.printStackTrace();
            
            // Fallback to show error message
            incomeTable.setItems(FXCollections.observableArrayList());
            incomeTable.setPlaceholder(new Label("Lỗi khi tải dữ liệu thu nhập."));
        }
    }

     private void populatePayPaneSummary() {
        if (payPaneExpenseSummaryContainer == null) {
            System.err.println("payPaneExpenseSummaryContainer is null. Check FXML file for fx:id.");
            return;
        }

        // CHANGED: Get username to fetch user-specific categories and expenses
        String username = loginController.loggedInUsername;
        if (username == null) {
            System.err.println("Cannot populate pay pane summary: No logged-in user.");
            payPaneExpenseSummaryContainer.getChildren().clear();
            payPaneExpenseSummaryContainer.getChildren().add(new Label("Lỗi: Không tìm thấy người dùng."));
            return;
        }

        // Lấy danh sách danh mục từ CSDL cho người dùng hiện tại
        List<Category> categoryList = CategoryDAO.getAllCategories(username); // CHANGED
        
        // Cập nhật số tiền đã chi cho mỗi danh mục
        for (Category category : categoryList) {
            double totalSpent = ExpenseDAO.getTotalSpentByCategoryId(category.getId(), username); // CHANGED
            category.setSpentAmount(totalSpent);
        }

        // Dọn dẹp nội dung cũ và hiển thị nội dung mới
        payPaneExpenseSummaryContainer.getChildren().clear();
        
        if (categoryList.isEmpty()) {
            Label placeholder = new Label("Chưa có danh mục nào để hiển thị.");
            placeholder.getStyleClass().add("section-subtitle");
            payPaneExpenseSummaryContainer.getChildren().add(placeholder);
        } else {
            for (Category category : categoryList) {
                // Tái sử dụng phương thức createExpenseStatusItem đã có
                HBox statusItem = createExpenseStatusItem(category); 
                payPaneExpenseSummaryContainer.getChildren().add(statusItem);
            }
        }
        System.out.println("Successfully populated payPane expense summary for user '" + username + "'.");
    }
    
    private void loadStatisticsData() {
        try {
            String selectedPeriod = timePeriodCombo != null ? 
                timePeriodCombo.getValue() : "Tháng này";
            
            String username = loginController.loggedInUsername;
            if (username == null || username.trim().isEmpty()) {
                System.err.println("No logged in user for statistics");
                return;
            }
            
            // Log statistics viewing activity
            ActivityLogger.logStatisticsView(selectedPeriod);
            
            // Use consistent statistics calculation
            StatisticsManager.StatisticsSummary summary = 
                StatisticsManager.getConsistentStatistics(username);
            
            System.out.println("=== STATISTICS LOADED ===");
            System.out.println("Income: " + summary.totalIncome);
            System.out.println("Expense: " + summary.totalExpense);
            System.out.println("Saving: " + summary.totalSaving);
            System.out.println("Rate: " + summary.savingRate + "%");
            System.out.println("Categories: " + summary.categories.size());
            
            updateStatisticsUI(summary);
            
        } catch (Exception e) {
            System.err.println("Error loading statistics data: " + e.getMessage());
            e.printStackTrace();
            ModernAlert.showError("Lỗi thống kê", 
                "Không thể tải dữ liệu thống kê: " + e.getMessage());
        }
    }
    
    private void updateStatisticsUI(StatisticsManager.StatisticsSummary summary) {
        Platform.runLater(() -> {
            try {
                // Update metric values
                if (totalIncomeValue != null) {
                    totalIncomeValue.setText(StatisticsManager.formatCurrency(summary.totalIncome));
                }
                if (totalExpenseValue != null) {
                    totalExpenseValue.setText(StatisticsManager.formatCurrency(summary.totalExpense));
                }
                if (totalSavingValue != null) {
                    totalSavingValue.setText(StatisticsManager.formatCurrency(summary.totalSaving));
                }
                if (savingRateValue != null) {
                    savingRateValue.setText(String.format("%.1f%%", summary.savingRate));
                }
                
                // Update change percentages
                if (incomeChangeLabel != null) {
                    incomeChangeLabel.setText(StatisticsManager.formatPercentageChange(summary.incomeChange));
                    incomeChangeLabel.getStyleClass().removeAll("positive", "negative", "neutral");
                    incomeChangeLabel.getStyleClass().add(summary.incomeChange > 0 ? "positive" : 
                        summary.incomeChange < 0 ? "negative" : "neutral");
                }
                if (expenseChangeLabel != null) {
                    expenseChangeLabel.setText(StatisticsManager.formatPercentageChange(summary.expenseChange));
                    expenseChangeLabel.getStyleClass().removeAll("positive", "negative", "neutral");
                    expenseChangeLabel.getStyleClass().add(summary.expenseChange > 0 ? "negative" : 
                        summary.expenseChange < 0 ? "positive" : "neutral");
                }
                if (savingChangeLabel != null) {
                    savingChangeLabel.setText(StatisticsManager.formatPercentageChange(summary.savingChange));
                    savingChangeLabel.getStyleClass().removeAll("positive", "negative", "neutral");
                    savingChangeLabel.getStyleClass().add(summary.savingChange > 0 ? "positive" : 
                        summary.savingChange < 0 ? "negative" : "neutral");
                }
                if (rateChangeLabel != null) {
                    rateChangeLabel.setText(StatisticsManager.formatPercentageChange(summary.rateChange));
                    rateChangeLabel.getStyleClass().removeAll("positive", "negative", "neutral");
                    rateChangeLabel.getStyleClass().add(summary.rateChange > 0 ? "positive" : 
                        summary.rateChange < 0 ? "negative" : "neutral");
                }
                
                // Update category breakdown
                updateCategoryBreakdown(summary);

                // Update monthly trend chart
                updateMonthlyTrend(summary);

                // Update financial goals if container exists
                updateFinancialGoals();

                // Update insights if container exists
                updateInsights(summary);
                
            } catch (Exception e) {
                System.err.println("Error updating statistics UI: " + e.getMessage());
            }
        });
    }

    private HBox createCategoryBreakdownItem(StatisticsManager.ExpenseCategory category) {
        // Container chính cho một dòng
        HBox categoryItem = new HBox();
        categoryItem.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        categoryItem.setSpacing(15.0);
        categoryItem.getStyleClass().add("category-item");

        // Dải màu chỉ báo
        VBox indicator = new VBox();
        indicator.setAlignment(javafx.geometry.Pos.CENTER);
        indicator.setMinWidth(8.0);
        indicator.setPrefWidth(8.0);
        indicator.getStyleClass().add("category-indicator");
        indicator.setStyle("-fx-background-color: " + category.color + ";");

        // Tên danh mục
        Label nameLabel = new Label(category.name);
        nameLabel.getStyleClass().add("category-name");
        HBox.setHgrow(nameLabel, javafx.scene.layout.Priority.ALWAYS);

        // Tỷ lệ phần trăm
        Label percentageLabel = new Label(String.format("%.1f%%", category.percentage));
        percentageLabel.getStyleClass().add("category-percentage");

        // Số tiền đã chi
        Label amountLabel = new Label(StatisticsManager.formatFullCurrency(category.amount));
        amountLabel.getStyleClass().add("category-amount");

        // Thêm tất cả vào HBox
        categoryItem.getChildren().addAll(indicator, nameLabel, percentageLabel, amountLabel);

        return categoryItem;
    }
    
    private void updateCategoryBreakdown(StatisticsManager.StatisticsSummary summary) {
        if (expenseBreakdownContainer == null) {
            System.err.println("expenseBreakdownContainer is null. Check FXML file.");
            return;
        }

        System.out.println("=== UPDATING DYNAMIC CATEGORY BREAKDOWN ===");
        
        // Xóa tất cả các mục cũ trước khi thêm mới
        expenseBreakdownContainer.getChildren().clear();

        if (summary.categories.isEmpty() || summary.categories.get(0).name.equals("Chưa có dữ liệu")) {
            Label placeholder = new Label("Chưa có dữ liệu chi tiêu để phân tích.");
            placeholder.getStyleClass().add("category-name");
            expenseBreakdownContainer.getChildren().add(placeholder);
            System.out.println("No categories to display - showing placeholder.");
        } else {
            for (StatisticsManager.ExpenseCategory category : summary.categories) {
                // Tạo một HBox cho mỗi dòng danh mục và thêm vào container
                HBox categoryItem = createCategoryBreakdownItem(category);
                expenseBreakdownContainer.getChildren().add(categoryItem);
            }
            System.out.println("✓ Category breakdown updated with " + summary.categories.size() + " dynamic items.");
        }
    }

    private void updateMonthlyTrend(StatisticsManager.StatisticsSummary summary) {
        if (monthlyTrendContainer == null) return;

        monthlyTrendContainer.getChildren().clear();

        if (summary.trends.isEmpty()) {
            monthlyTrendContainer.getChildren().add(new Label("Vui lòng sử dụng phần mềm đủ 1 tháng."));
        } else {
            for (StatisticsManager.MonthlyTrend trend : summary.trends) {
                monthlyTrendContainer.getChildren().add(createTrendItem(trend));
            }
        }
    }

    private HBox createTrendItem(StatisticsManager.MonthlyTrend trend) {
        HBox trendItem = new HBox();
        trendItem.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        trendItem.setSpacing(10.0);
        trendItem.getStyleClass().add("trend-item");

        Label monthLabel = new Label(trend.month);
        monthLabel.setMinWidth(80.0);
        monthLabel.getStyleClass().add("trend-month");

        VBox valuesContainer = new VBox(3.0);
        HBox.setHgrow(valuesContainer, javafx.scene.layout.Priority.ALWAYS);

        HBox incomeRow = new HBox(5.0);
        Label incomeLabel = new Label("Thu:");
        incomeLabel.getStyleClass().add("trend-label");
        Label incomeValue = new Label(String.format("%,.0f", trend.income));
        incomeValue.getStyleClass().addAll("trend-value", "income");
        incomeRow.getChildren().addAll(incomeLabel, incomeValue);

        HBox expenseRow = new HBox(5.0);
        Label expenseLabel = new Label("Chi:");
        expenseLabel.getStyleClass().add("trend-label");
        Label expenseValue = new Label(String.format("%,.0f", trend.expense));
        expenseValue.getStyleClass().addAll("trend-value", "expense");
        expenseRow.getChildren().addAll(expenseLabel, expenseValue);

        valuesContainer.getChildren().addAll(incomeRow, expenseRow);

        Label savingLabel = new Label(String.format("%s%,.0f", (trend.saving >= 0 ? "+" : ""), trend.saving));
        savingLabel.getStyleClass().add("trend-saving");
        savingLabel.getStyleClass().add(trend.saving >= 0 ? "positive" : "negative");

        trendItem.getChildren().addAll(monthLabel, valuesContainer, savingLabel);
        return trendItem;
    }

    private void updateFinancialGoals() {
        if (financialGoalsContainer == null) return;
        financialGoalsContainer.getChildren().clear();
        
        String username = loginController.loggedInUsername;
        if (username == null) return;

        List<model.FinancialGoal> goals = StatisticsManager.getFinancialGoalsWithProgress(username);

        if (goals.isEmpty()) {
            financialGoalsContainer.getChildren().add(new Label("Bạn chưa đặt mục tiêu nào."));
        } else {
            for (model.FinancialGoal goal : goals) {
                financialGoalsContainer.getChildren().add(createGoalItem(goal));
            }
        }
    }

    private VBox createGoalItem(model.FinancialGoal goal) {
        VBox goalItem = new VBox(5.0);
        goalItem.getStyleClass().add("goal-item");

        Label titleLabel = new Label(goal.getTitle());
        titleLabel.getStyleClass().add("goal-title");

        ProgressBar progressBar = new ProgressBar(goal.getProgressPercentage() / 100.0);
        progressBar.setMaxWidth(Double.MAX_VALUE);
        
        HBox progressText = new HBox();
        progressText.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        Label currentLabel = new Label(goal.getFormattedCurrentAmount());
        currentLabel.getStyleClass().add("goal-current");
        
        Label targetLabel = new Label(" / " + goal.getFormattedTargetAmount());
        targetLabel.getStyleClass().add("goal-target");
        
        progressText.getChildren().addAll(currentLabel, targetLabel);

        goalItem.getChildren().addAll(titleLabel, progressBar, progressText);
        return goalItem;
    }

    private void updateInsights(StatisticsManager.StatisticsSummary summary) {
        if (insightsContainer == null) return;
        insightsContainer.getChildren().clear();

        if (summary.insights.isEmpty()) {
            insightsContainer.getChildren().add(new Label("Chưa có nhận xét nào."));
        } else {
            for (StatisticsManager.Insight insight : summary.insights) {
                insightsContainer.getChildren().add(createInsightItem(insight));
            }
        }
    }

    private VBox createInsightItem(StatisticsManager.Insight insight) {
        VBox insightItem = new VBox(8.0);
        // Áp style class dựa trên loại nhận xét (positive, warning, danger, suggestion)
        insightItem.getStyleClass().add("insight-item");
        insightItem.getStyleClass().add(insight.type.name().toLowerCase());

        HBox content = new HBox(8.0);
        content.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

        // Create a simple text icon instead of FontAwesome
        Label iconLabel = new Label("ℹ");
        iconLabel.getStyleClass().add("insight-indicator");

        Label textLabel = new Label(insight.text);
        textLabel.setWrapText(true);
        textLabel.getStyleClass().add("insight-text");
        HBox.setHgrow(textLabel, javafx.scene.layout.Priority.ALWAYS);

        content.getChildren().addAll(iconLabel, textLabel);
        insightItem.getChildren().add(content);

        return insightItem;
    }
    
    private void resetCategoryDisplay() {
        try {
            if (expenseBreakdownContainer != null) {
                expenseBreakdownContainer.getChildren().clear();
                System.out.println("✓ Dynamic category breakdown container cleared.");
            }
        } catch (Exception e) {
            System.err.println("Error resetting category display: " + e.getMessage());
        }
    }
    
    private void handleExportStatistics() {
        try {
            // String selectedPeriod = timePeriodCombo != null ? 
            //     timePeriodCombo.getValue() : "Tháng này";

            String username = loginController.loggedInUsername;
            if (username == null) {
                ModernAlert.showError("Lỗi", "Không tìm thấy người dùng đăng nhập.");
                return;
            }
            
            // StatisticsManager.StatisticsSummary summary = 
            //     StatisticsManager.calculateStatistics(selectedPeriod);

            StatisticsManager.StatisticsSummary summary =
            StatisticsManager.getConsistentStatistics(username);
            
            StatisticsManager.exportReport(summary, mainDashboard);
            
        } catch (Exception e) {
            System.err.println("Error exporting statistics: " + e.getMessage());
            ModernAlert.showError("Lỗi xuất báo cáo", 
                "Không thể xuất báo cáo thống kê: " + e.getMessage());
        }
    }

    private void setUserInformation() {
        try {
            System.out.println("=== SETTING USER INFORMATION ===");
            
            // Set logged in user information
            String username = loginController.loggedInUsername;
            if (username != null) {
                System.out.println("Setting user information for: " + username);
                
                // Initialize user profile if not exists - This ensures default values
                UserAccountDAO.initializeUserProfile(username);
                System.out.println("✓ User profile initialized/verified");
                
                // Force load profile data to ensure it exists
                UserAccountDAO.UserProfileData profileData = UserAccountDAO.getUserProfile(username);
                if (profileData == null) {
                    System.err.println("WARNING: Profile data still null after initialization");
                    // Force create profile with explicit default values
                    createDefaultUserProfile(username);
                    profileData = UserAccountDAO.getUserProfile(username);
                }
                
                if (profileData != null) {
                    System.out.println("Profile data confirmed:");
                    System.out.println("  - Display Name: " + profileData.displayName);
                    System.out.println("  - Created Date: " + profileData.getFormattedCreatedDate());
                    System.out.println("  - Days Used: " + profileData.getFormattedDaysUsed());
                }
                
                // Get user profile for enhanced display
                String displayName = profileData != null ? profileData.displayName : "User";
                
                if (userNameLabel != null) {
                    userNameLabel.setText(WelcomeManager.getWelcomeText(displayName));
                    System.out.println("✓ User name label set: " + displayName);
                }
                if (accountNameLabel != null) {
                    accountNameLabel.setText(displayName);
                    System.out.println("✓ Account name label set: " + displayName);
                }
                
                // Load detailed account information with default values
                loadDetailedAccountInformation(username);
                
                // Load account statistics for display
                loadAccountStatistics();
                
                // Load and display financial summary
                loadFinancialSummary(username);
                
                System.out.println("✓ User information setup completed");
            } else {
                System.out.println("No logged in user - setting default info");
                if (userNameLabel != null) {
                    userNameLabel.setText("Chào mừng bạn đến với FinanceFlow");
                }
                if (accountNameLabel != null) {
                    accountNameLabel.setText("[Tên tài khoản]");
                }
                setDefaultAccountInfo();
                setDefaultFinancialInfo();
            }
        } catch (Exception e) {
            System.err.println("Error setting user information: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void loadDetailedAccountInformation(String username) {
        try {
            System.out.println("Loading detailed account information for: " + username);
            
            // Double-ensure user profile exists with retries
            UserAccountDAO.UserProfileData profileData = ensureUserProfileExists(username);
            
            if (profileData != null) {
                System.out.println("Profile data loaded:");
                System.out.println("  - Display Name: " + profileData.displayName);
                System.out.println("  - Monthly Income: " + profileData.monthlyIncome);
                System.out.println("  - Created Date: " + profileData.getFormattedCreatedDate());
                System.out.println("  - Days Used: " + profileData.getFormattedDaysUsed());
                System.out.println("  - Description: " + profileData.accountDescription);
                
                // Update UI with profile data - guaranteed to show default values for new users
                Platform.runLater(() -> {
                    // Set account creation date
                    if (accountCreatedDateLabel != null) {
                        accountCreatedDateLabel.setText(profileData.getFormattedCreatedDate());
                        System.out.println("✓ Account created date set: " + profileData.getFormattedCreatedDate());
                    }
                    
                    // Set days used - will be 0 for new users
                    if (accountDaysUsedLabel != null) {
                        accountDaysUsedLabel.setText(profileData.getFormattedDaysUsed());
                        System.out.println("✓ Days used set: " + profileData.getFormattedDaysUsed());
                    }
                    
                    // Set efficiency - will be "Chưa đánh giá" for new users with no income
                    if (accountEfficiencyLabel != null) {
                        String efficiency = UserAccountDAO.calculateEfficiency(username);
                        accountEfficiencyLabel.setText(efficiency);
                        System.out.println("✓ Efficiency set: " + efficiency);
                    }
                    
                    // Load account description if available
                    if (accountDescriptionArea != null) {
                        if (profileData.accountDescription != null && !profileData.accountDescription.trim().isEmpty()) {
                            accountDescriptionArea.setText(profileData.accountDescription);
                            System.out.println("✓ Description loaded: " + profileData.accountDescription.length() + " characters");
                        } else {
                            accountDescriptionArea.setText("");
                            accountDescriptionArea.setPromptText("Thêm mô tả về tài khoản của bạn...");
                            System.out.println("✓ Description area cleared with prompt text (default for new users)");
                        }
                    }
                    
                    // Update account name label with display name - will be "User" for new users
                    if (accountNameLabel != null) {
                        accountNameLabel.setText(profileData.displayName);
                        System.out.println("✓ Account name label updated: " + profileData.displayName);
                    }
                });
                
                System.out.println("✓ Detailed account information loaded successfully for: " + username);
            } else {
                System.err.println("ERROR: Could not create or load user profile, using fallback defaults");
                Platform.runLater(() -> {
                    setFallbackDefaultAccountInfo();
                });
            }
        } catch (Exception e) {
            System.err.println("Error loading detailed account information: " + e.getMessage());
            e.printStackTrace();
            Platform.runLater(() -> {
                setFallbackDefaultAccountInfo();
            });
        }
    }
    
    // Ensure user profile exists with multiple attempts
    private UserAccountDAO.UserProfileData ensureUserProfileExists(String username) {
        UserAccountDAO.UserProfileData profileData = null;
        
        try {
            // First attempt: try normal initialization
            UserAccountDAO.initializeUserProfile(username);
            profileData = UserAccountDAO.getUserProfile(username);
            
            if (profileData != null) {
                System.out.println("✓ User profile found on first attempt");
                return profileData;
            }
            
            // Second attempt: force creation
            System.out.println("First attempt failed, forcing creation...");
            createDefaultUserProfile(username);
            profileData = UserAccountDAO.getUserProfile(username);
            
            if (profileData != null) {
                System.out.println("✓ User profile created and retrieved successfully");
                return profileData;
            }
            
            // Third attempt: direct database check and manual creation
            System.out.println("Second attempt failed, trying direct database approach...");
            profileData = createAndRetrieveProfile(username);
            
            if (profileData != null) {
                System.out.println("✓ User profile manually created and retrieved");
                return profileData;
            }
            
        } catch (Exception e) {
            System.err.println("Error in ensureUserProfileExists: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.err.println("✗ All attempts to create user profile failed");
        return null;
    }
    
    // Manual profile creation and retrieval
    private UserAccountDAO.UserProfileData createAndRetrieveProfile(String username) {
        try {
            // Create a profile data object with default values
            UserAccountDAO.UserProfileData profile = new UserAccountDAO.UserProfileData();
            profile.username = username;
            profile.displayName = "User";
            profile.createdDate = java.time.LocalDateTime.now();
            profile.lastLogin = java.time.LocalDateTime.now();
            profile.totalLogins = 1;
            profile.monthlyIncome = 0.0;
            profile.accountDescription = null;
            profile.efficiencyScore = 0.0;
            profile.totalExpenses = 0.0;
            profile.totalIncome = 0.0;
            profile.savingsAmount = 0.0;
            
            // Try to update/insert
            boolean success = UserAccountDAO.updateUserProfile(profile);
            if (!success) {
                // If update failed, try direct insert
                createDefaultUserProfile(username);
                return UserAccountDAO.getUserProfile(username);
            }
            
            return profile;
            
        } catch (Exception e) {
            System.err.println("Error in createAndRetrieveProfile: " + e.getMessage());
            return null;
        }
    }
    
    // Fallback default account info when all else fails
    private void setFallbackDefaultAccountInfo() {
        try {
            if (accountCreatedDateLabel != null) {
                String today = java.time.LocalDateTime.now().format(
                    java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
                accountCreatedDateLabel.setText(today);
                System.out.println("✓ Fallback created date set: " + today);
            }
            if (accountDaysUsedLabel != null) {
                accountDaysUsedLabel.setText("0 ngày");
                System.out.println("✓ Fallback days used set: 0 ngày");
            }
            if (accountEfficiencyLabel != null) {
                accountEfficiencyLabel.setText("Chưa đánh giá");
                System.out.println("✓ Fallback efficiency set: Chưa đánh giá");
            }
            if (accountNameLabel != null) {
                accountNameLabel.setText("User");
                System.out.println("✓ Fallback account name set: User");
            }
            if (accountDescriptionArea != null) {
                accountDescriptionArea.setText("");
                accountDescriptionArea.setPromptText("Thêm mô tả về tài khoản của bạn...");
                System.out.println("✓ Fallback description area set with prompt");
            }
        } catch (Exception e) {
            System.err.println("Error setting fallback default info: " + e.getMessage());
        }
    }
    
    private void setDefaultAccountInfo() {
        if (accountCreatedDateLabel != null) {
            accountCreatedDateLabel.setText("[Ngày tạo tài khoản]");
        }
        if (accountDaysUsedLabel != null) {
            accountDaysUsedLabel.setText("[Số ngày]");
        }
        if (accountEfficiencyLabel != null) {
            accountEfficiencyLabel.setText("[Hiệu quả]");
        }
    }
    
    // Force create user profile with explicit default values
    private void createDefaultUserProfile(String username) {
        try {
            System.out.println("Force creating default user profile for: " + username);
            
            try (java.sql.Connection conn = DatabaseUtil.getConnection()) {
                String sql = """
                    INSERT OR REPLACE INTO user_profiles 
                    (username, display_name, created_date, last_login, total_logins, monthly_income, 
                     account_description, efficiency_score, total_expenses, total_income, savings_amount) 
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
                
                java.sql.PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, username);
                stmt.setString(2, "User"); // Default display name
                stmt.setTimestamp(3, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now())); // Created date = now
                stmt.setTimestamp(4, java.sql.Timestamp.valueOf(java.time.LocalDateTime.now())); // Last login = now
                stmt.setInt(5, 1); // Total logins = 1
                stmt.setDouble(6, 0.0); // Monthly income = 0
                stmt.setString(7, null); // Account description = null
                stmt.setDouble(8, 0.0); // Efficiency score = 0
                stmt.setDouble(9, 0.0); // Total expenses = 0
                stmt.setDouble(10, 0.0); // Total income = 0
                stmt.setDouble(11, 0.0); // Savings amount = 0
                
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    System.out.println("✓ Default user profile created successfully");
                } else {
                    System.err.println("✗ Failed to create default user profile");
                }
                
            }
            
        } catch (Exception e) {
            System.err.println("Error creating default user profile: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Public method for AccountSettingsManager to refresh account info
    public void refreshAccountInformation() {
        String username = loginController.loggedInUsername;
        if (username != null) {
            loadDetailedAccountInformation(username);
        }
    }
    
    // Public method to update just the efficiency
    public void updateEfficiencyLabel(String efficiency) {
        Platform.runLater(() -> {
            if (accountEfficiencyLabel != null) {
                accountEfficiencyLabel.setText(efficiency);
            }
        });
    }
    
    // Setup real-time validation for account form
    private void setupAccountFormValidation() {
        try {
            // Add input validation for account name field
            if (accountNameField != null) {
                accountNameField.textProperty().addListener((_obs, _oldText, newText) -> {
                    validateAccountNameField(newText);
                });
            }
            
            // Add input validation for income field
            if (accountIncomeField != null) {
                accountIncomeField.textProperty().addListener((_obs, _oldText, newText) -> {
                    validateIncomeField(newText);
                });
            }
            
            // Add input validation for description area
            if (accountDescriptionArea != null) {
                accountDescriptionArea.textProperty().addListener((_obs, _oldText, newText) -> {
                    validateDescriptionArea(newText);
                });
            }
            
        } catch (Exception e) {
            System.err.println("Error setting up form validation: " + e.getMessage());
        }
    }
    
    private void validateAccountNameField(String text) {
        if (accountNameField == null) return;
        
        if (text.isEmpty()) {
            // Clear any error styling
            accountNameField.getStyleClass().removeAll("error-field");
        } else if (!AccountSettingsManager.ValidationUtils.validateDisplayName(text)) {
            // Add error styling
            if (!accountNameField.getStyleClass().contains("error-field")) {
                accountNameField.getStyleClass().add("error-field");
            }
        } else {
            // Remove error styling
            accountNameField.getStyleClass().removeAll("error-field");
        }
    }
    
    private void validateIncomeField(String text) {
        if (accountIncomeField == null) return;
        
        if (text.isEmpty()) {
            // Clear any error styling
            accountIncomeField.getStyleClass().removeAll("error-field");
        } else if (!AccountSettingsManager.ValidationUtils.validateMonthlyIncome(text)) {
            // Add error styling
            if (!accountIncomeField.getStyleClass().contains("error-field")) {
                accountIncomeField.getStyleClass().add("error-field");
            }
        } else {
            // Remove error styling
            accountIncomeField.getStyleClass().removeAll("error-field");
        }
    }
    
    private void validateDescriptionArea(String text) {
        if (accountDescriptionArea == null) return;
        
        if (!AccountSettingsManager.ValidationUtils.validateAccountDescription(text)) {
            // Add error styling
            if (!accountDescriptionArea.getStyleClass().contains("error-field")) {
                accountDescriptionArea.getStyleClass().add("error-field");
            }
        } else {
            // Remove error styling
            accountDescriptionArea.getStyleClass().removeAll("error-field");
        }
    }
    
    private void loadUserPreferences() {
        try {
            // Load theme preference - default to light theme (false)
            boolean savedDarkTheme = AccountManager.getThemePreference();
            isDarkTheme = savedDarkTheme;
            System.out.println("Loaded user theme preference: " + (isDarkTheme ? "dark" : "light"));
        } catch (Exception e) {
            System.err.println("Error loading user preferences: " + e.getMessage());
            // Default to light theme if error
            isDarkTheme = false;
        }
    }
    
    private void showWelcomeMessage() {
        try {
            String username = loginController.loggedInUsername;
            if (username != null) {
                // Show welcome message after a short delay to ensure UI is ready
                Platform.runLater(() -> {
                    try {
                        Thread.sleep(1000); // Wait 1 second
                        WelcomeManager.showWelcomeMessage(username);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }
        } catch (Exception e) {
            System.err.println("Error showing welcome message: " + e.getMessage());
        }
    }
    
    private void loadAccountStatistics() {
        try {
            AccountManager.AccountStats stats = AccountManager.getAccountStatistics();
            // Update UI with statistics (placeholder for future implementation)
            System.out.println("Account stats loaded: " + stats.daysUsed + " days used, efficiency: " + stats.efficiency);
        } catch (Exception e) {
            System.err.println("Error loading account statistics: " + e.getMessage());
        }
    }
    
    // Load financial summary and update UI
    private void loadFinancialSummary(String username) {
        try {
            System.out.println("Loading financial summary for: " + username);
            
            // Get user profile to get monthly income
            UserAccountDAO.UserProfileData profileData = UserAccountDAO.getUserProfile(username);
            final double monthlyIncome;
            if (profileData != null) {
                monthlyIncome = profileData.monthlyIncome;
                System.out.println("Monthly income from profile: " + monthlyIncome);
            } else {
                monthlyIncome = 0;
            }
            
            // Get additional income (raw amount, not monthly equivalent)
            double additionalIncome = IncomeDAO.getTotalAdditionalIncomeRaw(username);
            System.out.println("Additional income (raw total): " + additionalIncome);
            
            // Calculate total income (main + additional)
            double totalIncome = monthlyIncome + additionalIncome;
            System.out.println("Total income calculated: " + totalIncome);
            
            // Calculate total expenses from all categories
            double totalExpenses = calculateTotalExpenses(username); // CHANGED
            System.out.println("Total expenses calculated: " + totalExpenses);
            
            // Calculate remaining amount (total income - expenses)
            double remainingAmount = totalIncome - totalExpenses;
            System.out.println("Remaining amount calculated: " + remainingAmount);
            
            // Update UI on JavaFX Application Thread
            Platform.runLater(() -> {
                updateFinancialDisplay(totalExpenses, totalIncome, remainingAmount);
            });
            
        } catch (Exception e) {
            System.err.println("Error loading financial summary: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Calculate total expenses from all categories
    private double calculateTotalExpenses(String username) { // CHANGED
        try {
            // Get all expenses from database for the specific user
            List<Expense> allExpenses = ExpenseDAO.getAllExpenses(username); // CHANGED
            double total = 0;
            
            for (Expense expense : allExpenses) {
                total += expense.getAmount();
            }
            
            System.out.println("Calculated total expenses: " + total + " from " + allExpenses.size() + " expenses for user '" + username + "'");
            return total;
            
        } catch (Exception e) {
            System.err.println("Error calculating total expenses: " + e.getMessage());
            return 0;
        }
    }
    
    // Update financial display in UI
    private void updateFinancialDisplay(double totalExpenses, double totalIncome, double remainingAmount) {
        try {
            // Update total spent label
            if (totalSpentLabel != null) {
                String formattedExpenses = String.format("%,.0f VNĐ", totalExpenses);
                totalSpentLabel.setText(formattedExpenses);
                System.out.println("✓ Total spent label updated: " + formattedExpenses);
            }
            
            // Update remaining label
            if (remainingLabel != null) {
                String formattedRemaining = String.format("%,.0f VNĐ", remainingAmount);
                remainingLabel.setText(formattedRemaining);
                
                // Add color coding based on remaining amount
                remainingLabel.getStyleClass().removeAll("negative-amount", "low-amount", "positive-amount");
                if (remainingAmount < 0) {
                    remainingLabel.getStyleClass().add("negative-amount");
                } else if (remainingAmount < totalIncome * 0.1) { // Less than 10% remaining
                    remainingLabel.getStyleClass().add("low-amount");
                } else {
                    remainingLabel.getStyleClass().add("positive-amount");
                }
                
                System.out.println("✓ Remaining label updated: " + formattedRemaining);
            }
            
            // Update user name label - Simple welcome message only
            if (userNameLabel != null) {
                String username = loginController.loggedInUsername;
                UserAccountDAO.UserProfileData profileData = UserAccountDAO.getUserProfile(username);
                String displayName = profileData != null ? profileData.displayName : username;
                
                String welcomeText = WelcomeManager.getWelcomeText(displayName);
                userNameLabel.setText(welcomeText);
                System.out.println("✓ User name label updated with welcome message");
            }
            
        } catch (Exception e) {
            System.err.println("Error updating financial display: " + e.getMessage());
        }
    }
    
    // Set default financial information
    private void setDefaultFinancialInfo() {
        try {
            if (totalSpentLabel != null) {
                totalSpentLabel.setText("0 VNĐ");
            }
            if (remainingLabel != null) {
                remainingLabel.setText("0 VNĐ");
                // Remove any color classes
                remainingLabel.getStyleClass().removeAll("negative-amount", "low-amount", "positive-amount");
            }
            System.out.println("✓ Default financial info set");
        } catch (Exception e) {
            System.err.println("Error setting default financial info: " + e.getMessage());
        }
    }

    private void showPane(Node paneToShow) {
        try {
            // Ẩn tất cả các pane trung tâm
            if (homePane != null) homePane.setVisible(false);
            if (accountPane != null) accountPane.setVisible(false);
            if (payPane != null) payPane.setVisible(false);
            if (incomePane != null) incomePane.setVisible(false);
            if (statisticsPane != null) statisticsPane.setVisible(false);

            // Hiện pane được chọn
            if (paneToShow != null) {
                paneToShow.setVisible(true);
                System.out.println("Switched to pane: " + paneToShow.getId());
                
                // Log navigation activity
                String paneName = getPaneName(paneToShow);
                ActivityLogger.logPaneNavigation(paneName);
            } else {
                System.err.println("Attempted to show null pane");
            }
        } catch (Exception e) {
            System.err.println("Error switching panes: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private String getPaneName(Node pane) {
        if (pane == homePane) return "Trang chủ";
        else if (pane == accountPane) return "Tài khoản";
        else if (pane == payPane) return "Chi tiêu";
        else if (pane == incomePane) return "Thu nhập";
        else if (pane == statisticsPane) return "Thống kê";
        else return "Không xác định";
    }

    // Form action handlers
    private void handleSaveAccount() {
        try {
            System.out.println("=== HANDLE SAVE ACCOUNT STARTED ===");
            
            // Get form data
            String newName = accountNameField != null ? accountNameField.getText() : "";
            String newIncome = accountIncomeField != null ? accountIncomeField.getText() : "";
            String description = accountDescriptionArea != null ? accountDescriptionArea.getText() : "";
            String username = loginController.loggedInUsername;
            
            System.out.println("Form data collected:");
            System.out.println("  - New Name: '" + newName + "'");
            System.out.println("  - New Income: '" + newIncome + "'");
            System.out.println("  - Description: '" + description + "'");
            System.out.println("  - Username: '" + username + "'");
            
            if (username == null || username.trim().isEmpty()) {
                System.err.println("ERROR: No logged in user");
                ModernAlert.showError("Lỗi", "Không thể xác định người dùng hiện tại!");
                return;
            }
            
            // Check if at least one field has data
            boolean hasData = (newName != null && !newName.trim().isEmpty()) ||
                            (newIncome != null && !newIncome.trim().isEmpty()) ||
                            (description != null && !description.trim().isEmpty());
            
            if (!hasData) {
                System.out.println("WARNING: No data to save");
                ModernAlert.showWarning("Cảnh báo", "Vui lòng nhập ít nhất một thông tin cần cập nhật!");
                return;
            }
            
            // Get current user profile data
            System.out.println("Getting current user profile...");
            UserAccountDAO.UserProfileData profileData = UserAccountDAO.getUserProfile(username);
            if (profileData == null) {
                System.err.println("ERROR: Cannot load user profile, trying to initialize...");
                // Try to initialize profile first
                UserAccountDAO.initializeUserProfile(username);
                profileData = UserAccountDAO.getUserProfile(username);
                
                if (profileData == null) {
                    System.err.println("ERROR: Still cannot load user profile after initialization");
                    ModernAlert.showError("Lỗi", "Không thể tải thông tin tài khoản!");
                    return;
                }
            }
            
            System.out.println("Current profile data loaded:");
            System.out.println("  - Current Display Name: '" + profileData.displayName + "'");
            System.out.println("  - Current Monthly Income: " + profileData.monthlyIncome);
            System.out.println("  - Current Description: '" + profileData.accountDescription + "'");
            
            // Validate and update display name
            if (newName != null && !newName.trim().isEmpty()) {
                System.out.println("Validating display name...");
                if (!AccountSettingsManager.ValidationUtils.validateDisplayName(newName.trim())) {
                    System.err.println("ERROR: Invalid display name");
                    ModernAlert.showWarning("Lỗi", "Tên hiển thị phải từ 2-50 ký tự và chỉ chứa chữ cái, số và khoảng trắng!");
                    return;
                }
                profileData.displayName = newName.trim();
                System.out.println("  ✓ Display name updated to: '" + profileData.displayName + "'");
            }
            
            // Validate and update monthly income
            if (newIncome != null && !newIncome.trim().isEmpty()) {
                System.out.println("Validating monthly income...");
                if (!AccountSettingsManager.ValidationUtils.validateMonthlyIncome(newIncome)) {
                    System.err.println("ERROR: Invalid monthly income format");
                    ModernAlert.showWarning("Cảnh báo", "Thu nhập phải là một số hợp lệ từ 0 đến 999,999,999!");
                    return;
                }
                try {
                    // Handle various number formats
                    String cleanIncome = newIncome.replace(",", "").replace(".", "").replace(" ", "");
                    double income = Double.parseDouble(cleanIncome);
                    if (income < 0 || income > 999999999) {
                        System.err.println("ERROR: Income out of range: " + income);
                        ModernAlert.showWarning("Cảnh báo", "Thu nhập phải từ 0 đến 999,999,999!");
                        return;
                    }
                    profileData.monthlyIncome = income;
                    System.out.println("  ✓ Monthly income updated to: " + profileData.monthlyIncome);
                } catch (NumberFormatException e) {
                    System.err.println("ERROR: Cannot parse income: " + e.getMessage());
                    ModernAlert.showWarning("Cảnh báo", "Thu nhập phải là một số hợp lệ!");
                    return;
                }
            }
            
            // Validate and update description
            if (description != null) {
                System.out.println("Validating account description...");
                if (!AccountSettingsManager.ValidationUtils.validateAccountDescription(description)) {
                    System.err.println("ERROR: Description too long");
                    ModernAlert.showWarning("Lỗi", "Mô tả tài khoản không được quá 500 ký tự!");
                    return;
                }
                profileData.accountDescription = description.trim();
                System.out.println("  ✓ Description updated");
            }
            
            // Save to database via UserAccountDAO
            System.out.println("Saving to database...");

            String finalDisplayName = profileData.displayName;
            double finalMonthlyIncome = profileData.monthlyIncome;
            String finalDescription = profileData.accountDescription;

            // boolean success = UserAccountDAO.updateUserProfile(profileData);
            boolean success = UserAccountDAO.updateBasicProfileInfo(username, finalDisplayName, finalMonthlyIncome, finalDescription);

            
            if (success) {
                System.out.println("✓ Database update successful");
                
                // Also update legacy AccountManager profile for compatibility
                // try {
                //     AccountManager.UserProfile legacyProfile = AccountManager.getCurrentUserProfile();
                //     if (legacyProfile != null) {
                //         if (newName != null && !newName.trim().isEmpty()) {
                //             legacyProfile.setDisplayName(newName.trim());
                //         }
                //         if (newIncome != null && !newIncome.trim().isEmpty()) {
                //             try {
                //                 String cleanIncome = newIncome.replace(",", "").replace(".", "").replace(" ", "");
                //                 double income = Double.parseDouble(cleanIncome);
                //                 legacyProfile.setMonthlyIncome(income);
                //             } catch (NumberFormatException e) {
                //                 System.err.println("Warning: Cannot update legacy profile income: " + e.getMessage());
                //             }
                //         }
                //         AccountManager.updateUserProfile(legacyProfile);
                //         System.out.println("✓ Legacy profile updated");
                //     }
                // } catch (Exception e) {
                //     System.err.println("Warning: Error updating legacy profile: " + e.getMessage());
                //     // Don't fail the whole operation for legacy profile issues
                // }
                
                // Show success message
                ModernAlert.showSuccess("Thành công", 
                    "Thông tin tài khoản đã được lưu thành công!\n" +
                    "• Tên hiển thị: " + profileData.displayName + "\n" +
                    "• Thu nhập: " + String.format("%,.0f VNĐ", profileData.monthlyIncome));
                
                // Log account update activity
                String changes = String.format("Tên: %s, Thu nhập: %,.0f VNĐ", 
                    profileData.displayName, profileData.monthlyIncome);
                ActivityLogger.logAccountUpdate(changes);
                
                // Refresh user information display
                System.out.println("Refreshing UI display...");
                setUserInformation();
                
                // Also refresh financial summary to update remaining amount
                loadFinancialSummary(username);
                
                // Clear form fields after successful save
                if (accountNameField != null) accountNameField.clear();
                if (accountIncomeField != null) accountIncomeField.clear();
                // Don't clear description area as it shows current description
                
                System.out.println("✓ UI refreshed and form fields cleared");
                
            } else {
                System.err.println("ERROR: Database update failed");
                ModernAlert.showError("Lỗi", "Không thể lưu thông tin tài khoản vào cơ sở dữ liệu!");
            }
            
            System.out.println("=== HANDLE SAVE ACCOUNT COMPLETED ===");
            
        } catch (Exception e) {
            System.err.println("ERROR: Exception in handleSaveAccount: " + e.getMessage());
            e.printStackTrace();
            ModernAlert.showError("Lỗi", "Có lỗi xảy ra khi lưu thông tin: " + e.getMessage());
        }
    }
    
    private void handleChangePassword() {
        try {
            Stage stage = (Stage) changePasswordBtn.getScene().getWindow();
            AccountSettingsManager.showModernPasswordChangeDialog(stage);
        } catch (Exception e) {
            ModernAlert.showError("Lỗi", "Có lỗi xảy ra khi mở dialog đổi mật khẩu: " + e.getMessage());
        }
    }
    
    private void handleDeleteAccount() {
        try {
            Stage stage = (Stage) deleteAccountBtn.getScene().getWindow();
            AccountSettingsManager.showModernAccountDeletionDialog(stage);
        } catch (Exception e) {
            ModernAlert.showError("Lỗi", "Có lỗi xảy ra khi xóa tài khoản: " + e.getMessage());
        }
    }
    
    private void showPasswordChangeDialog() {
        try {
            // Create a simple password change dialog using TextInputDialog
            javafx.scene.control.TextInputDialog currentPasswordDialog = new javafx.scene.control.TextInputDialog();
            currentPasswordDialog.setTitle("Đổi mật khẩu");
            currentPasswordDialog.setHeaderText("Nhập mật khẩu hiện tại:");
            currentPasswordDialog.setContentText("Mật khẩu hiện tại:");
            
            Optional<String> currentPasswordResult = currentPasswordDialog.showAndWait();
            if (!currentPasswordResult.isPresent()) return;
            
            javafx.scene.control.TextInputDialog newPasswordDialog = new javafx.scene.control.TextInputDialog();
            newPasswordDialog.setTitle("Đổi mật khẩu");
            newPasswordDialog.setHeaderText("Nhập mật khẩu mới:");
            newPasswordDialog.setContentText("Mật khẩu mới:");
            
            Optional<String> newPasswordResult = newPasswordDialog.showAndWait();
            if (!newPasswordResult.isPresent()) return;
            
            javafx.scene.control.TextInputDialog confirmPasswordDialog = new javafx.scene.control.TextInputDialog();
            confirmPasswordDialog.setTitle("Đổi mật khẩu");
            confirmPasswordDialog.setHeaderText("Xác nhận mật khẩu mới:");
            confirmPasswordDialog.setContentText("Xác nhận mật khẩu:");
            
            Optional<String> confirmPasswordResult = confirmPasswordDialog.showAndWait();
            if (!confirmPasswordResult.isPresent()) return;
            
            // Call AccountManager to change password
            AccountManager.changePassword(
                currentPasswordResult.get(),
                newPasswordResult.get(),
                confirmPasswordResult.get()
            );
            
        } catch (Exception e) {
                         ModernAlert.showError("Lỗi", "Có lỗi xảy ra khi đổi mật khẩu: " + e.getMessage());
         }
     }
     
             private void handleExportData() {
        try {
            // Log export activity
            ActivityLogger.logDataExport("Xuất dữ liệu người dùng");
            
            // Debug test first
            AccountSettingsManager.debugExportImport();
            
            Stage stage = (Stage) exportDataBtn.getScene().getWindow();
            AccountSettingsManager.exportUserDataEnhanced(stage);
        } catch (Exception e) {
            System.err.println("Export error: " + e.getMessage());
            e.printStackTrace();
            ModernAlert.showError("Lỗi", "Có lỗi xảy ra khi xuất dữ liệu: " + e.getMessage());
        }
    }
     
    private void handleImportData() {
        try {
            // Log import activity
            ActivityLogger.logDataImport("Nhập dữ liệu người dùng");
            
            // Debug test first
            AccountSettingsManager.debugExportImport();
            
            Stage stage = (Stage) exportDataBtn.getScene().getWindow();
            AccountSettingsManager.importUserDataEnhanced(stage);
        } catch (Exception e) {
            System.err.println("Import error: " + e.getMessage());
            e.printStackTrace();
            ModernAlert.showError("Lỗi", "Có lỗi xảy ra khi nhập dữ liệu: " + e.getMessage());
        }
    }
    
    private void handleSaveIncome() {
        try {
            System.out.println("=== HANDLE SAVE INCOME STARTED ===");
            
            String incomeName = incomeNameField.getText().trim();
            String incomeType = (String) incomeTypeCombo.getValue();
            String incomeValue = incomeValueField.getText().trim();
            String username = loginController.loggedInUsername;
            
            System.out.println("Form data collected:");
            System.out.println("  - Income Name: '" + incomeName + "'");
            System.out.println("  - Income Type: '" + incomeType + "'");
            System.out.println("  - Income Value: '" + incomeValue + "'");
            System.out.println("  - Username: '" + username + "'");
            
            // Validate inputs
            if (username == null || username.trim().isEmpty()) {
                System.err.println("ERROR: No logged in user");
                ModernAlert.showError("Lỗi", "Không thể xác định người dùng hiện tại!");
                return;
            }
            
            if (incomeName.isEmpty() || incomeValue.isEmpty() || incomeType == null) {
                System.out.println("ERROR: Missing required fields");
                ModernAlert.showWarning("Cảnh báo", "Vui lòng điền đầy đủ thông tin!\n" +
                    "• Tên thu nhập\n" +
                    "• Loại thu nhập\n" +
                    "• Giá trị thu nhập");
                return;
            }
            
            // Validate income name length
            if (incomeName.length() < 2 || incomeName.length() > 100) {
                System.err.println("ERROR: Invalid income name length");
                ModernAlert.showWarning("Cảnh báo", "Tên thu nhập phải từ 2-100 ký tự!");
                return;
            }
            
            // Parse and validate income value
            double amount = 0;
            try {
                // Handle various number formats
                String cleanValue = incomeValue.replace(",", "").replace(".", "").replace(" ", "");
                amount = Double.parseDouble(cleanValue);
                
                if (amount <= 0) {
                    System.err.println("ERROR: Income amount must be positive: " + amount);
                    ModernAlert.showWarning("Cảnh báo", "Giá trị thu nhập phải lớn hơn 0!");
                    return;
                }
                
                if (amount > 999999999) {
                    System.err.println("ERROR: Income amount too large: " + amount);
                    ModernAlert.showWarning("Cảnh báo", "Giá trị thu nhập không được vượt quá 999,999,999!");
                    return;
                }
                
            } catch (NumberFormatException e) {
                System.err.println("ERROR: Cannot parse income value: " + e.getMessage());
                ModernAlert.showWarning("Cảnh báo", "Giá trị thu nhập không hợp lệ!\nVui lòng nhập một số hợp lệ.");
                return;
            }
            
            System.out.println("All validations passed. Creating income object...");
            
            // Create new income object
            Income newIncome = new Income(username, incomeName, incomeType, amount);
            System.out.println("Income object created: " + newIncome);
            
            // Save to database
            System.out.println("Saving income to database...");
            boolean saved = IncomeDAO.insertIncome(newIncome);
            
            if (saved) {
                System.out.println("✓ Income saved successfully to database");
                
                // Log income addition activity
                ActivityLogger.logIncomeAdded(incomeName, amount, incomeType);
                System.out.println("✓ Activity logged");
                
                // Show success message with details
                String monthlyEquivalent = String.format("%,.0f VNĐ/tháng", newIncome.getMonthlyEquivalent());
                ModernAlert.showSuccess("Thành công", 
                    "Thu nhập đã được thêm thành công!\n\n" +
                    "• Tên: " + incomeName + "\n" +
                    "• Loại: " + incomeType + "\n" +
                    "• Giá trị: " + String.format("%,.0f VNĐ", amount) + "\n" +
                    "• Tương đương hàng tháng: " + monthlyEquivalent);
                
                // Refresh UI
                System.out.println("Refreshing UI components...");
                
                // Refresh income table
                populateIncomeTable(username);
                
                // Refresh financial summary to update the green amount
                loadFinancialSummary(username);
                
                // **NEW: Auto-refresh statistics when income changes**
                refreshStatisticsData();
                
                // Clear form fields
                incomeNameField.clear();
                incomeValueField.clear();
                incomeTypeCombo.setValue("Hàng tháng"); // Reset to default
                
                System.out.println("✓ UI, financial summary, and statistics refreshed and form cleared");
                
            } else {
                System.err.println("ERROR: Failed to save income to database");
                ModernAlert.showError("Lỗi", "Không thể lưu thu nhập vào cơ sở dữ liệu!\nVui lòng thử lại.");
            }
            
            System.out.println("=== HANDLE SAVE INCOME COMPLETED ===");
            
        } catch (Exception e) {
            System.err.println("ERROR: Exception in handleSaveIncome: " + e.getMessage());
            e.printStackTrace();
            ModernAlert.showError("Lỗi", "Có lỗi xảy ra khi lưu thu nhập:\n" + e.getMessage());
        }
    }
    
    private void handleImportExcel() {
        ModernAlert.showInfo("Thông báo", "Chức năng nhập từ Excel đang được phát triển!");
    }
    
    private void handleDeleteIncome() {
        try {
            // Get selected income from table
            if (incomeTable == null) {
                ModernAlert.showWarning("Lỗi", "Không thể truy cập bảng thu nhập!");
                return;
            }
            
            Income selectedIncome = (Income) incomeTable.getSelectionModel().getSelectedItem();
            
            if (selectedIncome == null) {
                ModernAlert.showWarning("Cảnh báo", "Vui lòng chọn một khoản thu nhập để xóa!");
                return;
            }
            
            // Check if trying to delete main income
            if ("Thu nhập chính".equals(selectedIncome.getName())) {
                ModernAlert.showWarning("Không thể xóa", 
                    "Thu nhập chính không thể xóa từ đây.\n\n" +
                    "Để thay đổi thu nhập chính, vui lòng:\n" +
                    "1. Vào mục 'QUẢN LÝ TÀI KHOẢN'\n" +
                    "2. Cập nhật 'Thu nhập hàng tháng'\n" +
                    "3. Hoặc đặt về 0 để ẩn khỏi danh sách");
                return;
            }
            
            // Confirm deletion for additional income only
            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Xác nhận xóa");
            confirmAlert.setHeaderText("Bạn có chắc chắn muốn xóa khoản thu nhập bổ sung này?");
            confirmAlert.setContentText(
                "• Tên: " + selectedIncome.getName() + "\n" +
                "• Loại: " + selectedIncome.getType() + "\n" +
                "• Giá trị: " + selectedIncome.getFormattedAmount() + "\n\n" +
                "Hành động này không thể hoàn tác!"
            );
            
            Optional<ButtonType> result = confirmAlert.showAndWait();
            
            if (result.isPresent() && result.get() == ButtonType.OK) {
                // Delete from database (only additional income has real ID)
                boolean deleted = IncomeDAO.deleteIncome(selectedIncome.getId());
                
                if (deleted) {
                    // Log deletion activity
                    String deletionDetails = String.format("Xóa thu nhập bổ sung: %s (%s) - %,.0f VNĐ", 
                        selectedIncome.getName(), selectedIncome.getType(), selectedIncome.getAmount());
                    ActivityLogger.logIncomeAdded(deletionDetails, 0, "Xóa");
                    
                    // Show success message
                    ModernAlert.showSuccess("Thành công", "Khoản thu nhập bổ sung đã được xóa!");
                    
                    // Refresh UI
                    String username = loginController.loggedInUsername;
                    if (username != null) {
                        populateIncomeTable(username);
                        loadFinancialSummary(username); // Update financial summary
                        
                        // **NEW: Auto-refresh statistics when income is deleted**
                        refreshStatisticsData();
                    }
                    
                } else {
                    ModernAlert.showError("Lỗi", "Không thể xóa khoản thu nhập từ cơ sở dữ liệu!");
                }
            }
            
        } catch (Exception e) {
            System.err.println("Error deleting income: " + e.getMessage());
            e.printStackTrace();
            ModernAlert.showError("Lỗi", "Có lỗi xảy ra khi xóa thu nhập: " + e.getMessage());
        }
    }

    

    private void handleClose() {
        try {
            Stage stage = (Stage) mainCloseBtn.getScene().getWindow();
            stage.close();
            System.exit(0);
        } catch (Exception e) {
            System.err.println("Error closing application: " + e.getMessage());
            System.exit(0);
        }
    }

    private void handleMinimize() {
        try {
            Stage stage = (Stage) mainMinimizeBtn.getScene().getWindow();
            stage.setIconified(true);
        } catch (Exception e) {
            System.err.println("Error minimizing window: " + e.getMessage());
        }
    }

    private void handleLogout() {
        try {
            // Log logout activity before clearing user
            String currentUser = loginController.loggedInUsername;
            if (currentUser != null) {
                ActivityLogger.logLogout(currentUser);
            }
            
            // Stop chat message cleanup scheduler
            ChatMessageScheduler.stopCleanupScheduler();
            
            // Stop account settings auto-refresh
            AccountSettingsManager.stopAutoRefresh();
            
            // Shutdown activity logger
            ActivityLogger.shutdown();
            
            // Clear logged in user
            loginController.loggedInUsername = null;
            loginController.loggedInRole = null;
            
            // Go back to login page
            Parent root = FXMLLoader.load(getClass().getResource("/view/loginPage.fxml"));
            Stage stage = new Stage();
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Quản lý chi tiêu - Đăng nhập");
            Image icon = new Image(getClass().getResourceAsStream("/assets/img/logo.png"));
            stage.getIcons().add(icon);
            stage.initStyle(StageStyle.UNDECORATED);
            stage.centerOnScreen();
            stage.show();
            
            // Close current window
            Stage currentStage = (Stage) mainLogoutBtn.getScene().getWindow();
            currentStage.close();
            
        } catch (Exception e) {
            System.err.println("Error during logout: " + e.getMessage());
            e.printStackTrace();
            ModernAlert.showError("Lỗi", "Có lỗi xảy ra khi đăng xuất: " + e.getMessage());
        }
    }

    private void handleSetting() {
        try {
            // Log settings access
            ActivityLogger.logSettingsAccess();
            
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/Setting.fxml"));
            Parent settingRoot = loader.load();
            
            // Lấy controller của Setting
            SettingController settingController = loader.getController();
            
            // Tạo Stage mới cho Setting
            Stage settingStage = new Stage();
            settingStage.setTitle("Cài đặt");
            settingStage.initModality(Modality.APPLICATION_MODAL);
            settingStage.initOwner(mainDashboard.getScene().getWindow());
            settingStage.initStyle(StageStyle.UNDECORATED);
            settingStage.setResizable(false);
            
            // Thiết lập Scene với kích thước cụ thể và CSS theme hiện tại
            Scene settingScene = new Scene(settingRoot);
            
            // Apply theme CSS cho setting window
            if (currentScene != null && !currentScene.getStylesheets().isEmpty()) {
                settingScene.getStylesheets().addAll(currentScene.getStylesheets());
            }
            
            // Add settings specific CSS
            try {
                String settingsCSS = getClass().getResource("/assets/settings-styles.css").toExternalForm();
                settingScene.getStylesheets().add(settingsCSS);
                System.out.println("Settings CSS loaded successfully: " + settingsCSS);
            } catch (Exception cssError) {
                System.err.println("Could not load settings CSS: " + cssError.getMessage());
            }
            
            settingStage.setScene(settingScene);
            
            // Đảm bảo stage có kích thước chính xác
            // settingStage.setWidth(520);
            // settingStage.setHeight(550);
            settingStage.sizeToScene(); 
            settingStage.centerOnScreen();
            
            // Thiết lập controller
            settingController.setStage(settingStage);
            settingController.setParentController(this);
            
            // Refresh account information để hiển thị thông tin mới nhất
            settingController.refreshAccountInformation();
            
            // Hiển thị setting window
            settingStage.showAndWait();
            
        } catch (Exception e) {
            System.err.println("Error opening settings: " + e.getMessage());
            e.printStackTrace();
            ModernAlert.showError("Lỗi", "Không thể mở trang cài đặt: " + e.getMessage());
        }
    }



    private void handleInfo() {
        showAlert("Thông tin ứng dụng", 
                "FinanceFlow v1.0\n" +
                "Ứng dụng quản lý tài chính cá nhân\n" +
                "Phát triển bởi: Nhóm phát triển FinanceFlow\n" +
                "Năm: 2024");
    }

    private void showAlert(String title, String message) {
        try {
            // Use ModernAlert instead of traditional alert
            ModernAlert.showInfo(title, message);
        } catch (Exception e) {
            System.err.println("Error showing alert: " + e.getMessage());
            // Fallback to traditional alert if ModernAlert fails
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        }
    }
    
    // ===============================================
    // THEME MANAGEMENT METHODS
    // ===============================================
    
    private void initializeTheme() {
        try {
            // Wait for scene to be available
            if (mainDashboard != null) {
                if (mainDashboard.getScene() != null) {
                    currentScene = mainDashboard.getScene();
                    
                    // Apply theme based on user preference
                    if (isDarkTheme) {
                        System.out.println("Loading saved dark theme...");
                        applyDarkTheme();
                    } else {
                        System.out.println("Loading light theme (default)...");
                        applyLightTheme();
                    }
                    
                    System.out.println("Theme initialized successfully - " + (isDarkTheme ? "Dark" : "Light") + " Mode");
                } else {
                    // Scene not ready yet, try again after a short delay
                    Platform.runLater(() -> {
                        try {
                            Thread.sleep(100); // Wait 100ms
                            if (mainDashboard.getScene() != null) {
                                currentScene = mainDashboard.getScene();
                                
                                // Apply theme based on user preference
                                if (isDarkTheme) {
                                    System.out.println("Loading saved dark theme (delayed)...");
                                    applyDarkTheme();
                                } else {
                                    System.out.println("Loading light theme (delayed, default)...");
                                    applyLightTheme();
                                }
                                
                                System.out.println("Theme initialized successfully (delayed) - " + (isDarkTheme ? "Dark" : "Light") + " Mode");
                            } else {
                                System.err.println("Scene still not available after delay");
                            }
                        } catch (Exception ex) {
                            System.err.println("Error in delayed theme initialization: " + ex.getMessage());
                        }
                    });
                }
            }
        } catch (Exception e) {
            System.err.println("Error initializing theme: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void handleThemeToggle() {
        try {
            System.out.println("Theme toggle button clicked!");
            
            if (currentScene == null) {
                System.err.println("Cannot toggle theme: scene is null - trying to get scene again");
                if (mainDashboard != null && mainDashboard.getScene() != null) {
                    currentScene = mainDashboard.getScene();
                    System.out.println("Scene retrieved successfully");
                } else {
                    System.err.println("Still cannot get scene");
                    return;
                }
            }
            
            System.out.println("Current theme: " + (isDarkTheme ? "dark" : "light"));
            
            if (isDarkTheme) {
                System.out.println("Switching to light theme...");
                switchToLightTheme();
            } else {
                System.out.println("Switching to dark theme...");
                switchToDarkTheme();
            }
        } catch (Exception e) {
            System.err.println("Error toggling theme: " + e.getMessage());
            e.printStackTrace();
            ModernAlert.showError("Lỗi", "Có lỗi xảy ra khi chuyển đổi giao diện: " + e.getMessage());
        }
    }
    
    // Method được gọi từ SettingController để toggle theme
    public void handleThemeToggleFromSetting() {
        handleThemeToggle();
    }
    
    private void switchToDarkTheme() {
        if (currentScene == null) return;
        
        // Simple direct theme switch for reliability
        applyDarkTheme();
        isDarkTheme = true;
        
        // Save theme preference
        AccountManager.saveThemePreference(true);
        
        // Log theme change activity
        ActivityLogger.logThemeChange(true);
        
        System.out.println("Switched to Dark Theme and saved preference");
    }
    
    private void switchToLightTheme() {
        if (currentScene == null) return;
        
        // Simple direct theme switch for reliability
        applyLightTheme();
        isDarkTheme = false;
        
        // Save theme preference
        AccountManager.saveThemePreference(false);
        
        // Log theme change activity
        ActivityLogger.logThemeChange(false);
        
        System.out.println("Switched to Light Theme and saved preference");
    }
    
    private void applyLightTheme() {
        if (currentScene == null) {
            System.err.println("Current scene is null");
            return;
        }
        
        try {
            // Clear existing stylesheets
            currentScene.getStylesheets().clear();
            
            // Force immediate refresh before adding new stylesheet
            Platform.runLater(() -> {
                try {
                    // Add light theme stylesheet  
                    String lightThemeCSS = getClass().getResource("/assets/main-light-theme-fixed.css").toExternalForm();
                    System.out.println("Loading light theme: " + lightThemeCSS);
                    currentScene.getStylesheets().add(lightThemeCSS);
                    
                    // Add home dashboard specific styles
                    String homeDashboardCSS = getClass().getResource("/assets/home-dashboard-styles.css").toExternalForm();
                    System.out.println("Loading home dashboard styles: " + homeDashboardCSS);
                    currentScene.getStylesheets().add(homeDashboardCSS);
                    
                    // Add account validation styles
                    String validationCSS = getClass().getResource("/assets/account-validation-styles.css").toExternalForm();
                    System.out.println("Loading validation styles: " + validationCSS);
                    currentScene.getStylesheets().add(validationCSS);
                    
                    // Force comprehensive refresh
                    currentScene.getRoot().applyCss();
                    currentScene.getRoot().requestLayout();
                    
                    // Force refresh all nodes
                    refreshNodeStyles(currentScene.getRoot());
                    
                    System.out.println("Light theme with home dashboard styles applied successfully");
                    
                } catch (Exception e) {
                    System.err.println("Error in Platform.runLater for light theme: " + e.getMessage());
                    e.printStackTrace();
                }
            });
            
        } catch (Exception e) {
            System.err.println("Error applying light theme: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void applyDarkTheme() {
        if (currentScene == null) {
            System.err.println("Current scene is null");
            return;
        }
        
        try {
            // Clear existing stylesheets
            currentScene.getStylesheets().clear();
            
            // Force immediate refresh before adding new stylesheet
            Platform.runLater(() -> {
                try {
                    // Add home dashboard specific styles
                    String homeDashboardCSS = getClass().getResource("/assets/home-dashboard-styles.css").toExternalForm();
                    System.out.println("Loading home dashboard styles: " + homeDashboardCSS);
                    currentScene.getStylesheets().add(homeDashboardCSS);

                    // Add dark theme stylesheet
                    String darkThemeCSS = getClass().getResource("/assets/main-dark-theme-fixed.css").toExternalForm();
                    System.out.println("Loading dark theme: " + darkThemeCSS);
                    currentScene.getStylesheets().add(darkThemeCSS);
                    
                    // Add account validation styles
                    String validationCSS = getClass().getResource("/assets/account-validation-styles.css").toExternalForm();
                    System.out.println("Loading validation styles: " + validationCSS);
                    currentScene.getStylesheets().add(validationCSS);
                    
                    // Force comprehensive refresh
                    currentScene.getRoot().applyCss();
                    currentScene.getRoot().requestLayout();
                    
                    // Force refresh all nodes
                    refreshNodeStyles(currentScene.getRoot());
                    
                    System.out.println("Dark theme with home dashboard styles applied successfully");
                    
                } catch (Exception e) {
                    System.err.println("Error in Platform.runLater for dark theme: " + e.getMessage());
                    e.printStackTrace();
                }
            });
            
        } catch (Exception e) {
            System.err.println("Error applying dark theme: " + e.getMessage());
            e.printStackTrace();
        }
    }
    

    
    private void forceSceneRefresh() {
        try {
            if (currentScene != null && currentScene.getRoot() != null) {
                // Force a layout update to apply new styles
                currentScene.getRoot().applyCss();
                currentScene.getRoot().requestLayout();
                
                // Force refresh all child nodes recursively
                refreshNodeStyles(currentScene.getRoot());
                
                System.out.println("Scene refresh completed");
            }
        } catch (Exception e) {
            System.err.println("Error refreshing scene: " + e.getMessage());
        }
    }
    
    private void refreshNodeStyles(javafx.scene.Node node) {
        try {
            if (node != null) {
                node.applyCss();
                
                // Request layout if it's a region (has requestLayout method)
                if (node instanceof javafx.scene.layout.Region) {
                    ((javafx.scene.layout.Region) node).requestLayout();
                }
                
                // If it's a parent node, refresh all children
                if (node instanceof javafx.scene.Parent) {
                    javafx.scene.Parent parent = (javafx.scene.Parent) node;
                    for (javafx.scene.Node child : parent.getChildrenUnmodifiable()) {
                        refreshNodeStyles(child);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error refreshing node styles: " + e.getMessage());
        }
    }
    
    private void testThemeSwitching() {
        try {
            // Wait a bit for scene to be ready
            javafx.application.Platform.runLater(() -> {
                try {
                    Thread.sleep(500); // Wait 500ms
                    System.out.println("Testing theme switching...");
                    
                    if (currentScene != null) {
                        System.out.println("Scene is ready for theme testing");
                        System.out.println("Current stylesheets: " + currentScene.getStylesheets());
                    } else {
                        System.err.println("Scene is still null during test");
                    }
                } catch (Exception e) {
                    System.err.println("Error in theme test: " + e.getMessage());
                }
            });
        } catch (Exception e) {
            System.err.println("Error setting up theme test: " + e.getMessage());
        }
    }
    
    // ======================== DATABASE INITIALIZATION ========================
    
    private void initializeDatabase() {
        try {
            System.out.println("=== DATABASE INITIALIZATION STARTED ===");
            
            // Create database tables
            DatabaseUtil.createTables();
            System.out.println("✓ Main database tables created");
            
            // Create user profiles table specifically
            UserAccountDAO.createUserProfilesTable();
            System.out.println("✓ User profiles table created");
            
            // Create chat messages table
            ChatMessageDAO.createChatMessagesTable();
            System.out.println("✓ Chat messages table created");
            
            // Create user activities table
            UserActivityDAO.createUserActivitiesTable();
            System.out.println("✓ User activities table created");
            
            // Create income table
            IncomeDAO.createIncomeTable();
            System.out.println("✓ Income table created");
            
            // Test database connection
            try (java.sql.Connection conn = DatabaseUtil.getConnection()) {
                if (conn != null) {
                    System.out.println("✓ Database connection test successful");
                } else {
                    System.err.println("✗ Database connection test failed");
                }
            }
            
            System.out.println("=== DATABASE INITIALIZATION COMPLETED ===");
        } catch (Exception e) {
            System.err.println("ERROR: Error initializing database: " + e.getMessage());
            e.printStackTrace();
            ModernAlert.showError("Lỗi cơ sở dữ liệu", "Không thể khởi tạo cơ sở dữ liệu: " + e.getMessage());
        }
    }
    
    // ======================== ACTIVITY LOGGING INITIALIZATION ========================
    
    private void initializeActivityLogging() {
        try {
            System.out.println("=== ACTIVITY LOGGING INITIALIZATION STARTED ===");
            
            // Set current user for activity logging
            String currentUser = loginController.loggedInUsername;
            if (currentUser != null) {
                ActivityLogger.setCurrentUsername(currentUser);
                System.out.println("✓ Activity logger initialized for user: " + currentUser);
            } else {
                System.out.println("⚠ No logged in user for activity logging");
            }
            
            // Clean up old activities (keep last 30 days)
            ActivityLogger.cleanupOldActivities();
            
            System.out.println("=== ACTIVITY LOGGING INITIALIZATION COMPLETED ===");
        } catch (Exception e) {
            System.err.println("ERROR: Error initializing activity logging: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // ======================== CATEGORY MANAGEMENT ========================
    
    private void initializeCategoryManagement() {
        try {
            // Initialize database first
            initializeDatabase();
            
            // Load categories from database
            loadCategoriesFromDatabase();
            
            // Set up add category button click handler
            if (addCategoryBtn != null) {
                addCategoryBtn.setOnMouseClicked(_e -> showAddCategoryModal());
            }
            
            System.out.println("Category management initialized");
            
        } catch (Exception e) {
            System.err.println("Error initializing category management: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public void loadCategoriesFromDatabase() {
        try {
            // CHANGED: Get username to fetch user-specific data
            String username = loginController.loggedInUsername;
            if (username == null) {
                System.err.println("Cannot load categories: No logged-in user.");
                categories.clear();
                Platform.runLater(this::updateCategoryDisplay);
                return;
            }

            // Log data refresh activity
            ActivityLogger.logDataRefresh("Danh mục chi tiêu");
            
            List<Category> loadedCategories = CategoryDAO.getAllCategories(username); // CHANGED
            categories.clear();
            categories.addAll(loadedCategories);
            
            // OPTIMIZATION: Fix N+1 query problem.
            // 1. Get all expenses in one query FOR THE CURRENT USER.
            List<Expense> allExpenses = ExpenseDAO.getAllExpenses(username); // CHANGED
            
            // 2. Group expenses by category ID in memory.
            Map<Integer, Double> totalSpentByCategory = allExpenses.stream()
                .collect(Collectors.groupingBy(
                    Expense::getCategoryId, 
                    Collectors.summingDouble(Expense::getAmount)
                ));

            // 3. Update spent amounts from the map.
            for (Category category : categories) {
                double totalSpent = totalSpentByCategory.getOrDefault(category.getId(), 0.0);
                category.setSpentAmount(totalSpent);
            }
            
            System.out.println("Loaded " + categories.size() + " categories from database for user '" + username + "'");
            
            // Update UI on JavaFX Application Thread
            Platform.runLater(() -> {
                updateCategoryDisplay();
                // Also refresh financial summary when categories change
                refreshFinancialSummary(); 
                // Refresh expense history table to update category names
                refreshExpenseHistoryTable();
            });
            
        } catch (Exception e) {
            System.err.println("Error loading categories from database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Public method to refresh financial summary
    public void refreshFinancialSummary() {
        try {
            String username = loginController.loggedInUsername;
            if (username != null) {
                loadFinancialSummary(username);
                // Always refresh income data when financial summary changes
                // because main income might have been updated in account management
                populateIncomeTable(username);
                
                // **NEW: Auto-refresh statistics when financial data changes**
                refreshStatisticsData();
                
                System.out.println("✓ Financial summary, income table, and statistics refreshed");
            }
        } catch (Exception e) {
            System.err.println("Error refreshing financial summary: " + e.getMessage());
        }
    }
    
    /**
     * Refresh statistics data - call this whenever any financial data changes
     * This ensures statistics pane always shows up-to-date information
     */
    private void refreshStatisticsData() {
        try {
            // Notify StatisticsManager about data changes
            StatisticsManager.refreshStatisticsData();
            
            // Refresh UI if needed
            Platform.runLater(() -> {
                try {
                    loadStatisticsData();
                    System.out.println("✓ Statistics data auto-refreshed");
                } catch (Exception e) {
                    System.err.println("Error auto-refreshing statistics UI: " + e.getMessage());
                }
            });
        } catch (Exception e) {
            System.err.println("Error in refreshStatisticsData: " + e.getMessage());
        }
    }
    
    /**
     * Validate data consistency between statistics and other panes
     */
    private void validateDataConsistency() {
        try {
            String username = loginController.loggedInUsername;
            if (username != null) {
                boolean consistent = StatisticsManager.validateDataConsistency(username);
                if (!consistent) {
                    System.err.println("⚠️ Data inconsistency detected between panes!");
                } else {
                    System.out.println("✓ Data consistency validated across all panes");
                }
            }
        } catch (Exception e) {
            System.err.println("Error validating data consistency: " + e.getMessage());
        }
    }
    
    // CHANGED: This method now requires a username to associate the categories with a user.
    private void addDefaultCategories(String username) {
        // Create default categories and save to database
        Category food = new Category("Ăn Uống", 5000000, "#ef4444", username);
        Category transport = new Category("Di Chuyển", 2000000, "#3b82f6", username);
        Category entertainment = new Category("Giải Trí", 1500000, "#f59e0b", username);
        
        // Save to database for the specific user
        if (CategoryDAO.insertCategory(food, username)) {
            categories.add(food);
        }
        if (CategoryDAO.insertCategory(transport, username)) {
            categories.add(transport);
        }
        if (CategoryDAO.insertCategory(entertainment, username)) {
            categories.add(entertainment);
        }
        
        System.out.println("Default categories created and saved to database for user '" + username + "'");
    }
    
    private void showAddCategoryModal() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/categoryModal.fxml"));
            Parent root = loader.load();
            
            // Get controller and set parent reference
            CategoryModalController modalController = loader.getController();
            modalController.setParentController(this);
            
            // Create modal stage
            Stage modalStage = new Stage();
            modalStage.setTitle("Thêm Danh Mục Mới");
            modalStage.initStyle(StageStyle.UNDECORATED);
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.initOwner(mainDashboard.getScene().getWindow());
            
            Scene scene = new Scene(root);
            // Apply enhanced modal CSS first for better styling
            scene.getStylesheets().add(getClass().getResource("/assets/category-modal-enhanced.css").toExternalForm());
            scene.getStylesheets().add(getClass().getResource("/assets/modal-animations.css").toExternalForm());
            
            // Apply theme-specific styles
            if (isDarkTheme) {
                root.getStyleClass().add("dark-theme");
                scene.getStylesheets().add(getClass().getResource("/assets/modal-dark-styles.css").toExternalForm());
            } else {
                scene.getStylesheets().add(getClass().getResource("/assets/modal-styles.css").toExternalForm());
            }
            
            modalStage.setScene(scene);
            modalStage.setResizable(false);
            modalStage.centerOnScreen();
            modalStage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
            ModernAlert.showError("Lỗi", "Không thể mở modal thêm danh mục: " + e.getMessage());
        }
    }
    
    public void addNewCategory(Category category) {
        // This method is now deprecated, use loadCategoriesFromDatabase instead
        // Keep for backward compatibility
        loadCategoriesFromDatabase();
    }
    
    private void updateCategoryDisplay() {
        try {
            if (categoryContainer == null) {
                System.err.println("Category container is null, trying to find it...");
                return;
            }
            
            System.out.println("Updating category display with " + categories.size() + " categories");
            
            // Clear existing category displays (keep add button)
            categoryContainer.getChildren().clear();
            
            // Add existing categories
            for (Category category : categories) {
                VBox categoryCard = createCategoryCard(category);
                categoryContainer.getChildren().add(categoryCard);
            }
            
            // Re-add the "Add Category" button at the end
            if (addCategoryBtn != null) {
                categoryContainer.getChildren().add(addCategoryBtn);
            }
            
            // Update expense status display
            updateExpenseStatusDisplay();
            
        } catch (Exception e) {
            System.err.println("Error updating category display: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void updateExpenseStatusDisplay() {
        try {
            if (expenseStatusContainer == null) {
                System.err.println("Expense status container is null");
                return;
            }

            // CHANGED: Get username to fetch user-specific top categories
            String username = loginController.loggedInUsername;
            if (username == null) {
                System.err.println("Cannot update expense status display: No logged-in user.");
                expenseStatusContainer.getChildren().clear();
                return;
            }
            
            // Clear existing expense status items
            expenseStatusContainer.getChildren().clear();

            List<Category> topCategories = CategoryDAO.getTopCategoriesByBudget(username, 3); // CHANGED
            
            // Add expense status items for each category
            for (Category category : topCategories) {
                HBox statusItem = createExpenseStatusItem(category);
                expenseStatusContainer.getChildren().add(statusItem);
            }
            
            System.out.println("Updated expense status display with " + topCategories.size() + " items for user '" + username + "'");
            
        } catch (Exception e) {
            System.err.println("Error updating expense status display: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private HBox createExpenseStatusItem(Category category) {
        try {
            HBox statusItem = new HBox();
            statusItem.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            statusItem.setSpacing(15.0);
            statusItem.getStyleClass().add("expense-status-item");
            
            // Progress Arc
            VBox arcContainer = new VBox();
            arcContainer.setAlignment(javafx.geometry.Pos.CENTER);
            arcContainer.setMinWidth(50.0);
            arcContainer.setPrefWidth(50.0);
            arcContainer.setSpacing(2.0);
            
            Arc progressArc = new Arc();
            progressArc.setRadiusX(20.0);
            progressArc.setRadiusY(20.0);
            progressArc.setStartAngle(90.0);
            progressArc.setLength(category.getSpentPercentage() * 3.6);
            progressArc.setType(javafx.scene.shape.ArcType.ROUND);
            
            // Set arc fill color
            String categoryColor = category.getColor();
            javafx.scene.paint.Color fillColor = javafx.scene.paint.Color.web(categoryColor);
            progressArc.setFill(fillColor);
            progressArc.setStroke(null);
            
            Label arcPercentage = new Label(String.format("%.0f%%", category.getSpentPercentage()));
            arcPercentage.getStyleClass().add("progress-percentage-mini");
            
            arcContainer.getChildren().addAll(progressArc, arcPercentage);
            
            // Category Info
            VBox categoryInfo = new VBox();
            categoryInfo.setSpacing(4.0);
            HBox.setHgrow(categoryInfo, javafx.scene.layout.Priority.ALWAYS);
            
            // Category name with color dot
            HBox nameRow = new HBox();
            nameRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            nameRow.setSpacing(10.0);
            
            Label categoryName = new Label(category.getName());
            categoryName.getStyleClass().add("category-name-status");
            
            VBox colorDot = new VBox();
            colorDot.setAlignment(javafx.geometry.Pos.CENTER);
            colorDot.setMinWidth(12.0);
            colorDot.setPrefWidth(12.0);
            colorDot.setMaxWidth(12.0);
            colorDot.setMinHeight(12.0);
            colorDot.setPrefHeight(12.0);
            colorDot.setMaxHeight(12.0);
            colorDot.getStyleClass().add("category-color-dot");
            colorDot.setStyle("-fx-background-color: " + categoryColor + "; -fx-background-radius: 6;");
            
            nameRow.getChildren().addAll(categoryName, colorDot);
            
            // Amount info
            HBox amountRow = new HBox();
            amountRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            amountRow.setSpacing(10.0);

            Label expenseAmount = new Label(category.getFormattedSpent());
            expenseAmount.getStyleClass().add("expense-amount");

            Label budgetInfo = new Label("/ " + category.getFormattedBudget());
            budgetInfo.getStyleClass().add("budget-info");

            amountRow.getChildren().addAll(expenseAmount, budgetInfo);

            // Progress bar
            HBox progressBarContainer = new HBox();
            progressBarContainer.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            progressBarContainer.getStyleClass().add("progress-bar-container-horizontal");
            
            VBox progressTrack = new VBox();
            progressTrack.getStyleClass().add("progress-track");
            HBox.setHgrow(progressTrack, javafx.scene.layout.Priority.ALWAYS);
            
            VBox progressFill = new VBox();
            progressFill.getStyleClass().add("progress-fill");
            progressFill.setStyle("-fx-background-color: linear-gradient(to right, " + categoryColor + ", " + adjustColorBrightness(categoryColor, -20) + "); -fx-pref-width: " + category.getSpentPercentage() + "%;");
            
            progressTrack.getChildren().add(progressFill);
            progressBarContainer.getChildren().add(progressTrack);
            
            categoryInfo.getChildren().addAll(nameRow, amountRow, progressBarContainer);
            
            // Status info
            VBox statusInfo = new VBox();
            statusInfo.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
            statusInfo.setSpacing(2.0);
            statusInfo.setMinWidth(80.0);
            
            String statusText = getStatusText(category.getSpentPercentage());
            String statusClass = getStatusClass(category.getSpentPercentage());
            
            Label statusLabel = new Label(statusText);
            statusLabel.getStyleClass().addAll("status-label", statusClass);
            
            double remaining = category.getBudgetAmount() - category.getSpentAmount();
            Label remainingAmount = new Label("Còn: " + formatCurrency((long)remaining));
            remainingAmount.getStyleClass().add("remaining-amount");
            
            statusInfo.getChildren().addAll(statusLabel, remainingAmount);
            
            statusItem.getChildren().addAll(arcContainer, categoryInfo, statusInfo);
            
            return statusItem;
            
        } catch (Exception e) {
            System.err.println("Error creating expense status item for " + category.getName() + ": " + e.getMessage());
            // Return simple fallback
            HBox fallback = new HBox();
            fallback.getStyleClass().add("expense-status-item");
            Label fallbackLabel = new Label(category.getName() + " - " + category.getFormattedSpent());
            fallback.getChildren().add(fallbackLabel);
            return fallback;
        }
    }
    
    private String getStatusText(double percentage) {
        if (percentage >= 90) return "VƯỢT MỨC";
        else if (percentage >= 80) return "CẢNH BÁO";
        else if (percentage >= 60) return "BÌNH THƯỜNG";
        else return "TỐT";
    }
    
    private String getStatusClass(double percentage) {
        if (percentage >= 90) return "status-danger";
        else if (percentage >= 80) return "status-warning";
        else if (percentage >= 60) return "status-good";
        else return "status-excellent";
    }
    
    private String adjustColorBrightness(String hexColor, int adjustment) {
        try {
            // Remove # if present
            if (hexColor.startsWith("#")) hexColor = hexColor.substring(1);
            
            // Parse RGB values
            int r = Integer.parseInt(hexColor.substring(0, 2), 16);
            int g = Integer.parseInt(hexColor.substring(2, 4), 16);
            int b = Integer.parseInt(hexColor.substring(4, 6), 16);
            
            // Adjust brightness
            r = Math.max(0, Math.min(255, r + adjustment));
            g = Math.max(0, Math.min(255, g + adjustment));
            b = Math.max(0, Math.min(255, b + adjustment));
            
            return String.format("#%02x%02x%02x", r, g, b);
        } catch (Exception e) {
            return hexColor; // Return original color if parsing fails
        }
    }
    
    private String formatCurrency(long amount) {
        return String.format("%,d", amount).replace(",", ".");
    }
    
    private VBox createCategoryCard(Category category) {
        try {
            VBox card = new VBox();
            card.setAlignment(javafx.geometry.Pos.CENTER);
            card.setSpacing(8.0);
            card.getStyleClass().add("category-card");
            
            // Set fixed size constraints
            card.setMinWidth(120.0);
            card.setPrefWidth(120.0);
            card.setMaxWidth(120.0);
            card.setMinHeight(120.0);
            card.setPrefHeight(120.0);
            card.setMaxHeight(120.0);
            
            // Create progress arc
            Arc progressArc = new Arc();
            progressArc.setRadiusX(22.0);
            progressArc.setRadiusY(22.0);
            progressArc.setStartAngle(90.0);
            progressArc.setLength(category.getSpentPercentage() * 3.6); // Convert percentage to degrees
            progressArc.setType(javafx.scene.shape.ArcType.ROUND);
            
            // Set arc fill color based on category color
            String categoryColor = category.getColor();
            javafx.scene.paint.Color fillColor = javafx.scene.paint.Color.web(categoryColor);
            progressArc.setFill(fillColor);
            progressArc.setStroke(null);
            
            // Create percentage label
            Label percentageLabel = new Label(String.format("%.0f%%", category.getSpentPercentage()));
            percentageLabel.getStyleClass().add("progress-percentage");
            
            // Create category name label - wrap text if needed
            Label nameLabel = new Label(category.getName());
            nameLabel.getStyleClass().add("progress-label");
            nameLabel.setWrapText(true);
            nameLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
            nameLabel.setMaxWidth(100.0); // Limit width for text wrapping
            
            // Add children to card
            card.getChildren().addAll(progressArc, percentageLabel, nameLabel);
            
            // Add click handler to show category details
            card.setOnMouseClicked(_e -> showCategoryDetails(category));
            card.setCursor(javafx.scene.Cursor.HAND);
            
            return card;
            
        } catch (Exception e) {
            System.err.println("Error creating category card for " + category.getName() + ": " + e.getMessage());
            // Return a simple fallback card with fixed size
            VBox fallback = new VBox();
            fallback.setAlignment(javafx.geometry.Pos.CENTER);
            fallback.getStyleClass().add("category-card");
            fallback.setMinWidth(120.0);
            fallback.setPrefWidth(120.0);
            fallback.setMaxWidth(120.0);
            fallback.setMinHeight(120.0);
            fallback.setPrefHeight(120.0);
            fallback.setMaxHeight(120.0);
            
            Label fallbackLabel = new Label(category.getName());
            fallbackLabel.getStyleClass().add("progress-label");
            fallback.getChildren().add(fallbackLabel);
            return fallback;
        }
    }
    
    public void showCategoryDetails(Category category) {
        // Log category detail viewing activity
        ActivityLogger.logCategoryDetailView(category.getName());
        
        // This will show a detailed modal for the category
        showCategoryDetailModal(category);
    }
    
    private void showCategoryDetailModal(Category category) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/categoryDetailModal.fxml"));
            Parent root = loader.load();
            
            // Get controller and set category data
            CategoryDetailController detailController = loader.getController();
            detailController.setCategory(category);
            detailController.setParentController(this);
            
            // Create modal stage
            Stage modalStage = new Stage();
            modalStage.setTitle("Chi Tiết Danh Mục - " + category.getName());
            modalStage.initStyle(StageStyle.UNDECORATED);
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.initOwner(mainDashboard.getScene().getWindow());
            
            Scene scene = new Scene(root);
            // Apply modal-specific CSS based on current theme
            if (isDarkTheme) {
                scene.getStylesheets().add(getClass().getResource("/assets/modal-dark-styles.css").toExternalForm());
            } else {
                scene.getStylesheets().add(getClass().getResource("/assets/modal-styles.css").toExternalForm());
            }
            
            modalStage.setScene(scene);
            modalStage.setResizable(false);
            modalStage.centerOnScreen();
            modalStage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
            ModernAlert.showError("Lỗi", "Không thể mở chi tiết danh mục: " + e.getMessage());
        }
    }
    
    // ======================== CHATBOT MANAGEMENT ========================
    
    private void initializeChatbot() {
        try {
            if (chatbotBtn != null) {
                chatbotBtn.setOnAction(_e -> showChatbotModal());
            }
            System.out.println("Chatbot initialized");
        } catch (Exception e) {
            System.err.println("Error initializing chatbot: " + e.getMessage());
        }
    }
    
    private void showChatbotModal() {
        try {
            // Log chatbot usage activity
            ActivityLogger.logChatbotUsage("Mở trợ lý AI");
            
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/chatbotModal.fxml"));
            Parent root = loader.load();
            
            // Get controller and set parent reference
            ChatbotModalController chatbotController = loader.getController();
            chatbotController.setParentController(this);
            
            // Get current username and initialize chat
            AccountManager.UserProfile profile = AccountManager.getCurrentUserProfile();
            if (profile != null) {
                chatbotController.initializeChat(profile.getUsername());
            }
            
            // Create modal stage
            Stage modalStage = new Stage();
            modalStage.setTitle("Trợ Lý AI - Quản Lý Tài Chính");
            modalStage.initStyle(StageStyle.UNDECORATED);
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.initOwner(mainDashboard.getScene().getWindow());
            
            Scene scene = new Scene(root);
            // Apply chatbot-specific CSS
            scene.getStylesheets().add(getClass().getResource("/assets/chatbot-styles.css").toExternalForm());
            
            // Apply theme-specific styles
            if (isDarkTheme) {
                root.getStyleClass().add("dark-theme");
            }
            
            modalStage.setScene(scene);
            modalStage.setResizable(false);
            modalStage.centerOnScreen();
            modalStage.show();
            
        } catch (Exception e) {
            e.printStackTrace();
            ModernAlert.showError("Lỗi", "Không thể mở chatbot: " + e.getMessage());
        }
    }
}