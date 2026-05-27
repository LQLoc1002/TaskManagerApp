package com.taskmanager.ui.project;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.taskmanager.database.AppDatabase;
import com.taskmanager.databinding.ActivityAddEditProjectBinding;
import com.taskmanager.model.Notification;
import com.taskmanager.model.Project;
import com.taskmanager.model.ProjectMember;
import com.taskmanager.utils.DateUtils;
import com.taskmanager.utils.SessionManager;
import java.util.Calendar;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddEditProjectActivity extends AppCompatActivity {

    private static final String TAG = "AddEditProject";

    private ActivityAddEditProjectBinding binding;
    private AppDatabase db;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private int editProjectId = -1;
    private long startDateMillis = 0;
    private long endDateMillis   = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding  = ActivityAddEditProjectBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db      = AppDatabase.getInstance(this);
        session = new SessionManager(this);

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        editProjectId = getIntent().getIntExtra("projectId", -1);
        getSupportActionBar().setTitle(editProjectId != -1 ? "Sửa dự án" : "Thêm dự án");

        if (editProjectId != -1) loadProject(editProjectId);

        binding.btnPickStart.setOnClickListener(v -> pickDate(true));
        binding.btnPickEnd.setOnClickListener(v -> pickDate(false));
        binding.btnSave.setOnClickListener(v -> saveProject());
    }

    private void pickDate(boolean isStart) {
        Calendar cal = Calendar.getInstance();
        new DatePickerDialog(this, (view, y, m, d) -> {
            cal.set(y, m, d);
            long millis = cal.getTimeInMillis();
            if (isStart) {
                startDateMillis = millis;
                binding.tvStartDate.setText("Bắt đầu: " + DateUtils.formatDateOnly(String.valueOf(millis)));
            } else {
                endDateMillis = millis;
                binding.tvEndDate.setText("Kết thúc: " + DateUtils.formatDateOnly(String.valueOf(millis)));
            }
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveProject() {
        String name   = binding.etName.getText().toString().trim();
        String desc   = binding.etDescription.getText().toString().trim();
        String budget = binding.etBudget.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            binding.etName.setError("Nhập tên dự án");
            return;
        }

        binding.btnSave.setEnabled(false);

        executor.execute(() -> {
            try {
                int userId = session.getUserId();
                String now = DateUtils.now();

                if (editProjectId == -1) {
                    // --- TẠO MỚI ---
                    Project project = new Project();
                    project.name        = name;
                    project.description = desc;
                    project.managerId   = userId;
                    project.budget      = budget;
                    project.status      = "active";
                    project.progress    = "0";
                    project.startDate   = startDateMillis > 0 ? String.valueOf(startDateMillis) : now;
                    project.endDate     = endDateMillis > 0 ? String.valueOf(endDateMillis) : "";
                    project.createdAt   = now;
                    project.updatedAt   = now;

                    long projectId = db.projectDao().insert(project);
                    Log.d(TAG, "Project inserted id=" + projectId);

                    // Thêm người tạo là trưởng nhóm
                    ProjectMember member = new ProjectMember((int) projectId, userId, "manager");
                    db.projectMemberDao().insert(member);

                    // Thông báo tạo dự án thành công
                    Notification notif = new Notification();
                    notif.userId  = userId;
                    notif.type    = "project_created";
                    notif.title   = "🎉 Tạo dự án thành công";
                    notif.message = "Dự án \"" + name + "\" đã được tạo thành công.";
                    notif.isRead  = 0;
                    notif.sentAt  = now;
                    db.notificationDao().insert(notif);

                } else {
                    // --- CẬP NHẬT ---
                    Project project = db.projectDao().getProjectByIdSync(editProjectId);
                    if (project != null) {
                        project.name        = name;
                        project.description = desc;
                        project.budget      = budget;
                        project.updatedAt   = now;
                        if (startDateMillis > 0) project.startDate = String.valueOf(startDateMillis);
                        if (endDateMillis > 0)   project.endDate   = String.valueOf(endDateMillis);
                        db.projectDao().update(project);
                        Log.d(TAG, "Project updated id=" + editProjectId);
                    }
                }

                runOnUiThread(() -> {
                    binding.btnSave.setEnabled(true);
                    Toast.makeText(this,
                        editProjectId == -1 ? "Lưu thành công!" : "Đã cập nhật!",
                        Toast.LENGTH_SHORT).show();
                    finish();
                });

            } catch (Exception e) {
                Log.e(TAG, "saveProject error", e);
                runOnUiThread(() -> {
                    binding.btnSave.setEnabled(true);
                    Toast.makeText(this,
                        "Lỗi khi lưu: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    private void loadProject(int projectId) {
        executor.execute(() -> {
            try {
                Project p = db.projectDao().getProjectByIdSync(projectId);
                if (p == null) return;
                runOnUiThread(() -> {
                    binding.etName.setText(p.name);
                    binding.etDescription.setText(p.description != null ? p.description : "");
                    binding.etBudget.setText(p.budget != null ? p.budget : "");
                    if (p.startDate != null && !p.startDate.isEmpty())
                        binding.tvStartDate.setText("Bắt đầu: " + DateUtils.formatDateOnly(p.startDate));
                    if (p.endDate != null && !p.endDate.isEmpty())
                        binding.tvEndDate.setText("Kết thúc: " + DateUtils.formatDateOnly(p.endDate));
                });
            } catch (Exception e) {
                Log.e(TAG, "loadProject error", e);
            }
        });
    }

    @Override public boolean onSupportNavigateUp() { finish(); return true; }
    @Override protected void onDestroy() { super.onDestroy(); executor.shutdown(); }
}
