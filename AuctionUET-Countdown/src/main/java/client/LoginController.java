package client;

import common.Protocol;
import common.Protocol.UserDto;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Màn hình đăng nhập / đăng ký. */
public class LoginController {
  @FXML private TextField username;
  @FXML private PasswordField password;
  @FXML private TextField email;
  @FXML private TextField fullName;
  @FXML private ComboBox<String> role;

  private ClientApp app;
  private ClientModel model;

  void init(ClientApp app, ClientModel model) {
    this.app = app;
    this.model = model;
    role.getItems().setAll("BIDDER", "SELLER");
    role.getSelectionModel().selectFirst();
  }

  @FXML
  private void login() {
    model.request(
        "login",
        Map.of("username", username.getText(), "password", password.getText()),
        data -> {
          model.user.set(Protocol.GSON.fromJson(data, UserDto.class));
          app.showMain();
        });
  }

  @FXML
  private void register() {
    model.request(
        "register",
        Map.of(
            "username",
            username.getText(),
            "password",
            password.getText(),
            "email",
            email.getText(),
            "fullName",
            fullName.getText(),
            "role",
            role.getValue()),
        data ->
            new Alert(Alert.AlertType.INFORMATION, "Đăng ký thành công, hãy đăng nhập.").show());
  }
}
