package com.taskmanager.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.taskmanager.model.Notification;
import java.util.List;

/**
 * NotificationDao - Data Access Object cho bảng notifications
 *
 * Quản lý thông báo trong ứng dụng: đọc, đánh dấu đã đọc, đếm chưa đọc.
 * LiveData được dùng rộng rãi để badge và danh sách thông báo tự cập nhật.
 */
@Dao
public interface NotificationDao {

    /** Thêm thông báo mới vào DB */
    @Insert
    long insert(Notification notification);

    /** Cập nhật thông báo (ít dùng, thường chỉ dùng markRead) */
    @Update
    void update(Notification notification);

    /** Xóa thông báo */
    @Delete
    void delete(Notification notification);

    /**
     * Lấy tất cả thông báo của user, sắp xếp theo ID giảm dần (mới nhất lên đầu).
     *
     * Lý do dùng ORDER BY id DESC thay vì sentAt DESC:
     * sentAt lưu dạng String timestamp → so sánh string có thể sai thứ tự.
     * id là autoincrement → phản ánh đúng thứ tự insert.
     *
     * Dùng trong NotificationFragment để hiển thị toàn bộ thông báo.
     */
    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY id DESC")
    LiveData<List<Notification>> getNotificationsByUser(int userId);

    /**
     * Lấy các thông báo chưa đọc của user.
     * Dùng khi cần hiển thị riêng danh sách chưa đọc.
     */
    @Query("SELECT * FROM notifications WHERE userId = :userId AND isRead = 0 ORDER BY id DESC")
    LiveData<List<Notification>> getUnreadNotifications(int userId);

    /**
     * Đếm số thông báo chưa đọc dạng LiveData.
     * Dùng trong MainActivity để hiển thị/xóa badge trên tab Notifications.
     * Tự động cập nhật khi có thông báo mới hoặc người dùng đọc thông báo.
     *
     * @param userId ID người dùng
     * @return LiveData<Integer> số thông báo chưa đọc (0 nếu không có)
     */
    @Query("SELECT COUNT(*) FROM notifications WHERE userId = :userId AND isRead = 0")
    LiveData<Integer> getUnreadCount(int userId);

    /**
     * Đánh dấu một thông báo là đã đọc (isRead = 1).
     * Gọi khi người dùng nhấn vào một thông báo cụ thể.
     *
     * @param id ID thông báo cần đánh dấu
     */
    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    void markRead(int id);

    /**
     * Đánh dấu tất cả thông báo của user là đã đọc.
     * Gọi khi người dùng nhấn nút "Đánh dấu tất cả đã đọc" trong NotificationFragment.
     *
     * @param userId ID người dùng
     */
    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId")
    void markAllRead(int userId);

    /**
     * Lấy thông báo chưa đọc theo taskId và loại (blocking).
     * Dùng để tránh tạo thông báo trùng lặp khi task được cập nhật nhiều lần.
     *
     * @param taskId ID task
     * @param type   Loại thông báo (ví dụ: "task_assigned")
     * @return Danh sách thông báo chưa đọc của task với loại đó
     */
    @Query("SELECT * FROM notifications WHERE taskId = :taskId AND type = :type AND isRead = 0")
    List<Notification> getUnreadNotificationsByTaskAndTypeSync(int taskId, String type);
}
