package com.taskmanager.adapter;

import android.content.Intent;
import android.net.Uri;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.taskmanager.R;
import com.taskmanager.database.AppDatabase;
import com.taskmanager.model.GroupChat;
import com.taskmanager.model.User;
import com.taskmanager.utils.DateUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GroupChatAdapter extends RecyclerView.Adapter<GroupChatAdapter.ChatViewHolder> {
    private List<GroupChat> messages;
    private final int currentUserId;
    private final AppDatabase db;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Map<Integer, String> userNameCache = new HashMap<>();
    private static final int VIEW_SENT     = 1;
    private static final int VIEW_RECEIVED = 2;

    public GroupChatAdapter(List<GroupChat> messages, int currentUserId, AppDatabase db) {
        this.messages      = messages;
        this.currentUserId = currentUserId;
        this.db            = db;
    }

    public void updateData(List<GroupChat> newMessages) {
        this.messages = newMessages;
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        return messages.get(position).senderId == currentUserId ? VIEW_SENT : VIEW_RECEIVED;
    }

    @NonNull @Override
    public ChatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = viewType == VIEW_SENT ? R.layout.item_chat_sent : R.layout.item_chat_received;
        View v = LayoutInflater.from(parent.getContext()).inflate(layout, parent, false);
        return new ChatViewHolder(v, viewType);
    }

    @Override
    public void onBindViewHolder(@NonNull ChatViewHolder holder, int position) {
        GroupChat msg = messages.get(position);
        boolean isFile = "file".equals(msg.messageType) && msg.fileUri != null;

        holder.tvMessage.setText(msg.content);
        holder.tvTime.setText(DateUtils.formatTimestamp(msg.sentAt));

        // Hiển thị tên người gửi trên tin nhắn nhận được
        if (holder.tvSenderName != null) {
            String cached = userNameCache.get(msg.senderId);
            if (cached != null) {
                holder.tvSenderName.setText(cached);
            } else {
                holder.tvSenderName.setText("");
                executor.execute(() -> {
                    User u = db.userDao().getUserByIdSync(msg.senderId);
                    String name = u != null ? u.fullName : "Người dùng";
                    userNameCache.put(msg.senderId, name);
                    if (holder.tvSenderName != null) {
                        holder.tvSenderName.post(() -> holder.tvSenderName.setText(name));
                    }
                });
            }
        }

        if (isFile) {
            holder.tvMessage.setTextColor(0xFF1565C0);
            holder.tvMessage.setCompoundDrawablesWithIntrinsicBounds(
                android.R.drawable.ic_menu_save, 0, 0, 0);
            holder.tvMessage.setCompoundDrawablePadding(8);
            String fileUri = msg.fileUri;
            holder.itemView.setOnClickListener(v -> {
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW);
                    intent.setDataAndType(Uri.parse(fileUri), "*/*");
                    intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    v.getContext().startActivity(Intent.createChooser(intent, "Mở tài liệu"));
                } catch (Exception e) {
                    Toast.makeText(v.getContext(), "Không thể mở tài liệu này.", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            holder.tvMessage.setTextColor(0xFF212121);
            holder.tvMessage.setCompoundDrawablesWithIntrinsicBounds(0, 0, 0, 0);
            holder.itemView.setOnClickListener(null);
        }
    }

    @Override
    public int getItemCount() { return messages != null ? messages.size() : 0; }

    static class ChatViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessage, tvTime, tvSenderName;
        ChatViewHolder(@NonNull View v, int viewType) {
            super(v);
            tvMessage    = v.findViewById(R.id.tvChatMessage);
            tvTime       = v.findViewById(R.id.tvChatTime);
            tvSenderName = v.findViewById(R.id.tvSenderName); // null cho tin nhắn gửi
        }
    }
}
