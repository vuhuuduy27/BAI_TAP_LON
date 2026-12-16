package client;

import common.Protocol;
import common.Protocol.UserDto;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Side;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.Map;

/** Màn hình chính: thanh tài khoản và các tab theo vai trò. */
public class MainController {

  @FXML
  private Label account;

  @FXML
  private Label avatar;
  @FXML
  private HBox userChip;
  @FXML private Label roleBadge;
  @FXML private VBox balanceBox;
  @FXML private Label balanceCaption;
  @FXML private Label balanceLabel;
  @FXML private VBox availableBox;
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
  private final ContextMenu userMenu = new ContextMenu();

  void init(ClientApp app, ClientModel model) {
    this.app = app;
    this.model = model;
    String role = model.user.get().role();
    wallet.setVisible(role.equals("BIDDER") || role.equals("SELLER"));
    topUpButton.setVisible(role.equals("BIDDER"));
    withdrawButton.setVisible(role.equals("SELLER"));
    amount.setPromptText(role.equals("BIDDER") ? "Số tiền nạp" : "Số tiền rút");

    if (!role.equals("SELLER")) {
      tabs.getTabs().remove(productsTab);
    }
    if (!role.equals("ADMIN")) {
      tabs.getTabs().remove(adminTab);
    }

    userMenu.getStyleClass().add("user-menu");
    // Dựng lại menu mỗi lần bấm, để luôn có đúng tên và vai trò hiện tại
    userChip.setOnMouseClicked(
            e -> {
              UserDto me = model.user.get();
              if (me != null) {
                buildUserMenu(me);
                userMenu.show(userChip, Side.BOTTOM, 0, 6);
              }
            });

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

    avatar.setText(firstLetter(user.fullName()));
    account.setText(user.fullName());
    roleBadge.setText(role);
    balanceBox.setVisible(bidder || seller);
    availableBox.setVisible(bidder);
    balanceCaption.setText(seller ? "Doanh thu" : "Số dư");
    balanceLabel.setText(money(user.balance()));
    availableLabel.setText(money(user.availableBalance()));

    buildUserMenu(user);
  }

  // Menu thả xuống khi bấm vào tên: thông tin người dùng và nút đăng xuất
  private void buildUserMenu(UserDto user) {

    Label name = new Label(user.fullName());
    name.getStyleClass().add("menu-name");

    Label role = new Label(roleText(user.role()));
    role.getStyleClass().add("menu-role");

    VBox header = new VBox(2, name, role);
    header.setPadding(new Insets(10, 14, 10, 14));
    CustomMenuItem info = new CustomMenuItem(header, false);

    Button logoutBtn = new Button("Đăng xuất");
    logoutBtn.getStyleClass().add("menu-logout");
    logoutBtn.setPrefWidth(180);
    logoutBtn.setOnAction(
            e -> {
              userMenu.hide();
              logout();
            });

    CustomMenuItem logoutItem = new CustomMenuItem(logoutBtn, false);
    userMenu.getItems().setAll(info, new SeparatorMenuItem(), logoutItem);
  }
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

  // Hàm định dạng số tiền
  private static String money(long value) {
    return String.format(Locale.US, "%,d", value).replace(',', '.') + " đ";
  }

  private static String firstLetter(String name) {
    if (name == null || name.isBlank()) {
      return "?";
    }
    return name.substring(0, 1).toUpperCase();
  }

  private static String roleText(String role) {
    if (role.equals("SELLER")) {
      return "Người bán (SELLER)";
    }
    if (role.equals("ADMIN")) {
      return "Quản trị viên (ADMIN)";
    }
    return "Người đấu giá (BIDDER)";
  }

  private void showAlert(Alert.AlertType type, String message) {
    Alert alert = new Alert(type, message);
    alert.setHeaderText(null);
    alert.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
    alert.showAndWait();
  }
}
