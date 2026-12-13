package factory;

import model.item.Art;
import model.item.Item;

public class ArtFactory extends ItemFactory {
  private final String sellerId;
  private final String name;
  private final String description;
  private final String artist;
  private final int creationYear;

  /** Khởi tạo Factory với dữ liệu cần thiết để tạo sản phẩm Art. */
  public ArtFactory(
      String sellerId, String name, String description, String artist, int creationYear) {
    this.sellerId = sellerId;
    this.name = name;
    this.description = description;
    this.artist = artist;
    this.creationYear = creationYear;
  }

  @Override
  /** Tạo và trả về đối tượng Item cụ thể do Factory này phụ trách. */
  public Item createItem() {
    return new Art(sellerId, name, description, artist, creationYear);
  }
}
