package com.taskmanager.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Model: ProjectMember (Thành viên dự án)
 *
 * Bảng trung gian biểu diễn mối quan hệ nhiều-nhiều giữa Project và User,
 * ánh xạ tới bảng "project_members".
 * Mỗi bản ghi thể hiện một người dùng tham gia vào một dự án với vai trò cụ thể.
 *
 * Quan hệ:
 *  - ProjectMember N-1 Project: nhiều thành viên thuộc một dự án
 *  - ProjectMember N-1 User   : một người có thể là thành viên nhiều dự án
 */
@Entity(tableName = "project_members")
public class ProjectMember {

    /** Khóa chính, tự động tăng */
    @PrimaryKey(autoGenerate = true)
    public int id;

    /** ID dự án mà người dùng tham gia */
    public int projectId;

    /** ID người dùng tham gia dự án */
    public int userId;

    /**
     * Vai trò của người dùng trong dự án này.
     * Ví dụ: "manager" | "developer" | "tester" | "designer"
     */
    public String role;

    /** Thời điểm gia nhập dự án (Unix timestamp milliseconds) */
    public String joinedAt;

    /** Constructor rỗng bắt buộc cho Room ORM */
    public ProjectMember() {}

    /**
     * Constructor tiện ích để thêm một thành viên vào dự án.
     *
     * @param projectId ID dự án
     * @param userId    ID người dùng
     * @param role      Vai trò trong dự án
     */
    public ProjectMember(int projectId, int userId, String role) {
        this.projectId = projectId;
        this.userId    = userId;
        this.role      = role;
        this.joinedAt  = String.valueOf(System.currentTimeMillis());
    }
}
