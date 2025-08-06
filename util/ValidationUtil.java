package util;

import java.util.regex.Pattern;
import java.text.DecimalFormat;
import java.text.ParseException;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

public class ValidationUtil {
    
    // Biểu thức chính quy kiểm tra email hợp lệ
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@(.+)$";
    private static final Pattern EMAIL_PATTERN = Pattern.compile(EMAIL_REGEX);

    /**
     * Kiểm tra một TextField có trống hay không
     * @param textField TextField cần kiểm tra
     * @param errorBox HBox chứa thông báo lỗi
     * @return true nếu hợp lệ, false nếu trống
     */
    public static boolean isNotEmpty(TextField textField, HBox errorBox) {
        boolean valid = !textField.getText().trim().isEmpty();
        showError(errorBox, !valid);
        return valid;
    }

    /**
     * Kiểm tra email có đúng định dạng không
     * @param textField TextField email cần kiểm tra
     * @param errorBox HBox chứa thông báo lỗi email
     * @return true nếu email hợp lệ, false nếu sai định dạng
     */
    public static boolean isValidEmail(TextField textField, HBox errorBox) {
        boolean valid = EMAIL_PATTERN.matcher(textField.getText().trim()).matches();
        showError(errorBox, !valid);
        return valid;
    }

    /**
     * Kiểm tra mật khẩu có đủ dài không
     * @param passwordField TextField mật khẩu
     * @param errorBox HBox chứa lỗi
     * @return true nếu hợp lệ, false nếu quá ngắn
     */
    public static boolean isValidPassword(TextField passwordField, HBox errorBox) {
        boolean valid = passwordField.getText().trim().length() >= 6;
        showError(errorBox, !valid);
        return valid;
    }

    /**
     * Kiểm tra confirm password có khớp với password không
     * @param passwordField TextField mật khẩu
     * @param confirmField TextField xác nhận mật khẩu
     * @param errorBox HBox chứa lỗi
     * @return true nếu khớp, false nếu không khớp
     */
    public static boolean isPasswordMatch(TextField passwordField, TextField confirmField, HBox errorBox) {
        boolean valid = passwordField.getText().trim().equals(confirmField.getText().trim());
        showError(errorBox, !valid);
        return valid;
    }

    /**
     * Thiết lập TextField chỉ cho phép nhập số
     * @param textField TextField cần thiết lập
     */
    public static void setupNumericField(TextField textField) {
        textField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*[.]?\\d*")) {
                textField.setText(oldValue);
            }
        });
    }

    /**
     * Thiết lập TextField cho việc nhập số tiền, tự động định dạng hàng nghìn.
     * @param textField TextField cần thiết lập
     */
    public static void setupCurrencyField(TextField textField) {
        final DecimalFormat format = new DecimalFormat("#,###");

        textField.textProperty().addListener((observable, oldValue, newValue) -> {
            // Tạm thời vô hiệu hóa listener để tránh vòng lặp vô hạn
            if (newValue.equals(oldValue)) {
                return;
            }

            // Lọc bỏ các ký tự không phải số
            String cleanString = newValue.replaceAll("[^\\d]", "");

            if (cleanString.isEmpty()) {
                // Sử dụng Platform.runLater để đảm bảo cập nhật an toàn trên UI thread
                Platform.runLater(() -> textField.clear());
                return;
            }

            try {
                // Chuyển đổi chuỗi thành số
                long number = Long.parseLong(cleanString);
                
                // Định dạng lại số với dấu phẩy
                String formatted = format.format(number);

                // Cập nhật lại text field nếu nó chưa được định dạng
                if (!formatted.equals(newValue)) {
                    Platform.runLater(() -> {
                        // Lưu vị trí con trỏ hiện tại
                        int caretPosition = textField.getCaretPosition();
                        int oldLength = oldValue.length();
                        int newLength = formatted.length();

                        textField.setText(formatted);
                        
                        // Cố gắng khôi phục vị trí con trỏ một cách thông minh
                        int newCaretPosition = caretPosition + (newLength - oldLength);
                        if (newCaretPosition >= 0 && newCaretPosition <= newLength) {
                            textField.positionCaret(newCaretPosition);
                        } else {
                            textField.positionCaret(newLength);
                        }
                    });
                }
            } catch (NumberFormatException e) {
                // Nếu người dùng nhập một số quá lớn, quay lại giá trị cũ
                Platform.runLater(() -> textField.setText(oldValue));
            }
        });
    }

    /**
     * Kiểm tra TextField có chứa số hợp lệ không
     * @param textField TextField cần kiểm tra
     * @return true nếu là số hợp lệ, false nếu không
     */
    public static boolean isValidNumber(TextField textField) {
        try {
            String text = textField.getText().trim();
            if (text.isEmpty()) return false;
            double value = Double.parseDouble(text);
            return value >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Hiển thị hoặc ẩn lỗi
     * @param errorBox HBox lỗi
     * @param show true để hiển thị, false để ẩn
     */
    private static void showError(HBox errorBox, boolean show) {
        errorBox.setVisible(show);
        errorBox.setManaged(show);
    }
}
