package model.user;

import model.UserRole;

public class Seller extends User {
  private static final long serialVersionUID = 1L;

  private long balance;
  private final Object balanceLock = new byte[0];

  /** Khởi tạo tài khoản người bán. */
  public Seller(String username, String rawPassword, String email, String fullName) {
    super(username, rawPassword, email, fullName);
    this.balance = 0;
  }

  // Lấy số dư
  /** Trả về số dư tài khoản. */
  public long getBalance() {
    synchronized (balanceLock) {
      return balance;
    }
  }

  // Nhận tiền từ giao dịch bán hàng
  /** Cộng tiền vào số dư Seller sau khi kiểm tra số tiền hợp lệ. */
  public boolean addBalance(long amount) {
    if (amount <= 0) {
      return false;
    }
    synchronized (balanceLock) {
      if (amount > Long.MAX_VALUE - balance) {
        return false;
      }

      balance += amount;
      return true;
    }
  }

  // Rút tiền
  /** Rút tiền khỏi số dư khả dụng nếu đủ tiền. */
  public boolean withdraw(long amount) {
    if (amount <= 0) {
      return false;
    }
    synchronized (balanceLock) {
      if (amount > balance) {
        return false;
      }
      balance -= amount;
      return true;
    }
  }

  @Override
  /** Trả về vai trò cụ thể của loại User này. */
  public UserRole getRole() {
    return UserRole.SELLER;
  }
}
