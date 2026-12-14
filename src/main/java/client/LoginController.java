package client;

import common.Protocol;
import common.Protocol.UserDto;
import java.io.IOException;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {
  @FXML private TextField username;
  @FXML private PasswordField password;
  @FXML private Label lblError;

  private ClientApp app;
  private ClientModel model;

  void init(ClientApp app, ClientModel model) {
    this.app = app;
    this.model = model;
  }

  void setPrefilledUsername(String user) {
    if (user != null && !user.isBlank()) {
      username.setText(user);
      password.requestFocus();
    }
  }

  @FXML
  private void login() {
    String user = username.getText().trim();
    String pass = password.getText();

    if (user.isEmpty() || pass.isEmpty()) {
      showError("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.");
      return;
    }

    hideError();
    model.request(
            "login",
            Map.of("username", user, "password", pass),
            data -> {
              model.user.set(Protocol.GSON.fromJson(data, UserDto.class));
              app.showMain();
            });
  }

  @FXML
  private void openRegister() {
    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/register.fxml"));
      Parent root = loader.load();
      RegisterController controller = loader.getController();
      controller.init(app, model);

      Stage stage = (Stage) username.getScene().getWindow();
      stage.setScene(new Scene(root));
      stage.centerOnScreen();
    } catch (IOException e) {
      showError("Không thể mở màn hình đăng ký: " + e.getMessage());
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
