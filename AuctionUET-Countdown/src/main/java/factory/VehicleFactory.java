package factory;

import model.item.Item;
import model.item.Vehicle;

public class VehicleFactory extends ItemFactory {
  private final String sellerId;
  private final String name;
  private final String description;
  private final String brand;
  private final int modelYear;
  private final long mileage;

  /** Khởi tạo Factory với dữ liệu cần thiết để tạo sản phẩm Vehicle. */
  public VehicleFactory(
      String sellerId, String name, String description, String brand, int modelYear, long mileage) {
    this.sellerId = sellerId;
    this.name = name;
    this.description = description;
    this.brand = brand;
    this.modelYear = modelYear;
    this.mileage = mileage;
  }

  @Override
  /** Tạo và trả về đối tượng Item cụ thể do Factory này phụ trách. */
  public Item createItem() {
    return new Vehicle(sellerId, name, description, brand, modelYear, mileage);
  }
}
