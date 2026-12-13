package client;

import common.Protocol.AuctionDto;
import common.Protocol.BidDto;
import java.util.Map;
import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;

/** Chi tiết sản phẩm và màn hình đấu giá trực tiếp. */
public class AuctionRoomController {
  @FXML private Label lblCountdown;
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
  @FXML private TableView<BidDto> history;

  private ClientModel model;
  private AuctionDto auction;
  private AuctionCountdown countdown;

  void init(ClientModel model, ObservableValue<AuctionDto> selected) {
    this.model = model;
    this.countdown = new AuctionCountdown(lblCountdown, () -> bid.setDisable(true));
    Views.column(history, "Thời gian", 130, BidDto::time);
    Views.column(history, "Người đặt", 130, BidDto::bidder);
    Views.column(history, "Giá", 110, BidDto::amount);
    selected.addListener((o, old, now) -> show(now));
    show(null);
  }

  private void show(AuctionDto a) {
    auction = a;
    String role = model.user.get() == null ? "" : model.user.get().role();
    boolean bidder = role.equals("BIDDER") && a != null;
    bidderActions.setVisible(bidder);
    cancel.setVisible(role.equals("ADMIN") && a != null);
    if (a == null) {
      countdown.start(null);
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
    countdown.start(a);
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
      amount.clear();
    }
  }
}