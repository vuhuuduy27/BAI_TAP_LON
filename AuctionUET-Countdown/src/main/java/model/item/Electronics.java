package model.item;

public class Electronics extends Item {
  private static final long serialVersionUID = 1L;

  private final String brand;
  private final int warranty;

  /** Khởi tạo sản phẩm điện tử cùng thương hiệu và thời hạn bảo hành. */
  public Electronics(String sellerId, String name, String description, String brand, int warranty) {
    super(sellerId, name, description);

    if (brand == null || brand.isBlank()) {
      throw new IllegalArgumentException("Brand không được để trống");
    }
    if (warranty <= 0) {
      throw new IllegalArgumentException("Warranty phải lớn hơn 0");
    }
    this.brand = brand;
    this.warranty = warranty;
  }

  /** Trả về thời hạn bảo hành của thiết bị. */
  public int getWarranty() {
    return warranty;
  }

  /** Trả về thương hiệu sản phẩm. */
  public String getBrand() {
    return brand;
  }

  @Override
  /** Tạo chuỗi thông tin mô tả riêng cho loại sản phẩm. */
  public String getInfo() {
    return "Electronics: " + super.getInfo() + " - " + brand + " - " + warranty;
  }
}
