package model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Bid implements java.io.Serializable {
  private static final long serialVersionUID = 1L;

  private final String id;
  private final String auctionId;
  private final String bidderId;
  private final long amount;
  private final LocalDateTime createdAt;

  /** Tạo một lượt đặt giá mới, gán mã phiên, người đặt, số tiền và thời điểm tạo. */
  public Bid(String auctionId, String bidderId, long amount) {
    if (auctionId == null || auctionId.isBlank()) {
      throw new IllegalArgumentException("ID phiên đấu giá không được bỏ trống");
    }
    if (bidderId == null || bidderId.isBlank()) {
      throw new IllegalArgumentException("ID người tham gia đấu giá không được để trống");
    }
    if (amount <= 0) {
      throw new IllegalArgumentException("Số tiền trả giá phải lớn hơn 0");
    }
    this.id = UUID.randomUUID().toString();
    this.auctionId = auctionId;
    this.bidderId = bidderId;
    this.amount = amount;
    this.createdAt = LocalDateTime.now();
  }

  /** Trả về mã định danh duy nhất của đối tượng. */
  public String getId() {
    return id;
  }

  public String getAuctionId() {
    return auctionId;
  }

  public String getBidderId() {
    return bidderId;
  }

  public long getAmount() {
    return amount;
  }

  /** Trả về thời điểm đối tượng được tạo. */
  public LocalDateTime getCreatedAt() {
    return createdAt;
  }
}
