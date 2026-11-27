package vn.edu.baicuoikynhom5.reminder;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import java.util.List;

import vn.edu.baicuoikynhom5.TimeUtil;
import vn.edu.baicuoikynhom5.api.Models;

/**
 * Dat bao thuc cho tung task co gio:
 *  - dung gio: thong bao "Den gio lam viec"
 *  - sau CHECK_DELAY_MIN phut: thong bao "Ban da hoan thanh chua?" (co nut Da xong / Nhac lai)
 */
public class ReminderScheduler {

    public static final int CHECK_DELAY_MIN = 15;

    public static void scheduleAll(Context context, List<Models.Task> tasks) {
        if (tasks == null) return;
        for (Models.Task t : tasks) schedule(context, t);
    }

    public static void schedule(Context context, Models.Task t) {
        cancel(context, t.id);
        if ("DONE".equals(t.status)) return;
        long due = TimeUtil.dueMillis(t.taskDate, t.taskTime);
        if (due < 0) return;
        long now = System.currentTimeMillis();
        if (due > now) setAlarm(context, t.id, t.title, NotificationHelper.TYPE_START, due);
        long check = due + CHECK_DELAY_MIN * 60_000L;
        if (check > now) setAlarm(context, t.id, t.title, NotificationHelper.TYPE_CHECK, check);
    }

    /** Hen hoi lai "da xong chua?" sau delayMin phut (nut "Nhac lai"). */
    public static void snooze(Context context, long taskId, String title, int delayMin) {
        setAlarm(context, taskId, title, NotificationHelper.TYPE_CHECK,
                System.currentTimeMillis() + delayMin * 60_000L);
    }

    public static void cancel(Context context, Long taskId) {
        if (taskId == null) return;
        AlarmManager am = context.getSystemService(AlarmManager.class);
        if (am != null) {
            am.cancel(pending(context, taskId, null, NotificationHelper.TYPE_START));
            am.cancel(pending(context, taskId, null, NotificationHelper.TYPE_CHECK));
        }
        NotificationHelper.cancel(context, taskId);
    }

    private static void setAlarm(Context context, long taskId, String title, int type, long at) {
        AlarmManager am = context.getSystemService(AlarmManager.class);
        if (am == null) return;
        PendingIntent pi = pending(context, taskId, title, type);
        boolean exact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms();
        if (exact) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
        } else {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi); // khong co quyen exact: van nhac, lech vai phut
        }
    }

    private static PendingIntent pending(Context context, long taskId, String title, int type) {
        Intent i = new Intent(context, ReminderReceiver.class).setAction(NotificationHelper.ACTION_ALARM)
                .putExtra(NotificationHelper.EXTRA_TASK_ID, taskId)
                .putExtra(NotificationHelper.EXTRA_TITLE, title)
                .putExtra(NotificationHelper.EXTRA_TYPE, type);
        return PendingIntent.getBroadcast(context, (int) (taskId * 10 + type + 5), i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
