package vn.edu.uet.Controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import vn.edu.uet.Service.AppService;
import vn.edu.uet.model.User;

import java.io.IOException;

public class HomeController {

    private static final String AUCTION_LIST = "/fxml/AuctionList.fxml";
    private static final String COMING_SOON = "/fxml/ComingSoon.fxml";

    private static final String STYLE_ITEM = "nav-item";
    private static final String STYLE_ITEM_ACTIVE = "nav-item-active";
    @FXML
    private Label avatarLabel;

    @FXML
    private Label labelWelcome;

    @FXML
    private VBox menuBox;

    @FXML
    private StackPane contentPane;

    @FXML
    private Button activeButton;

    @FXML
    public void initialize() {
        // LoginController đã lưu người dùng trong AuthService trước khi mở màn này
        User user = AppService.getAuthService().getCurrentUser();
        if (user != null) {
            String name = user.getUsername();
            avatarLabel.setText(name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase());
            labelWelcome.setText(name + " (" + user.getRole() + ")");
        }

        Button first = createMenuButton("Phiên đấu giá", AUCTION_LIST);
        createMenuButton("Sản phẩm của tôi", COMING_SOON);
        createMenuButton("Lượt đấu của tôi", COMING_SOON);
        createMenuButton("Tài khoản", COMING_SOON);

        selectMenu(first, AUCTION_LIST);
    }

    private Button createMenuButton(String title, String fxmlPath) {
        Button button = new Button(title);
        button.setMaxWidth(Double.MAX_VALUE);
        button.getStyleClass().add(STYLE_ITEM);
        button.setOnAction(e -> selectMenu(button, fxmlPath));
        menuBox.getChildren().add(button);
        return button;
    }

    private void selectMenu(Button button, String fxmlPath) {
        if (activeButton != null) {
            activeButton.getStyleClass().remove(STYLE_ITEM_ACTIVE);
        }
        activeButton = button;
        if (!activeButton.getStyleClass().contains(STYLE_ITEM_ACTIVE)) {
            activeButton.getStyleClass().add(STYLE_ITEM_ACTIVE);
        }
        loadPage(fxmlPath);
    }

    private void loadPage(String fxmlPath) {
        try {
            var resource = getClass().getResource(fxmlPath);
            if (resource == null) {
                System.out.println("Không tìm thấy file FXML: " + fxmlPath);
                return;
            }
            Parent page = FXMLLoader.load(resource);
            contentPane.getChildren().setAll(page);
        } catch (IOException e) {
            System.out.println("Không tải được trang: " + fxmlPath);
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogout() {
        AppService.getAuthService().logout();
        AppService.navigate("/fxml/Login.fxml", contentPane);
    }
}
