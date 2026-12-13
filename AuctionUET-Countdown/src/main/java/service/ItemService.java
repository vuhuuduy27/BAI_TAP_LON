package service;

import factory.ArtFactory;
import factory.ElectronicsFactory;
import factory.VehicleFactory;
import java.util.List;
import manager.AuctionManager;
import manager.ItemManager;
import model.*;
import model.item.Art;
import model.item.Electronics;
import model.item.Item;
import model.item.Vehicle;
import model.user.Seller;

public class ItemService {

  private static class Holder {
    private static final ItemService INSTANCE = new ItemService();
  }

  private final ItemManager itemManager;
  private final AuctionManager auctionManager;

  /** Khởi tạo dịch vụ quản lý sản phẩm; constructor private để áp dụng Singleton. */
  private ItemService() {
    itemManager = ItemManager.getInstance();
    auctionManager = AuctionManager.getInstance();
  }

  /** Trả về thể hiện Singleton dùng chung của lớp. */
  public static ItemService getInstance() {
    return Holder.INSTANCE;
  }

  // ==================== CREATE ====================

  // Tạo sản phẩm điện tử
  /** Tạo sản phẩm Electronics bằng Factory và lưu vào ItemManager. */
  public boolean createElectronics(
      Seller seller, String name, String description, String brand, int warranty) {

    if (seller == null || !seller.isActive()) {
      return false;
    }

    try {
      Electronics item =
          (Electronics)
              new ElectronicsFactory(seller.getId(), name, description, brand, warranty)
                  .createItem();

      return itemManager.addItem(item);

    } catch (IllegalArgumentException e) {
      return false;
    }
  }

  // Tạo tác phẩm nghệ thuật
  /** Tạo sản phẩm Art bằng Factory và lưu vào ItemManager. */
  public boolean createArt(
      Seller seller, String name, String description, String artist, int creationYear) {

    if (seller == null || !seller.isActive()) {
      return false;
    }

    try {
      Art item =
          (Art)
              new ArtFactory(seller.getId(), name, description, artist, creationYear).createItem();

      return itemManager.addItem(item);

    } catch (IllegalArgumentException e) {
      return false;
    }
  }

  // Tạo phương tiện
  /** Tạo sản phẩm Vehicle bằng Factory và lưu vào ItemManager. */
  public boolean createVehicle(
      Seller seller, String name, String description, String brand, int modelYear, long mileage) {

    if (seller == null || !seller.isActive()) {
      return false;
    }

    try {
      Vehicle item =
          (Vehicle)
              new VehicleFactory(seller.getId(), name, description, brand, modelYear, mileage)
                  .createItem();

      return itemManager.addItem(item);

    } catch (IllegalArgumentException e) {
      return false;
    }
  }

  // ==================== UPDATE ====================

  // Cập nhật thông tin chung của sản phẩm
  /**
   * Cập nhật thông tin sản phẩm sau khi xác minh Seller sở hữu và sản phẩm chưa bị khóa bởi phiên
   * hoạt động.
   */
  public boolean updateItem(Seller seller, String itemId, String newName, String newDescription) {

    if (seller == null || !seller.isActive() || itemId == null || itemId.isBlank()) {
      return false;
    }

    Item item = itemManager.getItemById(itemId);

    if (item == null) {
      return false;
    }

    // Kiểm tra quyền sở hữu
    if (!item.getSellerId().equals(seller.getId())) {
      return false;
    }

    // Không cho sửa sản phẩm đang được đấu giá
    if (isItemInActiveAuction(itemId)) {
      return false;
    }

    if (newName == null
        || newName.isBlank()
        || newDescription == null
        || newDescription.isBlank()) {
      return false;
    }

    item.setName(newName);
    item.setDescription(newDescription);
    return true;
  }

  // ==================== DELETE ====================

  // Xóa sản phẩm
  /** Xóa sản phẩm khi Seller sở hữu và sản phẩm không nằm trong phiên đấu giá đang hoạt động. */
  public boolean deleteItem(Seller seller, String itemId) {

    if (seller == null || !seller.isActive() || itemId == null || itemId.isBlank()) {
      return false;
    }

    Item item = itemManager.getItemById(itemId);

    if (item == null) {
      return false;
    }

    // Kiểm tra quyền sở hữu
    if (!item.getSellerId().equals(seller.getId())) {
      return false;
    }

    // Không cho xóa sản phẩm đang được đấu giá
    if (isItemInActiveAuction(itemId)) {
      return false;
    }

    return itemManager.removeItemById(itemId);
  }

  // ==================== GET ====================

  // Lấy sản phẩm theo ID
  /** Tìm sản phẩm theo ID. */
  public Item getItem(String itemId) {

    if (itemId == null || itemId.isBlank()) {
      return null;
    }

    return itemManager.getItemById(itemId);
  }

  // Lấy tất cả sản phẩm
  /** Lấy danh sách toàn bộ sản phẩm. */
  public List<Item> getAllItems() {
    return itemManager.getAllItems();
  }

  // Lấy sản phẩm của Seller
  /** Lấy danh sách sản phẩm do Seller sở hữu. */
  public List<Item> getItemsBySeller(Seller seller) {

    if (seller == null) {
      return List.of();
    }

    return itemManager.getItemsBySeller(seller.getId());
  }

  // ==================== PRIVATE METHODS ====================

  // Kiểm tra sản phẩm có thuộc phiên đấu giá đang hoạt động không
  /** Kiểm tra sản phẩm có thuộc phiên OPEN/RUNNING hoặc phiên chưa quyết toán hay không. */
  private boolean isItemInActiveAuction(String itemId) {

    for (Auction auction : auctionManager.getAllAuctions()) {

      if (!auction.getItem().getId().equals(itemId)) {
        continue;
      }

      AuctionStatus status = auction.getStatus();

      if (status == AuctionStatus.OPEN || status == AuctionStatus.RUNNING) {
        return true;
      }
    }

    return false;
  }
}
