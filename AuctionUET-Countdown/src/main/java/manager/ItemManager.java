package manager;

import java.util.*;
import model.item.Item;

public class ItemManager {

  private final Map<String, Item> itemMap;

  /** Khởi tạo bộ quản lý sản phẩm; constructor private để áp dụng Singleton. */
  private ItemManager() {
    this.itemMap = new HashMap<>();
  }

  private static class Holder {
    private static final ItemManager INSTANCE = new ItemManager();
  }

  /** Trả về thể hiện Singleton dùng chung của lớp. */
  public static ItemManager getInstance() {
    return Holder.INSTANCE;
  }

  // Thêm sản phẩm vào danh sách quản lý
  /** Thêm sản phẩm vào bộ quản lý nếu sản phẩm hợp lệ và chưa trùng ID. */
  public synchronized boolean addItem(Item item) {
    if (item == null) {
      return false;
    }
    return itemMap.putIfAbsent(item.getId(), item) == null;
  }

  // Tìm sản phẩm theo ID
  /** Tìm sản phẩm theo ID; trả về null nếu không tồn tại. */
  public synchronized Item getItemById(String itemId) {
    if (itemId == null || itemId.isBlank()) {
      return null;
    }
    return itemMap.get(itemId);
  }

  // Lấy tất cả sản phẩm
  /** Lấy danh sách toàn bộ sản phẩm. */
  public synchronized List<Item> getAllItems() {
    return List.copyOf(itemMap.values());
  }

  // Lấy sản phẩm theo seller
  /** Lấy danh sách sản phẩm do Seller sở hữu. */
  public synchronized List<Item> getItemsBySeller(String sellerId) {
    if (sellerId == null || sellerId.isBlank()) {
      return List.of();
    }
    List<Item> result = new ArrayList<>();
    for (Item item : itemMap.values()) {
      if (item.getSellerId().equals(sellerId)) {
        result.add(item);
      }
    }
    return List.copyOf(result);
  }

  // Xóa sản phẩm theo ID
  /** Xóa sản phẩm khỏi bộ quản lý theo ID nếu tìm thấy. */
  public synchronized boolean removeItemById(String itemId) {
    if (itemId == null || itemId.isBlank()) {
      return false;
    }
    return itemMap.remove(itemId) != null;
  }

  /** Nạp lại dữ liệu đã lưu (chỉ DAO gọi khi server khởi động hoặc test). */
  public synchronized void restore(java.util.Collection<Item> values) {
    itemMap.clear();
    values.forEach(value -> itemMap.put(value.getId(), value));
  }
}
