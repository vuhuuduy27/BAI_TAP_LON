package server;

import common.Protocol.AuctionDto;
import common.Protocol.BidDto;
import common.Protocol.ItemDto;
import common.Protocol.UserDto;
import dao.DataStore;
import exception.AuthenticationException;
import exception.AuctionException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import manager.UserManager;
import model.Auction;
import model.AuctionStatus;
import model.item.Art;
import model.item.Electronics;
import model.item.Item;
import model.item.Vehicle;
import model.user.Admin;
import model.user.Bidder;
import model.user.Seller;
import model.user.User;
import service.AuctionService;
import service.AuthService;
import service.ItemService;
import service.PaymentService;

/**
 * Controller phía server: nhận yêu cầu, kiểm tra quyền, gọi Service rồi lưu qua DAO. Mỗi hành động
 * là một Command trong bảng {@code commands}.
 */
public class AuctionController {
  private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("dd/MM HH:mm:ss");

  /** Command Pattern: mỗi yêu cầu của client ứng với một lệnh. */
  @FunctionalInterface
  private interface Command {
    Object run(Session session, Map<String, String> params);
  }

  /** Trạng thái của một kết nối: ai đang đăng nhập. */
  public static class Session {
    private volatile User user;

    public User getUser() {
      return user;
    }
  }

  private final AuthService auth = AuthService.getInstance();
  private final ItemService items = ItemService.getInstance();
  private final AuctionService auctions = AuctionService.getInstance();
  private final PaymentService payments = PaymentService.getInstance();
  private final Map<String, Command> commands = new HashMap<>();
  private final DataStore store;
  private final Runnable onChange;

  public AuctionController(DataStore store, Runnable onChange) {
    this.store = store;
    this.onChange = onChange;
    register();
    if (UserManager.getInstance().getUserByUsername("admin") == null) {
      UserManager.getInstance()
          .addUser(new Admin("admin", "admin123", "admin@uet.vn", "Quản trị viên"));
      store.save();
    }
  }

  // synchronized: mọi thay đổi và việc lưu file diễn ra tuần tự nên không mất cập nhật.
  /** Thực thi một hành động; sau thao tác ghi thì lưu dữ liệu và báo cho client. */
  public synchronized Object handle(Session session, String action, Map<String, String> params) {
    Command command = commands.get(action);
    if (command == null) {
      throw new AuctionException("Hành động không hỗ trợ: " + action);
    }
    boolean publicAction = action.equals("login") || action.equals("register");
    if (!publicAction && (session.user == null || !session.user.isActive())) {
      throw new AuctionException("Bạn chưa đăng nhập hoặc tài khoản đã bị khóa");
    }
    Object result = command.run(session, params == null ? Map.of() : params);
    if (!action.startsWith("list") && !action.equals("me") && !action.equals("login")) {
      store.save();
      onChange.run();
    }
    return result;
  }

  /** Giải phóng tài khoản khi client thoát hoặc mất kết nối. */
  public synchronized void disconnect(Session session) {
    auth.logout(session.user);
    session.user = null;
  }

  /** Được gọi mỗi giây: tự đóng phiên hết giờ, trả true nếu có phiên đổi trạng thái. */
  public synchronized boolean tick(Map<String, AuctionStatus> lastSeen) {
    boolean changed = false;
    for (Auction auction : auctions.getAllAuctions()) {
      AuctionStatus status = auction.getStatus();
      // Phiên kết thúc mà không ai đặt giá: hoàn cọc và chuyển CANCELED.
      if (status == AuctionStatus.FINISHED && auction.getHighestBid() == null) {
        payments.settleAuction(auction.getId());
        status = auction.getStatus();
      }
      AuctionStatus old = lastSeen.put(auction.getId(), status);
      changed |= old != null && old != status;
    }
    if (changed) {
      store.save();
    }
    return changed;
  }

