package client;

import common.Protocol.AuctionDto;
import common.Protocol.BidDto;
import java.util.Map;
import javafx.beans.binding.Bindings;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.chart.AreaChart;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** Chi tiết sản phẩm và màn hình đấu giá trực tiếp. */
public class AuctionRoomController {

  @FXML
  private Label title;

  @FXML
  private HBox infoRow;

  @FXML
  private Label leaderLabel;

  @FXML
  private Label depositHint;

  @FXML  private Label bidHint;

  @FXML
  private Label details;

  @FXML
  private Label price;

  @FXML
  private VBox bidderActions;

  @FXML
  private TextField amount;

  @FXML
  private Button join;

  @FXML
  private Button leave;

  @FXML
  private Button bid;

  @FXML
  private Button pay;

  @FXML  private Button chartBtn;

  @FXML  private AreaChart<String, Number> priceChart;

  @FXML
  private Button cancel;

  @FXML
  private TableView<BidDto> history;

  @FXML
  private Label countdown;

  private ClientModel model;
  private AuctionDto auction;
  private AuctionCountdown countDown;
  private PriceHistoryChart historyChart;

  void init(ClientModel model, ObservableValue<AuctionDto> selected) {

    this.model = model;
    this.countDown = new AuctionCountdown(countdown, () -> model.refresh());
    this.historyChart = new PriceHistoryChart(priceChart);

    Views.column(history, "Thời gian", 130, BidDto::time);
    Views.column(history, "Người đặt", 130, BidDto::bidder);
    Views.column(history, "Giá", 110, BidDto::amount);

    double[] ratios = {0.36, 0.34, 0.30};
    for (int i = 0; i < ratios.length; i++) {
      history.getColumns().get(i).prefWidthProperty().bind(
              Bindings.max(0, history.widthProperty().subtract(18)).multiply(ratios[i]));
    }

    infoRow.managedProperty().bind(infoRow.visibleProperty());
    leaderLabel.managedProperty().bind(leaderLabel.visibleProperty());
    bidderActions.managedProperty().bind(bidderActions.visibleProperty());
    cancel.managedProperty().bind(cancel.visibleProperty());
    if (chartBtn != null) {
      chartBtn.managedProperty().bind(chartBtn.visibleProperty());
    }
    if (priceChart != null) {
      priceChart.managedProperty().bind(priceChart.visibleProperty());
    }

    selected.addListener((o, old, now) -> show(now));
    show(null);
  }

  private void show(AuctionDto a) {

    auction = a;
    String role = model.user.get() == null ? "" : model.user.get().role();
    boolean bidder = role.equals("BIDDER") && a != null;
    boolean admin = role.equals("ADMIN");
    boolean seller = role.equals("SELLER");
    // Seller chỉ được hủy phiên thuộc sở hữu của mình.
    boolean owner = seller
            && a != null
            && model.user.get().id().equals(a.sellerId());
    // Admin và Seller sở hữu phiên mới nhìn thấy nút Hủy.
    boolean canSeeCancel = a != null && (admin || owner);
    infoRow.setVisible(a != null);
    bidderActions.setVisible(bidder);
    cancel.setVisible(canSeeCancel);

    if (chartBtn != null) {
      chartBtn.setVisible(a != null);
    }

    if (a == null) {
      if (countDown != null) {
        countDown.start(null);
      }
      if (priceChart != null) {
        priceChart.setVisible(false);
      }
      if (chartBtn != null) {
        chartBtn.setText("Xem biểu đồ giá");
      }
      historyChart.update(null);
      title.setText("Chọn một phiên để xem chi tiết");
      details.setText("");
      price.setText("");
      leaderLabel.setText("");
      history.getItems().clear();
      return;
    }

    boolean open = a.status().equals("OPEN");
    boolean winner = model.user.get().id().equals(a.leaderId());

    title.setText(a.itemName() + " - " + a.status());
    details.setText(
                    "Mô tả: " +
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

    price.setText(String.valueOf(a.currentPrice()));
    boolean hasLeader = !a.leader().isEmpty();
    leaderLabel.setText(hasLeader ? "Dẫn đầu: " + a.leader() : "");
    leaderLabel.setVisible(hasLeader);

    depositHint.setText("Đặt cọc " + a.deposit() + " để được đặt giá");
    bidHint.setText("Phải cao hơn " + a.currentPrice());

    join.setDisable((!open && !a.status().equals("RUNNING")) || a.joined());
    leave.setDisable((!open && !a.status().equals("RUNNING")) || !a.joined());
    bid.setDisable(!a.status().equals("RUNNING") || !a.joined());
    pay.setDisable(!a.status().equals("FINISHED") || !winner);
    boolean running = a.status().equals("RUNNING");
    boolean canCancel = admin
            ? (open || running)
            : (owner && open);
    cancel.setDisable(!canCancel);

    history.getItems().setAll(a.bids().reversed());
    countDown.start(a);
    historyChart.update(a);
  }

  @FXML
  private void toggleChart() {
    if (priceChart == null) {
      return;
    }
    boolean nextVisible = !priceChart.isVisible();
    priceChart.setVisible(nextVisible);
    if (nextVisible) {
      historyChart.update(auction);
    }
    if (chartBtn != null) {
      chartBtn.setText(nextVisible ? "Ẩn biểu đồ giá" : "Xem biểu đồ giá");
    }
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
    if (auction == null) {
      return;
    }
    model.request(
            "bid",
            Map.of("auctionId", auction.id(), "amount", amount.getText().trim()),
            data -> {
              Alert alert = new Alert(Alert.AlertType.INFORMATION);
              alert.setTitle("Thông báo");
              alert.setHeaderText(null);
              alert.setContentText("Đặt giá thành công");
              alert.show();
              amount.clear();
            });
  }
}