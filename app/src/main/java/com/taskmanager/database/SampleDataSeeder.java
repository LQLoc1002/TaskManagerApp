package com.taskmanager.database;

import android.content.Context;
import android.util.Log;
import com.taskmanager.utils.DateUtils;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * SampleDataSeeder - Khởi tạo dữ liệu mặc định khi ứng dụng chạy lần đầu
 *
 * Lớp này chỉ tạo tài khoản admin mặc định nếu cơ sở dữ liệu chưa có
 * người dùng nào. Được gọi từ SplashActivity khi khởi động ứng dụng.
 *
 * Lưu ý:
 * - Toàn bộ thao tác DB chạy trên background thread (ExecutorService)
 *   để không block UI thread.
 * - Callback onComplete được gọi sau khi hoàn thành (ngay cả khi có lỗi)
 *   để SplashActivity biết khi nào tiếp tục điều hướng.
 */
public class SampleDataSeeder {

    private static final String TAG = "SampleDataSeeder";

    /**
     * Kiểm tra database và tạo tài khoản admin mặc định nếu chưa có user nào.
     *
     * Phương thức này chạy bất đồng bộ trên background thread.
     * Tài khoản mặc định: username="admin", password="admin123"
     *
     * @param context    Android Context để lấy AppDatabase instance
     * @param onComplete Callback chạy trên CÙNG background thread sau khi hoàn thành.
     *                   SplashActivity cần dùng Handler để chuyển về main thread nếu cần
     *                   cập nhật UI từ callback này.
     */
    public static void seedIfEmpty(Context context, Runnable onComplete) {
        // Dùng single-thread executor để đảm bảo các thao tác DB tuần tự
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.execute(() -> {
            try {
                AppDatabase db = AppDatabase.getInstance(context);

                // Chỉ seed khi chưa có user nào trong DB
                if (db.userDao().getAllUsersSync().size() == 0) {
                    // Tạo tài khoản quản trị viên mặc định
                    com.taskmanager.model.User admin = new com.taskmanager.model.User();
                    admin.username  = "admin";
                    admin.password  = "admin123"; // Lưu ý: plaintext - chỉ phù hợp demo/local
                    admin.email     = "admin@taskmanager.com";
                    admin.fullName  = "Quản trị viên";
                    admin.role      = "admin";
                    admin.status    = "active";
                    admin.createdAt = DateUtils.now();
                    admin.updatedAt = DateUtils.now();
                    db.userDao().insert(admin);
                    Log.d(TAG, "Đã tạo tài khoản mặc định: admin / admin123");
                }

                // Gọi callback sau khi hoàn thành (dù có tạo user hay không)
                if (onComplete != null) onComplete.run();

            } catch (Exception e) {
                Log.e(TAG, "Lỗi khởi tạo dữ liệu", e);
                // Vẫn gọi callback để app không bị treo ở SplashActivity
                if (onComplete != null) onComplete.run();
            }
        });
        executor.shutdown();
    }
}
