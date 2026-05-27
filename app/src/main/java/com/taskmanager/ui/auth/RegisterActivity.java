package com.taskmanager.ui.auth;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.taskmanager.database.AppDatabase;
import com.taskmanager.databinding.ActivityRegisterBinding;
import com.taskmanager.model.User;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * RegisterActivity - Màn hình đăng ký tài khoản mới
 *
 * Cho phép người dùng tạo tài khoản mới với vai trò "member".
 * Kiểm tra username trùng lặp trong DB trước khi tạo tài khoản.
 * Tài khoản "admin" chỉ được tạo qua SampleDataSeeder khi khởi động.
 *
 * Validate phía client:
 *  - Tất cả trường không được rỗng
 *  - Mật khẩu ≥ 6 ký tự
 *  - Xác nhận mật khẩu phải khớp
 *
 * Validate phía DB:
 *  - Username không được trùng với tài khoản hiện có
 *
 * Sau khi đăng ký thành công: tự động quay về LoginActivity (finish()).
 */
public class RegisterActivity extends AppCompatActivity {

    /** View binding cho activity_register.xml */
    private ActivityRegisterBinding binding;

    /** Instance DB để gọi UserDao */
    private AppDatabase db;

    /** ExecutorService cho thao tác DB bất đồng bộ */
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);

        // Nhấn "Đăng ký" → xử lý đăng ký
        binding.btnRegister.setOnClickListener(v -> attemptRegister());

        // Nhấn "Đã có tài khoản" → quay về LoginActivity
        binding.tvLogin.setOnClickListener(v -> finish());
    }

    /**
     * Xử lý logic đăng ký:
     *  1. Lấy dữ liệu từ các EditText
     *  2. Validate input (client-side)
     *  3. Kiểm tra username trùng lặp trong DB (background thread)
     *  4. Tạo User mới và insert vào DB
     *  5. Thông báo thành công và quay về LoginActivity
     */
    private void attemptRegister() {
        // Lấy và trim dữ liệu từ form
        String fullName = binding.etFullName.getText().toString().trim();
        String username = binding.etUsername.getText().toString().trim();
        String email    = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String confirm  = binding.etConfirmPassword.getText().toString().trim();

        // Validate từng trường - dùng early return để tránh nesting sâu
        if (TextUtils.isEmpty(fullName)) { binding.etFullName.setError("Nhập họ tên"); return; }
        if (TextUtils.isEmpty(username)) { binding.etUsername.setError("Nhập tên đăng nhập"); return; }
        if (TextUtils.isEmpty(email))    { binding.etEmail.setError("Nhập email"); return; }
        if (TextUtils.isEmpty(password)) { binding.etPassword.setError("Nhập mật khẩu"); return; }
        if (!password.equals(confirm))   { binding.etConfirmPassword.setError("Mật khẩu không khớp"); return; }
        if (password.length() < 6)       { binding.etPassword.setError("Mật khẩu tối thiểu 6 ký tự"); return; }

        // Disable nút để tránh submit nhiều lần
        binding.btnRegister.setEnabled(false);

        executor.execute(() -> {
            // Kiểm tra username đã tồn tại chưa (SELECT ... WHERE username = ?)
            User existing = db.userDao().getUserByUsername(username);
            if (existing != null) {
                // Username đã tồn tại → báo lỗi trên UI thread
                runOnUiThread(() -> {
                    binding.btnRegister.setEnabled(true);
                    binding.etUsername.setError("Tên đăng nhập đã tồn tại");
                });
                return;
            }

            // Tạo User mới với role mặc định là "member"
            // Admin chỉ được tạo qua SampleDataSeeder hoặc trực tiếp trong DB
            User user = new User(username, email, password, fullName, "member");
            db.userDao().insert(user);

            // Thông báo thành công và đóng màn hình đăng ký
            runOnUiThread(() -> {
                Toast.makeText(this, "Đăng ký thành công! Hãy đăng nhập.", Toast.LENGTH_SHORT).show();
                finish(); // Quay về LoginActivity
            });
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdown(); // Giải phóng thread pool
    }
}
