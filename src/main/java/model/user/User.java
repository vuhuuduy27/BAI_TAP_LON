package model.user;

import java.time.LocalDateTime;
import java.util.UUID;
import model.UserRole;
import util.PasswordHasher;

public abstract class User implements java.io.Serializable {
  private static final long serialVersionUID = 1L;

  private final String id = UUID.randomUUID().toString();
  private final String username;
  private String passwordHash;
  private String email;
  private String fullName;
  private boolean active = true;
  private final LocalDateTime createdAt = LocalDateTime.now();
  private final Object lock = new byte[0];

  /** Khởi tạo tài khoản người dùng và băm mật khẩu trước khi lưu. */
  public User(String username, String rawPassword, String email, String fullName) {
    if (username == null
        || username.isBlank()
        || rawPassword == null
        || rawPassword.isBlank()
        || email == null
        || email.isBlank()
        || fullName == null
        || fullName.isBlank()) {
      throw new IllegalArgumentException("Thông tin người dùng không hợp lệ");
    }
    this.username = username.trim();
    this.passwordHash = PasswordHasher.hashPassword(rawPassword);
    this.email = email.trim();
    this.fullName = fullName.trim();
  }

  /** Trả về mã định danh duy nhất của đối tượng. */
  public String getId() {
    return id;
  }

  public String getUsername() {
    return username;
  }

  /** Trả về email của người dùng. */
  public String getEmail() {
    synchronized (lock) {
      return email;
    }
  }

  public String getFullName() {
    synchronized (lock) {
      return fullName;
    }
  }

  /** Cho biết tài khoản có đang hoạt động hay không. */
  public boolean isActive() {
    synchronized (lock) {
      return active;
    }
  }

  public LocalDateTime getCreatedAt() {
    return createdAt;
  }

  /** Cập nhật email sau khi kiểm tra dữ liệu đầu vào. */
  public void setEmail(String email) {
    if (email == null || email.isBlank()) throw new IllegalArgumentException("Email không hợp lệ");
    synchronized (lock) {
      this.email = email.trim();
    }
  }

  /** Cập nhật họ tên sau khi kiểm tra dữ liệu đầu vào. */
  public void setFullName(String fullName) {
    if (fullName == null || fullName.isBlank())
      throw new IllegalArgumentException("Họ tên không hợp lệ");
    synchronized (lock) {
      this.fullName = fullName.trim();
    }
  }

  /** Thay đổi trạng thái hoạt động của tài khoản. */
  public void setActive(boolean active) {
    synchronized (lock) {
      this.active = active;
    }
  }

  public boolean checkPassword(String rawPassword) {
    if (rawPassword == null) return false;
    synchronized (lock) {
      return passwordHash.equals(PasswordHasher.hashPassword(rawPassword));
    }
  }

  /** Ủy quyền User kiểm tra mật khẩu cũ và cập nhật mật khẩu mới. */
  public boolean changePassword(String oldPassword, String newPassword) {
    if (oldPassword == null
        || oldPassword.isBlank()
        || newPassword == null
        || newPassword.isBlank()
        || oldPassword.equals(newPassword)) return false;
    synchronized (lock) {
      if (!passwordHash.equals(PasswordHasher.hashPassword(oldPassword))) return false;
      passwordHash = PasswordHasher.hashPassword(newPassword);
      return true;
    }
  }

  @Override
  /** So sánh hai User dựa trên định danh duy nhất. */
  public boolean equals(Object other) {
    return other instanceof User user && id.equals(user.id);
  }

  @Override
  /** Tạo mã băm nhất quán với quy tắc equals. */
  public int hashCode() {
    return id.hashCode();
  }

  public abstract UserRole getRole();

  /** Trả về mô tả khái quát của người dùng. */
  public String getDescription() {
    return "User: "
        + username
        + ", Full name: "
        + getFullName()
        + ", Role: "
        + getRole()
        + ", Active: "
        + isActive();
  }
}
