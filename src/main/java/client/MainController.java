package client;

import common.Protocol;
import common.Protocol.UserDto;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;

/** Màn hình chính: thanh tài khoản và các tab theo vai trò. */
public class MainController {

  @FXML
  private Label account;

  @FXML private Label roleBadge;
  @FXML private HBox balanceBox;
  @FXML private Label balanceCaption;
  @FXML private Label balanceLabel;
  @FXML private HBox availableBox;
  @FXML private Label availableLabel;

  @FXML
  private HBox wallet;

  @FXML
  private TextField amount;

  @FXML
  private TabPane tabs;

  @FXML
  private Tab productsTab;

  @FXML
  private Tab adminTab;

  @FXML
  private AuctionListController auctionsController;

  @FXML
  private ProductController productsController;

  @FXML
  private AdminController adminController;

  @FXML
  private Button topUpButton;

  @FXML
  private Button withdrawButton;

  private ClientApp app;
  private ClientModel model;

  void init(ClientApp app, ClientModel model) {
    this.app = app;
    this.model = model;
    String role = model.user.get().role();
    wallet.setVisible(role.equals("BIDDER") || role.equals("SELLER"));
    topUpButton.setVisible(role.equals("BIDDER"));
    withdrawButton.setVisible(role.equals("SELLER"));

    if (!role.equals("SELLER")) {
      tabs.getTabs().remove(productsTab);
    }
    if (!role.equals("ADMIN")) {
      tabs.getTabs().remove(adminTab);
    }
    auctionsController.init(model);
    productsController.init(model);
    adminController.init(model);
    showAccount(model.user.get());
    model.user.addListener((o, old, now) -> showAccount(now));

  }

  private void showAccount(UserDto user) {
    if (user == null) {
      return;
    }
    String role = user.role();
    boolean bidder = role.equals("BIDDER");
    boolean seller = role.equals("SELLER");

    account.setText(user.fullName());
    roleBadge.setText(role);
    balanceBox.setVisible(bidder || seller);
    availableBox.setVisible(bidder);
    balanceCaption.setText(seller ? "Doanh thu:" : "Số dư:");
    balanceLabel.setText(String.valueOf(user.balance()));
    availableLabel.setText(String.valueOf(user.availableBalance()));
//    String money =
//        switch (user.role()) {
//          case "BIDDER" ->
//              " | Số dư: " + user.balance() + " (khả dụng " + user.availableBalance() + ")";
//          case "SELLER" -> " | Doanh thu: " + user.balance();
//          default -> "";
//        };
//    account.setText(user.fullName() + " [" + user.role() + "]" + money);
  }

  // Nạp tiền
@FXML
private void topUp() {
  String raw = amount.getText().trim();
  try {
    long val = Long.parseLong(raw);
    if (val <= 0) {
      showAlert(Alert.AlertType.ERROR, "Số tiền nạp phải lớn hơn 0.");
      return;
    }
    model.request(
            "topUp",
            Map.of("amount", raw),
            data -> {
              amount.clear();
              showAlert(Alert.AlertType.INFORMATION, "Nạp thành công !");
            });
  } catch (NumberFormatException e) {
    showAlert(Alert.AlertType.ERROR, "Số tiền nhập không hợp lệ.");
  }
}

  // Rút tiền
  @FXML
  private void withdraw(){
    String raw = amount.getText().trim();
    try {
      long val = Long.parseLong(raw);
      if (val <= 0) {
        showAlert(Alert.AlertType.ERROR, "Số tiền rút phải lớn hơn 0.");
        return;
      }
      UserDto me = model.user.get();
      if( me != null && val > me.availableBalance()){
        showAlert(Alert.AlertType.ERROR, "Số tiền rút vượt quá số dư");
        return;
      }
      // Thông báo thành công chỉ hiện khi server trả lời OK
      model.request(
              "withdraw",
              java.util.Map.of("amount", raw),
              data -> {
                amount.clear();
                showAlert(Alert.AlertType.INFORMATION, "Rút thành công !");
              });
    } catch (NumberFormatException e) {
      showAlert(Alert.AlertType.ERROR, "Số tiền nhập không hợp lệ.");
    }
  }
  @FXML
  private void logout() {
    app.logout();
  }

  private void showAlert(Alert.AlertType type, String message) {
    Alert alert = new Alert(type, message);
    alert.setHeaderText(null);
    alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
    alert.showAndWait();
  }
}
