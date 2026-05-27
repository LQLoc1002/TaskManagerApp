package com.taskmanager.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Model: Deadline (Hạn chót)
 *
 * Lưu thông tin hạn chót của task và cấu hình nhắc nhở,
 * ánh xạ tới bảng "deadlines".
 * Khi deadline sắp đến (dựa vào reminderOffset), hệ thống sẽ
 * lên lịch AlarmManager để gửi thông báo cho người dùng.
 *
 * Quan hệ:
 *  - Deadline N-1 Task: nhiều deadline có thể thuộc một task (tái sử dụng / lặp lại)
 *  - Deadline N-1 User: deadline áp dụng cho một người dùng cụ thể
 */
@Entity(tableName = "deadlines")
public class Deadline {

    /** Khóa chính, tự động tăng. Cũng được dùng làm requestCode cho AlarmManager */
    @PrimaryKey(autoGenerate = true)
    public int id;

    /** ID task liên kết (null nếu deadline cá nhân không gắn với task) */
    public Integer taskId;

    /** ID người dùng phải hoàn thành trước deadline này */
    public Integer userId;

    /** Thời điểm hết hạn (Unix timestamp milliseconds dạng String) */
    public String dueDateTime;

    /**
     * Khoảng thời gian trước deadline sẽ nhắc nhở (đơn vị: phút).
     * Ví dụ: 30 nghĩa là nhắc trước 30 phút so với dueDateTime.
     */
    public int reminderOffset;

    /**
     * Cờ đánh dấu đã gửi thông báo.
     * 0 = chưa gửi, 1 = đã gửi.
     * Dùng int vì SQLite không có kiểu boolean.
     */
    public int isNotified;

    /**
     * Trạng thái của deadline.
     * Giá trị hợp lệ: "pending" | "completed" | "overdue"
     */
    public String status;

    /** Constructor rỗng bắt buộc cho Room ORM */
    public Deadline() {}

    /**
     * Constructor tiện ích để tạo Deadline mới.
     *
     * @param taskId         ID task liên kết (có thể null)
     * @param userId         ID người dùng
     * @param dueDateTime    Thời hạn (timestamp ms)
     * @param reminderOffset Số phút nhắc trước khi hết hạn
     */
    public Deadline(Integer taskId, Integer userId, String dueDateTime, int reminderOffset) {
        this.taskId         = taskId;
        this.userId         = userId;
        this.dueDateTime    = dueDateTime;
        this.reminderOffset = reminderOffset;
        this.isNotified     = 0;         // Chưa gửi thông báo
        this.status         = "pending"; // Mặc định đang chờ
    }
}
