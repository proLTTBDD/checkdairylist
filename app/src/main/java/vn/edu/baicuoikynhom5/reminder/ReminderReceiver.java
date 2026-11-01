package vn.edu.baicuoikynhom5.reminder;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import vn.edu.baicuoikynhom5.api.ApiClient;
import vn.edu.baicuoikynhom5.api.Models;

/** Nhan bao thuc (hien thong bao) va xu ly nut bam tren thong bao. */
public class ReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        long taskId = intent.getLongExtra(NotificationHelper.EXTRA_TASK_ID, -1);
        String title = intent.getStringExtra(NotificationHelper.EXTRA_TITLE);
        if (action == null || taskId < 0) return;

        switch (action) {
            case NotificationHelper.ACTION_ALARM:
                NotificationHelper.show(context, taskId, title != null ? title : "Công việc",
                        intent.getIntExtra(NotificationHelper.EXTRA_TYPE, NotificationHelper.TYPE_START));
                break;

            case NotificationHelper.ACTION_SNOOZE:
                NotificationHelper.cancel(context, taskId);
                ReminderScheduler.snooze(context, taskId, title, ReminderScheduler.CHECK_DELAY_MIN);
                break;

            case NotificationHelper.ACTION_DONE:
                NotificationHelper.cancel(context, taskId);
                final PendingResult result = goAsync(); // giu receiver song den khi goi API xong
                final Context app = context.getApplicationContext();
                ApiClient.get(app).updateStatus(taskId, new Models.StatusRequest("DONE"))
                        .enqueue(new Callback<Models.Task>() {
                            @Override
                            public void onResponse(Call<Models.Task> call, Response<Models.Task> r) {
                                ReminderScheduler.cancel(app, taskId);
                                result.finish();
                            }

                            @Override
                            public void onFailure(Call<Models.Task> call, Throwable t) {
                                result.finish();
                            }
                        });
                break;
            default:
                break;
        }
    }
}
