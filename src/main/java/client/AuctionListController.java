package client;

import common.Protocol.AuctionDto;
import javafx.beans.binding.Bindings;
import javafx.fxml.FXML;
import javafx.scene.control.TableView;

/** Danh sách phiên đấu giá; chọn một dòng để xem chi tiết và đấu giá. */
public class AuctionListController {
  @FXML private TableView<AuctionDto> table;
  @FXML private AuctionRoomController roomController;

  void init(ClientModel model) {
    Views.column(table, "Sản phẩm", 150, AuctionDto::itemName);
    Views.column(table, "Giá hiện tại", 100, AuctionDto::currentPrice);
    Views.column(table, "Trạng thái", 90, AuctionDto::status);
    Views.column(table, "Kết thúc", 110, AuctionDto::end);
    Views.column(table, "Tham gia", 80, a -> a.joined() ? "Có" : "Không");

    // căn lại các cột
    double[] ratios = {0.24, 0.16, 0.20, 0.24, 0.16};
    for (int i = 0; i < ratios.length; i++) {
      table.getColumns().get(i).prefWidthProperty().bind(
              Bindings.max(0, table.widthProperty().subtract(2)).multiply(ratios[i]));
    }
    Views.bind(table, model.auctions, AuctionDto::id);
    roomController.init(model, table.getSelectionModel().selectedItemProperty());
  }
}
