package client;

import common.Protocol.AuctionDto;
import common.Protocol.BidDto;
import java.util.Map;
import javafx.beans.binding.Bindings;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.FlowPane;

/** Chi tiết sản phẩm và màn hình đấu giá trực tiếp. */
public class AuctionRoomController {

  @FXML private Label title;

  @FXML private Label details;

  @FXML private Label price;

  @FXML private FlowPane bidderActions;

  @FXML private TextField amount;

  @FXML private Button join;

  @FXML private Button leave;

  @FXML private Button bid;

  @FXML private Button pay;

  @FXML private Button cancel;

  @FXML private Button chartBtn;

  @FXML private TableView<BidDto> history;

  @FXML private Label countdown;

  private ClientModel model;
  private AuctionDto auction;
  private AuctionCountdown countDown;
  private final PriceHistoryChart historyChart = new PriceHistoryChart();

  void init(ClientModel model, ObservableValue<AuctionDto> selected) {
    this.model = model;
    this.countDown = new AuctionCountdown(countdown, () -> model.refresh());

    Views.column(history, "Thời gian", 130, BidDto::time);
    Views.column(history, "Người đặt", 130, BidDto::bidder);
    Views.column(history, "Giá", 110, BidDto::amount);

    double[] ratios = {0.36, 0.34, 0.30};
    for (int i = 0; i < ratios.length; i++) {
      history
              .getColumns()
              .get(i)
              .prefWidthProperty()
              .bind(Bindings.max(0, history.widthProperty().subtract(2)).multiply(ratios[i]));
    }

    bidderActions.managedProperty().bind(bidderActions.visibleProperty());
    cancel.managedProperty().bind(cancel.visibleProperty());
    if (chartBtn != null) {
      chartBtn.managedProperty().bind(chartBtn.visibleProperty());
    }

    selected.addListener((o, old, now) -> show(now));
    show(null);
  }

  private void show(AuctionDto a) {
    auction = a;
    String role = model.user.get() == null ? "" : model.user.get().role();
    boolean bidder = role.equals("BIDDER") && a != null;
    bidderActions.setVisible(bidder);
    cancel.setVisible(role.equals("ADMIN") && a != null);
    if (chartBtn != null) {
      chartBtn.setVisible(a != null);
    }
    if (a == null) {
      if (countDown != null) {
        countDown.start(null);
      }
      historyChart.setAuction(null);
      title.setText("Chọn một phiên để xem chi tiết");
      details.setText("");
      price.setText("");
      history.getItems().clear();
      return;
    }
    boolean open = a.status().equals("OPEN");
    boolean winner = model.user.get().id().equals(a.leaderId());
    title.setText(a.itemName() + " - " + a.status());
    details.setText(
            a.description()
                    + "\n"
                    + a.itemInfo()
                    + "\nGiá khởi điểm: "
                    + a.startingPrice()
                    + " | Tiền cọc: "
                    + a.deposit()
                    + "\nBắt đầu: "
                    + a.start()
                    + " | Kết thúc: "
                    + a.end());
    price.setText(
            "Giá hiện tại: "
                    + a.currentPrice()
                    + (a.leader().isEmpty() ? "" : " - dẫn đầu: " + a.leader()));
    join.setDisable((!open && !a.status().equals("RUNNING")) || a.joined());
    leave.setDisable(!open || !a.joined());
    bid.setDisable(!a.status().equals("RUNNING") || !a.joined());
    pay.setDisable(!a.status().equals("FINISHED") || !winner);
    cancel.setDisable(!open && !a.status().equals("FINISHED"));
    history.getItems().setAll(a.bids().reversed());
    countDown.start(a);
    historyChart.setAuction(a);
  }

  @FXML
  private void openChart() {
    historyChart.show();
  }

  private void act(String action) {
    if (auction != null) {
      model.send(action, Map.of("auctionId", auction.id()));
    }
  }

  @FXML
  private void join() {
    act("join");
  }

  @FXML
  private void leave() {
    act("leave");
  }

  @FXML
  private void pay() {
    act("pay");
  }

  @FXML
  private void cancel() {
    act("cancel");
  }

  @FXML
  private void bid() {
    if (auction != null) {
      model.send("bid", Map.of("auctionId", auction.id(), "amount", amount.getText()));
      // Hiển thị thông báo
      Alert alert = new Alert(Alert.AlertType.INFORMATION);
      alert.setTitle("Thông báo");
      alert.setHeaderText(null);
      alert.setContentText("Đặt giá thành công");
      alert.showAndWait();
      amount.clear();
    }
  }
}