  private void register() {
    commands.put(
        "register",
        (s, p) -> {
          boolean ok =
              switch (text(p, "role")) {
                case "BIDDER" ->
                    auth.registerBidder(
                        text(p, "username"),
                        text(p, "password"),
                        text(p, "email"),
                        text(p, "fullName"));
                case "SELLER" ->
                    auth.registerSeller(
                        text(p, "username"),
                        text(p, "password"),
                        text(p, "email"),
                        text(p, "fullName"));
                default -> false;
              };
          return require(ok, "Đăng ký thất bại: tên đăng nhập đã tồn tại hoặc thiếu thông tin");
        });
      commands.put(
              "login",
              (s, p) -> {
                  require(s.user == null, "Bạn đã đăng nhập");
                  s.user = auth.login(text(p, "username"), text(p, "password"));

                  if (s.user == null) {
                      throw new AuthenticationException(
                              "Sai tài khoản/mật khẩu, bị khóa hoặc đang đăng nhập nơi khác");
                  }

                  return toDto(s.user);
              });
    commands.put(
        "logout",
        (s, p) -> {
          disconnect(s);
          return null;
        });
    commands.put("me", (s, p) -> toDto(s.user));
    commands.put(
        "listAuctions",
        (s, p) ->
            auctions.getAllAuctions().stream()
                .sorted(Comparator.comparing(Auction::getEndTime))
                .map(a -> toDto(a, s.user))
                .toList());
    commands.put(
        "listItems",
        (s, p) -> items.getItemsBySeller(as(s, Seller.class)).stream().map(this::toDto).toList());
    commands.put(
        "createItem",
        (s, p) -> {
          Seller seller = as(s, Seller.class);
          String name = text(p, "name");
          String description = text(p, "description");
          boolean ok =
              switch (text(p, "type")) {
                case "ELECTRONICS" ->
                    items.createElectronics(
                        seller, name, description, text(p, "maker"), (int) number(p, "number"));
                case "ART" ->
                    items.createArt(
                        seller, name, description, text(p, "maker"), (int) number(p, "number"));
                case "VEHICLE" ->
                    items.createVehicle(
                        seller,
                        name,
                        description,
                        text(p, "maker"),
                        (int) number(p, "number"),
                        number(p, "mileage"));
                default -> false;
              };
          return require(ok, "Thông tin sản phẩm không hợp lệ");
        });
    commands.put(
        "updateItem",
        (s, p) ->
            require(
                items.updateItem(
                    as(s, Seller.class),
                    text(p, "itemId"),
                    text(p, "name"),
                    text(p, "description")),
                "Không sửa được: sai dữ liệu hoặc sản phẩm đang đấu giá"));
    commands.put(
        "deleteItem",
        (s, p) ->
            require(
                items.deleteItem(as(s, Seller.class), text(p, "itemId")),
                "Không xóa được: sản phẩm đang đấu giá"));
    commands.put(
        "createAuction",
        (s, p) -> {
          long delay = number(p, "delayMinutes");
          long duration = number(p, "durationMinutes");
          require(
              delay >= 1 && delay <= 10_000 && duration >= 1 && duration <= 10_000,
              "Thời gian chờ và thời lượng phải từ 1 đến 10000 phút");
          LocalDateTime start = LocalDateTime.now().plusMinutes(delay);
          return require(
              auctions.createAuction(
                  as(s, Seller.class),
                  text(p, "itemId"),
                  number(p, "price"),
                  number(p, "deposit"),
                  start,
                  start.plusMinutes(duration)),
              "Không tạo được phiên: giá/cọc phải > 0 và sản phẩm chưa có phiên dở dang");
        });
    commands.put(
        "topUp",
        (s, p) ->
            require(as(s, Bidder.class).deposit(number(p, "amount")), "Số tiền nạp không hợp lệ"));
    commands.put(
            "withdraw",
            (s, p) -> {
                    Seller seller = as(s, Seller.class);
                    long amount = number(p, "amount");
                    return require(
                            seller.withdraw(amount), "Không rút được: Số tiền phải > 0 và không vượt quá số dư.");
            });
    commands.put(
        "join",
        (s, p) ->
            require(
                auctions.joinAuction(as(s, Bidder.class), text(p, "auctionId")),
                "Không tham gia được: phiên đã kết thúc, đã tham gia hoặc không đủ tiền cọc"));
    commands.put(
        "leave",
        (s, p) ->
            require(
                auctions.leaveAuction(as(s, Bidder.class), text(p, "auctionId")),
                "Chỉ rời được phiên chưa bắt đầu mà bạn đã tham gia"));
    commands.put(
        "bid",
        (s, p) -> {
          auctions.placeBid(as(s, Bidder.class), text(p, "auctionId"), number(p, "amount"));
          return null;
        });
    commands.put(
        "pay",
        (s, p) -> {
          String auctionId = text(p, "auctionId");
          require(
              payments.payForAuction(as(s, Bidder.class), auctionId),
              "Không thanh toán được: bạn không phải người thắng hoặc không đủ tiền");
          payments.settleAuction(auctionId);
          return null;
        });
      commands.put(
              "cancel",
              (s, p) -> {
                  // Lấy tài khoản đang đăng nhập trong Session.
                  User requester = s.getUser();

                  // Lấy ID phiên đấu giá cần hủy.
                  String auctionId = text(p, "auctionId");

                  // Gửi yêu cầu xuống AuctionService để kiểm tra quyền
                  // và thực hiện nghiệp vụ hủy phiên.
                  return require(
                          auctions.cancelAuction(requester, auctionId),
                          "Không thể hủy phiên: không đủ quyền, "
                                  + "không phải chủ sở hữu hoặc phiên không ở trạng thái cho phép");
              });
      commands.put(
        "listUsers",
        (s, p) -> {
          as(s, Admin.class);
          return UserManager.getInstance().getAllUsers().stream().map(this::toDto).toList();
        });
    commands.put(
        "setActive",
        (s, p) -> {
          as(s, Admin.class);
          User user = UserManager.getInstance().getUserById(text(p, "userId"));
          require(user != null && !(user instanceof Admin), "Không thể khóa tài khoản này");
          user.setActive(Boolean.parseBoolean(text(p, "active")));
          return null;
        });
  }

