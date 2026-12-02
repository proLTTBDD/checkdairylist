package vn.edu.baicuoikynhom5;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;

/**
 * Bộ hộp thoại & BottomSheet giao diện hiện đại dùng chung toàn ứng dụng DailyFlow.
 */
public final class UiDialogs {

    private UiDialogs() {
    }

    public static BottomSheetDialog createBottomSheet(Context context, View contentView) {
        BottomSheetDialog dialog = new BottomSheetDialog(context);
        dialog.setContentView(contentView);
        dialog.setOnShowListener(d -> {
            FrameLayout sheet = dialog.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (sheet != null) {
                sheet.setBackgroundColor(Color.TRANSPARENT);
                BottomSheetBehavior<FrameLayout> behavior = BottomSheetBehavior.from(sheet);
                behavior.setSkipCollapsed(true);
                behavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            }
        });
        return dialog;
    }

    public static View addOptionRow(
            LayoutInflater inflater,
            LinearLayout container,
            int iconRes,
            int badgeBgColor,
            int iconTintColor,
            String title,
            String subtitle,
            String countBadge,
            boolean selected,
            Integer titleColorOverride,
            View.OnClickListener onClick) {

        View row = inflater.inflate(R.layout.item_sheet_option, container, false);
        View rowRoot = row.findViewById(R.id.rowRoot);
        FrameLayout iconBadge = row.findViewById(R.id.iconBadge);
        ImageView ivIcon = row.findViewById(R.id.ivOptionIcon);
        TextView tvTitle = row.findViewById(R.id.tvOptionTitle);
        TextView tvSubtitle = row.findViewById(R.id.tvOptionSubtitle);
        TextView tvCount = row.findViewById(R.id.tvOptionCount);
        ImageView ivCheck = row.findViewById(R.id.ivOptionCheck);

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(badgeBgColor);
        iconBadge.setBackground(circle);

        ivIcon.setImageResource(iconRes);
        ivIcon.setColorFilter(iconTintColor);

        tvTitle.setText(title);
        if (titleColorOverride != null) {
            tvTitle.setTextColor(titleColorOverride);
        } else if (selected) {
            tvTitle.setTextColor(ContextCompat.getColor(container.getContext(), R.color.primary_dark));
        }

        if (subtitle != null && !subtitle.isEmpty()) {
            tvSubtitle.setText(subtitle);
            tvSubtitle.setVisibility(View.VISIBLE);
        } else {
            tvSubtitle.setVisibility(View.GONE);
        }

        if (countBadge != null && !countBadge.isEmpty()) {
            tvCount.setText(countBadge);
            tvCount.setVisibility(View.VISIBLE);
        } else {
            tvCount.setVisibility(View.GONE);
        }

        if (selected) {
            rowRoot.setBackgroundResource(R.drawable.bg_sheet_item_selected);
            ivCheck.setVisibility(View.VISIBLE);
        } else {
            rowRoot.setBackgroundResource(R.drawable.bg_sheet_item);
            ivCheck.setVisibility(View.GONE);
        }

        rowRoot.setOnClickListener(onClick);
        container.addView(row);
        return row;
    }

    public static void showConfirmDialog(
            Context context,
            int iconRes,
            int badgeBgColor,
            int iconTintColor,
            String title,
            String message,
            String positiveText,
            int positiveBtnColor,
            Runnable onConfirm) {

        View view = LayoutInflater.from(context).inflate(R.layout.dialog_confirm, null);
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setView(view)
                .create();

        FrameLayout badge = view.findViewById(R.id.iconConfirmBadge);
        ImageView ivIcon = view.findViewById(R.id.ivConfirmIcon);
        TextView tvTitle = view.findViewById(R.id.tvConfirmTitle);
        TextView tvMsg = view.findViewById(R.id.tvConfirmMessage);
        MaterialButton btnCancel = view.findViewById(R.id.btnConfirmCancel);
        MaterialButton btnPositive = view.findViewById(R.id.btnConfirmPositive);

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(badgeBgColor);
        badge.setBackground(circle);

        ivIcon.setImageResource(iconRes);
        ivIcon.setColorFilter(iconTintColor);

        tvTitle.setText(title);
        tvMsg.setText(message);
        btnPositive.setText(positiveText);
        btnPositive.setBackgroundTintList(android.content.res.ColorStateList.valueOf(positiveBtnColor));

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnPositive.setOnClickListener(v -> {
            dialog.dismiss();
            if (onConfirm != null) {
                onConfirm.run();
            }
        });

        dialog.show();

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            DisplayMetrics dm = context.getResources().getDisplayMetrics();
            WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
            lp.copyFrom(window.getAttributes());
            lp.width = (int) (dm.widthPixels * 0.88f);
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            window.setAttributes(lp);
        }
    }

    public static int categoryIconRes(String categoryName) {
        String lower = categoryName != null ? categoryName.toLowerCase() : "";
        if (lower.contains("học") || lower.contains("hoc") || lower.contains("study") || lower.contains("sách")) {
            return R.drawable.ic_sparkle;
        } else if (lower.contains("việc") || lower.contains("viec") || lower.contains("work")
                || lower.contains("công") || lower.contains("cong")) {
            return R.drawable.ic_calendar;
        } else if (lower.contains("nhân") || lower.contains("nhan") || lower.contains("personal") || lower.contains("tôi")) {
            return R.drawable.ic_person;
        }
        return R.drawable.ic_tag;
    }
}
