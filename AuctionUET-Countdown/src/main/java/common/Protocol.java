package common;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import java.util.List;
import java.util.Map;

/** Giao thức client-server: mỗi thông điệp là một dòng JSON. */
public final class Protocol {
  public static final int PORT = 5050;
  public static final Gson GSON = new Gson();

  private Protocol() {}

  /** Yêu cầu từ client; id dùng để ghép với phản hồi. */
  public record Request(int id, String action, Map<String, String> params) {}

  /** Phản hồi (id > 0) hoặc sự kiện server tự đẩy xuống (event != null). */
  public record Message(int id, boolean ok, String error, String event, JsonElement data) {}

  public record UserDto(
      String id,
      String username,
      String fullName,
      String role,
      long balance,
      long availableBalance,
      boolean active) {}

  public record ItemDto(String id, String type, String name, String description, String info) {}

  public record BidDto(String bidder, long amount, String time) {}

  public record AuctionDto(
      String id,
      String itemName,
      String description,
      String itemInfo,
      String sellerId,
      long startingPrice,
      long currentPrice,
      long deposit,
      String start,
      String end,
      String status,
      String leaderId,
      String leader,
      boolean joined,
      List<BidDto> bids) {}
}
