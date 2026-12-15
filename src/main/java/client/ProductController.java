package client;

import common.Protocol.ItemDto;
import java.util.HashMap;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

/** Quản lý sản phẩm và mở phiên đấu giá (Seller). */
public class ProductController {
  @FXML private TableView<ItemDto> table;
  @FXML private ComboBox<String> type;
  @FXML private TextField name;
  @FXML private TextField description;
  @FXML private TextField maker;
  @FXML private TextField number;
  @FXML private TextField mileage;
  @FXML private TextField price;
  @FXML private TextField deposit;
  @FXML private TextField delay;
  @FXML private TextField duration;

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
  }

  @FXML
  private void create() {
    model.send(
        "createItem",
        Map.of(
            "type",
            type.getValue(),
            "name",
            name.getText(),
            "description",
            description.getText(),
            "maker",
            maker.getText(),
            "number",
            number.getText(),
            "mileage",
            mileage.getText()));
  }

  @FXML
  private void update() {
    withSelected(
        "updateItem", Map.of("name", name.getText(), "description", description.getText()));
  }

  @FXML
  private void delete() {
    withSelected("deleteItem", Map.of());
  }

  @FXML
  private void openAuction() {
    withSelected(
        "createAuction",
        Map.of(
            "price",
            price.getText(),
            "deposit",
            deposit.getText(),
            "delayMinutes",
            delay.getText(),
            "durationMinutes",
            duration.getText()));

  }

  private void withSelected(String action, Map<String, String> params) {
    ItemDto item = table.getSelectionModel().getSelectedItem();
    if (item == null) {
      ClientModel.showError("Hãy chọn một sản phẩm trong bảng");
      return;
    }
    Map<String, String> all = new HashMap<>(params);
    all.put("itemId", item.id());
    model.send(action, all);
  }
}
