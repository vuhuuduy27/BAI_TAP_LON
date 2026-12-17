package service;

import exception.AuctionException;
import exception.InvalidBidException;
import java.time.LocalDateTime;
import java.util.List;
import manager.AuctionManager;
import manager.ItemManager;
import model.Auction;
import model.AuctionStatus;
import model.Bid;
import model.item.Item;
import model.user.Admin;
import model.user.Bidder;
import model.user.Seller;
import model.user.User;

public class AuctionService {
  private final AuctionManager auctionManager = AuctionManager.getInstance();
  private final ItemManager itemManager = ItemManager.getInstance();

  /** Khởi tạo dịch vụ nghiệp vụ đấu giá; constructor private để áp dụng Singleton. */
  private AuctionService() {}

  private static class Holder {
    private static final AuctionService INSTANCE = new AuctionService();
  }

  /** Trả về thể hiện Singleton dùng chung của lớp. */
  public static AuctionService getInstance() {
    return Holder.INSTANCE;
  }

  /** Tạo phiên cho sản phẩm thuộc Seller; kiểm tra quyền sở hữu và phiên chưa quyết toán. */
  public synchronized boolean createAuction(
      Seller seller,
      String itemId,
      long startingPrice,
      long requiredDeposit,
      LocalDateTime startTime,
      LocalDateTime endTime) {
    if (seller == null || !seller.isActive() || itemId == null || itemId.isBlank()) return false;
    Item item = itemManager.getItemById(itemId);
    if (item == null || !item.getSellerId().equals(seller.getId()) || hasUnfinishedAuction(itemId))
      return false;
    try {
      return auctionManager.addAuction(
          new Auction(item, startingPrice, requiredDeposit, startTime, endTime));
    } catch (IllegalArgumentException ex) {
      return false;
    }
  }

  /** Giữ tiền đặt cọc, thêm Bidder vào phiên và đăng ký Observer. */
  public synchronized boolean joinAuction(Bidder bidder, String auctionId) {
    if (bidder == null || !bidder.isActive() || auctionId == null || auctionId.isBlank())
      return false;
    Auction auction = auctionManager.getAuctionById(auctionId);
    if (auction == null || auction.getItem().getSellerId().equals(bidder.getId())) return false;
    if (!bidder.placeDeposit(auctionId, auction.getRequiredDeposit())) return false;
    if (!auction.addParticipant(bidder)) {
      bidder.refundDeposit(auctionId);
      return false;
    }
    auction.addObserver(bidder);
    return true;
  }

  /** Cho Bidder rời phiên và hoàn tiền đặt cọc nếu quy tắc phiên cho phép. */
  public synchronized boolean leaveAuction(Bidder bidder, String auctionId) {
    if (bidder == null || auctionId == null || auctionId.isBlank()) return false;
    Auction auction = auctionManager.getAuctionById(auctionId);
    if (auction == null || bidder.getDepositByAuction(auctionId) <= 0) return false;
    if (!auction.removeParticipant(bidder.getId())) return false;
    auction.removeObserver(bidder);
    return bidder.refundDeposit(auctionId);
  }

  /** Gửi một lượt đặt giá vào phiên sau khi xác nhận người dùng đã tham gia và có tiền cọc. */
  /** Đặt giá; mọi lỗi nghiệp vụ được báo bằng AuctionException. */
  public void placeBid(Bidder bidder, String auctionId, long amount) {
    if (bidder == null || !bidder.isActive()) {
      throw new AuctionException("Tài khoản không được phép đặt giá");
    }
    Auction auction = getAuction(auctionId);
    if (auction == null) {
      throw new AuctionException("Không tìm thấy phiên đấu giá");
    }
    if (amount <= 0) {
      throw new InvalidBidException("Giá đặt phải lớn hơn 0");
    }
    auction.addBid(new Bid(auctionId, bidder.getId(), amount));
  }


