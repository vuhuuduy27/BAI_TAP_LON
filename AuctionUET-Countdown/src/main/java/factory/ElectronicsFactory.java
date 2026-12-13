package factory;

import model.item.Electronics;
import model.item.Item;

public class ElectronicsFactory extends ItemFactory {
  private final String sellerId;
  private final String name;
  private final String description;
  private final String brand;
  private final int warranty;

  /** Khởi tạo Factory với dữ liệu cần thiết để tạo sản phẩm Electronics. */
  public ElectronicsFactory(
      String sellerId, String name, String description, String brand, int warranty) {
    this.sellerId = sellerId;
    this.name = name;
    this.description = description;
    this.brand = brand;
    this.warranty = warranty;
  }

  @Override
  /** Tạo và trả về đối tượng Item cụ thể do Factory này phụ trách. */
  public Item createItem() {
    return new Electronics(sellerId, name, description, brand, warranty);
  }
}
