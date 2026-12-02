package vn.edu.baicuoikynhom5.reminder;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;

import vn.edu.baicuoikynhom5.R;
import vn.edu.baicuoikynhom5.TaskListActivity;

/** Tao kenh thong bao (co am thanh + rung) va hien thong bao nhac viec. */
public class NotificationHelper {

    public static final String CHANNEL_ID = "dailyflow_reminder";
    public static final String ACTION_ALARM = "vn.edu.baicuoikynhom5.ALARM";
    public static final String ACTION_DONE = "vn.edu.baicuoikynhom5.ACTION_DONE";
    public static final String ACTION_SNOOZE = "vn.edu.baicuoikynhom5.ACTION_SNOOZE";

    public static final String EXTRA_TASK_ID = "task_id";
    public static final String EXTRA_TITLE = "title";
    public static final String EXTRA_TYPE = "type";
    public static final String EXTRA_DUE = "due";

    /** Den gio lam viec. */
    public static final int TYPE_START = 0;
    /** Hoi "da hoan thanh chua?". */
    public static final int TYPE_CHECK = 1;

    public static void createChannel(Context context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return;
        Uri sound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
        NotificationChannel ch = new NotificationChannel(CHANNEL_ID, "Nhắc việc DailyFlow",
                NotificationManager.IMPORTANCE_HIGH);
        ch.setDescription("Thông báo khi đến giờ làm việc và hỏi bạn đã hoàn thành chưa");
        ch.enableVibration(true);
        ch.setVibrationPattern(new long[]{0, 300, 200, 300});
        ch.setSound(sound, new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
        NotificationManager nm = context.getSystemService(NotificationManager.class);
        if (nm != null) nm.createNotificationChannel(ch);
    }

    public static void show(Context context, long taskId, String title, int type) {
        createChannel(context);
        int id = (int) taskId;

        PendingIntent open = PendingIntent.getActivity(context, id,
                new Intent(context, TaskListActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder b = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(ContextCompat.getColor(context, R.color.primary))
                .setSubText(type == TYPE_START ? "Nhắc việc đúng giờ" : "Kiểm tra tiến độ")
                .setShowWhen(true)
                .setContentIntent(open)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .addAction(R.drawable.ic_check, "Hoàn thành", actionIntent(context, ACTION_DONE, taskId, title, 1))
                .addAction(R.drawable.ic_clock, "Tạm hoãn 15 phút",
                        actionIntent(context, ACTION_SNOOZE, taskId, title, 2));

        if (type == TYPE_START) {
            String msg = "Đã đến giờ thực hiện: " + title;
            b.setContentTitle(title)
                    .setContentText("Đã đến giờ thực hiện công việc này")
                    .setStyle(new NotificationCompat.BigTextStyle()
                            .setBigContentTitle(title)
                            .bigText(msg));
        } else {
            String msg = "Bạn đã hoàn thành \"" + title + "\" chưa? Bấm Hoàn thành để cập nhật tiến độ.";
            b.setContentTitle("Cập nhật tiến độ công việc")
                    .setContentText(title)
                    .setStyle(new NotificationCompat.BigTextStyle()
                            .setBigContentTitle("Cập nhật tiến độ: " + title)
                            .bigText(msg));
        }
        NotificationManager nm = context.getSystemService(NotificationManager.class);
        if (nm != null) nm.notify(id, b.build());
    }

    private static PendingIntent actionIntent(Context c, String action, long taskId, String title, int salt) {
        Intent i = new Intent(c, ReminderReceiver.class).setAction(action)
                .putExtra(EXTRA_TASK_ID, taskId).putExtra(EXTRA_TITLE, title);
        return PendingIntent.getBroadcast(c, (int) (taskId * 10 + salt), i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    public static void showOverdueNotification(Context context, int overdueCount, String firstOverdueTitle) {
        createChannel(context);
        int id = 8888;

        PendingIntent open = PendingIntent.getActivity(context, id,
                new Intent(context, TaskListActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        String title = overdueCount == 1
                ? "Có 1 công việc đã quá hạn"
                : "Có " + overdueCount + " công việc đã quá hạn";
        String content = "Công việc \"" + firstOverdueTitle + "\" đã quá thời gian dự kiến. Nhấn để xem và xử lý.";

        NotificationCompat.Builder b = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setColor(ContextCompat.getColor(context, R.color.rose_primary))
                .setSubText("Cảnh báo tiến độ")
                .setShowWhen(true)
                .setContentTitle(title)
                .setContentText(content)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(content))
                .setContentIntent(open)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setDefaults(NotificationCompat.DEFAULT_ALL);

        NotificationManager nm = context.getSystemService(NotificationManager.class);
        if (nm != null) nm.notify(id, b.build());
    }

    public static void cancel(Context context, long taskId) {
        NotificationManager nm = context.getSystemService(NotificationManager.class);
        if (nm != null) nm.cancel((int) taskId);
    }
}
