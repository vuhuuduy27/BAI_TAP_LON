package client;

import javafx.application.Application;

/** Điểm khởi chạy client (tách khỏi lớp Application để chạy được từ classpath). */
public final class ClientMain {
  private ClientMain() {}

  public static void main(String[] args) {
    Application.launch(ClientApp.class, args);
  }
}
