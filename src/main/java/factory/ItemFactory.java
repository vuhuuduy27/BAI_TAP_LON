package factory;

import model.item.Item;

public abstract class ItemFactory {
  /** Tạo và trả về đối tượng Item cụ thể do Factory này phụ trách. */
  public abstract Item createItem();
}
