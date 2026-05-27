package com.taskmanager.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Model: User (Người dùng)
 *
 * Lưu thông tin tài khoản người dùng trong ứng dụng, ánh xạ tới bảng "users".
 * Hệ thống có hai vai trò: "admin" (quản trị viên) và "member" (thành viên).
 *
 * Lưu ý bảo mật: Mật khẩu hiện được lưu dưới dạng plaintext trong SQLite local.
 * Trong môi trường production nên băm mật khẩu bằng bcrypt hoặc tương đương.
 *
 * Quan hệ:
 *  - User 1-N Task         : người dùng có thể được giao nhiều task
 *  - User 1-N ProjectMember: người dùng tham gia nhiều dự án
 *  - User 1-N Notification : người dùng nhận nhiều thông báo
 *  - User 1-N Schedule     : người dùng có nhiều lịch biểu
 */
@Entity(tableName = "users")
public class User {

    /** Khóa chính, tự động tăng */
    @PrimaryKey(autoGenerate = true)
    public int id;

    /** Tên đăng nhập, phải là duy nhất trong hệ thống */
    public String username;

    /** Địa chỉ email của người dùng */
    public String email;

    /** Mật khẩu (lưu plaintext trong DB local) */
    public String password;

    /** Họ và tên đầy đủ để hiển thị trên giao diện */
    public String fullName;

    /**
     * Vai trò của người dùng trong hệ thống.
     * Giá trị hợp lệ: "admin" | "member"
     */
    public String role;

    /**
     * Trạng thái tài khoản.
     * Giá trị hợp lệ: "active" | "inactive"
     * Chỉ tài khoản "active" mới được phép đăng nhập.
     */
    public String status;

    /** Thời điểm tạo tài khoản (Unix timestamp milliseconds) */
    public String createdAt;

    /** Thời điểm cập nhật thông tin lần cuối (Unix timestamp milliseconds) */
    public String updatedAt;

    /** Constructor rỗng bắt buộc cho Room ORM */
    public User() {}

    /**
     * Constructor tiện ích để tạo User mới.
     *
     * @param username Tên đăng nhập
     * @param email    Email
     * @param password Mật khẩu
     * @param fullName Họ tên đầy đủ
     * @param role     Vai trò: "admin" hoặc "member"
     */
    public User(String username, String email, String password, String fullName, String role) {
        this.username  = username;
        this.email     = email;
        this.password  = password;
        this.fullName  = fullName;
        this.role      = role;
        this.status    = "active"; // Tài khoản mới mặc định là active
        this.createdAt = String.valueOf(System.currentTimeMillis());
        this.updatedAt = String.valueOf(System.currentTimeMillis());
    }
}
