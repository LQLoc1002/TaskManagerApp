package com.taskmanager.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.taskmanager.model.Deadline;
import java.util.List;

/**
 * DeadlineDao - Data Access Object cho bảng deadlines
 *
 * Quản lý hạn chót của task: tạo, cập nhật, truy vấn để hiển thị
 * và lên lịch nhắc nhở bằng AlarmManager.
 */
@Dao
public interface DeadlineDao {

    /**
     * Thêm deadline mới.
     * @return ID tự sinh của deadline (dùng làm requestCode cho AlarmManager)
     */
    @Insert
    long insert(Deadline deadline);

    /** Cập nhật deadline */
    @Update
    void update(Deadline deadline);

    /** Xóa deadline */
    @Delete
    void delete(Deadline deadline);

    /**
     * Lấy deadline theo ID đồng bộ (blocking).
     * Dùng khi cần thông tin deadline trong background thread.
     */
    @Query("SELECT * FROM deadlines WHERE id = :id")
    Deadline getDeadlineByIdSync(int id);

    /**
     * Lấy tất cả deadline của người dùng được giao (không phải người tạo),
     * sắp xếp theo thời hạn tăng dần (deadline gần nhất lên đầu).
     *
     * Điều kiện d.userId = :userId: chỉ lấy deadline của task mà user là
     * người ĐƯỢC GIAO (usersId), không phải người tạo (createdBy) giao cho người khác.
     * JOIN với tasks để đảm bảo deadline thuộc về task hợp lệ.
     *
     * Dùng trong ScheduleFragment để hiển thị lịch deadline của người dùng.
     */
    @Query("SELECT d.* FROM deadlines d " +
           "INNER JOIN tasks t ON d.taskId = t.id " +
           "WHERE d.userId = :userId " +
           "ORDER BY d.dueDateTime ASC")
    LiveData<List<Deadline>> getDeadlinesByUser(int userId);

    /**
     * Lấy deadline đầu tiên của task (LiveData, dùng cho UI).
     * Mỗi task thường chỉ có một deadline; lấy cái sớm nhất.
     * Dùng trong TaskDetailActivity để hiển thị deadline của task.
     *
     * @param taskId ID task
     */
    @Query("SELECT * FROM deadlines WHERE taskId = :taskId ORDER BY dueDateTime ASC LIMIT 1")
    LiveData<Deadline> getDeadlineByTask(int taskId);

    /**
     * Lấy deadline đầu tiên của task đồng bộ (blocking).
     * Dùng trong background thread để lên lịch AlarmManager.
     *
     * @param taskId ID task
     */
    @Query("SELECT * FROM deadlines WHERE taskId = :taskId ORDER BY dueDateTime ASC LIMIT 1")
    Deadline getDeadlineByTaskSync(int taskId);

    /**
     * Lấy tất cả deadline của task đồng bộ (cho task có nhiều hạn chót).
     * Dùng khi cần xử lý tất cả deadline của một task (ít dùng).
     *
     * @param taskId ID task
     */
    @Query("SELECT * FROM deadlines WHERE taskId = :taskId ORDER BY dueDateTime ASC")
    List<Deadline> getAllDeadlinesByTaskSync(int taskId);

    /**
     * Lấy tất cả deadline đang chờ và chưa gửi thông báo.
     * Dùng trong BootReceiver để đặt lại alarm sau khi reboot thiết bị.
     *
     * @return Danh sách deadline cần lên lịch alarm
     */
    @Query("SELECT * FROM deadlines WHERE status = 'pending' AND isNotified = 0")
    List<Deadline> getPendingUnnotifiedDeadlines();

    /**
     * Đánh dấu deadline đã gửi thông báo (isNotified = 1).
     * Gọi trong NotificationReceiver sau khi hiển thị thông báo.
     *
     * @param id ID deadline
     */
    @Query("UPDATE deadlines SET isNotified = 1 WHERE id = :id")
    void markNotified(int id);

    /**
     * Cập nhật trạng thái deadline.
     *
     * @param id     ID deadline
     * @param status Trạng thái mới: "pending" / "completed" / "overdue"
     */
    @Query("UPDATE deadlines SET status = :status WHERE id = :id")
    void updateStatus(int id, String status);

    /**
     * Cập nhật thời gian và reset trạng thái nhắc nhở của deadline.
     * Reset isNotified = 0 và status = "pending" để alarm được lên lịch lại.
     * Gọi khi người dùng chỉnh sửa thời hạn trong AddEditTaskActivity.
     *
     * @param id             ID deadline
     * @param dueDateTime    Thời hạn mới (timestamp ms)
     * @param reminderOffset Số phút nhắc trước khi hết hạn (mới)
     */
    @Query("UPDATE deadlines SET dueDateTime = :dueDateTime, reminderOffset = :reminderOffset, " +
           "isNotified = 0, status = 'pending' WHERE id = :id")
    void updateDateTime(int id, String dueDateTime, int reminderOffset);

    /**
     * Xóa tất cả deadline của một task.
     * Gọi khi xóa task hoặc trước khi tạo lại deadline mới.
     *
     * @param taskId ID task
     */
    @Query("DELETE FROM deadlines WHERE taskId = :taskId")
    void deleteByTask(int taskId);
}
