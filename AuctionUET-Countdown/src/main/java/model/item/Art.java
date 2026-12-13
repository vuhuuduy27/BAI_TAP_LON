package model.item;

import java.time.Year;

public class Art extends Item {
  private static final long serialVersionUID = 1L;

  private final String artist;
  private final int creationYear;

  /** Khởi tạo sản phẩm nghệ thuật cùng thông tin nghệ sĩ và năm sáng tác. */
  public Art(String sellerId, String name, String description, String artist, int creationYear) {
    super(sellerId, name, description);

    if (artist == null || artist.isBlank()) {
      throw new IllegalArgumentException("Tên tác giả không được để trống");
    }
    if (creationYear <= 0 || creationYear > Year.now().getValue()) {
      throw new IllegalArgumentException("Năm sáng tác không hợp lệ");
    }
    this.artist = artist;
    this.creationYear = creationYear;
  }

  /** Trả về tên nghệ sĩ của tác phẩm. */
  public String getArtist() {
    return artist;
  }

  /** Trả về năm sáng tác/tạo ra tác phẩm. */
  public int getCreationYear() {
    return creationYear;
  }

  @Override
  /** Tạo chuỗi thông tin mô tả riêng cho loại sản phẩm. */
  public String getInfo() {
    return "Art: " + super.getInfo() + " - " + artist + " - " + creationYear;
  }
}
