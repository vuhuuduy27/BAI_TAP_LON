package client;

import com.google.gson.JsonElement;
import common.Protocol;
import common.Protocol.Message;
import common.Protocol.Request;
import exception.DataAccessException;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** Kết nối socket tới server; luồng nền đọc phản hồi và sự kiện nên giao diện không bị đơ. */
public class ServerConnection implements AutoCloseable {
  private final Socket socket;
  private final PrintWriter out;
  private final AtomicInteger nextId = new AtomicInteger(1);
  private final Map<Integer, CompletableFuture<JsonElement>> pending = new ConcurrentHashMap<>();
  private volatile Runnable onChanged = () -> {};
  private volatile Runnable onDisconnected = () -> {};
  private volatile boolean closed;

  public ServerConnection(String host, int port) throws IOException {
    socket = new Socket(host, port);
    out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8);
    BufferedReader in =
        new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
    Thread.ofPlatform().daemon().start(() -> readLoop(in));
  }

  public void setListeners(Runnable changed, Runnable disconnected) {
    onChanged = changed;
    onDisconnected = disconnected;
  }

  /** Gửi yêu cầu; kết quả hoàn thành khi server trả lời. */
  public CompletableFuture<JsonElement> send(String action, Map<String, String> params) {
    int id = nextId.getAndIncrement();
    CompletableFuture<JsonElement> future = new CompletableFuture<>();
    pending.put(id, future);
    synchronized (out) {
      out.println(Protocol.GSON.toJson(new Request(id, action, params)));
      if (out.checkError()) {
        pending.remove(id);
        future.completeExceptionally(new DataAccessException("Mất kết nối tới server"));
      }
    }
    return future;
  }

  private void readLoop(BufferedReader in) {
    try {
      String line;
      while ((line = in.readLine()) != null) {
        Message message = Protocol.GSON.fromJson(line, Message.class);
        if (message.event() != null) {
          onChanged.run();
          continue;
        }
        CompletableFuture<JsonElement> future = pending.remove(message.id());
        if (future == null) {
          continue;
        }
        if (message.ok()) {
          future.complete(message.data());
        } else {
          future.completeExceptionally(new DataAccessException(message.error()));
        }
      }
    } catch (IOException | RuntimeException e) {
      System.err.println("Lỗi đọc từ server: " + e.getMessage());
    }
    pending
        .values()
        .forEach(f -> f.completeExceptionally(new DataAccessException("Mất kết nối tới server")));
    pending.clear();
    if (!closed) {
      onDisconnected.run();
    }
  }

  @Override
  public void close() throws IOException {
    closed = true;
    socket.close();
  }
}
