package com.taskmanager.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Model: Task (Công việc)
 *
 * Đây là entity trung tâm của ứng dụng, ánh xạ tới bảng "tasks" trong SQLite (Room).
 * Mỗi Task đại diện cho một công việc cụ thể, có thể thuộc về một dự án (projectsId)
 * hoặc là công việc cá nhân (projectsId = null).
 *
 * Quan hệ:
 *  - Task N-1 Project   : nhiều task thuộc một dự án
 *  - Task N-1 User      : mỗi task được giao cho một người (usersId)
 *  - Task 1-1 Deadline  : mỗi task có thể có một deadline
 *  - Task 1-N TaskProgress : lịch sử cập nhật tiến độ của task
 *  - Task N-N Resource  : task dùng nhiều tài nguyên (qua TaskResource)
 */
@Entity(tableName = "tasks")
public class Task {

    /** Khóa chính, tự động tăng */
    @PrimaryKey(autoGenerate = true)
    public int id;

    /** ID dự án chứa task này; null nếu là task cá nhân */
    public Integer projectsId;

    /** ID người dùng được giao thực hiện task */
    public Integer usersId;

    /** ID người dùng đã tạo task */
    public Integer createdBy;

    /** Tiêu đề ngắn gọn của công việc */
    public String title;

    /** Mô tả chi tiết nội dung công việc */
    public String description;

    /**
     * Mức độ ưu tiên của task.
     * Giá trị hợp lệ: "low" | "medium" | "high" | "critical"
     */
    public String priority;

    /**
     * Trạng thái hiện tại của task.
     * Giá trị hợp lệ: "todo" | "in_progress" | "done" | "cancelled"
     */
    public String status;

    /** Danh mục / nhóm phân loại công việc (do người dùng tự đặt) */
    public String category;

    /** ID của deadline liên kết với task này (khóa ngoại tới bảng deadlines) */
    public Integer deadlineId;

    /** ID của lịch biểu liên kết (khóa ngoại tới bảng schedules) */
    public Integer scheduleId;

    /** Thời điểm tạo task, lưu dạng Unix timestamp (milliseconds) dưới dạng String */
    public String createdAt;

    /** Thời điểm cập nhật gần nhất, lưu dạng Unix timestamp (milliseconds) dưới dạng String */
    public String updatedAt;

    /** Constructor rỗng bắt buộc cho Room ORM */
    public Task() {}

    /**
     * Constructor tiện ích để tạo Task mới.
     *
     * @param title       Tiêu đề công việc
     * @param description Mô tả chi tiết
     * @param priority    Mức ưu tiên: "low" / "medium" / "high" / "critical"
     * @param status      Trạng thái ban đầu: thường là "todo"
     * @param category    Danh mục phân loại
     * @param usersId     ID người được giao
     * @param createdBy   ID người tạo
     * @param projectsId  ID dự án (null nếu task cá nhân)
     */
    public Task(String title, String description, String priority, String status,
                String category, Integer usersId, Integer createdBy, Integer projectsId) {
        this.title       = title;
        this.description = description;
        this.priority    = priority;
        this.status      = status;
        this.category    = category;
        this.usersId     = usersId;
        this.createdBy   = createdBy;
        this.projectsId  = projectsId;
        // Ghi lại thời điểm tạo theo Unix timestamp (ms)
        this.createdAt   = String.valueOf(System.currentTimeMillis());
        this.updatedAt   = String.valueOf(System.currentTimeMillis());
    }
}
