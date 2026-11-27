package vn.edu.baicuoikynhom5;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import vn.edu.baicuoikynhom5.api.Models;

/**
 * Adapter danh sách công việc theo phong cách thanh lịch, tối giản & hiện đại.
 * Thẻ bo tròn mềm mại, checkbox tròn tím, nút gắn sao ưu tiên một chạm.
 */
public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.Holder> {

    public interface Listener {
        void onClick(Models.Task task);
        void onLongClick(Models.Task task);
        void onStatusClick(Models.Task task);
        void onStarClick(Models.Task task);
    }

    private final List<Models.Task> items = new ArrayList<>();
    private final Listener listener;

    public TaskAdapter(Listener listener) {
        this.listener = listener;
    }

    /** Sắp xếp: Việc chưa xong lên trước, việc gắn sao lên đầu, sau đó theo ngày/giờ; việc đã xong xuống cuối. */
    public void setItems(List<Models.Task> data) {
        items.clear();
        if (data != null) items.addAll(data);
        Collections.sort(items, new Comparator<Models.Task>() {
            @Override
            public int compare(Models.Task a, Models.Task b) {
                boolean da = "DONE".equals(a.status), db = "DONE".equals(b.status);
                if (da != db) return da ? 1 : -1;

                boolean starA = "HIGH".equals(a.priority), starB = "HIGH".equals(b.priority);
                if (starA != starB) return starA ? -1 : 1;

                int c = String.valueOf(a.taskDate).compareTo(String.valueOf(b.taskDate));
                if (c != 0) return c;
                String ta = a.taskTime == null ? "99:99" : a.taskTime;
                String tb = b.taskTime == null ? "99:99" : b.taskTime;
                return ta.compareTo(tb);
            }
        });
        notifyDataSetChanged();
    }

    public void refreshCountdown() {
        notifyDataSetChanged();
    }

    public int size() {
        return items.size();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_task, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder h, int position) {
        Models.Task t = items.get(position);
        boolean done = "DONE".equals(t.status);
        boolean starred = "HIGH".equals(t.priority);
        Context ctx = h.itemView.getContext();

        // 1. Tiêu đề công việc
        h.title.setText(t.title != null ? t.title : "");
        if (done) {
            h.title.setTextColor(ContextCompat.getColor(ctx, R.color.text_muted));
            h.title.setPaintFlags(h.title.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        } else {
            h.title.setTextColor(ContextCompat.getColor(ctx, R.color.text_primary));
            h.title.setPaintFlags(h.title.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
        }

        // 2. Checkbox tròn tím (theo ảnh mẫu)
        if (done) {
            h.toggle.setBackgroundResource(R.drawable.bg_circle_checked);
            h.toggle.setImageResource(R.drawable.ic_check);
            h.toggle.setImageTintList(ColorStateList.valueOf(Color.WHITE));
        } else {
            h.toggle.setBackgroundResource(R.drawable.bg_circle_outline);
            h.toggle.setImageDrawable(null);
        }

        // 3. Nút Star (Đánh dấu việc quan trọng)
        if (starred) {
            h.star.setImageResource(R.drawable.ic_star_filled);
            h.star.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(ctx, R.color.star_active)));
        } else {
            h.star.setImageResource(R.drawable.ic_star_outline);
            h.star.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(ctx, R.color.star_inactive)));
        }

        // 4. Thông tin phụ (Danh mục, Giờ, Đếm ngược / Quá hạn)
        StringBuilder sb = new StringBuilder();
        if (t.categoryName != null && !t.categoryName.trim().isEmpty()) {
            sb.append("🏷 ").append(t.categoryName.trim());
        }
        if (t.taskDate != null && !t.taskDate.trim().isEmpty()) {
            if (sb.length() > 0) sb.append("  •  ");
            sb.append(TimeUtil.prettyDate(t.taskDate));
            if (t.taskTime != null && !t.taskTime.trim().isEmpty()) {
                sb.append(" ").append(TimeUtil.hhmm(t.taskTime));
            }
        }
        TimeUtil.Countdown cd = TimeUtil.countdown(t);
        if (!done && (cd.state == TimeUtil.STATE_OVERDUE || cd.state == TimeUtil.STATE_SOON || cd.state == TimeUtil.STATE_UPCOMING)) {
            if (sb.length() > 0) sb.append("  •  ");
            sb.append(cd.text);
        }
        if (sb.length() > 0) {
            h.details.setVisibility(View.VISIBLE);
            h.details.setText(sb.toString());
            if (!done && cd.state == TimeUtil.STATE_OVERDUE) {
                h.details.setTextColor(ContextCompat.getColor(ctx, R.color.overdue));
            } else if (!done && cd.state == TimeUtil.STATE_SOON) {
                h.details.setTextColor(ContextCompat.getColor(ctx, R.color.amber_primary));
            } else {
                h.details.setTextColor(ContextCompat.getColor(ctx, R.color.text_secondary));
            }
        } else {
            h.details.setVisibility(View.GONE);
        }

        // 5. Sự kiện tương tác
        h.toggle.setOnClickListener(v -> listener.onStatusClick(t));
        h.star.setOnClickListener(v -> listener.onStarClick(t));
        View.OnClickListener itemClick = v -> listener.onClick(t);
        h.itemView.setOnClickListener(itemClick);
        h.title.setOnClickListener(itemClick);
        h.details.setOnClickListener(itemClick);
        h.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(t);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {
        final MaterialCardView card;
        final TextView title, details;
        final ImageButton toggle, star;

        Holder(View v) {
            super(v);
            card = v.findViewById(R.id.cardTask);
            title = v.findViewById(R.id.tvTitle);
            details = v.findViewById(R.id.tvDetails);
            toggle = v.findViewById(R.id.btnToggle);
            star = v.findViewById(R.id.btnStar);
        }
    }
}
