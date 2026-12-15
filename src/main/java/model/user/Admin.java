package model.user;

import model.UserRole;

public class Admin extends User {
  private static final long serialVersionUID = 1L;

  /** Khởi tạo tài khoản quản trị viên. */
  public Admin(String username, String rawPassword, String email, String fullName) {
    super(username, rawPassword, email, fullName);
  }

  @Override
  /** Trả về vai trò cụ thể của loại User này. */
  public UserRole getRole() {
    return UserRole.ADMIN;
  }
}
