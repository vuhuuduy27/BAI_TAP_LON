package manager;

import java.util.*;
import model.user.User;

public class UserManager {

  private final Map<String, User> userMap;

  /** Khởi tạo bộ quản lý người dùng; constructor private để áp dụng Singleton. */
  private UserManager() {
    this.userMap = new HashMap<>();
  }

  private static class Holder {
    private static final UserManager INSTANCE = new UserManager();
  }

  /** Trả về thể hiện Singleton dùng chung của lớp. */
  public static UserManager getInstance() {
    return Holder.INSTANCE;
  }

  // Thêm người dùng vào danh sách quản lý
  /** Đăng ký một User vào bộ quản lý; từ chối username hoặc ID bị trùng. */
  public synchronized boolean addUser(User user) {
    if (user == null) {
      return false;
    }
    // Username không phân biệt chữ hoa/chữ thường.
    for (User existingUser : userMap.values()) {
      if (existingUser.getUsername().equalsIgnoreCase(user.getUsername())) return false;
    }
    return userMap.putIfAbsent(user.getId(), user) == null;
  }

  // Tìm tài khoản theo ID
  /** Tìm người dùng theo ID. */
  public synchronized User getUserById(String userId) {
    if (userId == null || userId.isBlank()) {
      return null;
    }
    return userMap.get(userId);
  }

  // Tìm tài khoản theo username
  /** Tìm người dùng theo username. */
  public synchronized User getUserByUsername(String username) {
    if (username == null || username.isBlank()) {
      return null;
    }
    for (User user : userMap.values()) {
      if (user.getUsername().equalsIgnoreCase(username.trim())) {
        return user;
      }
    }
    return null;
  }

  // Lấy tất cả người dùng
  /** Trả về danh sách chỉ đọc của toàn bộ người dùng. */
  public synchronized List<User> getAllUsers() {
    return List.copyOf(userMap.values());
  }

  /** Nạp lại dữ liệu đã lưu (chỉ DAO gọi khi server khởi động hoặc test). */
  public synchronized void restore(java.util.Collection<User> values) {
    userMap.clear();
    values.forEach(value -> userMap.put(value.getId(), value));
  }
}
