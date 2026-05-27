package com.taskmanager.ui.project;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.taskmanager.R;
import com.taskmanager.database.AppDatabase;
import com.taskmanager.databinding.ActivityMemberListBinding;
import com.taskmanager.model.Notification;
import com.taskmanager.model.ProjectMember;
import com.taskmanager.model.User;
import com.taskmanager.utils.DateUtils;
import com.taskmanager.utils.SessionManager;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MemberListActivity extends AppCompatActivity {

    private ActivityMemberListBinding binding;
    private AppDatabase db;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private int projectId;
    private boolean isManager = false;
    private int currentUserId;
    private MemberAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMemberListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = AppDatabase.getInstance(this);
        session = new SessionManager(this);
        projectId = getIntent().getIntExtra("projectId", -1);
        currentUserId = session.getUserId();
        if (projectId == -1) { finish(); return; }

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Thành viên dự án");
        }

        adapter = new MemberAdapter();
        binding.rvMembers.setLayoutManager(new LinearLayoutManager(this));
        binding.rvMembers.setAdapter(adapter);

        loadMembers();
        binding.btnAddMember.setOnClickListener(v -> showAddMemberDialog());
    }

    private void loadMembers() {
        db.projectMemberDao().getMembersByProject(projectId).observe(this, members -> {
            isManager = false;
            for (ProjectMember pm : members) {
                if (pm.userId == currentUserId && "manager".equals(pm.role)) {
                    isManager = true;
                    break;
                }
            }
            binding.btnAddMember.setVisibility(isManager ? View.VISIBLE : View.GONE);
            loadMembersWithUsers(members);
        });
    }

    private void loadMembersWithUsers(List<ProjectMember> members) {
        executor.execute(() -> {
            List<MemberItem> items = new ArrayList<>();
            for (ProjectMember pm : members) {
                User u = db.userDao().getUserByIdSync(pm.userId);
                if (u != null) items.add(new MemberItem(pm, u));
            }
            runOnUiThread(() -> adapter.updateData(items, isManager, currentUserId, projectId, db, executor, this));
        });
    }

    private void showAddMemberDialog() {
        executor.execute(() -> {
            List<User> allUsers = db.userDao().getAllUsersSync();
            List<ProjectMember> currentMembers =
                db.projectMemberDao().getMembersByProjectSync(projectId);
            List<Integer> memberIds = new ArrayList<>();
            for (ProjectMember pm : currentMembers) memberIds.add(pm.userId);

            List<User> nonMembers = new ArrayList<>();
            for (User u : allUsers) if (!memberIds.contains(u.id)) nonMembers.add(u);

            runOnUiThread(() -> {
                if (nonMembers.isEmpty()) {
                    Toast.makeText(this, "Không còn người dùng để thêm.", Toast.LENGTH_SHORT).show();
                    return;
                }
                String[] names = new String[nonMembers.size()];
                for (int i = 0; i < nonMembers.size(); i++)
                    names[i] = nonMembers.get(i).fullName + " (@" + nonMembers.get(i).username + ")";

                new AlertDialog.Builder(this)
                    .setTitle("Thêm thành viên")
                    .setItems(names, (dialog, which) -> {
                        User selected = nonMembers.get(which);
                        executor.execute(() -> {
                            String now = DateUtils.now();
                            ProjectMember pm = new ProjectMember(projectId, selected.id, "member");
                            db.projectMemberDao().insert(pm);

                            Notification notif = new Notification();
                            notif.userId  = selected.id;
                            notif.type    = "project_added";
                            notif.title   = "🎉 Bạn đã được thêm vào dự án";
                            notif.message = "Bạn đã được thêm vào dự án với vai trò Thành viên.";
                            notif.isRead  = 0;
                            notif.sentAt  = now;
                            db.notificationDao().insert(notif);

                            runOnUiThread(() ->
                                Toast.makeText(this, "Đã thêm " + selected.fullName,
                                    Toast.LENGTH_SHORT).show());
                        });
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
            });
        });
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }

    @Override
    protected void onDestroy() { super.onDestroy(); executor.shutdown(); }

    // ---- Data class ----
    static class MemberItem {
        ProjectMember member;
        User user;
        MemberItem(ProjectMember m, User u) { member = m; user = u; }
    }

    // ---- Adapter ----
    static class MemberAdapter extends RecyclerView.Adapter<MemberAdapter.VH> {

        private List<MemberItem> items = new ArrayList<>();
        private boolean isManager = false;
        private int currentUserId = -1;
        private int projectId = -1;
        private AppDatabase db;
        private ExecutorService executor;
        private MemberListActivity activity;

        void updateData(List<MemberItem> newItems, boolean isManager, int currentUserId,
                        int projectId, AppDatabase db, ExecutorService executor,
                        MemberListActivity activity) {
            this.items         = newItems;
            this.isManager     = isManager;
            this.currentUserId = currentUserId;
            this.projectId     = projectId;
            this.db            = db;
            this.executor      = executor;
            this.activity      = activity;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_member, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            MemberItem item = items.get(position);
            holder.tvName.setText(item.user.fullName);
            holder.tvUsername.setText("@" + item.user.username);

            boolean isMgr = "manager".equals(item.member.role);
            holder.tvRole.setText(isMgr ? "👑 Trưởng nhóm" : "👤 Thành viên");
            holder.tvRole.setTextColor(isMgr ? 0xFFE65100 : 0xFF555555);

            // Chỉ trưởng nhóm hiện tại mới thấy menu, và KHÔNG hiện menu trên chính mình
            boolean canManage = isManager && item.user.id != currentUserId;
            if (canManage) {
                holder.itemView.setOnLongClickListener(v -> {
                    String promoteLabel = isMgr ? "Hạ xuống thành viên" : "Nâng lên trưởng nhóm";

                    // FIX #4: Trưởng nhóm không thể bị kick bởi chính mình
                    // Chỉ có thể kick thành viên (không phải manager), hoặc nâng cấp thành viên
                    String[] options;
                    if (isMgr) {
                        // Chỉ có thể hạ manager xuống, không kick
                        options = new String[]{promoteLabel};
                    } else {
                        options = new String[]{promoteLabel, "Xóa khỏi dự án"};
                    }

                    new AlertDialog.Builder(holder.itemView.getContext())
                        .setTitle(item.user.fullName)
                        .setItems(options, (d, which) -> {
                            if (which == 0) {
                                // Nâng/hạ chức
                                if (!isMgr) {
                                    // FIX #4: Nâng lên manager -> hạ tất cả manager cũ (bao gồm người dùng hiện tại)
                                    executor.execute(() -> {
                                        String now = DateUtils.now();
                                        for (MemberItem mi : items) {
                                            if ("manager".equals(mi.member.role)) {
                                                mi.member.role = "member";
                                                db.projectMemberDao().update(mi.member);
                                                // Thông báo bị hạ chức (kể cả người đang dùng)
                                                Notification n = new Notification();
                                                n.userId  = mi.user.id;
                                                n.type    = "role_changed";
                                                n.title   = "📢 Thay đổi vai trò";
                                                n.message = "Vai trò của bạn trong dự án đã thay đổi thành Thành viên.";
                                                n.isRead  = 0;
                                                n.sentAt  = now;
                                                db.notificationDao().insert(n);
                                            }
                                        }
                                        item.member.role = "manager";
                                        db.projectMemberDao().update(item.member);
                                        // Thông báo thăng chức
                                        Notification n = new Notification();
                                        n.userId  = item.user.id;
                                        n.type    = "role_promoted";
                                        n.title   = "🎉 Bạn được thăng làm trưởng nhóm!";
                                        n.message = "Bạn đã được chọn làm Trưởng nhóm của dự án.";
                                        n.isRead  = 0;
                                        n.sentAt  = now;
                                        db.notificationDao().insert(n);

                                        if (activity != null) {
                                            activity.runOnUiThread(() -> {
                                                notifyDataSetChanged();
                                                Toast.makeText(holder.itemView.getContext(),
                                                    "Đã nâng " + item.user.fullName + " lên trưởng nhóm! Bạn đã trở thành thành viên.",
                                                    Toast.LENGTH_LONG).show();
                                            });
                                        }
                                    });
                                } else {
                                    // Hạ xuống member
                                    item.member.role = "member";
                                    executor.execute(() -> {
                                        db.projectMemberDao().update(item.member);
                                        String now = DateUtils.now();
                                        Notification n = new Notification();
                                        n.userId  = item.user.id;
                                        n.type    = "role_changed";
                                        n.title   = "📢 Thay đổi vai trò";
                                        n.message = "Vai trò của bạn trong dự án đã thay đổi thành Thành viên.";
                                        n.isRead  = 0;
                                        n.sentAt  = now;
                                        db.notificationDao().insert(n);
                                    });
                                    notifyItemChanged(position);
                                    Toast.makeText(holder.itemView.getContext(),
                                        "Đã cập nhật quyền!", Toast.LENGTH_SHORT).show();
                                }
                            } else if (which == 1 && !isMgr) {
                                // FIX #4: Chỉ xóa được thành viên (không phải manager)
                                new AlertDialog.Builder(holder.itemView.getContext())
                                    .setTitle("Xác nhận xóa")
                                    .setMessage("Bạn có chắc muốn xóa " + item.user.fullName + " khỏi dự án?")
                                    .setPositiveButton("Xóa", (dd, ww) -> {
                                        executor.execute(() -> {
                                            db.projectMemberDao().removeMember(projectId, item.user.id);
                                            String now = DateUtils.now();
                                            Notification n = new Notification();
                                            n.userId  = item.user.id;
                                            n.type    = "project_removed";
                                            n.title   = "❌ Bạn đã bị xóa khỏi dự án";
                                            n.message = "Bạn đã bị xóa khỏi dự án bởi trưởng nhóm.";
                                            n.isRead  = 0;
                                            n.sentAt  = now;
                                            db.notificationDao().insert(n);
                                        });
                                        items.remove(position);
                                        notifyItemRemoved(position);
                                        Toast.makeText(holder.itemView.getContext(),
                                            "Đã xóa thành viên!", Toast.LENGTH_SHORT).show();
                                    })
                                    .setNegativeButton("Hủy", null)
                                    .show();
                            }
                        })
                        .show();
                    return true;
                });
            } else {
                holder.itemView.setOnLongClickListener(null);
            }
        }

        @Override
        public int getItemCount() { return items != null ? items.size() : 0; }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvName, tvUsername, tvRole;
            VH(@NonNull View v) {
                super(v);
                tvName     = v.findViewById(R.id.tvMemberName);
                tvUsername = v.findViewById(R.id.tvMemberUsername);
                tvRole     = v.findViewById(R.id.tvMemberRole);
            }
        }
    }
}
