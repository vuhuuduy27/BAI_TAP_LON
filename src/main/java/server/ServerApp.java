package server;

import common.Protocol.Message;
import dao.DataStore;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import model.AuctionStatus;

/** Server: nhận kết nối, đẩy sự kiện realtime (Observer) và đóng phiên đúng giờ. */
public class ServerApp implements AutoCloseable {
  private final Set<ClientHandler> clients = ConcurrentHashMap.newKeySet();
  private final ScheduledExecutorService timer = Executors.newSingleThreadScheduledExecutor();
  private final ServerSocket serverSocket;
  private final AuctionController controller;

  public ServerApp(int port, Path dataFile) throws IOException {
    DataStore store = new DataStore(dataFile);
    store.load();
    controller = new AuctionController(store, this::broadcast);
    serverSocket = new ServerSocket(port);
  }

  public int port() {
    return serverSocket.getLocalPort();
  }

  AuctionController controller() {
    return controller;
  }

  /** Bắt đầu nhận client trên luồng nền. */
  public void start() {
    Map<String, AuctionStatus> lastSeen = new HashMap<>();
    timer.scheduleAtFixedRate(
        () -> {
          try {
            if (controller.tick(lastSeen)) {
              broadcast();
            }
          } catch (RuntimeException e) {
            e.printStackTrace(); // nếu để ngoại lệ thoát ra, timer sẽ dừng hẳn
          }
        },
        0,
        1,
        TimeUnit.SECONDS);
    new Thread(this::acceptLoop, "accept").start();
  }

  private void acceptLoop() {
    while (!serverSocket.isClosed()) {
      try {
        Socket socket = serverSocket.accept();
        ClientHandler handler = new ClientHandler(socket, this);
        clients.add(handler);
        Thread.ofVirtual().start(handler);
      } catch (IOException e) {
        if (!serverSocket.isClosed()) {
          System.err.println("Lỗi nhận kết nối: " + e.getMessage());
        }
      }
    }
  }

  // Chỉ báo "có thay đổi"; mỗi client tự tải lại nên luôn thấy trạng thái mới nhất, không polling.
  private void broadcast() {
    Message event = new Message(0, true, null, "CHANGED", null);
    clients.stream().filter(ClientHandler::isLoggedIn).forEach(client -> client.send(event));
  }

  void remove(ClientHandler client) {
    clients.remove(client);
  }

  @Override
  public void close() throws IOException {
    timer.shutdownNow();
    serverSocket.close();
  }
}
