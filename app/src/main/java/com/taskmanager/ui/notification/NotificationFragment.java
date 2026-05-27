package com.taskmanager.ui.notification;

import android.os.Bundle;
import android.view.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.taskmanager.adapter.NotificationAdapter;
import com.taskmanager.database.AppDatabase;
import com.taskmanager.databinding.FragmentNotificationBinding;
import com.taskmanager.utils.SessionManager;
import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class NotificationFragment extends Fragment {
    private FragmentNotificationBinding binding;
    private NotificationAdapter adapter;
    private AppDatabase db;
    private SessionManager session;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentNotificationBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = AppDatabase.getInstance(requireContext());
        session = new SessionManager(requireContext());
        int userId = session.getUserId();

        // FIX #4: Tạo adapter với callback rỗng (popup đã tự xử lý markRead)
        adapter = new NotificationAdapter(new ArrayList<>(), notification -> {});
        adapter.setDb(db, userId);

        binding.rvNotifications.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvNotifications.setAdapter(adapter);

        // FIX #4: Observe LiveData - mỗi khi có thông báo mới sẽ tự cập nhật
        // Dùng getNotificationsByUser để lấy TẤT CẢ (cả đọc và chưa đọc) theo thứ tự mới nhất
        db.notificationDao().getNotificationsByUser(userId).observe(getViewLifecycleOwner(), notifications -> {
            if (binding == null) return;
            // FIX #4: Dùng new ArrayList để đảm bảo DiffUtil/notifyDataSetChanged nhận danh sách mới
            adapter.updateData(notifications != null ? new ArrayList<>(notifications) : new ArrayList<>());
            binding.tvEmpty.setVisibility(
                notifications == null || notifications.isEmpty() ? View.VISIBLE : View.GONE);
        });

        binding.btnMarkAllRead.setOnClickListener(v ->
            executor.execute(() -> db.notificationDao().markAllRead(userId)));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        executor.shutdown();
        binding = null;
    }
}
