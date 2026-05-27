package com.taskmanager.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Model: Schedule (Lịch biểu)
 *
 * Lưu lịch biểu cá nhân của người dùng, ánh xạ tới bảng "schedules".
 * Hỗ trợ đồng bộ với Google Calendar thông qua trường googleCalendarId.
 *
 * Quan hệ:
 *  - Schedule N-1 User: nhiều lịch biểu thuộc về một người dùng
 *  - Schedule 1-1 Task: lịch biểu có thể liên kết với một task (qua Task.scheduleId)
 */
@Entity(tableName = "schedules")
public class Schedule {

    /** Khóa chính, tự động tăng */
    @PrimaryKey(autoGenerate = true)
    public int id;

    /** ID người dùng sở hữu lịch biểu này */
    public int userId;

    /** Tiêu đề sự kiện / lịch */
    public String title;

    /**
     * Loại lịch biểu.
     * Ví dụ: "meeting" | "task" | "reminder" | "personal"
     */
    public String type;

    /** Thời điểm bắt đầu (Unix timestamp milliseconds dạng String) */
    public String startDateTime;

    /** Thời điểm kết thúc (Unix timestamp milliseconds dạng String) */
    public String endDateTime;

    /**
     * ID sự kiện tương ứng trên Google Calendar.
     * Null nếu chưa đồng bộ hoặc không dùng tính năng sync.
     * Dùng để cập nhật / xóa sự kiện trên Google Calendar API.
     */
    public String googleCalendarId;

    /** Constructor rỗng bắt buộc cho Room ORM */
    public Schedule() {}

    /**
     * Constructor tiện ích để tạo Schedule mới.
     *
     * @param userId        ID người dùng
     * @param title         Tiêu đề lịch
     * @param type          Loại lịch
     * @param startDateTime Thời điểm bắt đầu (timestamp ms)
     * @param endDateTime   Thời điểm kết thúc (timestamp ms)
     */
    public Schedule(int userId, String title, String type,
                    String startDateTime, String endDateTime) {
        this.userId        = userId;
        this.title         = title;
        this.type          = type;
        this.startDateTime = startDateTime;
        this.endDateTime   = endDateTime;
        // googleCalendarId = null cho đến khi đồng bộ
    }
}
