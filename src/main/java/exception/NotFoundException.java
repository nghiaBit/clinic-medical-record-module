package exception;

/**
 * Ngoại lệ không tìm thấy bản ghi theo Thiết kế theo Hợp đồng (Chương 10).
 */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
