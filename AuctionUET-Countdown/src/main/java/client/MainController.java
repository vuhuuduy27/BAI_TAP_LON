package client;

import common.Protocol.UserDto;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

/** Màn hình chính: thanh tài khoản và các tab theo vai trò. */
public class MainController {
  @FXML private Label account;
  @FXML private HBox wallet;
  @FXML private TextField amount;
  @FXML private TabPane tabs;
  @FXML private Tab productsTab;
  @FXML private Tab adminTab;
  @FXML private AuctionListController auctionsController;
  @FXML private ProductController productsController;
  @FXML private AdminController adminController;

  private ClientApp app;
  private ClientModel model;

  void init(ClientApp app, ClientModel model) {
    this.app = app;
    this.model = model;
    String role = model.user.get().role();
    wallet.setVisible(role.equals("BIDDER"));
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
    String money =
        switch (user.role()) {
          case "BIDDER" ->
              " | Số dư: " + user.balance() + " (khả dụng " + user.availableBalance() + ")";
          case "SELLER" -> " | Doanh thu: " + user.balance();
          default -> "";
        };
    account.setText(user.fullName() + " [" + user.role() + "]" + money);
  }

  @FXML
  private void topUp() {
    model.send("topUp", java.util.Map.of("amount", amount.getText()));
    amount.clear();
  }

  @FXML
  private void logout() {
    app.logout();
  }
}
