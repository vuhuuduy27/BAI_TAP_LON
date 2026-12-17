package model;

import exception.AuctionClosedException;
import exception.InvalidBidException;
import java.time.LocalDateTime;
import java.util.*;
import model.item.Item;
import model.user.Bidder;

public class Auction implements java.io.Serializable {
  private static final long serialVersionUID = 1L;

  private final String id = UUID.randomUUID().toString();
  private final Item item;
  private final long startingPrice;
  private long currentPrice;
  private final long requiredDeposit;
  private final LocalDateTime startTime;
  private LocalDateTime endTime;
  private AuctionStatus status = AuctionStatus.OPEN;
  private String leadingBidderId;
  private final Map<String, Bidder> participants = new HashMap<>();
  private final List<Bid> bids = new ArrayList<>();
  // Observer gắn với kết nối đang chạy nên không lưu xuống file.
  private transient List<AuctionObserver> observers = new ArrayList<>();
  private boolean paymentCompleted;
  private boolean settled;

  private long snipeWindowSeconds = 30; // X
  private long extendSeconds = 60; // Y

  /** Khởi tạo phiên đấu giá, kiểm tra dữ liệu đầu vào và thiết lập giá/trạng thái ban đầu. */
  public Auction(
      Item item,
      long startingPrice,
      long requiredDeposit,
      LocalDateTime startTime,
      LocalDateTime endTime) {
    if (item == null
        || startingPrice <= 0
        || requiredDeposit <= 0
        || startTime == null
        || endTime == null
        || !startTime.isBefore(endTime)) {
      throw new IllegalArgumentException("Thông tin phiên đấu giá không hợp lệ");
    }
    this.item = item;
    this.startingPrice = startingPrice;
    this.currentPrice = startingPrice;
    this.requiredDeposit = requiredDeposit;
    this.startTime = startTime;
    this.endTime = endTime;
  }

  /** Trả về mã định danh duy nhất của đối tượng. */
  public String getId() {
    return id;
  }

  public Item getItem() {
    return item;
  }

  /** Trả về giá khởi điểm của phiên. */
  public long getStartingPrice() {
    return startingPrice;
  }

  public synchronized long getCurrentPrice() {
    return currentPrice;
  }

  /** Trả về số tiền đặt cọc bắt buộc để tham gia. */
  public long getRequiredDeposit() {
    return requiredDeposit;
  }

  public LocalDateTime getStartTime() {
    return startTime;
  }

  /** Trả về thời điểm kết thúc đã cấu hình. */
  public LocalDateTime getEndTime() {
    return endTime;
  }

  public synchronized AuctionStatus getStatus() {
    refreshStatus();
    return status;
  }

  /** Trả về ID người đang giữ mức giá cao nhất. */
  public synchronized String getLeadingBidderId() {
    return leadingBidderId;
  }

  public synchronized boolean isPaymentCompleted() {
    return paymentCompleted;
  }

  /** Cho biết phiên đấu giá đã được quyết toán hay chưa. */
  public synchronized boolean isSettled() {
    return settled;
  }

  // Chuyển OPEN -> RUNNING chỉ trong khoảng thời gian đã cấu hình.
  /** Làm mới trạng thái theo thời gian và xác nhận phiên đã đến thời điểm chạy. */
  public synchronized boolean start() {
    refreshStatus();
    return status == AuctionStatus.RUNNING;
  }

  /** Làm mới trạng thái và cho biết phiên vừa chuyển sang FINISHED hay chưa. */
  public synchronized boolean finish() {
    AuctionStatus before = status;
    refreshStatus();
    return before != AuctionStatus.FINISHED && status == AuctionStatus.FINISHED;
  }

  // Lazy time-based transition: every access can refresh the lifecycle.
  /** Tự chuyển OPEN sang RUNNING và RUNNING sang FINISHED khi đến mốc thời gian. */
  public synchronized void refreshStatus() {
    if (status == AuctionStatus.OPEN && !LocalDateTime.now().isBefore(startTime)) {
      status = AuctionStatus.RUNNING;
    }
    if (status == AuctionStatus.RUNNING && !LocalDateTime.now().isBefore(endTime)) {
      status = AuctionStatus.FINISHED;
    }
  }


  /**
   * Hủy phiên đấu giá nếu phiên đang OPEN hoặc RUNNING.
   *
   * Admin có thể hủy phiên ở cả hai trạng thái này.
   * Việc kiểm tra quyền Admin/Seller được thực hiện tại AuctionService.
   */
  public synchronized boolean cancel() {
    // Cập nhật trạng thái theo thời gian thực trước khi kiểm tra.
    refreshStatus();
    // Chỉ cho phép hủy phiên chưa bắt đầu hoặc đang diễn ra.
    if (status != AuctionStatus.OPEN && status != AuctionStatus.RUNNING) {
      return false;
    }
    // Chuyển trạng thái sang đã hủy.
    status = AuctionStatus.CANCELED;
    return true;
  }

