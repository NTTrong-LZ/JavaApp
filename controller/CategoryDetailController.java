package controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.scene.paint.Color;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import util.ModernAlert;
import util.ValidationUtil;
import util.ExpenseDAO;
import util.CategoryDAO;
import model.Category;
import model.Expense;
import java.util.List;
import java.util.Optional;
import controller.loginController; // ADDED: Import để lấy username

public class CategoryDetailController {
    
    @FXML private Circle categoryColorCircle;
    @FXML private Label categoryNameLabel;
    @FXML private Label budgetAmountLabel;
    @FXML private Label spentAmountLabel;
    @FXML private Label remainingAmountLabel;
    @FXML private Label progressPercentageLabel;
    @FXML private ProgressBar spendingProgressBar;
    @FXML private TextField expenseAmountField;
    @FXML private TextField expenseDescriptionField;
    @FXML private Button addExpenseBtn;
    @FXML private TableView<Expense> expensesTable;
    @FXML private TableColumn<Expense, String> dateColumn;
    @FXML private TableColumn<Expense, String> amountColumn;
    @FXML private TableColumn<Expense, String> descriptionColumn;
    @FXML private TableColumn<Expense, Void> actionColumn;
    @FXML private Button editCategoryBtn;
    @FXML private Button deleteCategoryBtn;
    @FXML private Button closeBtn;
    
    private Category category;
    private mainController parentController;
    
    @FXML
    public void initialize() {
        ValidationUtil.setupCurrencyField(expenseAmountField);
        setupTableColumns();
    }
    
    private void setupTableColumns() {
        if (expensesTable != null) {
            expensesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        }
        
        if (dateColumn != null && amountColumn != null && descriptionColumn != null) {
            dateColumn.setCellValueFactory(new PropertyValueFactory<>("formattedDateTime"));
            amountColumn.setCellValueFactory(new PropertyValueFactory<>("formattedAmount"));
            descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
            
            if (actionColumn != null) {
                actionColumn.setCellFactory(col -> {
                    TableCell<Expense, Void> cell = new TableCell<>() {
                        private final Button deleteBtn = new Button("Xóa");
                        
                        {
                            deleteBtn.getStyleClass().add("danger-btn");
                            deleteBtn.setOnAction(e -> {
                                if (getTableRow() != null && getTableRow().getItem() != null) {
                                    Expense expense = getTableRow().getItem();
                                    handleDeleteExpense(expense);
                                }
                            });
                        }
                        
                        @Override
                        protected void updateItem(Void item, boolean empty) {
                            super.updateItem(item, empty);
                            setGraphic(empty ? null : deleteBtn);
                        }
                    };
                    return cell;
                });
            }
        }
    }
    
