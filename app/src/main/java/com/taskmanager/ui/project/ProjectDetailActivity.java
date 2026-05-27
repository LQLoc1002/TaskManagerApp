package com.taskmanager.ui.project;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.taskmanager.adapter.TaskAdapter;
import com.taskmanager.database.AppDatabase;
import com.taskmanager.databinding.ActivityProjectDetailBinding;
import com.taskmanager.model.Notification;
import com.taskmanager.model.Project;
import com.taskmanager.model.ProjectMember;
import com.taskmanager.model.Task;
import com.taskmanager.model.TaskProgress;
import com.taskmanager.model.User;
import com.taskmanager.ui.chat.GroupChatActivity;
import com.taskmanager.ui.task.AddEditTaskActivity;
import com.taskmanager.ui.task.TaskDetailActivity;
import com.taskmanager.utils.DateUtils;
import com.taskmanager.utils.SessionManager;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ProjectDetailActivity extends AppCompatActivity {
    private ActivityProjectDetailBinding binding;
    private AppDatabase db;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private int projectId;
    private Project currentProject;
    private TaskAdapter taskAdapter;
    private boolean isManager = false;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProjectDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        db            = AppDatabase.getInstance(this);
        session       = new SessionManager(this);
        projectId     = getIntent().getIntExtra("projectId", -1);
        currentUserId = session.getUserId();
        if (projectId == -1) { finish(); return; }

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Chi tiết dự án");
        }

        taskAdapter = new TaskAdapter(new ArrayList<>(), task -> {
            if (isManager) checkAndShowTaskOptions(task);
            else {
                Intent i = new Intent(this, TaskDetailActivity.class);
                i.putExtra("taskId", task.id);
                startActivity(i);
            }
        });
        taskAdapter.setDb(db, currentUserId);
        binding.rvProjectTasks.setLayoutManager(new LinearLayoutManager(this));
        binding.rvProjectTasks.setAdapter(taskAdapter);

        setupButtons();
        observeRole();
        observeProject();
        observeTasks();
    }

    private void setupButtons() {
        binding.btnChat.setOnClickListener(v -> {
            Intent i = new Intent(this, GroupChatActivity.class);
            i.putExtra("projectId", projectId);
            i.putExtra("projectName", currentProject != null ? currentProject.name : "");
            startActivity(i);
        });
        binding.btnMembers.setOnClickListener(v -> {
            Intent i = new Intent(this, MemberListActivity.class);
            i.putExtra("projectId", projectId);
            startActivity(i);
        });
        binding.btnAddTask.setOnClickListener(v -> {
            if (!isManager) {
                Toast.makeText(this, "Chỉ trưởng nhóm mới có thể thêm công việc!", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent i = new Intent(this, AddEditTaskActivity.class);
            i.putExtra("projectId", projectId);
            startActivity(i);
        });
        binding.btnEditProject.setOnClickListener(v -> {
            if (!isManager) {
                Toast.makeText(this, "Chỉ trưởng nhóm mới có thể chỉnh sửa dự án!", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent i = new Intent(this, AddEditProjectActivity.class);
            i.putExtra("projectId", projectId);
            startActivity(i);
        });

        // FIX #2: Rời khỏi dự án
        binding.btnLeaveProject.setOnClickListener(v -> {
            if (isManager) {
                showLeaveAsManagerDialog();
            } else {
                confirmLeave();
            }
        });
    }

    /** FIX #2: Trưởng nhóm rời dự án -> phải chọn người kế nhiệm */
    private void showLeaveAsManagerDialog() {
        executor.execute(() -> {
            List<ProjectMember> members = db.projectMemberDao().getMembersByProjectSync(projectId);
            List<User> candidates = new ArrayList<>();
            List<String> names = new ArrayList<>();

            for (ProjectMember pm : members) {
                if (pm.userId != currentUserId) {
                    User u = db.userDao().getUserByIdSync(pm.userId);
                    if (u != null) { candidates.add(u); names.add(u.fullName + " (@" + u.username + ")"); }
                }
            }

            runOnUiThread(() -> {
                if (candidates.isEmpty()) {
                    // Không còn ai -> hỏi có muốn xóa dự án không
                    new AlertDialog.Builder(this)
                        .setTitle("Rời khỏi dự án")
                        .setMessage("Bạn là trưởng nhóm duy nhất và không còn thành viên nào. Rời dự án sẽ xóa dự án này. Bạn có chắc không?")
                        .setPositiveButton("Xóa dự án", (d, w) -> leaveAndDelete())
                        .setNegativeButton("Hủy", null)
                        .show();
                    return;
                }

                new AlertDialog.Builder(this)
                    .setTitle("🚪 Chọn trưởng nhóm kế nhiệm")
                    .setMessage("Bạn là trưởng nhóm. Vui lòng chọn người sẽ làm trưởng nhóm sau khi bạn rời:")
                    .setItems(names.toArray(new String[0]), (d, which) -> {
                        User successor = candidates.get(which);
                        new AlertDialog.Builder(this)
                            .setTitle("Xác nhận rời nhóm")
                            .setMessage("Chuyển quyền trưởng nhóm cho " + successor.fullName + " và rời dự án?")
                            .setPositiveButton("Xác nhận", (dd, ww) -> {
                                executor.execute(() -> {
                                    String now = DateUtils.now();
                                    // Nâng người được chọn lên manager
                                    ProjectMember pm = db.projectMemberDao().getMemberSync(projectId, successor.id);
                                    if (pm != null) { pm.role = "manager"; db.projectMemberDao().update(pm); }

                                    // Gửi thông báo cho người kế nhiệm
                                    Notification n = new Notification();
                                    n.userId = successor.id; n.type = "role_promoted";
                                    n.title = "🎉 Bạn được làm trưởng nhóm!";
                                    n.message = "Trưởng nhóm cũ đã rời dự án và chuyển quyền cho bạn.";
                                    n.isRead = 0; n.sentAt = now;
                                    db.notificationDao().insert(n);

                                    // Xóa người dùng hiện tại khỏi dự án
                                    db.projectMemberDao().removeMember(projectId, currentUserId);

                                    runOnUiThread(() -> {
                                        Toast.makeText(this, "Đã rời dự án. " + successor.fullName + " là trưởng nhóm mới.", Toast.LENGTH_LONG).show();
                                        finish();
                                    });
                                });
                            })
                            .setNegativeButton("Hủy", null)
                            .show();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
            });
        });
    }

    private void leaveAndDelete() {
        executor.execute(() -> {
            db.projectMemberDao().removeMember(projectId, currentUserId);
            // Optionally delete project tasks etc - for now just leave
            runOnUiThread(() -> { Toast.makeText(this, "Đã rời dự án.", Toast.LENGTH_SHORT).show(); finish(); });
        });
    }

    private void confirmLeave() {
        new AlertDialog.Builder(this)
            .setTitle("Rời khỏi dự án")
            .setMessage("Bạn có chắc muốn rời khỏi dự án này không?")
            .setPositiveButton("Rời nhóm", (d, w) -> {
                executor.execute(() -> {
                    db.projectMemberDao().removeMember(projectId, currentUserId);
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Đã rời dự án.", Toast.LENGTH_SHORT).show();
                        finish();
                    });
                });
            })
            .setNegativeButton("Hủy", null)
            .show();
    }

    private void checkAndShowTaskOptions(Task task) {
        executor.execute(() -> {
            List<Notification> rejectedNotifs = db.notificationDao()
                .getUnreadNotificationsByTaskAndTypeSync(task.id, "task_rejected");
            boolean isRejected = rejectedNotifs != null && !rejectedNotifs.isEmpty();
            runOnUiThread(() -> {
                // Trưởng nhóm luôn có thể: xem, sửa, giao lại (khi bị từ chối)
                java.util.ArrayList<String> optList = new java.util.ArrayList<>();
                optList.add("📋 Xem chi tiết");
                optList.add("✏️ Sửa công việc");
                if (isRejected) optList.add("🔄 Giao lại cho người khác");
                String[] options = optList.toArray(new String[0]);

                final List<Notification> finalRejected = rejectedNotifs;
                new AlertDialog.Builder(this)
                    .setTitle(task.title)
                    .setItems(options, (d, which) -> {
                        if (which == 0) {
                            // Xem chi tiết
                            Intent i = new Intent(this, TaskDetailActivity.class);
                            i.putExtra("taskId", task.id);
                            startActivity(i);
                        } else if (which == 1) {
                            // Sửa công việc - mở AddEditTaskActivity với taskId
                            Intent i = new Intent(this, AddEditTaskActivity.class);
                            i.putExtra("taskId", task.id);
                            i.putExtra("projectId", projectId);
                            startActivity(i);
                        } else if (which == 2 && isRejected) {
                            // Giao lại
                            showReassignDialog(task, finalRejected);
                        }
                    }).show();
            });
        });
    }

    private void showReassignDialog(Task task, List<Notification> rejectedNotifs) {
        executor.execute(() -> {
            List<ProjectMember> members = db.projectMemberDao().getMembersByProjectSync(projectId);
            List<User> memberUsers = new ArrayList<>();
            List<String> names = new ArrayList<>();
            for (ProjectMember pm : members) {
                if (pm.userId != currentUserId && pm.userId != task.usersId) {
                    User u = db.userDao().getUserByIdSync(pm.userId);
                    if (u != null) { memberUsers.add(u); names.add(u.fullName + " (@" + u.username + ")"); }
                }
            }
            runOnUiThread(() -> {
                if (names.isEmpty()) {
                    Toast.makeText(this, "Không còn thành viên nào để giao!", Toast.LENGTH_SHORT).show();
                    return;
                }
                new AlertDialog.Builder(this)
                    .setTitle("🔄 Giao lại: " + task.title)
                    .setItems(names.toArray(new String[0]), (d, which) -> {
                        User newAssignee = memberUsers.get(which);
                        executor.execute(() -> {
                            String now = DateUtils.now();
                            task.usersId = newAssignee.id; task.updatedAt = now;
                            db.taskDao().update(task);
                            for (Notification n : rejectedNotifs) db.notificationDao().markRead(n.id);
                            Notification an = new Notification();
                            an.userId = newAssignee.id; an.taskId = task.id; an.type = "task_assigned";
                            an.title = "📋 Được phân công công việc mới";
                            an.message = "Trưởng nhóm đã giao cho bạn công việc \"" + task.title + "\". Bạn có chấp nhận không?";
                            an.isRead = 0; an.sentAt = now;
                            db.notificationDao().insert(an);
                            runOnUiThread(() -> Toast.makeText(this, "Đã giao lại cho " + newAssignee.fullName, Toast.LENGTH_SHORT).show());
                        });
                    })
                    .setNegativeButton("Hủy", null).show();
            });
        });
    }

    private void observeRole() {
        db.projectMemberDao().getMembersByProject(projectId).observe(this, members -> {
            isManager = false;
            for (ProjectMember pm : members)
                if (pm.userId == currentUserId && "manager".equals(pm.role)) { isManager = true; break; }
            binding.tvRoleBadge.setText(isManager ? "👑 Trưởng nhóm" : "👤 Thành viên");
            binding.tvMemberCount.setText(members.size() + " thành viên");
        });
    }

    private void observeProject() {
        db.projectDao().getProjectById(projectId).observe(this, project -> {
            if (project == null) return;
            currentProject = project;
            binding.tvProjectName.setText(project.name);
            binding.tvProjectDesc.setText(project.description != null ? project.description : "");
            binding.tvProjectStatus.setText(getStatusLabel(project.status));
            binding.tvBudget.setText(project.budget != null && !project.budget.isEmpty()
                ? project.budget + " VNĐ" : "Chưa đặt ngân sách");
            binding.tvStartDate.setText(project.startDate != null && !project.startDate.isEmpty()
                ? DateUtils.formatDateOnly(project.startDate) : "Chưa đặt");
            binding.tvEndDate.setText(project.endDate != null && !project.endDate.isEmpty()
                ? DateUtils.formatDateOnly(project.endDate) : "Chưa đặt");
            int prog = 0;
            try { prog = Integer.parseInt(project.progress); } catch (Exception ignored) {}
            binding.progressProject.setProgress(prog);
            binding.tvProjectProgress.setText(prog + "%");
        });
    }

    private void observeTasks() {
        db.taskDao().getTasksByProject(projectId).observe(this, tasks -> {
            taskAdapter.updateData(tasks);
            if (tasks != null && !tasks.isEmpty() && isManager)
                executor.execute(() -> recalcDetailedProgress(tasks));
        });
    }

    private void recalcDetailedProgress(List<Task> snapshot) {
        int total = snapshot.size(); if (total == 0) return;
        int sum = 0;
        for (Task t : snapshot) {
            Task f = db.taskDao().getTaskByIdSync(t.id); if (f == null) continue;
            int pct = "done".equals(f.status) ? 100 : 0;
            TaskProgress lp = db.taskProgressDao().getLatestProgressSync(f.id);
            if (lp != null && !"done".equals(f.status)) pct = lp.progressPercent;
            sum += pct;
        }
        db.projectDao().updateProgress(projectId, String.valueOf(sum / total), DateUtils.now());
    }

    @Override protected void onResume() {
        super.onResume();
        executor.execute(() -> {
            List<Task> tasks = db.taskDao().getTasksByProjectSync(projectId);
            if (tasks != null && !tasks.isEmpty() && isManager) recalcDetailedProgress(tasks);
        });
    }

    private String getStatusLabel(String s) {
        if (s == null) return "";
        switch (s) {
            case "active":    return "🟢 Đang hoạt động";
            case "completed": return "✅ Hoàn thành";
            case "archived":  return "📦 Lưu trữ";
            default: return s;
        }
    }

    @Override public boolean onSupportNavigateUp() { finish(); return true; }
    @Override protected void onDestroy() { super.onDestroy(); executor.shutdown(); }
}
