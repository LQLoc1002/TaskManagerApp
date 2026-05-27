package com.taskmanager.ui.task;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import com.taskmanager.R;
import com.taskmanager.database.AppDatabase;
import com.taskmanager.databinding.ActivityTaskDetailBinding;
import com.taskmanager.model.Deadline;
import com.taskmanager.model.ProjectMember;
import com.taskmanager.model.Task;
import com.taskmanager.model.TaskProgress;
import com.taskmanager.utils.DateUtils;
import com.taskmanager.utils.NotificationHelper;
import com.taskmanager.utils.SessionManager;
import java.util.Calendar;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskDetailActivity extends AppCompatActivity {
    private ActivityTaskDetailBinding binding;
    private AppDatabase db;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private int taskId;
    private Task currentTask;
    private boolean canUpdateProgress = false;
    private Deadline currentDeadline  = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTaskDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        db      = AppDatabase.getInstance(this);
        session = new SessionManager(this);
        taskId  = getIntent().getIntExtra("taskId", -1);

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Chi tiết công việc");
        }
        if (taskId == -1) { finish(); return; }

        loadTask();

        binding.btnUpdateProgress.setOnClickListener(v -> {
            if (!canUpdateProgress) {
                Toast.makeText(this,
                    "Chỉ trưởng nhóm hoặc người được giao mới có thể cập nhật tiến độ!",
                    Toast.LENGTH_SHORT).show();
                return;
            }
            showProgressDialog();
        });

        // FIX 2: Nút cập nhật deadline
        binding.btnPickDeadline.setOnClickListener(v -> showDeadlineDialog());

        binding.btnEditTask.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditTaskActivity.class);
            intent.putExtra("taskId", taskId);
            startActivity(intent);
        });
    }

    private void loadTask() {
        int currentUserId = session.getUserId();
        db.taskDao().getTaskById(taskId).observe(this, task -> {
            if (task == null) return;
            currentTask = task;

            binding.tvTitle.setText(task.title);
            binding.tvDescription.setText(
                task.description != null && !task.description.isEmpty()
                    ? task.description : "Không có mô tả");
            binding.tvPriority.setText(getPriorityLabel(task.priority));
            binding.tvStatus.setText(getStatusLabel(task.status));
            binding.tvCategory.setText(
                task.category != null && !task.category.isEmpty()
                    ? task.category : "Chưa phân loại");
            binding.tvCreatedAt.setText(DateUtils.formatTimestamp(task.createdAt));

            // Load deadline
            executor.execute(() -> {
                Deadline dl = db.deadlineDao().getDeadlineByTaskSync(taskId);
                currentDeadline = dl;
                runOnUiThread(() -> {
                    if (dl != null && dl.dueDateTime != null && !dl.dueDateTime.equals("0")) {
                        boolean overdue = DateUtils.isOverdue(dl.dueDateTime);
                        binding.tvDeadline.setText(
                            DateUtils.formatTimestamp(dl.dueDateTime)
                            + (overdue ? " ⚠️ (Quá hạn!)" : ""));
                    } else {
                        binding.tvDeadline.setText("Chưa đặt deadline — nhấn để đặt");
                    }
                });
            });

            // Quyền cập nhật tiến độ
            if (task.usersId != null && task.usersId == currentUserId) {
                canUpdateProgress = true;
                binding.btnUpdateProgress.setVisibility(View.VISIBLE);
            } else if (task.projectsId != null) {
                executor.execute(() -> {
                    ProjectMember pm = db.projectMemberDao()
                        .getMember(task.projectsId, currentUserId);
                    boolean isMgr = pm != null && "manager".equals(pm.role);
                    canUpdateProgress = isMgr;
                    runOnUiThread(() ->
                        binding.btnUpdateProgress.setVisibility(
                            isMgr ? View.VISIBLE : View.GONE));
                });
            } else {
                boolean isOwner = task.createdBy != null && task.createdBy == currentUserId;
                canUpdateProgress = isOwner;
                binding.btnUpdateProgress.setVisibility(isOwner ? View.VISIBLE : View.GONE);
            }
        });

        db.taskProgressDao().getProgressByTask(taskId).observe(this, progressList -> {
            if (progressList != null && !progressList.isEmpty()) {
                TaskProgress latest = progressList.get(0);
                binding.progressBar.setProgress(latest.progressPercent);
                binding.tvProgressPercent.setText(latest.progressPercent + "%");
                binding.tvProgressNote.setText(latest.note != null ? latest.note : "");
            } else {
                binding.progressBar.setProgress(0);
                binding.tvProgressPercent.setText("0%");
                binding.tvProgressNote.setText("");
            }
        });
    }

    // FIX 2: Show deadline picker - create new or update existing
    private void showDeadlineDialog() {
        Calendar cal = Calendar.getInstance();
        if (currentDeadline != null && currentDeadline.dueDateTime != null) {
            try {
                cal.setTimeInMillis(Long.parseLong(currentDeadline.dueDateTime));
            } catch (Exception ignored) {}
        }

        new DatePickerDialog(this, (view, y, m, d) -> {
            cal.set(y, m, d);
            new TimePickerDialog(this, (v, h, min) -> {
                cal.set(Calendar.HOUR_OF_DAY, h);
                cal.set(Calendar.MINUTE, min);
                long newMillis = cal.getTimeInMillis();

                // Chọn thời gian nhắc
                String[] reminderLabels   = {"1 giờ trước","1 ngày trước","1 tuần trước"};
                int[]    reminderMinutes  = {60, 1440, 10080};

                new AlertDialog.Builder(this)
                    .setTitle("Nhắc nhở trước deadline")
                    .setItems(reminderLabels, (dlg, which) -> {
                        int offset = reminderMinutes[which];
                        executor.execute(() -> saveDeadline(newMillis, offset));
                    })
                    .setNegativeButton("Không nhắc", (dlg, w) ->
                        executor.execute(() -> saveDeadline(newMillis, 0)))
                    .show();

            }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show();
        }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void saveDeadline(long millis, int offsetMinutes) {
        String now = DateUtils.now();
        int userId = session.getUserId();

        if (currentDeadline != null) {
            // FIX 2: Update existing deadline (xóa cũ insert mới để tránh duplicate)
            db.deadlineDao().deleteByTask(taskId);
        }

        // Tạo deadline mới
        Deadline dl = new Deadline();
        dl.taskId         = taskId;
        dl.userId         = userId;
        dl.dueDateTime    = String.valueOf(millis);
        dl.reminderOffset = offsetMinutes;
        dl.isNotified     = 0;
        dl.status         = "pending";
        long dlId = db.deadlineDao().insert(dl);

        // Cập nhật deadlineId trong task
        db.taskDao().updateDeadlineId(taskId, (int) dlId, now);

        // Hủy alarm cũ nếu có, đặt alarm mới
        if (currentDeadline != null) {
            NotificationHelper.cancelReminder(this, currentDeadline.id);
        }
        if (offsetMinutes > 0) {
            long reminderTime = millis - offsetMinutes * 60_000L;
            if (reminderTime > System.currentTimeMillis()) {
                String title = currentTask != null ? currentTask.title : "Công việc";
                NotificationHelper.scheduleDeadlineReminder(this, (int) dlId,
                    "Sắp đến deadline!",
                    "Công việc \"" + title + "\" sắp hết hạn!",
                    reminderTime);
            }
        }

        currentDeadline = dl;
        runOnUiThread(() -> {
            binding.tvDeadline.setText(DateUtils.formatTimestamp(String.valueOf(millis)));
            Toast.makeText(this, "Đã cập nhật deadline!", Toast.LENGTH_SHORT).show();
        });
    }

    private void showProgressDialog() {
        EditText etPercent = new EditText(this);
        etPercent.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        etPercent.setHint("Nhập % hoàn thành (0-100)");
        EditText etNote = new EditText(this);
        etNote.setHint("Ghi chú tiến độ");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 0);
        layout.addView(etPercent);
        layout.addView(etNote);

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle("Cập nhật tiến độ")
            .setView(layout)
            .setPositiveButton("Lưu", null)
            .setNegativeButton("Hủy", null)
            .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String pStr = etPercent.getText().toString().trim();
                if (pStr.isEmpty()) { etPercent.setError("Nhập % tiến độ"); return; }
                int percent = Math.min(100, Math.max(0, Integer.parseInt(pStr)));
                String note = etNote.getText().toString().trim();
                dialog.dismiss();
                executor.execute(() -> {
                    TaskProgress progress = new TaskProgress(taskId, session.getUserId(), percent, note);
                    db.taskProgressDao().insert(progress);
                    if (percent == 100)
                        db.taskDao().updateStatus(taskId, "done", DateUtils.now());
                    if (currentTask != null && currentTask.projectsId != null)
                        recalcDetailedProgress(currentTask.projectsId);
                    runOnUiThread(() ->
                        Toast.makeText(this, "Đã cập nhật tiến độ!", Toast.LENGTH_SHORT).show());
                });
            });
        });
        dialog.show();
    }

    private void recalcDetailedProgress(int projId) {
        List<Task> tasks = db.taskDao().getTasksByProjectSync(projId);
        if (tasks == null || tasks.isEmpty()) return;
        int sumProgress = 0;
        for (Task t : tasks) {
            Task fresh = db.taskDao().getTaskByIdSync(t.id);
            if (fresh == null) continue;
            int pct;
            if ("done".equals(fresh.status))      pct = 100;
            else if ("cancelled".equals(fresh.status)) pct = 0;
            else {
                TaskProgress latest = db.taskProgressDao().getLatestProgressSync(fresh.id);
                pct = (latest != null) ? latest.progressPercent : 0;
            }
            sumProgress += pct;
        }
        db.projectDao().updateProgress(projId,
            String.valueOf(sumProgress / tasks.size()), DateUtils.now());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_task_detail, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_delete) {
            new AlertDialog.Builder(this)
                .setTitle("Xoá công việc")
                .setMessage("Bạn có chắc muốn xoá công việc này không?")
                .setPositiveButton("Xoá", (d, w) -> executor.execute(() -> {
                    if (currentTask != null) {
                        Integer projId = currentTask.projectsId;
                        db.taskDao().delete(currentTask);
                        if (projId != null) recalcDetailedProgress(projId);
                    }
                    runOnUiThread(this::finish);
                }))
                .setNegativeButton("Hủy", null).show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private String getPriorityLabel(String p) {
        if (p == null) return "Không xác định";
        switch (p) {
            case "low":      return "🟢 Thấp";
            case "medium":   return "🟡 Trung bình";
            case "high":     return "🔴 Cao";
            case "critical": return "🚨 Khẩn cấp";
            default: return p;
        }
    }

    private String getStatusLabel(String s) {
        if (s == null) return "Không xác định";
        switch (s) {
            case "todo":        return "⬜ Chưa làm";
            case "in_progress": return "🔵 Đang làm";
            case "done":        return "✅ Hoàn thành";
            case "cancelled":   return "❌ Đã huỷ";
            default: return s;
        }
    }

    @Override public boolean onSupportNavigateUp() { finish(); return true; }
    @Override protected void onDestroy() { super.onDestroy(); executor.shutdown(); }
}
