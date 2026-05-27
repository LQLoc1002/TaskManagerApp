package com.taskmanager.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.taskmanager.MainActivity;
import com.taskmanager.R;
import com.taskmanager.database.AppDatabase;
import com.taskmanager.database.SampleDataSeeder;
import com.taskmanager.model.User;
import com.taskmanager.utils.SessionManager;
import java.util.concurrent.Executors;

/**
 * SplashActivity - Màn hình khởi động (Splash Screen)
 *
 * Activity đầu tiên được mở khi ứng dụng khởi động. Thực hiện 3 nhiệm vụ:
 *  1. Hiển thị logo/splash trong ≥ 1.2 giây (trải nghiệm người dùng)
 *  2. Khởi tạo dữ liệu mặc định (tạo tài khoản admin nếu DB trống)
 *  3. Kiểm tra session → điều hướng về LoginActivity hoặc MainActivity
 *
 * Tất cả thao tác nặng chạy trên background thread, UI được cập nhật
 * thông qua Handler(Looper.getMainLooper()).
 *
 * Luồng điều hướng:
 *  - Chưa đăng nhập          → LoginActivity
 *  - Đã đăng nhập nhưng userId không còn trong DB → xóa session → LoginActivity
 *  - Đã đăng nhập hợp lệ    → MainActivity
 */
public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Toàn bộ logic khởi động chạy trên background thread
        Executors.newSingleThreadExecutor().execute(() -> {

            // Bước 1: Khởi tạo dữ liệu mặc định (chỉ chạy hiệu quả nếu DB trống)
            // Callback null vì chạy tuần tự trong cùng thread
            SampleDataSeeder.seedIfEmpty(this, null);

            // Bước 2: Đảm bảo hiển thị splash ít nhất 1.2 giây
            try { Thread.sleep(1200); } catch (InterruptedException ignored) {}

            // Bước 3: Kiểm tra trạng thái phiên đăng nhập
            SessionManager session = new SessionManager(this);

            if (!session.isLoggedIn()) {
                // Chưa đăng nhập → về LoginActivity
                goTo(LoginActivity.class);
                return;
            }

            // Bước 4: Xác minh userId trong session vẫn tồn tại trong DB
            // (tránh trường hợp DB bị reset nhưng session SharedPreferences vẫn còn)
            AppDatabase db = AppDatabase.getInstance(this);
            User user = db.userDao().getUserByIdSync(session.getUserId());

            if (user == null) {
                // User không còn trong DB (ví dụ DB bị xóa khi nâng cấp version)
                session.clearSession(); // Xóa session không hợp lệ
                goTo(LoginActivity.class);
            } else {
                // Session hợp lệ → vào màn hình chính
                goTo(MainActivity.class);
            }
        });
    }

    /**
     * Điều hướng đến Activity chỉ định trên Main Thread và đóng SplashActivity.
     *
     * Dùng Handler(mainLooper) vì startActivity() phải được gọi trên UI thread.
     * finish() để SplashActivity không nằm trong back stack.
     *
     * @param cls Activity đích cần mở
     */
    private void goTo(Class<?> cls) {
        new Handler(Looper.getMainLooper()).post(() -> {
            startActivity(new Intent(this, cls));
            finish(); // Xóa SplashActivity khỏi back stack
        });
    }
}
