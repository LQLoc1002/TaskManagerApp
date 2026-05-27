package com.taskmanager.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;
import com.taskmanager.R;
import com.taskmanager.database.AppDatabase;
import com.taskmanager.model.Notification;
import com.taskmanager.model.Task;
import com.taskmanager.model.User;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {
    private List<Task> tasks;
    private final OnTaskClickListener listener;
    private AppDatabase db;
    private int currentUserId;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    public interface OnTaskClickListener { void onTaskClick(Task task); }

    public TaskAdapter(List<Task> tasks, OnTaskClickListener listener) {
        this.tasks = tasks;
        this.listener = listener;
    }

    public void setDb(AppDatabase db, int currentUserId) {
        this.db = db;
        this.currentUserId = currentUserId;
    }

    public void updateData(List<Task> newTasks) {
        this.tasks = newTasks;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = tasks.get(position);
        holder.tvTitle.setText(task.title);
        holder.tvPriority.setText(getPriorityLabel(task.priority));
        holder.tvStatus.setText(getStatusLabel(task.status));
        holder.tvCategory.setText(task.category != null ? task.category : "");
        setCardColor(holder.cardView, task.priority);
        holder.itemView.setOnClickListener(v -> listener.onTaskClick(task));

        // FIX #5: Hiển thị người được giao
        if (db != null && task.usersId != null && task.createdBy != null) {
            executor.execute(() -> {
                User assignee = db.userDao().getUserByIdSync(task.usersId);
                // Kiểm tra xem task này có đang chờ chấp nhận không
                // (khi createdBy != usersId = đã giao cho người khác)
                boolean isAssignedToOther = !task.usersId.equals(task.createdBy);
                boolean isPendingAccept = false;

                if (isAssignedToOther) {
                    // Kiểm tra thông báo task_assigned chưa đọc
                    List<Notification> notifications = db.notificationDao()
                        .getUnreadNotificationsByTaskAndTypeSync(task.id, "task_assigned");
                    isPendingAccept = notifications != null && !notifications.isEmpty();
                }

                final User finalAssignee = assignee;
                final boolean finalPending = isPendingAccept;
                final boolean finalAssigned = isAssignedToOther;

                holder.tvAssignee.post(() -> {
                    if (finalAssigned && finalAssignee != null) {
                        holder.tvAssignee.setText("👤 Giao cho: " + finalAssignee.fullName);
                        holder.tvAssignee.setVisibility(View.VISIBLE);
                    } else {
                        holder.tvAssignee.setVisibility(View.GONE);
                    }

                    if (finalPending) {
                        holder.tvPendingAccept.setVisibility(View.VISIBLE);
                    } else {
                        holder.tvPendingAccept.setVisibility(View.GONE);
                    }
                });
            });
        } else {
            holder.tvAssignee.setVisibility(View.GONE);
            holder.tvPendingAccept.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() { return tasks != null ? tasks.size() : 0; }

    private String getPriorityLabel(String p) {
        if (p == null) return "";
        switch (p) {
            case "low": return "🟢 Thấp";
            case "medium": return "🟡 TB";
            case "high": return "🔴 Cao";
            case "critical": return "🚨 Khẩn";
            default: return p;
        }
    }

    private String getStatusLabel(String s) {
        if (s == null) return "";
        switch (s) {
            case "todo": return "Chưa làm";
            case "in_progress": return "Đang làm";
            case "done": return "Hoàn thành";
            case "cancelled": return "Đã hủy";
            default: return s;
        }
    }

    private void setCardColor(CardView card, String priority) {
        int color;
        if (priority == null) { card.setCardBackgroundColor(0xFFFFFFFF); return; }
        switch (priority) {
            case "critical": color = 0xFFFFEBEE; break;
            case "high":     color = 0xFFFFF3E0; break;
            case "medium":   color = 0xFFFFFDE7; break;
            default:         color = 0xFFF1F8E9; break;
        }
        card.setCardBackgroundColor(color);
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {
        CardView cardView;
        TextView tvTitle, tvPriority, tvStatus, tvCategory, tvAssignee, tvPendingAccept;

        TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            cardView         = itemView.findViewById(R.id.cardTask);
            tvTitle          = itemView.findViewById(R.id.tvTaskTitle);
            tvPriority       = itemView.findViewById(R.id.tvTaskPriority);
            tvStatus         = itemView.findViewById(R.id.tvTaskStatus);
            tvCategory       = itemView.findViewById(R.id.tvTaskCategory);
            tvAssignee       = itemView.findViewById(R.id.tvTaskAssignee);
            tvPendingAccept  = itemView.findViewById(R.id.tvTaskPendingAccept);
        }
    }
}
