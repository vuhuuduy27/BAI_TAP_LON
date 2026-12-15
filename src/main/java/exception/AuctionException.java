package exception;


/** Lỗi nghiệp vụ; thông điệp được gửi nguyên về client để hiển thị. */
public class AuctionException extends RuntimeException {
  private static final long serialVersionUID = 1L;

  public AuctionException(String message) {
    super(message);
  }

  public AuctionException(String message, Throwable cause) {
    super(message, cause);
  }
}
