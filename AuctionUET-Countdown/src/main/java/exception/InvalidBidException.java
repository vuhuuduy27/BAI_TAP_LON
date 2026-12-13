package exception;

/** Giá đặt không hợp lệ (thấp hơn giá hiện tại, chưa tham gia...). */
public class InvalidBidException extends AuctionException {
  private static final long serialVersionUID = 1L;

  public InvalidBidException(String message) {
    super(message);
  }

  public InvalidBidException(String message, Throwable cause) {
    super(message, cause);
  }
}
