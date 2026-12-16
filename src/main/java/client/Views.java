package client;

import java.util.function.Function;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.ObservableList;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/** Tiện ích dựng bảng, tránh lặp code giữa các Controller. */
final class Views {
    private Views() {}

    private final Label label = new Label();

  static <T> void column(
      TableView<T> table, String title, double width, Function<T, Object> value) {
    TableColumn<T, String> column = new TableColumn<>(title);
    column.setPrefWidth(width);
      column.setMinWidth(80);
      column.setCellValueFactory(
              cell -> new ReadOnlyStringWrapper(String.valueOf(value.apply(cell.getValue()))));

      // Mỗi ô là một Label có xuống dòng, rộng bằng cột (trừ phần đệm 16px)
      column.setCellFactory(
              col ->
                      new TableCell<T, String>() {
                          private final Label label = new Label();

                          {
                              label.setWrapText(true);
                              label.getStyleClass().add("cell-text");
                              label.maxWidthProperty().bind(col.widthProperty().subtract(16));
                          }

                          @Override
                          protected void updateItem(String item, boolean empty) {
                              super.updateItem(item, empty);
                              if (empty || item == null) {
                                  setGraphic(null);
                              } else {
                                  label.setText(item);
                                  setGraphic(label);
                              }
                          }
                      });

      table.getColumns().add(column);
  }

  /** Gắn dữ liệu vào bảng và giữ nguyên dòng đang chọn sau khi tải lại. */
  static <T> void bind(TableView<T> table, ObservableList<T> data, Function<T, String> id) {
    String[] selected = new String[1];
    table
        .getSelectionModel()
        .selectedItemProperty()
        .addListener(
            (o, old, now) -> {
              if (now != null) {
                selected[0] = id.apply(now);
              }
            });
    table.setItems(data);
    data.addListener(
        (javafx.collections.ListChangeListener<T>)
            change -> {
              String wanted = selected[0];
              javafx.application.Platform.runLater(
                  () ->
                      data.stream()
                          .filter(row -> id.apply(row).equals(wanted))
                          .findFirst()
                          .ifPresent(table.getSelectionModel()::select));
            });
  }
}
