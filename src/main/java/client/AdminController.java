package client;

import common.Protocol.UserDto;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.scene.control.TableView;

/** Admin: xem danh sách tài khoản, khóa và mở khóa. */
public class AdminController {
  @FXML private TableView<UserDto> table;

  private ClientModel model;

  void init(ClientModel model) {
    this.model = model;
    Views.column(table, "Tài khoản", 180, UserDto::username);
    Views.column(table, "Họ tên", 250, UserDto::fullName);
    Views.column(table, "Vai trò", 100, UserDto::role);
    Views.column(table, "Hoạt động", 100, u -> u.active() ? "Có" : "Đã khóa");
    Views.bind(table, model.users, UserDto::id);
  }

  @FXML
  private void toggle() {
    UserDto user = table.getSelectionModel().getSelectedItem();
    if (user != null) {
      model.send(
          "setActive", Map.of("userId", user.id(), "active", String.valueOf(!user.active())));
    }
  }
}
