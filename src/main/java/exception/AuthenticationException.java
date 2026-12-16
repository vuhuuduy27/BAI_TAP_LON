package exception;

/** Lỗi xác thực khi đăng nhập không thành công. */
public class AuthenticationException extends AuctionException {
    private static final long serialVersionUID = 1L;

    public AuthenticationException(String message) {
        super(message);
    }

    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }
}
