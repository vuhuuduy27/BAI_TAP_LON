package client;

import com.google.gson.JsonElement;
import common.Protocol;
import common.Protocol.AuctionDto;
import common.Protocol.ItemDto;
import common.Protocol.UserDto;
import java.util.Arrays;
import java.util.Map;
import java.util.function.Consumer;
import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;

/** Model phía client: dữ liệu quan sát được; View tự cập nhật khi Model đổi (Observer). */
public class ClientModel {
  final ServerConnection connection;
  final ObjectProperty<UserDto> user = new SimpleObjectProperty<>();
  final ObservableList<AuctionDto> auctions = FXCollections.observableArrayList();
  final ObservableList<ItemDto> items = FXCollections.observableArrayList();
  final ObservableList<UserDto> users = FXCollections.observableArrayList();

  ClientModel(ServerConnection connection) {
    this.connection = connection;
  }

  /** Gửi yêu cầu; xử lý kết quả trên luồng JavaFX và hiện hộp thoại nếu lỗi. */
  void request(String action, Map<String, String> params, Consumer<JsonElement> onSuccess) {
    connection
        .send(action, params)
        .whenComplete(
            (data, error) ->
                Platform.runLater(
                    () -> {
                      if (error != null) {
                        showError(error.getMessage());
                      } else {
                        onSuccess.accept(data);
                      }
                    }));
  }

  void send(String action, Map<String, String> params) {
    request(action, params, data -> {});
  }

  /** Tải lại dữ liệu theo vai trò; gọi sau đăng nhập và mỗi khi server báo có thay đổi. */
  void refresh() {
    if (user.get() == null) {
      return;
    }
    String role = user.get().role();
    request("me", Map.of(), d -> user.set(Protocol.GSON.fromJson(d, UserDto.class)));
    request("listAuctions", Map.of(), d -> auctions.setAll(parse(d, AuctionDto[].class)));
    if (role.equals("SELLER")) {
      request("listItems", Map.of(), d -> items.setAll(parse(d, ItemDto[].class)));
    } else if (role.equals("ADMIN")) {
      request("listUsers", Map.of(), d -> users.setAll(parse(d, UserDto[].class)));
    }
  }

  private static <T> java.util.List<T> parse(JsonElement data, Class<T[]> type) {
    return Arrays.asList(Protocol.GSON.fromJson(data, type));
  }

  static void showError(String message) {
    Alert alert = new Alert(Alert.AlertType.ERROR, message);
    alert.setTitle("Lỗi");
    alert.setHeaderText(null);
    alert.show();
  }
}
