package dao;

import exception.DataAccessException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import manager.AuctionManager;
import manager.ItemManager;
import manager.UserManager;
import model.Auction;
import model.item.Item;
import model.user.User;

/** DAO lưu toàn bộ dữ liệu vào một file bằng Java Serialization. Chỉ server dùng lớp này. */
public class DataStore {
  private final Path file;

  public DataStore(Path file) {
    this.file = file;
  }

  // Lưu chung một đối tượng để các tham chiếu (phiên -> sản phẩm, Bidder) không bị nhân bản.
  private record Snapshot(List<User> users, List<Item> items, List<Auction> auctions)
      implements Serializable {}

  /** Ghi ra file tạm rồi đổi tên, tránh hỏng dữ liệu nếu server tắt giữa chừng. */
  public void save() {
    Snapshot snapshot =
        new Snapshot(
            new ArrayList<>(UserManager.getInstance().getAllUsers()),
            new ArrayList<>(ItemManager.getInstance().getAllItems()),
            new ArrayList<>(AuctionManager.getInstance().getAllAuctions()));
    try {
      Path parent = file.toAbsolutePath().getParent();
      Files.createDirectories(parent);
      Path temp = Files.createTempFile(parent, "data", ".tmp");
      try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp))) {
        out.writeObject(snapshot);
      }
      Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
    } catch (IOException e) {
      throw new DataAccessException("Không lưu được dữ liệu", e);
    }
  }

  /** Đọc dữ liệu vào các Manager; bỏ qua nếu chưa có file. */
  public void load() {
    if (!Files.exists(file)) {
      return;
    }
    try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
      Snapshot snapshot = (Snapshot) in.readObject();
      UserManager.getInstance().restore(snapshot.users());
      ItemManager.getInstance().restore(snapshot.items());
      AuctionManager.getInstance().restore(snapshot.auctions());
    } catch (IOException | ClassNotFoundException e) {
      throw new DataAccessException("File dữ liệu bị lỗi: " + file, e);
    }
  }
}