  /** Thêm Bidder vào danh sách người tham gia khi phiên còn cho phép tham gia. */
  public synchronized boolean addParticipant(Bidder bidder) {
    refreshStatus();
    if (bidder == null || (status != AuctionStatus.OPEN && status != AuctionStatus.RUNNING)) {
      return false;
    }
    return participants.putIfAbsent(bidder.getId(), bidder) == null;
  }

  /** Loại Bidder khỏi phiên nếu phiên chưa chạy và Bidder chưa từng đặt giá. */
  public synchronized boolean removeParticipant(String bidderId) {
    refreshStatus();
    if (bidderId == null || bidderId.isBlank() || status != AuctionStatus.OPEN && status != AuctionStatus.RUNNING) return false;
    if (bids.stream().anyMatch(b -> b.getBidderId().equals(bidderId))) return false;
    return participants.remove(bidderId) != null;
  }

  /** Kiểm tra một Bidder có đang nằm trong danh sách tham gia hay không. */
  public synchronized boolean isParticipant(String bidderId) {
    return bidderId != null && participants.containsKey(bidderId);
  }

  // Toàn bộ kiểm tra + cập nhật giá nằm trong cùng critical section.
  /** Ghi nhận giá mới một cách nguyên tử rồi thông báo Observer; ném ngoại lệ nếu không hợp lệ. */
  public void addBid(Bid bid) {
    List<AuctionObserver> listeners;
    synchronized (this) {
      refreshStatus();
      if (bid == null || !bid.getAuctionId().equals(id)) {
        throw new InvalidBidException("Lượt đặt giá không thuộc phiên này");
      }
      if (status != AuctionStatus.RUNNING) {
        throw new AuctionClosedException("Phiên không ở trạng thái đang đấu giá: " + status);
      }
      if (!participants.containsKey(bid.getBidderId())) {
        throw new InvalidBidException("Bạn chưa đăng ký tham gia phiên này");
      }
      if (bid.getAmount() <= currentPrice) {
        throw new InvalidBidException("Giá đặt phải cao hơn giá hiện tại: " + currentPrice);
      }
      currentPrice = bid.getAmount();
      leadingBidderId = bid.getBidderId();
      bids.add(bid);
      if (!LocalDateTime.now().isBefore(endTime.minusSeconds(snipeWindowSeconds))) {
        endTime = endTime.plusSeconds(extendSeconds);
      }
      listeners = List.copyOf(observers);
    }
    // Không gọi code bên ngoài khi đang giữ khóa của Auction.
    for (AuctionObserver observer : listeners) {
      try {
        observer.onNewBid(this, bid);
      } catch (RuntimeException ignored) {
        // Một observer lỗi không được làm hỏng lượt đặt giá đã ghi nhận.
      }
    }
  }

  /** Đăng ký Observer để nhận thông báo khi có lượt đặt giá mới. */
  public synchronized void addObserver(AuctionObserver observer) {
    if (observer != null && !observers.contains(observer)) observers.add(observer);
  }

  /** Hủy đăng ký Observer khỏi phiên đấu giá. */
  public synchronized void removeObserver(AuctionObserver observer) {
    observers.remove(observer);
  }

  /** Trả về bản sao chỉ đọc của lịch sử đặt giá. */
  public synchronized List<Bid> getBids() {
    return List.copyOf(bids);
  }

  public synchronized Bid getHighestBid() {
    return bids.isEmpty() ? null : bids.get(bids.size() - 1);
  }

  /** Trả về danh sách người tham gia hiện tại. */
  public synchronized List<Bidder> getParticipants() {
    return List.copyOf(participants.values());
  }

  /** Đánh dấu thanh toán đã hoàn tất và chuyển trạng thái sang PAID. */
  public synchronized void markPaymentCompleted() {
    if (status != AuctionStatus.FINISHED || paymentCompleted) {
      throw new IllegalStateException("Phiên chưa sẵn sàng để ghi nhận thanh toán");
    }
    paymentCompleted = true;
    status = AuctionStatus.PAID;
  }

  /** Đánh dấu phiên đã hoàn tất quyết toán tiền. */
  public synchronized void markSettled() {
    if ((status != AuctionStatus.FINISHED && status != AuctionStatus.PAID) || settled) {
      throw new IllegalStateException("Phiên chưa thể quyết toán");
    }
    settled = true;
    if (!paymentCompleted) {
      status = AuctionStatus.CANCELED;
    }
  }

  /** Khôi phục danh sách Observer (không được lưu) sau khi đọc từ file. */
  private void readObject(java.io.ObjectInputStream in)
      throws java.io.IOException, ClassNotFoundException {
    in.defaultReadObject();
    observers = new ArrayList<>();
  }

  /** Cấu hình vùng X giây cuối và số giây Y được gia hạn. */
  public synchronized void configureAntiSniping(long windowSeconds, long extendBySeconds) {
    snipeWindowSeconds = windowSeconds;
    extendSeconds = extendBySeconds;
  }
}
