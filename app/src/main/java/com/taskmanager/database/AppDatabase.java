package com.taskmanager.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.taskmanager.dao.*;
import com.taskmanager.model.*;

/**
 * AppDatabase - Cơ sở dữ liệu Room của ứng dụng (Singleton)
 *
 * Lớp trung tâm quản lý toàn bộ SQLite thông qua thư viện Room (Android Jetpack).
 * Chỉ có một instance duy nhất trong suốt vòng đời ứng dụng.
 *
 * Các bảng: users, tasks, projects, project_members, deadlines,
 *            schedules, task_progress, notifications, resources,
 *            group_chats, task_resources
 *
 * Version hiện tại: 7
 * Khi thay đổi schema (thêm cột, bảng...): tăng version và thêm Migration.
 * fallbackToDestructiveMigration() hiện được dùng → xóa DB khi migrate.
 */
@Database(
    entities = {
        User.class, Task.class, Project.class, ProjectMember.class,
        Deadline.class, Schedule.class, TaskProgress.class,
        Notification.class, Resource.class, GroupChat.class,
        TaskResource.class
    },
    version = 7,
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    /** Instance Singleton, volatile đảm bảo visibility giữa các thread */
    private static volatile AppDatabase INSTANCE;

    // ===== DAO Accessors =====
    // Room tự sinh code cho các phương thức abstract này.

    /** Truy cập DAO bảng users */
    public abstract UserDao userDao();
    /** Truy cập DAO bảng tasks */
    public abstract TaskDao taskDao();
    /** Truy cập DAO bảng projects */
    public abstract ProjectDao projectDao();
    /** Truy cập DAO bảng project_members */
    public abstract ProjectMemberDao projectMemberDao();
    /** Truy cập DAO bảng deadlines */
    public abstract DeadlineDao deadlineDao();
    /** Truy cập DAO bảng schedules */
    public abstract ScheduleDao scheduleDao();
    /** Truy cập DAO bảng task_progress */
    public abstract TaskProgressDao taskProgressDao();
    /** Truy cập DAO bảng notifications */
    public abstract NotificationDao notificationDao();
    /** Truy cập DAO bảng resources */
    public abstract ResourceDao resourceDao();
    /** Truy cập DAO bảng group_chats */
    public abstract GroupChatDao groupChatDao();
    /** Truy cập DAO bảng task_resources */
    public abstract TaskResourceDao taskResourceDao();

    /**
     * Lấy instance AppDatabase duy nhất (Double-Checked Locking Singleton).
     *
     * Thread-safe: dùng synchronized + kiểm tra null 2 lần.
     * Luôn truyền applicationContext để tránh memory leak.
     *
     * @param context Context (Activity, Fragment, Service đều được)
     * @return Instance AppDatabase duy nhất
     */
    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(), // tránh leak
                            AppDatabase.class,
                            "task_manager.db")
                        // Xóa & tạo lại DB khi version tăng (mất dữ liệu cũ).
                        // Production: thay bằng addMigrations(...) để giữ dữ liệu.
                        .fallbackToDestructiveMigration()
                        .build();
                }
            }
        }
        return INSTANCE;
    }
}
