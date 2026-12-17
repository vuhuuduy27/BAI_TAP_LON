package client;

import com.google.gson.JsonElement;
import common.Protocol.ItemDto;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/** Quản lý sản phẩm và mở phiên đấu giá (Seller). */
public class ProductController {

  @FXML
  private TableView<ItemDto> table;

  @FXML
  private ComboBox<String> type;

  @FXML
  private TextField name;

  @FXML
  private TextField description;

  @FXML
  private TextField maker;

  @FXML
  private TextField number;

  @FXML
  private TextField mileage;

  @FXML
  private TextField price;

  @FXML
  private TextField deposit;

  @FXML
  private TextField delay;

  @FXML
  private TextField duration;

  private ClientModel model;

  void init(ClientModel model) {
    this.model = model;
    type.getItems().setAll("ELECTRONICS", "ART", "VEHICLE");
    type.getSelectionModel().selectFirst();
    Views.column(table, "Tên", 180, ItemDto::name);
    Views.column(table, "Mô tả", 250, ItemDto::description);
    Views.column(table, "Thông tin", 450, ItemDto::info);
    Views.bind(table, model.items, ItemDto::id);
    table
            .getSelectionModel()
            .selectedItemProperty()
            .addListener(
                    (o, old, now) -> {
                      if (now != null && (old == null || !old.id().equals(now.id()))) {
                        name.setText(now.name());
                        description.setText(now.description());
                      }
                    });

    // Đặt trong initialize() (hoặc hàm khởi tạo sau khi đã nạp danh sách và chọn giá trị mặc định cho ComboBox)
    type.valueProperty().addListener((obs, oldVal, newVal) -> updatePrompts(newVal));
    updatePrompts(type.getValue()); // cập nhật ngay lần đầu mở tab
  }

  @FXML
  private void create() {
    model.send(
            "createItem",
            Map.of(
                    "type", type.getValue(),
                    "name", name.getText(),
                    "description", description.getText(),
                    "maker", maker.getText(),
                    "number", number.getText(),
                    "mileage", mileage == null ? "" : mileage.getText()));
  }

  @FXML
  private void update() {
    withSelected(
            "updateItem",
            Map.of("name", name.getText(), "description", description.getText()),
            data -> showInfo("Sửa sản phẩm thành công"));
  }

  @FXML
  private void delete() {
    withSelected("deleteItem", Map.of(), data -> showInfo("Xóa thành công"));
  }

  @FXML
  private void openAuction() {
    withSelected(
            "createAuction",
            Map.of(
                    "price", price.getText(),
                    "deposit", deposit.getText(),
                    "delayMinutes", delay.getText(),
                    "durationMinutes", duration.getText()),
            data -> showInfo("Mở phiên đấu giá thành công"));
  }

  private void withSelected(
          String action, Map<String, String> params, Consumer<JsonElement> onSuccess) {
    ItemDto item = table.getSelectionModel().getSelectedItem();
    if (item == null) {
      ClientModel.showError("Hãy chọn một sản phẩm trong bảng");
      return;
    }
    Map<String, String> all = new HashMap<>(params);
    all.put("itemId", item.id());
    model.request(action, all, onSuccess);
  }

  private void withSelected(String action, Map<String, String> params) {
    withSelected(action, params, data -> {});
  }

  private void updatePrompts(String selectedType) {

    boolean isVehicle = "VEHICLE".equals(selectedType);
    mileage.setDisable(!isVehicle);
    mileage.setPromptText("Số km đã đi");
    if (!isVehicle) {
      mileage.clear();
    }

    if (selectedType == null) {
      return;
    }
    switch (selectedType) {
      case "ELECTRONICS" -> {
        maker.setPromptText("Hãng sản xuất");
        number.setPromptText("Bảo hành (tháng)");
      }
      case "ART" -> {
        maker.setPromptText("Tác giả");
        number.setPromptText("Năm sáng tác");
      }
      case "VEHICLE" -> {
        maker.setPromptText("Hãng xe");
        number.setPromptText("Số năm đã sử dụng");
      }
      default -> {
        maker.setPromptText("Hãng / Tác giả");
        number.setPromptText("Bảo hành (tháng) / Năm");
      }
    }
  }

  private void showInfo(String message) {
    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle("Thông báo");
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
  }
}