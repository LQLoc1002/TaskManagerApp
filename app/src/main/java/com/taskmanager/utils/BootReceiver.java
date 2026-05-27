package com.taskmanager.utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * BootReceiver - Khôi phục alarm sau khi thiết bị khởi động lại
 *
 * AlarmManager lưu alarm trong bộ nhớ RAM nên tất cả alarm bị mất
 * khi thiết bị tắt nguồn hoặc khởi động lại. BootReceiver lắng nghe
 * sự kiện ACTION_BOOT_COMPLETED để có cơ hội đặt lại các alarm.
 *
 * Yêu cầu quyền RECEIVE_BOOT_COMPLETED trong AndroidManifest.xml:
 *   <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED"/>
 *
 * TODO: Cần bổ sung logic truy vấn DB để lấy lại danh sách deadline chưa qua hạn
 * và gọi NotificationHelper.scheduleDeadlineReminder() cho từng deadline.
 * Hiện tại chỉ tạo lại notification channel (đủ để thông báo không bị lỗi channel).
 */
public class BootReceiver extends BroadcastReceiver {

    /**
     * Được gọi sau khi thiết bị khởi động hoàn tất.
     *
     * @param context Android Context
     * @param intent  Intent với action = ACTION_BOOT_COMPLETED
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            // Tạo lại notification channel (bị xóa khi app bị gỡ/reinstall, không phải khi reboot)
            // Nhưng gọi lại vẫn an toàn và đảm bảo channel luôn tồn tại.
            NotificationHelper.createNotificationChannel(context);

            // TODO: Truy vấn deadlines chưa qua hạn từ DB và đặt lại alarm cho từng deadline
            // Ví dụ:
            // AppDatabase db = AppDatabase.getInstance(context);
            // List<Deadline> pendingDeadlines = db.deadlineDao().getPendingUnnotifiedDeadlines();
            // for (Deadline d : pendingDeadlines) {
            //     long triggerAt = Long.parseLong(d.dueDateTime) - d.reminderOffset * 60_000L;
            //     if (triggerAt > System.currentTimeMillis()) {
            //         NotificationHelper.scheduleDeadlineReminder(context, d.id, ..., triggerAt);
            //     }
            // }
        }
    }
}
