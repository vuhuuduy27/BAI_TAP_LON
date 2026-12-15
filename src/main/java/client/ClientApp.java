package client;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Map;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/** Ứng dụng JavaFX. Tham số tùy chọn: địa chỉ server, cổng. */
public class ClientApp extends Application {
  private Stage stage;
  private ClientModel model;

  @Override
  public void start(Stage primaryStage) {

    stage = primaryStage;
    stage.setTitle("AuctionUET");
    var iconStream = getClass().getResourceAsStream("/images/UET.png");
    if (iconStream != null) {
      stage.getIcons().add(new Image(iconStream));
    }

    List<String> args = getParameters().getRaw();
    String host = args.isEmpty() ? "localhost" : args.get(0);
    int port = args.size() > 1 ? Integer.parseInt(args.get(1)) : common.Protocol.PORT;
    try {
      model = new ClientModel(new ServerConnection(host, port));
    } catch (IOException e) {
      new javafx.scene.control.Alert(
              javafx.scene.control.Alert.AlertType.ERROR,
              "Không kết nối được server " + host + ":" + port)
          .showAndWait();
      Platform.exit();
      return;
    }
    model.connection.setListeners(
        () -> Platform.runLater(model::refresh),
        () ->
            Platform.runLater(
                () -> ClientModel.showError("Mất kết nối tới server. Hãy mở lại ứng dụng.")));
    showLogin();
    stage.show();
  }

  void showLogin() {
    model.user.set(null);
    LoginController controller = load("login.fxml", 420, 420);
    controller.init(this, model);
  }

  void showMain() {
    MainController controller = load("main.fxml", 1100, 650);
    controller.init(this, model);
    model.refresh();
  }

  void logout() {
    model.request("logout", Map.of(), data -> showLogin());
  }

  private <T> T load(String view, double width, double height) {
    try {
      FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/" + view));
      Parent root = loader.load();
      stage.setScene(new Scene(root, width, height));
      return loader.getController();
    } catch (IOException e) {
      throw new UncheckedIOException("Không nạp được " + view, e);
    }
  }

  @Override
  public void stop() throws IOException {
    if (model != null) {
      model.connection.close();
    }
  }
}
