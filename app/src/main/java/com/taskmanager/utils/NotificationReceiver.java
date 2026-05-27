package com.taskmanager.utils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * NotificationReceiver - BroadcastReceiver nhận alarm và hiển thị thông báo
 *
 * Được kích hoạt bởi AlarmManager vào đúng thời điểm đã lên lịch trong NotificationHelper.
 * Khi nhận được broadcast, lấy nội dung từ Intent extras và gọi NotificationHelper
 * để hiển thị thông báo hệ thống cho người dùng.
 *
 * Phải được đăng ký trong AndroidManifest.xml với intent-filter hoặc
 * với action cụ thể để nhận broadcast từ AlarmManager.
 *
 * Luồng:
 *  AlarmManager (hệ thống) -> NotificationReceiver.onReceive() -> NotificationHelper.showNotification()
 */
public class NotificationReceiver extends BroadcastReceiver {

    /**
     * Được gọi khi AlarmManager kích hoạt alarm đã đặt lịch.
     *
     * Phương thức này chạy trên main thread và phải hoàn thành nhanh
     * (dưới 10 giây). Không được thực hiện thao tác DB hoặc mạng trực tiếp.
     *
     * @param context Android Context (application context)
     * @param intent  Intent chứa các extra: "deadlineId", EXTRA_TITLE, EXTRA_MESSAGE
     *                được đặt trong NotificationHelper.scheduleDeadlineReminder()
     */
    @Override
    public void onReceive(Context context, Intent intent) {
        // Lấy deadlineId để dùng làm notification ID (cho phép hủy/thay thế thông báo)
        int deadlineId = intent.getIntExtra("deadlineId", -1);

        // Lấy nội dung thông báo từ Intent extras
        String title   = intent.getStringExtra(NotificationHelper.EXTRA_TITLE);
        String message = intent.getStringExtra(NotificationHelper.EXTRA_MESSAGE);

        // Fallback nếu extras bị null (trường hợp hiếm gặp)
        if (title   == null) title   = "Nhắc nhở deadline";
        if (message == null) message = "Bạn có deadline sắp đến!";

        // Đảm bảo channel tồn tại trước khi gửi thông báo (cần thiết sau khi reboot)
        NotificationHelper.createNotificationChannel(context);

        // Hiển thị thông báo hệ thống
        NotificationHelper.showNotification(context, deadlineId, title, message);
    }
}
