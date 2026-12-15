package service;

import manager.UserManager;
import model.user.Bidder;
import model.user.Seller;
import model.user.User;

public class AuthService {
  private final UserManager userManager = UserManager.getInstance();
  private final java.util.Set<String> loggedInUserIds =
      java.util.concurrent.ConcurrentHashMap.newKeySet();

  /** Khởi tạo dịch vụ xác thực; constructor private để áp dụng Singleton. */
  private AuthService() {}

  private static class Holder {
    private static final AuthService INSTANCE = new AuthService();
  }

  /** Trả về thể hiện Singleton dùng chung của lớp. */
  public static AuthService getInstance() {
    return Holder.INSTANCE;
  }

  public boolean registerBidder(
      String username, String rawPassword, String email, String fullName) {
    try {
      return userManager.addUser(new Bidder(username, rawPassword, email, fullName));
    } catch (IllegalArgumentException ex) {
      return false;
    }
  }

  /** Tạo tài khoản Seller mới và đăng ký vào UserManager. */
  public boolean registerSeller(
      String username, String rawPassword, String email, String fullName) {
    try {
      return userManager.addUser(new Seller(username, rawPassword, email, fullName));
    } catch (IllegalArgumentException ex) {
      return false;
    }
  }

  /** Xác thực username/mật khẩu và ghi nhận ID người dùng đang đăng nhập. */
  public User login(String username, String rawPassword) {
    if (username == null || username.isBlank() || rawPassword == null || rawPassword.isBlank())
      return null;
    User user = userManager.getUserByUsername(username);
    if (user == null || !user.isActive() || !user.checkPassword(rawPassword)) return null;
    // Một tài khoản chỉ có một phiên đăng nhập trong mô hình hiện tại.
    if (!loggedInUserIds.add(user.getId())) return null;
    return user;
  }

  /** Kết thúc trạng thái đăng nhập của người dùng. */
  public boolean logout(User user) {
    return user != null && loggedInUserIds.remove(user.getId());
  }

  /** Ủy quyền User kiểm tra mật khẩu cũ và cập nhật mật khẩu mới. */
  public boolean changePassword(User user, String oldPassword, String newPassword) {
    return user != null && user.isActive() && user.changePassword(oldPassword, newPassword);
  }
}
