package com.taskmanager.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Model: TaskProgress (Lịch sử tiến độ công việc)
 *
 * Ghi lại mỗi lần cập nhật tiến độ của một task, ánh xạ tới bảng "task_progress".
 * Mỗi bản ghi là một mốc cập nhật, cho phép theo dõi lịch sử tiến độ theo thời gian.
 *
 * Quan hệ:
 *  - TaskProgress N-1 Task: nhiều bản ghi tiến độ thuộc về một task
 *  - TaskProgress N-1 User: người cập nhật tiến độ
 */
@Entity(tableName = "task_progress")
public class TaskProgress {

    /** Khóa chính, tự động tăng */
    @PrimaryKey(autoGenerate = true)
    public int id;

    /** ID task được cập nhật tiến độ */
    public int taskId;

    /** ID người dùng thực hiện cập nhật tiến độ */
    public int userId;

    /** Phần trăm hoàn thành tại thời điểm cập nhật (0-100) */
    public int progressPercent;

    /** Ghi chú / nhận xét kèm theo lần cập nhật này */
    public String note;

    /** Thời điểm cập nhật (Unix timestamp milliseconds) */
    public String updatedAt;

    /** Constructor rỗng bắt buộc cho Room ORM */
    public TaskProgress() {}

    /**
     * Constructor tiện ích để ghi nhận một lần cập nhật tiến độ.
     *
     * @param taskId          ID task
     * @param userId          ID người cập nhật
     * @param progressPercent Phần trăm hoàn thành (0-100)
     * @param note            Ghi chú
     */
    public TaskProgress(int taskId, int userId, int progressPercent, String note) {
        this.taskId          = taskId;
        this.userId          = userId;
        this.progressPercent = progressPercent;
        this.note            = note;
        this.updatedAt       = String.valueOf(System.currentTimeMillis());
    }
}
