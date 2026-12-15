package model.user;

import java.util.HashMap;
import java.util.Map;
import model.Auction;
import model.AuctionObserver;
import model.Bid;
import model.UserRole;

public class Bidder extends User implements AuctionObserver {
  private static final long serialVersionUID = 1L;

  private long balance;
  private final Map<String, Long> depositByAuction = new HashMap<>();
  private final Object fundsLock = new byte[0];
  private volatile Bid lastObservedBid;

  /** Khởi tạo tài khoản người tham gia đấu giá. */
  public Bidder(String username, String rawPassword, String email, String fullName) {
    super(username, rawPassword, email, fullName);
  }

  /** Tính tổng số tiền đang bị giữ làm tiền đặt cọc ở các phiên. */
  private long totalReserved() {
    long total = 0;
    for (long value : depositByAuction.values()) total = Math.addExact(total, value);
    return total;
  }

  /** Trả về số dư tài khoản. */
  public long getBalance() {
    synchronized (fundsLock) {
      return balance;
    }
  }

  public long getTotalDeposit() {
    synchronized (fundsLock) {
      return totalReserved();
    }
  }

  /** Tính số dư còn có thể sử dụng sau khi trừ các khoản đang giữ. */
  public long getAvailableBalance() {
    synchronized (fundsLock) {
      return balance - totalReserved();
    }
  }

  public long getDepositByAuction(String auctionId) {
    if (auctionId == null || auctionId.isBlank()) return 0;
    synchronized (fundsLock) {
      return depositByAuction.getOrDefault(auctionId, 0L);
    }
  }

  /** Nạp tiền vào số dư Bidder nếu số tiền hợp lệ. */
  public boolean deposit(long amount) {
    if (amount <= 0) return false;
    synchronized (fundsLock) {
      if (amount > Long.MAX_VALUE - balance) return false;
      balance += amount;
      return true;
    }
  }

  /** Rút tiền khỏi số dư khả dụng nếu đủ tiền. */
  public boolean withdraw(long amount) {
    if (amount <= 0) return false;
    synchronized (fundsLock) {
      if (amount > balance - totalReserved()) return false;
      balance -= amount;
      return true;
    }
  }

  /** Giữ một khoản tiền đặt cọc cho phiên đấu giá nếu đủ số dư khả dụng. */
  public boolean placeDeposit(String auctionId, long amount) {
    if (auctionId == null || auctionId.isBlank() || amount <= 0) return false;
    synchronized (fundsLock) {
      if (depositByAuction.containsKey(auctionId) || amount > balance - totalReserved())
        return false;
      depositByAuction.put(auctionId, amount);
      return true;
    }
  }

  /** Hoàn lại khoản đặt cọc đang giữ của phiên cho Bidder. */
  public boolean refundDeposit(String auctionId) {
    if (auctionId == null || auctionId.isBlank()) return false;
    synchronized (fundsLock) {
      return depositByAuction.remove(auctionId) != null;
    }
  }

  /** Tịch thu khoản đặt cọc của phiên theo quy tắc nghiệp vụ. */
  public boolean forfeitDeposit(String auctionId) {
    if (auctionId == null || auctionId.isBlank()) return false;
    synchronized (fundsLock) {
      Long amount = depositByAuction.get(auctionId);
      if (amount == null || amount > balance) return false;
      depositByAuction.remove(auctionId);
      balance -= amount;
      return true;
    }
  }

  // Tiền cọc chỉ được giải phóng sau khi đã trừ giá thắng.
  /** Thanh toán giá thắng và giải phóng khoản đặt cọc của phiên. */
  public boolean completePayment(String auctionId, long winningPrice) {
    if (auctionId == null || auctionId.isBlank() || winningPrice <= 0) return false;
    synchronized (fundsLock) {
      Long ownDeposit = depositByAuction.get(auctionId);
      if (ownDeposit == null) return false;
      long reservedForOtherAuctions = totalReserved() - ownDeposit;
      if (winningPrice > balance - reservedForOtherAuctions) return false;
      balance -= winningPrice;
      depositByAuction.remove(auctionId);
      return true;
    }
  }

  @Override
  /** Callback Observer: ghi nhận lượt đặt giá mới được phiên đấu giá phát thông báo. */
  public void onNewBid(Auction auction, Bid bid) {
    if (auction != null && bid != null) lastObservedBid = bid;
  }

  /** Trả về lượt đặt giá mới nhất mà Observer này đã nhận. */
  public Bid getLastObservedBid() {
    return lastObservedBid;
  }

  @Override
  /** Trả về vai trò cụ thể của loại User này. */
  public UserRole getRole() {
    return UserRole.BIDDER;
  }
}
