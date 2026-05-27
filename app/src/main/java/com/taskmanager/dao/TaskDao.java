package com.taskmanager.dao;

import androidx.lifecycle.LiveData;
import androidx.room.*;
import com.taskmanager.model.Task;
import java.util.List;

/**
 * TaskDao - Data Access Object cho bảng tasks
 *
 * Định nghĩa toàn bộ các thao tác CRUD và truy vấn dữ liệu cho Task.
 * Room tự động sinh code thực thi cho các phương thức này dựa trên annotation.
 *
 * Quy tắc sử dụng:
 *  - Phương thức trả về LiveData: quan sát theo thời gian thực, phải gọi từ main thread,
 *    Room tự xử lý background query.
 *  - Phương thức trả về kiểu đồng bộ (Sync): PHẢI gọi từ background thread,
 *    KHÔNG được gọi trực tiếp từ UI thread (gây NetworkOnMainThreadException).
 */
@Dao
public interface TaskDao {

    // ===== WRITE OPERATIONS =====

    /**
     * Thêm một Task mới vào DB.
     * @return ID tự sinh của task vừa được insert (dùng để update deadlineId sau)
     */
    @Insert
    long insert(Task task);

    /**
     * Cập nhật toàn bộ thông tin một Task đã tồn tại (dựa theo id).
     */
    @Update
    void update(Task task);

    /**
     * Xóa một Task khỏi DB (dựa theo id).
     */
    @Delete
    void delete(Task task);

    // ===== READ - LiveData (realtime, dùng cho UI) =====

    /**
     * Lấy một Task theo ID, trả về LiveData để tự động cập nhật UI.
     * Dùng trong TaskDetailActivity để hiển thị chi tiết task.
     *
     * @param id ID task cần lấy
     */
    @Query("SELECT * FROM tasks WHERE id = :id")
    LiveData<Task> getTaskById(int id);

    /**
     * Lấy tất cả task được giao cho một người dùng (sắp xếp mới nhất lên đầu).
     * Dùng trong TaskFragment để hiển thị danh sách task của người đang đăng nhập.
     *
     * @param userId ID người dùng được giao task
     */
    @Query("SELECT * FROM tasks WHERE usersId = :userId ORDER BY createdAt DESC")
    LiveData<List<Task>> getTasksByUser(int userId);

    /**
     * Lấy tất cả task thuộc một dự án.
     * Dùng trong ProjectDetailActivity để hiển thị task của dự án.
     *
     * @param projectId ID dự án
     */
    @Query("SELECT * FROM tasks WHERE projectsId = :projectId ORDER BY createdAt DESC")
    LiveData<List<Task>> getTasksByProject(int projectId);

    /**
     * Lấy task theo trạng thái của một người dùng.
     * Dùng trong TaskFragment khi người dùng lọc theo trạng thái (spinner filter).
     *
     * @param status Trạng thái: "todo" / "in_progress" / "done" / "cancelled"
     * @param userId ID người dùng
     */
    @Query("SELECT * FROM tasks WHERE status = :status AND usersId = :userId ORDER BY createdAt DESC")
    LiveData<List<Task>> getTasksByStatus(String status, int userId);

    /**
     * Lấy task theo mức độ ưu tiên của một người dùng.
     *
     * @param priority Mức ưu tiên: "low" / "medium" / "high" / "critical"
     * @param userId   ID người dùng
     */
    @Query("SELECT * FROM tasks WHERE priority = :priority AND usersId = :userId ORDER BY createdAt DESC")
    LiveData<List<Task>> getTasksByPriority(String priority, int userId);

    /**
     * Lấy các task cá nhân (không thuộc dự án nào) của người dùng.
     * projectsId IS NULL: task không gắn với dự án.
     *
     * @param userId ID người dùng
     */
    @Query("SELECT * FROM tasks WHERE projectsId IS NULL AND usersId = :userId ORDER BY createdAt DESC")
    LiveData<List<Task>> getPersonalTasks(int userId);

    /**
     * Lấy tất cả task mà người dùng có thể truy cập:
     * - Task được giao trực tiếp cho user (usersId = userId)
     * - Task thuộc dự án mà user là thành viên (qua bảng project_members)
     *
     * @param userId ID người dùng
     */
    @Query("SELECT * FROM tasks WHERE usersId = :userId " +
           "OR projectsId IN (SELECT projectId FROM project_members WHERE userId = :userId) " +
           "ORDER BY createdAt DESC")
    LiveData<List<Task>> getAllAccessibleTasks(int userId);

    // ===== READ - Synchronous (chỉ dùng trên background thread) =====

    /**
     * Lấy Task theo ID đồng bộ (blocking).
     * PHẢI gọi từ background thread. Dùng trong các thao tác xử lý
     * như cập nhật deadlineId sau khi insert task.
     *
     * @param id ID task
     */
    @Query("SELECT * FROM tasks WHERE id = :id")
    Task getTaskByIdSync(int id);

    /**
     * Lấy tất cả task của dự án đồng bộ (blocking).
     * Dùng để tính tiến độ dự án từ background thread.
     *
     * @param projectId ID dự án
     */
    @Query("SELECT * FROM tasks WHERE projectsId = :projectId")
    List<Task> getTasksByProjectSync(int projectId);

    // ===== STATISTICS =====

    /**
     * Đếm số task đã hoàn thành của người dùng.
     * Dùng để hiển thị thống kê trong ProfileActivity.
     *
     * @param userId ID người dùng
     * @return Số task có status = "done"
     */
    @Query("SELECT COUNT(*) FROM tasks WHERE usersId = :userId AND status = 'done'")
    int getCompletedCount(int userId);

    /**
     * Đếm số task đang chờ/đang làm của người dùng.
     * Dùng để hiển thị thống kê trong ProfileActivity.
     *
     * @param userId ID người dùng
     * @return Số task chưa hoàn thành và chưa hủy
     */
    @Query("SELECT COUNT(*) FROM tasks WHERE usersId = :userId AND status != 'done' AND status != 'cancelled'")
    int getPendingCount(int userId);

    // ===== PARTIAL UPDATES =====

    /**
     * Cập nhật chỉ trường status và updatedAt của task (hiệu quả hơn @Update toàn bộ).
     * Dùng trong TaskDetailActivity khi người dùng thay đổi trạng thái task.
     *
     * @param taskId    ID task cần cập nhật
     * @param status    Trạng thái mới
     * @param updatedAt Timestamp hiện tại (DateUtils.now())
     */
    @Query("UPDATE tasks SET status = :status, updatedAt = :updatedAt WHERE id = :taskId")
    void updateStatus(int taskId, String status, String updatedAt);

    /**
     * Cập nhật chỉ trường deadlineId của task.
     * Dùng sau khi insert Deadline mới để liên kết với task.
     *
     * @param taskId     ID task
     * @param deadlineId ID deadline vừa tạo
     * @param updatedAt  Timestamp hiện tại
     */
    @Query("UPDATE tasks SET deadlineId = :deadlineId, updatedAt = :updatedAt WHERE id = :taskId")
    void updateDeadlineId(int taskId, int deadlineId, String updatedAt);
}
