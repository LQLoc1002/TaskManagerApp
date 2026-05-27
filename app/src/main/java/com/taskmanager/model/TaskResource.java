package com.taskmanager.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Model: TaskResource (Tài nguyên sử dụng trong Task)
 *
 * Bảng trung gian biểu diễn mối quan hệ nhiều-nhiều giữa Task và Resource,
 * ánh xạ tới bảng "task_resources".
 * Ghi nhận lượng tài nguyên thực tế được sử dụng bởi từng task.
 *
 * Quan hệ:
 *  - TaskResource N-1 Task    : nhiều bản ghi có thể liên kết với một task
 *  - TaskResource N-1 Resource: nhiều task có thể dùng cùng một tài nguyên
 */
@Entity(tableName = "task_resources")
public class TaskResource {

    /** Khóa chính, tự động tăng */
    @PrimaryKey(autoGenerate = true)
    public int id;

    /** ID task sử dụng tài nguyên */
    public int taskId;

    /** ID tài nguyên được sử dụng */
    public int resourceId;

    /** Lượng tài nguyên đã sử dụng (theo đơn vị của Resource) */
    public double amountUsed;

    /** Ghi chú về mục đích sử dụng */
    public String note;

    /** Constructor rỗng bắt buộc cho Room ORM */
    public TaskResource() {}
}
