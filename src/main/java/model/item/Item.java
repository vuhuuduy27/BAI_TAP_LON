package model.item;

import java.time.LocalDateTime;
import java.util.UUID;

public abstract class Item implements java.io.Serializable {
  private static final long serialVersionUID = 1L;

  private final String id;
  private final String sellerId;

  private String name;
  private String description;

  private final LocalDateTime createdAt;

  private final Object infoLock = new byte[0];

  /** Khởi tạo sản phẩm chung, gán người bán, tên, mô tả và thời điểm tạo. */
  public Item(String sellerId, String name, String description) {

    if (sellerId == null
        || sellerId.isBlank()
        || name == null
        || name.isBlank()
        || description == null
        || description.isBlank()) {
      throw new IllegalArgumentException("Thông tin sản phẩm không hợp lệ!");
    }

    this.id = UUID.randomUUID().toString();
    this.sellerId = sellerId;
    this.name = name;
    this.description = description;
    this.createdAt = LocalDateTime.now();
  }

  /** Trả về mã định danh duy nhất của đối tượng. */
  public String getId() {
    return id;
  }

  /** Trả về ID Seller sở hữu sản phẩm. */
  public String getSellerId() {
    return sellerId;
  }

  /** Trả về tên sản phẩm hoặc tên người dùng. */
  public String getName() {
    synchronized (infoLock) {
      return name;
    }
  }

  /** Cập nhật tên sản phẩm sau khi kiểm tra dữ liệu đầu vào. */
  public void setName(String name) {
    if (name == null || name.isBlank()) {
      throw new IllegalArgumentException("Tên sản phẩm không được để trống!");
    }

    synchronized (infoLock) {
      this.name = name;
    }
  }

  /** Trả về mô tả khái quát của người dùng. */
  public String getDescription() {
    synchronized (infoLock) {
      return description;
    }
  }

  /** Cập nhật mô tả sản phẩm sau khi kiểm tra dữ liệu đầu vào. */
  public void setDescription(String description) {
    if (description == null || description.isBlank()) {
      throw new IllegalArgumentException("Mô tả sản phẩm không được để trống!");
    }

    synchronized (infoLock) {
      this.description = description;
    }
  }

  /** Trả về thời điểm đối tượng được tạo. */
  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  /** Tạo chuỗi thông tin mô tả riêng cho loại sản phẩm. */
  public String getInfo() {
    return id + " - " + getName() + " - " + sellerId;
  }
}
