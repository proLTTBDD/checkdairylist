package vn.edu.baicuoikynhom5;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import vn.edu.baicuoikynhom5.api.Models;

/** Tien ich ngay/gio (minSdk 25 nen khong dung java.time). */
public class TimeUtil {

    public static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    /** "13:30:00" -> "13:30". null -> null. */
    public static String hhmm(String time) {
        if (time == null || time.length() < 5) return null;
        return time.substring(0, 5);
    }

    /** Thoi diem (ms) task den han; -1 neu task khong dat gio. */
    public static long dueMillis(String date, String time) {
        if (date == null || time == null) return -1;
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).parse(date + " " + hhmm(time));
            return d != null ? d.getTime() : -1;
        } catch (ParseException e) {
            return -1;
        }
    }

    /** "dd/MM/yyyy" cho nguoi dung doc. */
    public static String prettyDate(String date) {
        if (date == null) return "";
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date);
            if (date.equals(today())) return "Hôm nay";
            return new SimpleDateFormat("dd/MM/yyyy", Locale.US).format(d);
        } catch (ParseException e) {
            return date;
        }
    }

    public static String duration(long ms) {
        long minutes = Math.abs(ms) / 60000;
        long days = minutes / (60 * 24);
        long hours = (minutes % (60 * 24)) / 60;
        long mins = minutes % 60;
        if (days > 0) return days + " ngày " + hours + " giờ";
        if (hours > 0) return hours + " giờ " + mins + " phút";
        return Math.max(mins, 1) + " phút";
    }

    public static final int STATE_NONE = 0, STATE_UPCOMING = 1, STATE_SOON = 2, STATE_OVERDUE = 3, STATE_DONE = 4;

    public static class Countdown {
        public final String text;
        public final int state;
        Countdown(String text, int state) { this.text = text; this.state = state; }
    }

    /** "Canh gio": con bao lau nua / da qua han bao lau. */
    public static Countdown countdown(Models.Task t) {
        if ("DONE".equals(t.status)) return new Countdown("Đã hoàn thành", STATE_DONE);
        long due = dueMillis(t.taskDate, t.taskTime);
        long now = System.currentTimeMillis();
        if (due < 0) {
            int cmp = t.taskDate == null ? 0 : t.taskDate.compareTo(today());
            if (cmp < 0) return new Countdown("Quá hạn (cả ngày)", STATE_OVERDUE);
            return new Countdown(cmp == 0 ? "Trong hôm nay" : "Chưa đặt giờ", STATE_NONE);
        }
        long diff = due - now;
        if (diff < 0) return new Countdown("Quá hạn " + duration(diff), STATE_OVERDUE);
        return new Countdown("Còn " + duration(diff), diff <= 30 * 60 * 1000 ? STATE_SOON : STATE_UPCOMING);
    }
}
