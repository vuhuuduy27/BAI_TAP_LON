package model.item;

import java.time.Year;

public class Vehicle extends Item {
  private static final long serialVersionUID = 1L;

  private final String brand;
  private final int modelYear;
  private final long mileage;

  /** Khởi tạo phương tiện cùng thương hiệu, năm sản xuất và số kilomet đã đi. */
  public Vehicle(
      String sellerId, String name, String description, String brand, int modelYear, long mileage) {
    super(sellerId, name, description);
    if (brand == null || brand.isBlank()) {
      throw new IllegalArgumentException("Brand không được để trống");
    }
    if (modelYear <= 0 || modelYear > Year.now().getValue()) {
      throw new IllegalArgumentException("ModelYear không hợp lệ");
    }
    if (mileage < 0) {
      throw new IllegalArgumentException("Mileage không được âm");
    }
    this.brand = brand;
    this.modelYear = modelYear;
    this.mileage = mileage;
  }

  /** Trả về thương hiệu sản phẩm. */
  public String getBrand() {
    return brand;
  }

  /** Trả về năm sản xuất/mẫu xe. */
  public int getModelYear() {
    return modelYear;
  }

  /** Trả về số kilomet đã đi của phương tiện. */
  public long getMileage() {
    return mileage;
  }

  @Override
  /** Tạo chuỗi thông tin mô tả riêng cho loại sản phẩm. */
  public String getInfo() {
    return "Vehicle: " + super.getInfo() + " - " + brand + " - " + modelYear + " - " + mileage;
  }
}
