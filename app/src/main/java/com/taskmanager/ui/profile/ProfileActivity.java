package com.taskmanager.ui.profile;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.taskmanager.database.AppDatabase;
import com.taskmanager.databinding.ActivityProfileBinding;
import com.taskmanager.model.User;
import com.taskmanager.utils.DateUtils;
import com.taskmanager.utils.SessionManager;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProfileActivity extends AppCompatActivity {
    private ActivityProfileBinding binding;
    private AppDatabase db;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private User currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Thông tin cá nhân");
        }

        loadProfile();
        binding.btnSave.setOnClickListener(v -> saveProfile());
    }

    private void loadProfile() {
        int userId = session.getUserId();
        db.userDao().getUserById(userId).observe(this, user -> {
            if (user == null) return;
            currentUser = user;
            binding.tvUsername.setText("@" + user.username);
            binding.etFullName.setText(user.fullName);
            binding.etEmail.setText(user.email);
            binding.tvRole.setText("manager".equals(user.role) ? "👑 Quản trị viên" : "👤 Thành viên");
            binding.tvCreatedAt.setText("Tạo lúc: " + DateUtils.formatTimestamp(user.createdAt));

            executor.execute(() -> {
                int done    = db.taskDao().getCompletedCount(userId);
                int pending = db.taskDao().getPendingCount(userId);
                runOnUiThread(() -> {
                    binding.tvTasksDone.setText(String.valueOf(done));
                    binding.tvTasksPending.setText(String.valueOf(pending));
                });
            });
        });
    }

    private void saveProfile() {
        String fullName     = binding.etFullName.getText().toString().trim();
        String email        = binding.etEmail.getText().toString().trim();
        String oldPass      = binding.etOldPassword.getText().toString().trim();
        String newPass      = binding.etNewPassword.getText().toString().trim();
        String confirmPass  = binding.etConfirmPassword.getText().toString().trim();

        if (fullName.isEmpty()) { binding.etFullName.setError("Nhập họ tên"); return; }
        if (email.isEmpty())    { binding.etEmail.setError("Nhập email"); return; }

        // Kiểm tra logic đổi mật khẩu
        boolean wantsChangePassword = !oldPass.isEmpty() || !newPass.isEmpty() || !confirmPass.isEmpty();

        if (wantsChangePassword) {
            if (oldPass.isEmpty()) {
                binding.etOldPassword.setError("Nhập mật khẩu cũ");
                return;
            }
            if (newPass.isEmpty()) {
                binding.etNewPassword.setError("Nhập mật khẩu mới");
                return;
            }
            if (newPass.length() < 6) {
                binding.etNewPassword.setError("Mật khẩu tối thiểu 6 ký tự");
                return;
            }
            if (!newPass.equals(confirmPass)) {
                binding.etConfirmPassword.setError("Xác nhận mật khẩu không khớp");
                return;
            }
        }

        executor.execute(() -> {
            if (currentUser == null) return;

            if (wantsChangePassword) {
                // Kiểm tra mật khẩu cũ
                if (!oldPass.equals(currentUser.password)) {
                    runOnUiThread(() ->
                        binding.etOldPassword.setError("Mật khẩu cũ không đúng"));
                    return;
                }
                currentUser.password = newPass;
            }

            currentUser.fullName  = fullName;
            currentUser.email     = email;
            currentUser.updatedAt = DateUtils.now();
            db.userDao().update(currentUser);

            session.saveSession(currentUser.id, currentUser.username,
                currentUser.fullName, currentUser.role);

            runOnUiThread(() -> {
                // Xóa các trường mật khẩu
                binding.etOldPassword.setText("");
                binding.etNewPassword.setText("");
                binding.etConfirmPassword.setText("");
                Toast.makeText(this, "Lưu thành công!", Toast.LENGTH_SHORT).show();
            });
        });
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
    @Override
    protected void onDestroy() { super.onDestroy(); executor.shutdown(); }
}