    private void handleDeleteExpense(Expense expense) {
        // ADDED: Get username for security check
        String username = loginController.loggedInUsername;
        if (username == null) {
            ModernAlert.showError("Lỗi", "Không thể xác định người dùng.");
            return;
        }

        Alert confirmationDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationDialog.setTitle("Xác nhận xóa");
        confirmationDialog.setHeaderText("Bạn có chắc muốn xóa khoản chi tiêu này?");
        confirmationDialog.setContentText("Số tiền: " + expense.getFormattedAmount() + "\nMô tả: " + expense.getDescription());
        styleConfirmationDialog(confirmationDialog);
        
        Optional<ButtonType> result = confirmationDialog.showAndWait();
        
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // CHANGED: Pass username to deleteExpense method. This assumes ExpenseDAO will be updated.
            boolean deleted = ExpenseDAO.deleteExpense(expense.getId(), username);
            if (deleted) {
                parentController.loadCategoriesFromDatabase();
                
                // CHANGED: Pass username to getCategoryById to reload the correct category
                Category updatedCategory = CategoryDAO.getCategoryById(category.getId(), username);
                if (updatedCategory != null) {
                    setCategory(updatedCategory);
                } else {
                    // Category might have been deleted in another context, close the window
                    handleClose();
                }

                ModernAlert.showSuccess("Thành công", "Đã xóa khoản chi tiêu.");
            } else {
                ModernAlert.showError("Lỗi", "Không thể xóa khoản chi tiêu.");
            }
        }
    }
    
    public void setCategory(Category category) {
        this.category = category;
        updateUI();
        loadExpenseHistory();
    }
    
    private void loadExpenseHistory() {
        // ADDED: Get username to load user-specific expenses
        String username = loginController.loggedInUsername;
        if (username == null) {
            expensesTable.setItems(FXCollections.observableArrayList());
            expensesTable.setPlaceholder(new Label("Lỗi: Không tìm thấy người dùng."));
            return;
        }

        if (category != null && expensesTable != null) {
            // CHANGED: Pass username to getExpensesByCategoryId. This assumes ExpenseDAO will be updated.
            List<Expense> expenses = ExpenseDAO.getExpensesByCategoryId(category.getId(), username);
            ObservableList<Expense> observableExpenses = FXCollections.observableArrayList(expenses);
            expensesTable.setItems(observableExpenses);
            expensesTable.setPlaceholder(new Label("Chưa có chi tiêu nào cho danh mục này."));
        }
    }
    
    public void setParentController(mainController controller) {
        this.parentController = controller;
    }
    
    private void updateUI() {
        if (category == null) return;
        
        categoryNameLabel.setText(category.getName());
        budgetAmountLabel.setText(category.getFormattedBudget());
        spentAmountLabel.setText(category.getFormattedSpent());
        remainingAmountLabel.setText(category.getFormattedRemaining());
        
        double percentage = category.getSpentPercentage();
        progressPercentageLabel.setText(String.format("%.1f%%", percentage));
        spendingProgressBar.setProgress(percentage / 100.0);
        
        try {
            categoryColorCircle.setFill(Color.web(category.getColor()));
        } catch (Exception e) {
            categoryColorCircle.setFill(Color.BLUE); // Default color
        }
        
        updateProgressBarStyle(percentage);
    }
    
    private void updateProgressBarStyle(double percentage) {
        spendingProgressBar.getStyleClass().removeAll("progress-bar-normal", "progress-bar-warning", "progress-bar-danger");
        
        if (percentage >= 90) {
            spendingProgressBar.getStyleClass().add("progress-bar-danger");
        } else if (percentage >= 75) {
            spendingProgressBar.getStyleClass().add("progress-bar-warning");
        } else {
            spendingProgressBar.getStyleClass().add("progress-bar-normal");
        }
    }
    
    @FXML
    private void handleAddExpense() {
        // ADDED: Get username to associate with the new expense
        String username = loginController.loggedInUsername;
        if (username == null) {
            ModernAlert.showError("Lỗi", "Không thể xác định người dùng.");
            return;
        }

        String amountText = expenseAmountField.getText().trim();
        String description = expenseDescriptionField.getText().trim();
        
        if (amountText.isEmpty()) {
            ModernAlert.showWarning("Lỗi nhập liệu", "Vui lòng nhập số tiền chi tiêu");
            expenseAmountField.requestFocus();
            return;
        }
        
        try {
            double amount = Double.parseDouble(amountText.replace(",", ""));
            if (amount <= 0) {
                ModernAlert.showWarning("Lỗi nhập liệu", "Số tiền phải lớn hơn 0");
                expenseAmountField.requestFocus();
                return;
            }
            
            // CHANGED: Create new expense with username. This assumes the Expense model will be updated.
            Expense newExpense = new Expense(category.getId(), amount, description.isEmpty() ? "Chi tiêu" : description, username);
            
            // CHANGED: Save expense to database with username. This assumes ExpenseDAO will be updated.
            boolean expenseSaved = ExpenseDAO.insertExpense(newExpense);
            
            if (expenseSaved) {
                // The logic to manually update spent amount is error-prone. 
                // It's better to reload the category from the database to get the true spent amount.
                // However, to fix the current logic, we must pass the username.
                
                // Recalculate total spent for this category for this user
                double newTotalSpent = ExpenseDAO.getTotalSpentByCategoryId(category.getId(), username);
                
                // CHANGED: Update category spent amount in database for the correct user.
                boolean categoryUpdated = CategoryDAO.updateCategorySpentAmount(category.getId(), newTotalSpent, username);
                
                if (categoryUpdated) {
                    ModernAlert.showSuccess("Thành công", "Đã thêm khoản chi tiêu thành công.");
                    
                    expenseAmountField.clear();
                    expenseDescriptionField.clear();
                    
                    // Reload data to ensure consistency
                    parentController.loadCategoriesFromDatabase();
                    Category updatedCategory = CategoryDAO.getCategoryById(category.getId(), username);
                    if (updatedCategory != null) {
                        setCategory(updatedCategory); // This reloads the UI and expense history table
                    }
                } else {
                    ModernAlert.showError("Lỗi", "Không thể cập nhật danh mục trong cơ sở dữ liệu");
                }
            } else {
                ModernAlert.showError("Lỗi", "Không thể lưu chi tiêu vào cơ sở dữ liệu");
            }
            
        } catch (NumberFormatException e) {
            ModernAlert.showError("Lỗi nhập liệu", "Vui lòng nhập số tiền hợp lệ");
            expenseAmountField.requestFocus();
        }
    }
    
    @FXML
    private void handleEditCategory() {
        // ADDED: Get username to pass to the update method
        String username = loginController.loggedInUsername;
        if (username == null) {
            ModernAlert.showError("Lỗi", "Không thể xác định người dùng.");
            return;
        }

        Dialog<Category> dialog = new Dialog<>();
        dialog.setTitle("Chỉnh sửa danh mục");
        dialog.setHeaderText("Thay đổi thông tin cho danh mục: " + category.getName());

        ButtonType saveButtonType = new ButtonType("Lưu thay đổi", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 150, 10, 10));

        TextField nameField = new TextField(category.getName());
        nameField.setPromptText("Tên danh mục");
        TextField budgetField = new TextField(String.format("%.0f", category.getBudgetAmount()));
        ValidationUtil.setupCurrencyField(budgetField);
        ColorPicker colorPicker = new ColorPicker(Color.web(category.getColor()));

        grid.add(new Label("Tên danh mục:"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Ngân sách:"), 0, 1);
        grid.add(budgetField, 1, 1);
        grid.add(new Label("Màu sắc:"), 0, 2);
        grid.add(colorPicker, 1, 2);

        dialog.getDialogPane().setContent(grid);
        
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                try {
                    String newName = nameField.getText();
                    double newBudget = Double.parseDouble(budgetField.getText().replace(",", ""));
                    Color newColor = colorPicker.getValue();
                    String hexColor = String.format("#%02x%02x%02x",
                        (int)(newColor.getRed() * 255),
                        (int)(newColor.getGreen() * 255),
                        (int)(newColor.getBlue() * 255));
                    
                    category.setName(newName);
                    category.setBudgetAmount(newBudget);
                    category.setColor(hexColor);
                    // The username is already in the category object, so no need to set it again
                    return category;
                } catch (NumberFormatException e) {
                    ModernAlert.showError("Lỗi", "Vui lòng nhập ngân sách hợp lệ.");
                    return null;
                }
            }
            return null;
        });

        Optional<Category> result = dialog.showAndWait();
        result.ifPresent(updatedCategory -> {
            // CHANGED: Pass username to updateCategory method
            if (CategoryDAO.updateCategory(updatedCategory, username)) {
                ModernAlert.showSuccess("Thành công", "Đã cập nhật danh mục.");
                this.setCategory(updatedCategory);
                parentController.loadCategoriesFromDatabase();
            } else {
                ModernAlert.showError("Lỗi", "Không thể cập nhật danh mục.");
            }
        });
    }
    
    @FXML
    private void handleDeleteCategory() {
        // ADDED: Get username to ensure the correct user is deleting
        String username = loginController.loggedInUsername;
        if (username == null) {
            ModernAlert.showError("Lỗi", "Không thể xác định người dùng.");
            return;
        }

        String confirmationMessage = String.format("Bạn có chắc chắn muốn xóa danh mục '%s'?\n\nHành động này sẽ xóa vĩnh viễn toàn bộ các khoản chi tiêu liên quan và không thể hoàn tác.", category.getName());
        Alert confirmationDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationDialog.setTitle("Xác nhận xóa danh mục");
        confirmationDialog.setHeaderText(null);
        confirmationDialog.setContentText(confirmationMessage);
        styleConfirmationDialog(confirmationDialog);

        Optional<ButtonType> result = confirmationDialog.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            // CHANGED: Pass username to deleteCategory method
            boolean deleted = CategoryDAO.deleteCategory(category.getId(), username);
            if (deleted) {
                ModernAlert.showSuccess("Thành công", "Đã xóa danh mục '" + category.getName() + "'.");
                parentController.loadCategoriesFromDatabase();
                handleClose();
            } else {
                ModernAlert.showError("Lỗi", "Không thể xóa danh mục.");
            }
        }
    }

     private void styleConfirmationDialog(Alert alert) {
        try {
            DialogPane dialogPane = alert.getDialogPane();
            dialogPane.getStylesheets().add(getClass().getResource("/assets/modal-styles.css").toExternalForm());
            dialogPane.getStyleClass().add("confirmation-dialog");
        } catch (Exception e) {
            // Ignore if css not found
        }
    }

    @FXML
    private void handleClose() {
        Stage stage = (Stage) closeBtn.getScene().getWindow();
        stage.close();
    }
}