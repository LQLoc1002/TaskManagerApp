package com.taskmanager.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.taskmanager.MainActivity;
import com.taskmanager.database.AppDatabase;
import com.taskmanager.databinding.ActivityLoginBinding;
import com.taskmanager.model.User;
import com.taskmanager.utils.SessionManager;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * LoginActivity - Màn hình đăng nhập
 *
 * Xác thực thông tin đăng nhập của người dùng bằng cách truy vấn Room DB.
 * Thao tác DB được thực hiện trên background thread (ExecutorService)
 * để không block UI thread (ANR).
 *
 * Luồng hoạt động:
 *  1. Người dùng nhập username + password → nhấn "Đăng nhập"
 *  2. Validate input (không được để trống)
 *  3. Truy vấn DB trên background thread (UserDao.login)
 *  4. Nếu tìm thấy user active → lưu session → mở MainActivity
 *  5. Nếu không tìm thấy → hiện Toast lỗi
 *
 * Điều hướng vào màn hình này:
 *  - SplashActivity (chưa đăng nhập hoặc session không hợp lệ)
 *  - RegisterActivity (nhấn "Đã có tài khoản? Đăng nhập")
 */
public class LoginActivity extends AppCompatActivity {

    /** View binding cho activity_login.xml */
    private ActivityLoginBinding binding;

    /** Instance DB để gọi UserDao */
    private AppDatabase db;

    /** Quản lý phiên đăng nhập */
    private SessionManager session;

    /**
     * ExecutorService single-thread để chạy thao tác DB bất đồng bộ.
     * Single-thread đảm bảo các thao tác DB tuần tự, tránh race condition.
     */
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db      = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        // Nhấn "Đăng nhập" → xác thực thông tin
        binding.btnLogin.setOnClickListener(v -> attemptLogin());

        // Nhấn "Đăng ký" → mở RegisterActivity
        binding.tvRegister.setOnClickListener(v ->
            startActivity(new Intent(this, RegisterActivity.class)));
    }

    /**
     * Xử lý logic đăng nhập:
     *  1. Validate input (username, password không trống)
     *  2. Disable nút đăng nhập để tránh nhấn nhiều lần
     *  3. Truy vấn DB trên background thread
     *  4. Cập nhật UI trên main thread sau khi có kết quả
     */
    private void attemptLogin() {
        String username = binding.etUsername.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        // Validate: kiểm tra input không rỗng trước khi truy vấn DB
        if (TextUtils.isEmpty(username)) {
            binding.etUsername.setError("Nhập tên đăng nhập");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            binding.etPassword.setError("Nhập mật khẩu");
            return;
        }

        // Disable nút để tránh submit nhiều lần trong khi đang xử lý
        binding.btnLogin.setEnabled(false);

        // Thao tác DB PHẢI chạy trên background thread (Room không cho phép trên main thread)
        executor.execute(() -> {
            // Gọi UserDao.login(): SELECT * FROM users WHERE username=? AND password=? LIMIT 1
            User user = db.userDao().login(username, password);

            // Cập nhật UI phải chạy lại trên main thread
            runOnUiThread(() -> {
                binding.btnLogin.setEnabled(true);

                if (user != null && "active".equals(user.status)) {
                    // Đăng nhập thành công: lưu session và vào màn hình chính
                    session.saveSession(user.id, user.username, user.fullName, user.role);
                    startActivity(new Intent(this, MainActivity.class));
                    finish(); // Đóng LoginActivity để không quay lại được bằng nút Back
                } else {
                    // Tài khoản không tồn tại, sai mật khẩu, hoặc bị inactive
                    Toast.makeText(this, "Sai tên đăng nhập hoặc mật khẩu!", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Giải phóng ExecutorService khi Activity bị hủy để tránh memory leak
        executor.shutdown();
    }
}
