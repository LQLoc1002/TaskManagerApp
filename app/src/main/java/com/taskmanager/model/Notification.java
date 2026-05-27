package com.taskmanager.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Model: Notification (Thông báo)
 *
 * Lưu các thông báo trong ứng dụng, ánh xạ tới bảng "notifications".
 * Thông báo được tạo ra khi: deadline sắp đến, task được giao, hoặc
 * có cập nhật quan trọng trong dự án.
 *
 * Quan hệ:
 *  - Notification N-1 User    : mỗi thông báo thuộc về một người dùng
 *  - Notification N-1 Task    : thông báo có thể liên quan đến một task
 *  - Notification N-1 Deadline: thông báo có thể liên quan đến một deadline
 */
@Entity(tableName = "notifications")
public class Notification {

    /** Khóa chính, tự động tăng. Cũng dùng làm ID cho hệ thống thông báo Android */
    @PrimaryKey(autoGenerate = true)
    public int id;

    /** ID người dùng nhận thông báo này */
    public int userId;

    /** ID deadline liên quan (null nếu thông báo không phải về deadline) */
    public Integer deadlineId;

    /** ID task liên quan (null nếu thông báo không phải về task cụ thể) */
    public Integer taskId;

    /**
     * Loại thông báo.
     * Ví dụ: "deadline_reminder" | "task_assigned" | "task_updated"
     */
    public String type;

    /** Tiêu đề ngắn gọn của thông báo */
    public String title;

    /** Nội dung chi tiết của thông báo */
    public String message;

    /**
     * Trạng thái đã đọc.
     * 0 = chưa đọc, 1 = đã đọc.
     * Dùng int thay boolean do Room/SQLite không hỗ trợ kiểu boolean trực tiếp.
     */
    public int isRead;

    /** Thời điểm gửi thông báo (Unix timestamp milliseconds dạng String) */
    public String sentAt;

    /** Constructor rỗng bắt buộc cho Room ORM */
    public Notification() {}

    /**
     * Constructor tiện ích để tạo Notification mới.
     *
     * @param userId     ID người nhận
     * @param deadlineId ID deadline liên quan (có thể null)
     * @param taskId     ID task liên quan (có thể null)
     * @param type       Loại thông báo
     * @param title      Tiêu đề thông báo
     * @param message    Nội dung thông báo
     */
    public Notification(int userId, Integer deadlineId, Integer taskId,
                        String type, String title, String message) {
        this.userId     = userId;
        this.deadlineId = deadlineId;
        this.taskId     = taskId;
        this.type       = type;
        this.title      = title;
        this.message    = message;
        this.isRead     = 0; // Mặc định chưa đọc
        this.sentAt     = String.valueOf(System.currentTimeMillis());
    }
}