  /**
   * Hủy phiên đấu giá theo quyền của người yêu cầu.
   *
   * Admin:
   * - Được hủy phiên OPEN.
   * - Được hủy phiên RUNNING.
   *
   * Seller:
   * - Chỉ được hủy phiên thuộc sở hữu của mình.
   * - Chỉ được hủy phiên OPEN.
   *
   * Sau khi hủy, hoàn lại tiền đặt cọc cho tất cả Bidder.
   */
  public synchronized boolean cancelAuction(User requester, String auctionId) {
    // 1. Kiểm tra người yêu cầu hợp lệ.
    if (requester == null || !requester.isActive()
            || auctionId == null || auctionId.isBlank()) {
      return false;
    }
    // 2. Tìm phiên đấu giá.
    Auction auction = getAuction(auctionId);
    if (auction == null) {
      return false;
    }
    // 3. Xác định trạng thái hiện tại của phiên.
    AuctionStatus status = auction.getStatus();
    // 4. Kiểm tra quyền hủy.
    if (requester instanceof Admin) {
      // Admin được hủy OPEN và RUNNING.
      if (status != AuctionStatus.OPEN
              && status != AuctionStatus.RUNNING) {
        return false;
      }
    } else if (requester instanceof Seller seller) {
      // Seller chỉ được hủy phiên của chính mình.
      String sellerId = auction.getItem().getSellerId();
      if (!sellerId.equals(seller.getId())) {
        return false;
      }
      // Seller chỉ được hủy phiên chưa bắt đầu.
      if (status != AuctionStatus.OPEN) {
        return false;
      }
    } else {
      // Bidder và các loại User khác không được hủy.
      return false;
    }
    // 5. Chuyển trạng thái phiên sang CANCELED.
    if (!auction.cancel()) {
      return false;
    }
    // 6. Hoàn lại tiền đặt cọc cho tất cả người tham gia.
    for (Bidder bidder : auction.getParticipants()) {
      bidder.refundDeposit(auctionId);
    }
    return true;
  }

  /** Cho Seller sở hữu phiên yêu cầu bắt đầu phiên đấu giá. */
  public boolean startAuction(Seller seller, String auctionId) {
    if (seller == null || !seller.isActive() || auctionId == null || auctionId.isBlank())
      return false;
    Auction auction = auctionManager.getAuctionById(auctionId);
    return auction != null
        && auction.getItem().getSellerId().equals(seller.getId())
        && auction.start();
  }

  // Có thể được gọi bởi scheduler hoặc server khi đến hạn kết thúc.
  /** Yêu cầu làm mới/kết thúc phiên theo thời gian; có thể được Scheduler gọi. */
  public boolean finishAuction(String auctionId) {
    if (auctionId == null || auctionId.isBlank()) return false;
    Auction auction = auctionManager.getAuctionById(auctionId);
    return auction != null && auction.finish();
  }

  /** Lấy một phiên đấu giá theo ID. */
  public Auction getAuction(String auctionId) {
    return auctionId == null || auctionId.isBlank()
        ? null
        : auctionManager.getAuctionById(auctionId);
  }

  /** Lấy toàn bộ phiên đấu giá. */
  public List<Auction> getAllAuctions() {
    return auctionManager.getAllAuctions();
  }

  public List<Auction> getAuctionsByStatus(AuctionStatus status) {
    return status == null ? List.of() : auctionManager.getAuctionsByStatus(status);
  }

  /** Lấy lịch sử Bid của phiên mà Bidder đang tham gia. */
  public List<Bid> getBidHistory(Bidder bidder, String auctionId) {
    if (bidder == null || !bidder.isActive() || auctionId == null || auctionId.isBlank())
      return List.of();
    Auction auction = auctionManager.getAuctionById(auctionId);
    return auction == null || !auction.isParticipant(bidder.getId())
        ? List.of()
        : auction.getBids();
  }

  /** Kiểm tra sản phẩm đã có phiên đang mở/chạy hoặc đã kết thúc nhưng chưa quyết toán chưa. */
  private boolean hasUnfinishedAuction(String itemId) {
    for (Auction auction : auctionManager.getAllAuctions()) {
      if (auction.getItem().getId().equals(itemId)
          && (auction.getStatus() == AuctionStatus.OPEN
              || auction.getStatus() == AuctionStatus.RUNNING
              || auction.getStatus() == AuctionStatus.PAID // đã bán thì không đấu giá lại
              || (auction.getStatus() == AuctionStatus.FINISHED && !auction.isSettled())))
        return true;
    }
    return false;
  }
}
