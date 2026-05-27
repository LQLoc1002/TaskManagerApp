package com.taskmanager;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.badge.BadgeDrawable;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.taskmanager.databinding.ActivityMainBinding;
import com.taskmanager.ui.auth.LoginActivity;
import com.taskmanager.ui.notification.NotificationFragment;
import com.taskmanager.ui.profile.ProfileActivity;
import com.taskmanager.ui.project.ProjectFragment;
import com.taskmanager.ui.resource.ResourceFragment;
import com.taskmanager.ui.schedule.ScheduleFragment;
import com.taskmanager.ui.task.TaskFragment;
import com.taskmanager.utils.NotificationHelper;
import com.taskmanager.utils.SessionManager;
import com.taskmanager.database.AppDatabase;

/**
 * MainActivity - Màn hình chính của ứng dụng
 *
 * Activity trung tâm chứa BottomNavigationView để điều hướng giữa 5 tab:
 *  1. Tasks (nav_tasks)        → TaskFragment
 *  2. Projects (nav_projects)  → ProjectFragment
 *  3. Schedule (nav_schedule)  → ScheduleFragment
 *  4. Notifications (nav_notif)→ NotificationFragment
 *  5. Resources (nav_resource) → ResourceFragment
 *
 * Chức năng bổ sung:
 *  - Hiển thị badge số thông báo chưa đọc trên tab Notifications (LiveData)
 *  - Menu toolbar: xem thông tin tài khoản, chỉnh sửa hồ sơ, đăng xuất
 *
 * Yêu cầu: Người dùng phải đã đăng nhập (SplashActivity kiểm tra trước khi vào đây).
 */
public class MainActivity extends AppCompatActivity {

    /** View binding tương ứng với activity_main.xml */
    private ActivityMainBinding binding;

    /** Quản lý phiên đăng nhập (đọc userId, fullName, role) */
    private SessionManager session;

    /** Instance cơ sở dữ liệu để observe thông báo chưa đọc */
    private AppDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        session = new SessionManager(this);
        db      = AppDatabase.getInstance(this);

        // Cấu hình Toolbar: tiêu đề và tên người dùng
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Quản lý Công việc");
            getSupportActionBar().setSubtitle(session.getFullName()); // Tên người đang đăng nhập
        }

        // Tạo Notification Channel ngay khi vào app (an toàn khi gọi nhiều lần)
        NotificationHelper.createNotificationChannel(this);

        // Mặc định hiển thị TaskFragment khi mở app lần đầu
        if (savedInstanceState == null) loadFragment(new TaskFragment());

        // Xử lý sự kiện chọn tab BottomNavigationView
        binding.bottomNav.setOnItemSelectedListener(item -> {
            Fragment f  = null;
            int id      = item.getItemId();
            if      (id == R.id.nav_tasks)    f = new TaskFragment();
            else if (id == R.id.nav_projects) f = new ProjectFragment();
            else if (id == R.id.nav_schedule) f = new ScheduleFragment();
            else if (id == R.id.nav_notif) {
                f = new NotificationFragment();
                clearNotifBadge(); // Xóa badge khi người dùng mở tab thông báo
            }
            else if (id == R.id.nav_resource) f = new ResourceFragment();
            if (f != null) loadFragment(f);
            return true;
        });

        // Bắt đầu observe số thông báo chưa đọc để hiển thị badge
        observeUnreadCount();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Observe lại khi quay về từ ProfileActivity hoặc các màn hình khác
        // để badge luôn cập nhật đúng
        observeUnreadCount();
    }

    /**
     * Theo dõi số lượng thông báo chưa đọc bằng LiveData.
     * Tự động cập nhật badge trên tab Notifications khi có thay đổi.
     *
     * BadgeDrawable hiển thị số đỏ góc trên-phải icon nav_notif.
     * Badge bị xóa khi count = 0 hoặc khi người dùng mở tab Notifications.
     */
    private void observeUnreadCount() {
        int userId = session.getUserId();
        // LiveData<Integer>: tự động cập nhật UI khi DB thay đổi (Room + LiveData)
        db.notificationDao().getUnreadCount(userId).observe(this, count -> {
            if (count != null && count > 0) {
                // Hiển thị badge với số lượng và màu đỏ
                BadgeDrawable badge = binding.bottomNav.getOrCreateBadge(R.id.nav_notif);
                badge.setVisible(true);
                badge.setNumber(count);
                badge.setBackgroundColor(0xFFE53935); // Material Red 600
            } else {
                // Xóa badge khi không còn thông báo chưa đọc
                binding.bottomNav.removeBadge(R.id.nav_notif);
            }
        });
    }

    /**
     * Xóa badge thông báo khỏi tab nav_notif.
     * Được gọi khi người dùng nhấn vào tab Notifications.
     */
    private void clearNotifBadge() {
        binding.bottomNav.removeBadge(R.id.nav_notif);
    }

    /**
     * Thay thế nội dung fragment_container bằng Fragment được chỉ định.
     * Dùng replace() thay add() để chỉ giữ một fragment tại một thời điểm.
     *
     * @param f Fragment cần hiển thị
     */
    private void loadFragment(Fragment f) {
        getSupportFragmentManager().beginTransaction()
            .replace(R.id.fragment_container, f)
            .commit();
    }

    /** Inflate menu toolbar từ res/menu/menu_main.xml */
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    /**
     * Xử lý sự kiện nhấn item trên toolbar menu.
     * action_user_menu: mở dialog thông tin tài khoản / đăng xuất.
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_user_menu) {
            showUserMenu();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /**
     * Hiển thị dialog menu tài khoản với 3 tùy chọn:
     *  [0] Xem tên và vai trò (chỉ đọc)
     *  [1] Chỉnh sửa thông tin → mở ProfileActivity
     *  [2] Đăng xuất → xóa session và quay về LoginActivity
     */
    private void showUserMenu() {
        String name = session.getFullName();
        String role = "admin".equals(session.getRole()) ? "Quản trị viên" : "Thành viên";
        String[] options = {
            "👤 " + name + " (" + role + ")",
            "✏️ Chỉnh sửa thông tin",
            "🔓 Đăng xuất"
        };

        new AlertDialog.Builder(this)
            .setTitle("Tài khoản")
            .setItems(options, (dialog, which) -> {
                if (which == 1) {
                    // Mở màn hình chỉnh sửa hồ sơ
                    startActivity(new Intent(this, ProfileActivity.class));
                } else if (which == 2) {
                    // Xác nhận trước khi đăng xuất
                    new AlertDialog.Builder(this)
                        .setTitle("Đăng xuất")
                        .setMessage("Bạn có chắc muốn đăng xuất không?")
                        .setPositiveButton("Đăng xuất", (d, w) -> {
                            session.clearSession(); // Xóa SharedPreferences session
                            Intent intent = new Intent(this, LoginActivity.class);
                            // FLAG_CLEAR_TASK: xóa toàn bộ back stack, không thể quay lại
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
                }
            })
            .show();
    }
}
