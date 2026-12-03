package com.mootcourtclub.web.util;

import java.util.OptionalInt;

/**
 * Xử lý số trang do người dùng gửi lên (chỉ số bắt đầu từ 0): chặn giá trị làm truy vấn lỗi
 * và tìm trang hợp lệ gần nhất.
 */
public final class PageIndexUtil {

    private PageIndexUtil() {
    }

    /**
     * Đưa chỉ số trang về khoảng truy vấn được. Offset (chỉ số trang x cỡ trang) phải vừa kiểu int,
     * nếu không truy vấn phân trang ném lỗi.
     */
    public static int toQueryIndex(long requestedIndex, int pageSize) {
        long maxIndex = Integer.MAX_VALUE / Math.max(1, pageSize);
        return (int) Math.max(0, Math.min(requestedIndex, maxIndex));
    }

    /**
     * Trang cần chuyển tới khi chỉ số yêu cầu âm hoặc vượt trang cuối; rỗng nếu giữ nguyên.
     * Danh sách không có dữ liệu thì chỉ số quá lớn được giữ nguyên để hiện trạng thái trống.
     */
    public static OptionalInt redirectIndex(long requestedIndex, int totalPages) {
        if (requestedIndex < 0) {
            return OptionalInt.of(0);
        }
        if (totalPages > 0 && requestedIndex >= totalPages) {
            return OptionalInt.of(totalPages - 1);
        }
        return OptionalInt.empty();
    }
}
