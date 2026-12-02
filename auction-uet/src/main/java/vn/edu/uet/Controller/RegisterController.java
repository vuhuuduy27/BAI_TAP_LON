package vn.edu.uet.Controller;

import javafx.animation.PauseTransition;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import vn.edu.uet.Service.AppService;
import vn.edu.uet.model.User;
import vn.edu.uet.model.userRole;
import vn.edu.uet.util.Validator;

// Đã chuyển từ RegisterController của Nguyễn Quang Minh: dùng AuthService của trưởng nhóm.
public class RegisterController {

    @FXML
    private TextField textUsername;

    @FXML
    private TextField textEmail;

    @FXML
    private TextField textFullName;

    @FXML
    private PasswordField textPassword;

    @FXML
    private PasswordField textConfirmPassword;

    @FXML
    private ComboBox<userRole> comboBoxRole;

    @FXML
    private Label labelMessage;

    @FXML
    public void initialize() {
        // Chỉ cho phép đăng ký Bidder và Seller (không có Admin trong userRole của nhóm)
        comboBoxRole.getItems().addAll(userRole.BIDDER, userRole.SELLER);
    }

    private void showMessage(String message, Color color) {
        labelMessage.setText(message);
        labelMessage.setTextFill(color);
    }

    @FXML
    private void onRegisterButtonClick() {
        String username = textUsername.getText().trim();
        String email = textEmail.getText().trim();
        String fullName = textFullName.getText().trim();
        String password = textPassword.getText();
        String confirmPassword = textConfirmPassword.getText();
        userRole role = comboBoxRole.getValue();

        if (username.isEmpty() || email.isEmpty() || fullName.isEmpty()
                || password.isEmpty() || confirmPassword.isEmpty() || role == null) {
            showMessage("Vui lòng điền đầy đủ các thông tin!", Color.RED);
            return;
        }
        if (!Validator.validateUsername(username)) {
            showMessage(
                    "Tên đăng nhập phải từ 4-20 ký tự, chỉ gồm chữ cái, số hoặc dấu gạch dưới!",
                    Color.RED);
            return;
        }
        if (!Validator.validateEmail(email)) {
            showMessage("Định dạng email không hợp lệ!", Color.RED);
            return;
        }
        if (!Validator.validatePassword(password)) {
            showMessage(
                    "Mật khẩu phải có ít nhất 8 ký tự, gồm chữ hoa, chữ thường và chữ số!",
                    Color.RED);
            return;
        }
        if (!password.equals(confirmPassword)) {
            showMessage("Mật khẩu không khớp!", Color.RED);
            return;
        }

        User created = AppService.getAuthService().register(username, password, email, fullName, role);

        if (created != null) {
            showMessage("Đăng ký thành công! Đang chuyển sang Đăng nhập...", Color.GREEN);
            textPassword.clear();
            textConfirmPassword.clear();
            // Chờ 1,5 giây thì chuyển sang màn đăng nhập
            PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
            pause.setOnFinished(e -> AppService.navigate("/fxml/Login.fxml", labelMessage));
            pause.play();
        } else {
            showMessage("Tên đăng nhập đã tồn tại hoặc đăng ký thất bại!", Color.RED);
        }
    }

    @FXML
    private void onBackToLoginClick() {
        AppService.navigate("/fxml/Login.fxml", labelMessage);
    }
}
