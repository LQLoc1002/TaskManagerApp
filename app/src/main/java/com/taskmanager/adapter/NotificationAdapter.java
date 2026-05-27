package com.taskmanager.adapter;

import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.taskmanager.R;
import com.taskmanager.database.AppDatabase;
import com.taskmanager.model.Notification;
import com.taskmanager.model.Task;
import com.taskmanager.model.User;
import com.taskmanager.utils.DateUtils;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotifViewHolder> {
    private List<Notification> notifications;
    private final OnNotifClickListener listener;
    private AppDatabase db;
    private int currentUserId;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public interface OnNotifClickListener { void onNotifClick(Notification notification); }

    public NotificationAdapter(List<Notification> notifications, OnNotifClickListener listener) {
        this.notifications = notifications;
        this.listener = listener;
    }

    public void setDb(AppDatabase db, int currentUserId) {
        this.db = db;
        this.currentUserId = currentUserId;
    }

    public void updateData(List<Notification> newList) {
        this.notifications = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NotifViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_notification, parent, false);
        return new NotifViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull NotifViewHolder holder, int position) {
        Notification notif = notifications.get(position);
        holder.tvTitle.setText(notif.title);
        holder.tvMessage.setText(notif.message);
        holder.tvTime.setText(DateUtils.formatTimestamp(notif.sentAt));
        holder.tvType.setText(getTypeLabel(notif.type));

        if (notif.isRead == 0) {
            holder.tvTitle.setTypeface(null, Typeface.BOLD);
            holder.card.setCardBackgroundColor(0xFFE3F2FD);
        } else {
            holder.tvTitle.setTypeface(null, Typeface.NORMAL);
            holder.card.setCardBackgroundColor(0xFFFFFFFF);
        }

        // Click vào thông báo -> popup chi tiết + đánh dấu đã đọc
        holder.itemView.setOnClickListener(v -> {
            showNotifDetailDialog(v.getContext(), notif, holder);
        });

        // Hiển thị nút chấp nhận/từ chối cho loại task_assigned và chưa đọc
        boolean showActions = "task_assigned".equals(notif.type) && notif.isRead == 0 && db != null;
        holder.layoutTaskActions.setVisibility(showActions ? View.VISIBLE : View.GONE);

        if (showActions) {
            holder.btnAcceptTask.setOnClickListener(v -> {
                executor.execute(() -> {
                    String now = DateUtils.now();
                    // Đánh dấu đã đọc
                    db.notificationDao().markRead(notif.id);
                    notif.isRead = 1;

                    // Lấy thông tin task để biết ai là người giao
                    Task task = notif.taskId != null ? db.taskDao().getTaskByIdSync(notif.taskId) : null;

                    // Cập nhật task: gán rõ ràng cho người chấp nhận
                    if (task != null) {
                        task.status = "todo";
                        task.usersId = currentUserId;
                        db.taskDao().update(task);
                    }

                    // Gửi thông báo lại cho trưởng nhóm (người tạo task)
                    if (task != null && task.createdBy != currentUserId) {
                        User me = db.userDao().getUserByIdSync(currentUserId);
                        String myName = me != null ? me.fullName : "Thành viên";
                        Notification reply = new Notification();
                        reply.userId  = task.createdBy;
                        reply.taskId  = task.id;
                        reply.type    = "task_accepted";
                        reply.title   = "✅ Công việc được chấp nhận";
                        reply.message = myName + " đã chấp nhận công việc \"" + task.title + "\".";
                        reply.isRead  = 0;
                        reply.sentAt  = now;
                        db.notificationDao().insert(reply);
                    }

                    if (holder.layoutTaskActions != null) {
                        holder.layoutTaskActions.post(() -> {
                            holder.layoutTaskActions.setVisibility(View.GONE);
                            holder.card.setCardBackgroundColor(0xFFFFFFFF);
                        });
                    }
                });
            });

            holder.btnRejectTask.setOnClickListener(v -> {
                executor.execute(() -> {
                    String now = DateUtils.now();
                    db.notificationDao().markRead(notif.id);
                    notif.isRead = 1;

                    Task task = notif.taskId != null ? db.taskDao().getTaskByIdSync(notif.taskId) : null;

                    // Gửi thông báo yêu cầu giao lại cho trưởng nhóm
                    if (task != null && task.createdBy != currentUserId) {
                        User me = db.userDao().getUserByIdSync(currentUserId);
                        String myName = me != null ? me.fullName : "Thành viên";
                        Notification reply = new Notification();
                        reply.userId  = task.createdBy;
                        reply.taskId  = task.id;
                        reply.type    = "task_rejected";
                        reply.title   = "❌ Công việc bị từ chối - Cần giao lại";
                        reply.message = myName + " đã từ chối công việc \"" + task.title + "\". Bạn cần giao lại công việc này cho người khác.";
                        reply.isRead  = 0;
                        reply.sentAt  = now;
                        db.notificationDao().insert(reply);

                        // Reset task về trạng thái chưa được giao (giao lại cho người tạo)
                        task.usersId = task.createdBy;
                        db.taskDao().update(task);
                    }

                    if (holder.layoutTaskActions != null) {
                        holder.layoutTaskActions.post(() ->
                            holder.layoutTaskActions.setVisibility(View.GONE));
                    }
                });
            });
        }
    }

    private void showNotifDetailDialog(Context ctx, Notification notif, NotifViewHolder holder) {
        // Đánh dấu đã đọc khi mở
        if (notif.isRead == 0 && db != null) {
            executor.execute(() -> {
                db.notificationDao().markRead(notif.id);
                notif.isRead = 1;
            });
            holder.card.setCardBackgroundColor(0xFFFFFFFF);
            holder.tvTitle.setTypeface(null, Typeface.NORMAL);
        }

        String timeStr = DateUtils.formatTimestamp(notif.sentAt);
        String typeLabel = getTypeLabel(notif.type);

        String detail = typeLabel + "\n\n"
            + notif.message + "\n\n"
            + "🕐 " + timeStr;

        new AlertDialog.Builder(ctx)
            .setTitle(notif.title)
            .setMessage(detail)
            .setPositiveButton("Đóng", null)
            .show();

        listener.onNotifClick(notif);
    }

    @Override
    public int getItemCount() { return notifications != null ? notifications.size() : 0; }

    private String getTypeLabel(String type) {
        if (type == null) return "";
        switch (type) {
            case "deadline":        return "⏰ Nhắc deadline";
            case "task_assigned":   return "📋 Được phân công";
            case "task_accepted":   return "✅ Chấp nhận công việc";
            case "task_rejected":   return "❌ Từ chối công việc";
            case "project_created": return "🎉 Dự án mới";
            case "task_created":    return "✅ Tạo công việc";
            case "project_added":   return "👥 Thêm vào nhóm";
            case "project_removed": return "❌ Bị xóa khỏi nhóm";
            case "role_promoted":   return "🎉 Thăng chức";
            case "role_changed":    return "📢 Thay đổi vai trò";
            default: return type;
        }
    }

    static class NotifViewHolder extends RecyclerView.ViewHolder {
        CardView card;
        TextView tvTitle, tvMessage, tvTime, tvType;
        View layoutTaskActions;
        Button btnAcceptTask, btnRejectTask;

        NotifViewHolder(@NonNull View itemView) {
            super(itemView);
            card              = itemView.findViewById(R.id.cardNotif);
            tvTitle           = itemView.findViewById(R.id.tvNotifTitle);
            tvMessage         = itemView.findViewById(R.id.tvNotifMessage);
            tvTime            = itemView.findViewById(R.id.tvNotifTime);
            tvType            = itemView.findViewById(R.id.tvNotifType);
            layoutTaskActions = itemView.findViewById(R.id.layoutTaskActions);
            btnAcceptTask     = itemView.findViewById(R.id.btnAcceptTask);
            btnRejectTask     = itemView.findViewById(R.id.btnRejectTask);
        }
    }
}
