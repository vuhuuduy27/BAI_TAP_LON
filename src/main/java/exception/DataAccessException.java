package exception;

/** Lỗi đọc/ghi dữ liệu. */
public class DataAccessException extends AuctionException {
  private static final long serialVersionUID = 1L;

  public DataAccessException(String message) {
    super(message);
  }

  public DataAccessException(String message, Throwable cause) {
    super(message, cause);
  }
}
