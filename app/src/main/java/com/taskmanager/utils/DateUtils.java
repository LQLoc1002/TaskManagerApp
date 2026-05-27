package com.taskmanager.utils;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * DateUtils - Tiện ích xử lý ngày giờ
 *
 * Cung cấp các phương thức chuyển đổi giữa các định dạng thời gian:
 *  - Unix timestamp (milliseconds, dạng String): dùng để lưu vào DB
 *  - "dd/MM/yyyy HH:mm": hiển thị cho người dùng
 *  - "dd/MM/yyyy": chỉ ngày, không giờ
 *
 * Lý do lưu timestamp dạng String: Room không có kiểu Date/Long nội bộ thuận tiện,
 * lưu String timestamp đơn giản hóa việc so sánh và sắp xếp bằng SQL.
 */
public class DateUtils {

    /** Định dạng hiển thị đầy đủ ngày giờ cho người dùng */
    public static final String DISPLAY_FORMAT   = "dd/MM/yyyy HH:mm";

    /** Định dạng chỉ ngày (không giờ), dùng khi hiển thị deadline ngày */
    public static final String DATE_ONLY_FORMAT = "dd/MM/yyyy";

    /** Định dạng lưu trữ chuẩn (hiện không dùng chính, timestamp dùng String ms) */
    public static final String STORAGE_FORMAT   = "yyyy-MM-dd HH:mm:ss";

    /**
     * Chuyển Unix timestamp (ms, dạng String) sang chuỗi hiển thị "dd/MM/yyyy HH:mm".
     * Dùng để hiển thị createdAt, updatedAt, sentAt trên màn hình.
     *
     * @param timestamp Chuỗi số biểu diễn Unix timestamp (ms)
     * @return Chuỗi ngày giờ định dạng "dd/MM/yyyy HH:mm",
     *         hoặc trả lại chuỗi gốc nếu không parse được
     */
    public static String formatTimestamp(String timestamp) {
        try {
            long ms   = Long.parseLong(timestamp);
            Date date = new Date(ms);
            return new SimpleDateFormat(DISPLAY_FORMAT, Locale.getDefault()).format(date);
        } catch (Exception e) {
            // Nếu không phải số (ví dụ đã được format sẵn), trả về nguyên bản
            return timestamp;
        }
    }

    /**
     * Chuyển Unix timestamp (ms, dạng String) sang chuỗi chỉ ngày "dd/MM/yyyy".
     * Dùng để hiển thị startDate, endDate của dự án.
     *
     * @param timestamp Chuỗi số biểu diễn Unix timestamp (ms)
     * @return Chuỗi ngày định dạng "dd/MM/yyyy", hoặc chuỗi gốc nếu lỗi
     */
    public static String formatDateOnly(String timestamp) {
        try {
            long ms   = Long.parseLong(timestamp);
            Date date = new Date(ms);
            return new SimpleDateFormat(DATE_ONLY_FORMAT, Locale.getDefault()).format(date);
        } catch (Exception e) {
            return timestamp;
        }
    }

    /**
     * Chuyển chuỗi ngày giờ dạng "dd/MM/yyyy HH:mm" sang Unix timestamp (ms).
     * Dùng khi người dùng nhập ngày giờ từ DatePicker/TimePicker để lưu vào DB.
     *
     * @param dateStr Chuỗi ngày giờ theo định dạng DISPLAY_FORMAT
     * @return Unix timestamp tương ứng (ms), hoặc thời điểm hiện tại nếu parse lỗi
     */
    public static long parseToMillis(String dateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat(DISPLAY_FORMAT, Locale.getDefault());
            Date d = sdf.parse(dateStr);
            return d != null ? d.getTime() : System.currentTimeMillis();
        } catch (ParseException e) {
            // Fallback về thời điểm hiện tại để tránh crash
            return System.currentTimeMillis();
        }
    }

    /**
     * Trả về thời điểm hiện tại dưới dạng Unix timestamp (ms) dạng String.
     * Dùng cho tất cả các trường createdAt, updatedAt, sentAt khi tạo entity mới.
     *
     * @return Chuỗi số biểu diễn System.currentTimeMillis()
     */
    public static String now() {
        return String.valueOf(System.currentTimeMillis());
    }

    /**
     * Kiểm tra một mốc thời gian có đã qua (quá hạn) hay chưa.
     * Dùng để đánh dấu deadline overdue trong UI.
     *
     * @param dueDateTimeMillis Unix timestamp (ms) của deadline dạng String
     * @return true nếu thời điểm đó đã qua so với thời điểm hiện tại
     */
    public static boolean isOverdue(String dueDateTimeMillis) {
        try {
            long due = Long.parseLong(dueDateTimeMillis);
            return System.currentTimeMillis() > due;
        } catch (Exception e) {
            return false; // Nếu không parse được, coi như chưa quá hạn
        }
    }
}
