package vn.edu.uet.Controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.io.IOException;

public class HomeController {

    @FXML
    private Label userLabel;

    @FXML
    private VBox menuBox;

    @FXML
    private StackPane contentPane;

    @FXML
    private Button activeButton;

    @FXML
    public void initialize() {
        userLabel.setText("Xin chào");

        // Tạo nút menu "Phiên đấu giá" (sau này nhóm có thể thêm các nút khác vào menuBox)
        Button btnAuctions = createMenuButton("Phiên đấu giá", "/fxml/AuctionList.fxml");
        menuBox.getChildren().add(btnAuctions);

        // Tự động mở sẵn trang Danh sách phiên đấu giá khi vừa vào Home
        selectMenu(btnAuctions, "/fxml/AuctionList.fxml");
    }

    private Button createMenuButton(String title, String fxmlPath) {
        Button button = new Button(title);
        button.getStyleClass().add("nav-button");
        button.setMaxWidth(Double.MAX_VALUE);
        button.setOnAction(e -> selectMenu(button, fxmlPath));
        return button;
    }

    private void selectMenu(Button button, String fxmlPath) {
        if (activeButton != null) {
            activeButton.getStyleClass().remove("nav-button-active");
        }
        activeButton = button;
        if (!activeButton.getStyleClass().contains("nav-button-active")) {
            activeButton.getStyleClass().add("nav-button-active");
        }
        loadPage(fxmlPath);
    }

    private void loadPage(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent page = loader.load();
            contentPane.getChildren().setAll(page);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleLogout() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Đăng xuất");
        alert.setHeaderText(null);
        alert.setContentText("Bạn đã bấm Đăng xuất!");
        alert.showAndWait();
    }
}
