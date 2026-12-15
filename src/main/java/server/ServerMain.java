package server;

import common.Protocol;
import java.io.IOException;
import java.nio.file.Path;

/** Điểm khởi chạy server. Tham số tùy chọn: cổng, file dữ liệu. */
public final class ServerMain {
  private ServerMain() {}

  public static void main(String[] args) throws IOException {
    int port = args.length > 0 ? Integer.parseInt(args[0]) : Protocol.PORT;
    Path data = Path.of(args.length > 1 ? args[1] : "data/auction.dat");
    ServerApp server = new ServerApp(port, data);
    server.start();
    System.out.println("Server đang chạy ở cổng " + server.port());
  }
}
