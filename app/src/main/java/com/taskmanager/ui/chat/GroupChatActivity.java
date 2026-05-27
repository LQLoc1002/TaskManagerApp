package com.taskmanager.ui.chat;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.taskmanager.adapter.GroupChatAdapter;
import com.taskmanager.database.AppDatabase;
import com.taskmanager.databinding.ActivityGroupChatBinding;
import com.taskmanager.model.GroupChat;
import com.taskmanager.utils.SessionManager;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GroupChatActivity extends AppCompatActivity {
    private ActivityGroupChatBinding binding;
    private AppDatabase db;
    private SessionManager session;
    private GroupChatAdapter adapter;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private int projectId;
    private String projectName;

    private final ActivityResultLauncher<String> filePicker =
        registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri == null) return;
            try {
                getContentResolver().takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (Exception ignored) {}
            String fileName = getFileNameFromUri(uri);
            executor.execute(() -> {
                GroupChat msg = new GroupChat(projectId, session.getUserId(), "file",
                    "📎 " + fileName);
                msg.fileUri = uri.toString();
                db.groupChatDao().insert(msg);
            });
        });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding     = ActivityGroupChatBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        db          = AppDatabase.getInstance(this);
        session     = new SessionManager(this);
        projectId   = getIntent().getIntExtra("projectId", -1);
        projectName = getIntent().getStringExtra("projectName");
        if (projectId == -1) { finish(); return; }

        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("💬 " + (projectName != null ? projectName : "Chat nhóm"));
        }

        adapter = new GroupChatAdapter(new ArrayList<>(), session.getUserId(), db);
        LinearLayoutManager lm = new LinearLayoutManager(this);
        binding.rvChat.setLayoutManager(lm);
        binding.rvChat.setAdapter(adapter);

        db.groupChatDao().getChatsByProject(projectId).observe(this, messages -> {
            adapter.updateData(messages);
            if (!messages.isEmpty())
                binding.rvChat.smoothScrollToPosition(messages.size() - 1);
        });

        binding.btnSend.setOnClickListener(v -> sendMessage());
        binding.btnAttach.setOnClickListener(v -> showAttachDialog());
    }

    private void showAttachDialog() {
        new AlertDialog.Builder(this)
            .setTitle("Đính kèm tài liệu")
            .setMessage("Chọn file để chia sẻ với nhóm")
            .setPositiveButton("Chọn file", (d, w) -> filePicker.launch("*/*"))
            .setNegativeButton("Hủy", null)
            .show();
    }

    private void sendMessage() {
        String content = binding.etMessage.getText().toString().trim();
        if (TextUtils.isEmpty(content)) return;
        binding.etMessage.setText("");
        executor.execute(() -> {
            GroupChat msg = new GroupChat(projectId, session.getUserId(), "TEXT", content);
            db.groupChatDao().insert(msg);
        });
    }

    private String getFileNameFromUri(Uri uri) {
        try {
            android.database.Cursor cursor = getContentResolver().query(
                uri, null, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) {
                    String name = cursor.getString(idx);
                    cursor.close();
                    return name != null ? name : "tài liệu";
                }
                cursor.close();
            }
        } catch (Exception ignored) {}
        String path = uri.getPath();
        if (path == null) return "tài liệu";
        int cut = path.lastIndexOf('/');
        return cut >= 0 ? path.substring(cut + 1) : path;
    }

    @Override public boolean onSupportNavigateUp() { finish(); return true; }
    @Override protected void onDestroy() { super.onDestroy(); executor.shutdown(); }
}
