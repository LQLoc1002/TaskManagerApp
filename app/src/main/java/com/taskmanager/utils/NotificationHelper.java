package com.taskmanager.utils;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import androidx.core.app.NotificationCompat;
import com.taskmanager.R;
import com.taskmanager.MainActivity;

/**
 * NotificationHelper - Tiện ích quản lý thông báo hệ thống Android
 *
 * Cung cấp 3 chức năng chính:
 *  1. Tạo Notification Channel (bắt buộc từ Android 8.0 / API 26)
 *  2. Hiển thị thông báo hệ thống ngay lập tức
 *  3. Lên lịch nhắc nhở deadline bằng AlarmManager
 *
 * Luồng hoạt động nhắc nhở deadline:
 *  AddEditTaskActivity lưu Deadline
 *      -> scheduleDeadlineReminder() đặt alarm
 *      -> AlarmManager kích hoạt NotificationReceiver.onReceive() đúng giờ
 *      -> NotificationReceiver gọi showNotification() để hiển thị thông báo
 *
 * Lưu ý về quyền (Permissions) từ Android 12+:
 *  Cần quyền SCHEDULE_EXACT_ALARM trong AndroidManifest.xml
 *  để setExactAndAllowWhileIdle() hoạt động chính xác.
 */
public class NotificationHelper {

    /** ID kênh thông báo, phải nhất quán khi tạo và gửi thông báo */
    public static final String CHANNEL_ID   = "task_manager_channel";

    /** Tên hiển thị của kênh trong cài đặt thông báo hệ thống */
    public static final String CHANNEL_NAME = "Task Manager Notifications";

    /** Key Intent extra: tiêu đề thông báo */
    public static final String EXTRA_TITLE  = "notification_title";

    /** Key Intent extra: nội dung thông báo */
    public static final String EXTRA_MESSAGE = "notification_message";

    /**
     * Tạo Notification Channel cho Android 8.0+ (API 26+).
     *
     * Notification Channel phải được tạo trước khi gửi bất kỳ thông báo nào.
     * Gọi phương thức này khi ứng dụng khởi động (trong MainActivity.onCreate()
     * và NotificationReceiver.onReceive() để đảm bảo channel luôn tồn tại).
     * Gọi nhiều lần với cùng CHANNEL_ID là an toàn - Android sẽ bỏ qua nếu đã tồn tại.
     *
     * @param context Android Context
     */
    public static void createNotificationChannel(Context context) {
        // Chỉ cần tạo channel trên Android 8.0 (Oreo) trở lên
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH // Độ ưu tiên cao: hiện banner, phát âm thanh
            );
            channel.setDescription("Nhắc nhở deadline và thông báo phân công công việc");
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }

    /**
     * Hiển thị thông báo hệ thống ngay lập tức.
     *
     * Thông báo được hiển thị trong thanh trạng thái. Khi người dùng nhấn vào,
     * ứng dụng sẽ mở MainActivity (tab hiện tại).
     * Thông báo tự động biến mất khi người dùng nhấn (setAutoCancel = true).
     *
     * @param context  Android Context
     * @param notifId  ID định danh thông báo. Dùng deadlineId để dễ hủy sau này.
     *                 Hai thông báo cùng ID sẽ thay thế nhau thay vì xếp chồng.
     * @param title    Tiêu đề thông báo
     * @param message  Nội dung chi tiết thông báo
     */
    public static void showNotification(Context context, int notifId,
                                         String title, String message) {
        // Intent mở MainActivity khi người dùng nhấn vào thông báo
        Intent intent = new Intent(context, MainActivity.class);
        // FLAG_ACTIVITY_CLEAR_TASK: xóa back stack, đưa MainActivity lên đầu
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        // FLAG_IMMUTABLE: bắt buộc từ Android 12 (API 31) để bảo mật PendingIntent
        PendingIntent pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // Xây dựng thông báo với NotificationCompat để tương thích nhiều API level
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)        // Icon nhỏ trên thanh trạng thái
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)   // Hiện banner ngay cả khi màn hình tắt
            .setAutoCancel(true)                              // Tự xóa khi người dùng nhấn
            .setContentIntent(pendingIntent);                 // Hành động khi nhấn thông báo

        NotificationManager manager =
            (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) manager.notify(notifId, builder.build());
    }

    /**
     * Đặt lịch nhắc nhở deadline bằng AlarmManager.
     *
     * Lên lịch để NotificationReceiver được gọi đúng tại thời điểm triggerAtMillis.
     * AlarmManager đảm bảo alarm hoạt động ngay cả khi thiết bị đang ở chế độ Doze
     * (kể từ Android 6.0) nhờ setExactAndAllowWhileIdle().
     *
     * Gọi phương thức này ngay sau khi lưu Deadline vào DB trong AddEditTaskActivity.
     * Nếu người dùng chỉnh sửa deadline, gọi cancelReminder() trước rồi gọi lại phương thức này.
     *
     * @param context         Android Context
     * @param deadlineId      ID deadline (dùng làm requestCode để có thể hủy sau)
     * @param title           Tiêu đề thông báo sẽ hiển thị
     * @param message         Nội dung thông báo
     * @param triggerAtMillis Thời điểm kích hoạt (Unix timestamp ms) = dueDateTime - reminderOffset
     */
    public static void scheduleDeadlineReminder(Context context, int deadlineId,
                                                 String title, String message,
                                                 long triggerAtMillis) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        // Intent gửi đến NotificationReceiver khi alarm kích hoạt
        Intent intent = new Intent(context, NotificationReceiver.class);
        intent.putExtra("deadlineId", deadlineId);
        intent.putExtra(EXTRA_TITLE, title);
        intent.putExtra(EXTRA_MESSAGE, message);

        // Dùng deadlineId làm requestCode để mỗi deadline có PendingIntent riêng biệt
        // FLAG_IMMUTABLE bắt buộc từ Android 12
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
            context, deadlineId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        // setExactAndAllowWhileIdle: hoạt động kể cả khi thiết bị đang Doze mode (API 23+)
        // setExact (API cũ hơn): chính xác nhưng không hoạt động trong Doze mode
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP, // Đánh thức CPU nếu cần
                triggerAtMillis,
                pendingIntent
            );
        } else {
            alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent);
        }
    }

    /**
     * Hủy lịch nhắc nhở đã đặt cho một deadline.
     *
     * Gọi phương thức này khi:
     * - Người dùng xóa task / deadline
     * - Người dùng hoàn thành task trước hạn
     * - Người dùng chỉnh sửa thời gian deadline (hủy rồi đặt lại)
     *
     * @param context    Android Context
     * @param deadlineId ID deadline cần hủy alarm (phải trùng với requestCode khi đặt lịch)
     */
    public static void cancelReminder(Context context, int deadlineId) {
        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (alarmManager == null) return;

        // Tạo lại PendingIntent với cùng requestCode để AlarmManager nhận dạng và hủy đúng alarm
        Intent intent = new Intent(context, NotificationReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
            context, deadlineId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        alarmManager.cancel(pendingIntent);
    }
}
