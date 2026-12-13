package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class PasswordHasher {
  /** Ngăn tạo đối tượng tiện ích; các thao tác băm được gọi qua phương thức static. */
  private PasswordHasher() {}

  public static String hashPassword(String password) {
    if (password == null) throw new IllegalArgumentException("Mật khẩu không được null");
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      return HexFormat.of().formatHex(digest.digest(password.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException e) {
      throw new IllegalStateException("Không hỗ trợ SHA-256", e);
    }
  }
}