  private static <T extends User> T as(Session session, Class<T> role) {
    if (!role.isInstance(session.user)) {
      throw new AuctionException("Bạn không có quyền thực hiện thao tác này");
    }
    return role.cast(session.user);
  }

  private static Object require(boolean condition, String error) {
    if (!condition) {
      throw new AuctionException(error);
    }
    return null;
  }

  private static String text(Map<String, String> params, String key) {
    String value = params.get(key);
    if (value == null || value.isBlank()) {
      throw new AuctionException("Thiếu thông tin: " + key);
    }
    return value.trim();
  }

  private static long number(Map<String, String> params, String key) {
    try {
      return Long.parseLong(text(params, key));
    } catch (NumberFormatException e) {
      throw new AuctionException("Phải nhập số nguyên: " + key, e);
    }
  }

  private UserDto toDto(User user) {
    long balance = 0;
    long available = 0;
    if (user instanceof Bidder bidder) {
      balance = bidder.getBalance();
      available = bidder.getAvailableBalance();
    } else if (user instanceof Seller seller) {
      balance = seller.getBalance();
      available = balance;
    }
    return new UserDto(
        user.getId(),
        user.getUsername(),
        user.getFullName(),
        user.getRole().name(),
        balance,
        available,
        user.isActive());
  }

  private ItemDto toDto(Item item) {
    String type =
        item instanceof Electronics ? "ELECTRONICS" : item instanceof Art ? "ART" : "VEHICLE";
    return new ItemDto(item.getId(), type, item.getName(), item.getDescription(), details(item));
  }

  private static String details(Item item) {
    if (item instanceof Electronics e) {
      return "Điện tử, hãng " + e.getBrand() + ", bảo hành " + e.getWarranty() + " tháng";
    }
    if (item instanceof Art a) {
      return "Nghệ thuật, tác giả " + a.getArtist() + ", được sáng tác năm " + a.getCreationYear();
    }
    Vehicle v = (Vehicle) item;
    return "Phương tiện, hãng "
        + v.getBrand()
        + ", đã sử dụng được "
        + v.getModelYear()
        + " năm";
//        + ", đã đi ";
//        + v.getMileage()
//        + " km";
  }

  private static String name(String userId) {
    User user = UserManager.getInstance().getUserById(userId);
    return user == null ? "" : user.getUsername();
  }

  private AuctionDto toDto(Auction a, User viewer) {
    List<BidDto> bids =
        a.getBids().stream()
            .map(
                b ->
                    new BidDto(name(b.getBidderId()), b.getAmount(), TIME.format(b.getCreatedAt())))
            .toList();
    Item item = a.getItem();
    return new AuctionDto(
        a.getId(),
        item.getName(),
        item.getDescription(),
        details(item),
        item.getSellerId(),
        a.getStartingPrice(),
        a.getCurrentPrice(),
        a.getRequiredDeposit(),
        TIME.format(a.getStartTime()),
        TIME.format(a.getEndTime()),
        a.getStatus().name(),
        a.getLeadingBidderId(),
        name(a.getLeadingBidderId()),
        a.isParticipant(viewer.getId()),
        bids);
  }
}
