package server;

import common.Protocol;
import common.Protocol.Message;
import common.Protocol.Request;
import exception.AuctionException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/** Phục vụ một client: một luồng đọc yêu cầu, một luồng ghi từ hàng đợi. */
class ClientHandler implements Runnable {
  private final Socket socket;
  private final ServerApp server;
  // Hàng đợi giúp client mạng chậm không làm nghẽn những client khác.
  private final BlockingQueue<String> outbox = new LinkedBlockingQueue<>();
  private final AuctionController.Session session = new AuctionController.Session();

  ClientHandler(Socket socket, ServerApp server) {
    this.socket = socket;
    this.server = server;
  }

  void send(Message message) {
    outbox.add(Protocol.GSON.toJson(message));
  }

  boolean isLoggedIn() {
    return session.getUser() != null;
  }

  @Override
  public void run() {
    Thread writer = Thread.ofVirtual().start(this::writeLoop);
    try (socket;
        BufferedReader in =
            new BufferedReader(
                new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8))) {
      String line;
      while ((line = in.readLine()) != null) {
        send(process(line));
      }
    } catch (IOException e) {
      System.err.println("Mất kết nối client: " + e.getMessage());
    } finally {
      server.remove(this);
      server.controller().disconnect(session);
      writer.interrupt();
    }
  }

  private Message process(String line) {
    int id = 0;
    try {
      Request request = Protocol.GSON.fromJson(line, Request.class);
      id = request.id();
      Object result = server.controller().handle(session, request.action(), request.params());
      return new Message(id, true, null, null, Protocol.GSON.toJsonTree(result));
    } catch (AuctionException e) {
      return new Message(id, false, e.getMessage(), null, null);
    } catch (RuntimeException e) {
      e.printStackTrace();
      return new Message(id, false, "Dữ liệu không hợp lệ hoặc lỗi server", null, null);
    }
  }

  private void writeLoop() {
    try {
      PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
      while (true) {
        out.println(outbox.take());
      }
    } catch (IOException e) {
      System.err.println("Không gửi được dữ liệu: " + e.getMessage());
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
    }
  }
}
