package vn.edu.uet.Controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.paint.Color;
import vn.edu.uet.Service.AppService;

// Đã chuyển từ LoginController của Nguyễn Quang Minh: dùng AuthService của trưởng nhóm.
public class LoginController {

    @FXML
    private TextField txtUsername;

    @FXML
    private PasswordField txtPassword;

    @FXML
    private Label labelMessage;

    @FXML
    private void onRegisterLinkClick() {
        AppService.navigate("/fxml/Register.fxml", labelMessage);
    }

    @FXML
    protected void onLoginButtonClick() {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText();

        if (username.isEmpty() || password.isEmpty()) {
            showMessage("Please enter full username and password", Color.RED);
            return;
        }

        // login() của trưởng nhóm trả về boolean và tự lưu người dùng hiện tại
        if (AppService.getAuthService().login(username, password)) {
            // Sau khi đăng nhập thành công, mở màn hình Home (khung chính của bạn)
            AppService.navigate("/fxml/Home.fxml", labelMessage);
        } else {
            showMessage("Username or password not correct!", Color.RED);
            txtPassword.clear();
        }
    }

    private void showMessage(String message, Color color) {
        labelMessage.setText(message);
        labelMessage.setTextFill(color);
    }
}
