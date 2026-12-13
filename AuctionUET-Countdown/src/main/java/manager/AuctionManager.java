package manager;

import java.util.*;
import model.Auction;
import model.AuctionStatus;
import model.item.Item;

public class AuctionManager {

  private final Map<String, Auction> auctionMap;

  /** Khởi tạo bộ quản lý phiên đấu giá; constructor private để áp dụng Singleton. */
  private AuctionManager() {
    this.auctionMap = new HashMap<>();
  }

  private static class Holder {
    private static final AuctionManager INSTANCE = new AuctionManager();
  }

  /** Trả về thể hiện Singleton dùng chung của lớp. */
  public static AuctionManager getInstance() {
    return Holder.INSTANCE;
  }

  // Thêm phiên đấu giá vào danh sách quản lý
  /** Thêm một phiên đấu giá vào bộ quản lý nếu dữ liệu hợp lệ và ID chưa tồn tại. */
  public synchronized boolean addAuction(Auction auction) {
    if (auction == null) return false;
    for (Auction existing : auctionMap.values()) {
      if (existing.getItem().getId().equals(auction.getItem().getId())) {
        AuctionStatus status = existing.getStatus();
        if (status == AuctionStatus.OPEN
            || status == AuctionStatus.RUNNING
            || (status == AuctionStatus.FINISHED && !existing.isSettled())) {
          return false;
        }
      }
    }
    return auctionMap.putIfAbsent(auction.getId(), auction) == null;
  }

  // Tìm phiên theo id
  /** Tìm phiên đấu giá theo mã định danh; trả về null nếu không tìm thấy. */
  public synchronized Auction getAuctionById(String auctionId) {
    if (auctionId == null || auctionId.isBlank()) {
      return null;
    }
    return auctionMap.get(auctionId);
  }

  // Tìm phiên theo sản phẩm
  /** Tìm phiên đấu giá gắn với sản phẩm được truyền vào. */
  public synchronized Auction getAuctionByItem(Item item) {
    if (item == null) {
      return null;
    }
    for (Auction auction : auctionMap.values()) {
      if (auction.getItem().getId().equals(item.getId())) {
        return auction;
      }
    }
    return null;
  }

  // In danh sách tất cả các phiên đấu giá
  /** Lấy toàn bộ phiên đấu giá. */
  public synchronized List<Auction> getAllAuctions() {
    return List.copyOf(auctionMap.values());
  }

  // In danh sách phiên theo trạng thái
  /** Lấy các phiên đấu giá theo trạng thái. */
  public synchronized List<Auction> getAuctionsByStatus(AuctionStatus status) {
    if (status == null) {
      return List.of();
    }
    List<Auction> result = new ArrayList<>();
    for (Auction auction : auctionMap.values()) {
      if (auction.getStatus() == status) {
        result.add(auction);
      }
    }
    return List.copyOf(result);
  }

  /** Nạp lại dữ liệu đã lưu (chỉ DAO gọi khi server khởi động hoặc test). */
  public synchronized void restore(java.util.Collection<Auction> values) {
    auctionMap.clear();
    values.forEach(value -> auctionMap.put(value.getId(), value));
  }
}
