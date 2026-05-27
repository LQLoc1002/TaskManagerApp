package com.taskmanager.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.taskmanager.model.User;
import java.util.List;

/**
 * UserDao - Data Access Object cho bảng users
 *
 * Cung cấp các thao tác CRUD và truy vấn người dùng.
 * Đặc biệt có phương thức login() để xác thực đăng nhập.
 */
@Dao
public interface UserDao {

    /** Thêm user mới. @return ID tự sinh của user */
    @Insert
    long insert(User user);

    /** Cập nhật thông tin user (dựa vào id) */
    @Update
    void update(User user);

    /** Xóa user khỏi DB */
    @Delete
    void delete(User user);

    /**
     * Lấy user theo ID dạng LiveData (realtime).
     * Dùng trong ProfileActivity để hiển thị thông tin người dùng.
     */
    @Query("SELECT * FROM users WHERE id = :id")
    LiveData<User> getUserById(int id);

    /**
     * Lấy user theo ID đồng bộ (blocking, dùng trên background thread).
     * Dùng trong SplashActivity để xác minh session còn hợp lệ.
     */
    @Query("SELECT * FROM users WHERE id = :id")
    User getUserByIdSync(int id);

    /**
     * Xác thực đăng nhập: tìm user khớp cả username và password.
     *
     * Lưu ý bảo mật: so sánh password plaintext. Chỉ phù hợp với
     * ứng dụng local demo. Production cần hàm băm (bcrypt, PBKDF2).
     *
     * @param username Tên đăng nhập
     * @param password Mật khẩu plaintext
     * @return User nếu khớp, null nếu không tìm thấy
     */
    @Query("SELECT * FROM users WHERE username = :username AND password = :password LIMIT 1")
    User login(String username, String password);

    /**
     * Tìm user theo username (kiểm tra trùng lặp khi đăng ký).
     *
     * @param username Tên đăng nhập cần kiểm tra
     * @return User nếu tồn tại, null nếu username chưa được dùng
     */
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    User getUserByUsername(String username);

    /**
     * Tìm user theo email.
     * Dùng để kiểm tra email trùng lặp (chưa implement trong UI hiện tại).
     */
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    User getUserByEmail(String email);

    /**
     * Lấy tất cả user có status = "active" dạng LiveData.
     * Dùng trong AddEditTaskActivity để hiển thị danh sách người có thể được giao task.
     */
    @Query("SELECT * FROM users WHERE status = 'active'")
    LiveData<List<User>> getAllActiveUsers();

    /**
     * Lấy toàn bộ user đồng bộ (blocking).
     * Dùng trong SampleDataSeeder để kiểm tra DB có trống không.
     */
    @Query("SELECT * FROM users")
    List<User> getAllUsersSync();
}
