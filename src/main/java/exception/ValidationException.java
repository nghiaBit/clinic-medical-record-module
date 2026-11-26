package exception;

/**
 * Ngoại lệ xác thực dữ liệu đầu vào theo Thiết kế theo Hợp đồng (Chương 10).
 */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) {
        super(message);
    }
}
