package exception;

/** Đấu giá khi phiên chưa mở hoặc đã đóng. */
public class AuctionClosedException extends AuctionException {
  private static final long serialVersionUID = 1L;

  public AuctionClosedException(String message) {
    super(message);
  }

  public AuctionClosedException(String message, Throwable cause) {
    super(message, cause);
  }
}
