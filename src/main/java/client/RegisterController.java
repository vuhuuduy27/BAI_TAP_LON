package client;

import java.io.IOException;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class RegisterController {
    @FXML private TextField fullName;
    @FXML private TextField username;
    @FXML private TextField email;
    @FXML private ComboBox<String> role;
    @FXML private PasswordField password;
    @FXML private PasswordField confirmPassword;
    @FXML private Label lblError;

    private ClientApp app;
    private ClientModel model;

    void init(ClientApp app, ClientModel model) {
        this.app = app;
        this.model = model;
        role.getItems().setAll("BIDDER", "SELLER");
        role.getSelectionModel().selectFirst();
    }

    @FXML
    private void register() {
        String name = fullName.getText().trim();
        String user = username.getText().trim();
        String mail = email.getText().trim();
        String pass = password.getText();
        String confirm = confirmPassword.getText();

        if (name.isEmpty() || user.isEmpty() || mail.isEmpty() || pass.isEmpty()) {
            showError("Vui lòng điền đầy đủ tất cả thông tin.");
            return;
        }

        if (!mail.contains("@")) {
            showError("Địa chỉ email không hợp lệ.");
            return;
        }

        if (!pass.equals(confirm)) {
            showError("Mật khẩu xác nhận không khớp.");
            return;
        }

        hideError();
        model.request(
                "register",
                Map.of(
                        "username", user,
                        "password", pass,
                        "email", mail,
                        "fullName", name,
                        "role", role.getValue()),
                data -> {
                    Alert alert = new Alert(Alert.AlertType.INFORMATION, "Đăng ký thành công, hãy đăng nhập.");
                    alert.setHeaderText(null);
                    alert.showAndWait();
                    switchToLogin(user);
                });
    }

    @FXML
    private void backToLogin() {
        switchToLogin(null);
    }

    private void switchToLogin(String prefilledUser) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/login.fxml"));
            Parent root = loader.load();
            LoginController controller = loader.getController();
            controller.init(app, model);
            controller.setPrefilledUsername(prefilledUser);

            Stage stage = (Stage) username.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.centerOnScreen();
        } catch (IOException e) {
            showError("Không thể quay lại màn hình đăng nhập: " + e.getMessage());
        }
    }

    private void showError(String msg) {
        lblError.setText(msg);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    private void hideError() {
        lblError.setVisible(false);
        lblError.setManaged(false);
    }
}
