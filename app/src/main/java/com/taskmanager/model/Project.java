package com.taskmanager.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Model: Project (Dự án)
 *
 * Đại diện cho một dự án làm việc nhóm, ánh xạ tới bảng "projects" trong SQLite.
 * Một dự án được quản lý bởi một người (managerId) và có nhiều thành viên tham gia
 * thông qua bảng trung gian ProjectMember.
 *
 * Quan hệ:
 *  - Project 1-N Task          : một dự án có nhiều công việc
 *  - Project 1-N ProjectMember : danh sách thành viên tham gia
 *  - Project 1-N Resource      : các tài nguyên phục vụ dự án
 *  - Project 1-N GroupChat     : tin nhắn nhóm trong dự án
 */
@Entity(tableName = "projects")
public class Project {

    /** Khóa chính, tự động tăng */
    @PrimaryKey(autoGenerate = true)
    public int id;

    /** Tên dự án */
    public String name;

    /** Mô tả mục tiêu / nội dung của dự án */
    public String description;

    /** ID người quản lý dự án (khóa ngoại tới bảng users) */
    public Integer managerId;

    /**
     * Trạng thái dự án.
     * Giá trị hợp lệ: "active" | "completed" | "on_hold" | "cancelled"
     */
    public String status;

    /** Ngân sách dự án (lưu dạng String để hỗ trợ nhiều đơn vị tiền tệ) */
    public String budget;

    /** Tiến độ tổng thể của dự án, lưu dạng số nguyên từ 0-100 dưới dạng String */
    public String progress;

    /** Ngày bắt đầu dự án (lưu dạng Unix timestamp milliseconds) */
    public String startDate;

    /** Ngày kết thúc dự kiến (lưu dạng Unix timestamp milliseconds) */
    public String endDate;

    /** Thời điểm tạo dự án (Unix timestamp milliseconds) */
    public String createdAt;

    /** Thời điểm cập nhật lần cuối (Unix timestamp milliseconds) */
    public String updatedAt;

    /** Constructor rỗng bắt buộc cho Room ORM */
    public Project() {}

    /**
     * Constructor tiện ích để tạo Project mới.
     *
     * @param name        Tên dự án
     * @param description Mô tả dự án
     * @param managerId   ID người quản lý
     * @param startDate   Ngày bắt đầu (timestamp ms)
     * @param endDate     Ngày kết thúc (timestamp ms)
     * @param budget      Ngân sách
     */
    public Project(String name, String description, Integer managerId,
                   String startDate, String endDate, String budget) {
        this.name        = name;
        this.description = description;
        this.managerId   = managerId;
        this.startDate   = startDate;
        this.endDate     = endDate;
        this.budget      = budget;
        this.status      = "active";   // Mặc định là đang hoạt động
        this.progress    = "0";        // Tiến độ ban đầu là 0%
        this.createdAt   = String.valueOf(System.currentTimeMillis());
        this.updatedAt   = String.valueOf(System.currentTimeMillis());
    }
}
