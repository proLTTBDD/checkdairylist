package vn.edu.baicuoikynhom5;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;

/**
 * Hệ thống thông báo nổi (Floating Pill Banner) chuyên nghiệp thay cho Toast mặc định.
 */
public final class UiNotifier {

    public enum Type {
        SUCCESS,
        INFO,
        WARNING,
        ERROR
    }

    private static final String BANNER_TAG = "DAILYFLOW_TOP_BANNER";
    private static final Handler HANDLER = new Handler(Looper.getMainLooper());

    private static PendingBanner pendingBanner;

    private static final class PendingBanner {
        final Type type;
        final int iconRes;
        final String title;
        final String subtitle;

        PendingBanner(Type type, int iconRes, String title, String subtitle) {
            this.type = type;
            this.iconRes = iconRes;
            this.title = title;
            this.subtitle = subtitle;
        }
    }

    private UiNotifier() {
    }

    public static void showSuccess(Activity activity, String title, String subtitle) {
        show(activity, Type.SUCCESS, R.drawable.ic_check, title, subtitle);
    }

    public static void showInfo(Activity activity, int iconRes, String title, String subtitle) {
        show(activity, Type.INFO, iconRes != 0 ? iconRes : R.drawable.ic_sparkle, title, subtitle);
    }

    public static void showWarning(Activity activity, String title, String subtitle) {
        show(activity, Type.WARNING, R.drawable.ic_flag, title, subtitle);
    }

    public static void showError(Activity activity, String title, String subtitle) {
        show(activity, Type.ERROR, R.drawable.ic_flag, title, subtitle);
    }

    public static void queueSuccessForNextScreen(String title, String subtitle) {
        pendingBanner = new PendingBanner(Type.SUCCESS, R.drawable.ic_check, title, subtitle);
    }

    public static void queueForNextScreen(Type type, int iconRes, String title, String subtitle) {
        pendingBanner = new PendingBanner(type, iconRes, title, subtitle);
    }

    public static void consumePending(Activity activity) {
        if (pendingBanner != null && activity != null && !activity.isFinishing()) {
            final PendingBanner b = pendingBanner;
            pendingBanner = null;
            HANDLER.postDelayed(() -> show(activity, b.type, b.iconRes, b.title, b.subtitle), 120);
        }
    }

    public static void show(Activity activity, Type type, int iconRes, String title, String subtitle) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        ViewGroup root = activity.findViewById(android.R.id.content);
        if (root == null) {
            return;
        }

        // Xóa banner cũ nếu đang hiển thị để không bị chồng lấn
        View existing = root.findViewWithTag(BANNER_TAG);
        if (existing != null) {
            existing.animate().cancel();
            root.removeView(existing);
        }

        View banner = LayoutInflater.from(activity).inflate(R.layout.layout_top_banner, root, false);
        banner.setTag(BANNER_TAG);
        banner.setElevation(48f);

        float density = activity.getResources().getDisplayMetrics().density;
        int sidePad = (int) (16f * density);
        int bottomPad = (int) (14f * density);
        int[] rootLoc = new int[2];
        root.getLocationOnScreen(rootLoc);
        int topPad;
        if (rootLoc[1] > 0) {
            topPad = (int) (12f * density);
        } else {
            WindowInsetsCompat windowInsets = ViewCompat.getRootWindowInsets(root);
            int insetTop = 0;
            if (windowInsets != null) {
                Insets bars = windowInsets.getInsets(
                        WindowInsetsCompat.Type.statusBars() | WindowInsetsCompat.Type.displayCutout()
                );
                insetTop = bars.top;
            }
            topPad = (insetTop > 0 ? insetTop : (int) (36f * density)) + (int) (8f * density);
        }
        banner.setPadding(sidePad, topPad, sidePad, bottomPad);

        MaterialCardView card = banner.findViewById(R.id.bannerCard);
        FrameLayout iconBg = banner.findViewById(R.id.bannerIconBg);
        ImageView ivIcon = banner.findViewById(R.id.ivBannerIcon);
        TextView tvTitle = banner.findViewById(R.id.tvBannerTitle);
        TextView tvSubtitle = banner.findViewById(R.id.tvBannerSubtitle);

        int badgeBgColor;
        int iconTintColor;
        int strokeColor;
        long durationMs = 2500L;

        switch (type) {
            case INFO:
                badgeBgColor = Color.parseColor("#F4F0FA");
                iconTintColor = Color.parseColor("#846EB2");
                strokeColor = Color.parseColor("#DDD6FE");
                break;
            case WARNING:
                badgeBgColor = Color.parseColor("#FEF3C7");
                iconTintColor = Color.parseColor("#D97706");
                strokeColor = Color.parseColor("#FDE68A");
                durationMs = 2800L;
                break;
            case ERROR:
                badgeBgColor = Color.parseColor("#FEE2E2");
                iconTintColor = Color.parseColor("#DC2626");
                strokeColor = Color.parseColor("#FECACA");
                durationMs = 3400L;
                break;
            case SUCCESS:
            default:
                badgeBgColor = Color.parseColor("#D1FAE5");
                iconTintColor = Color.parseColor("#059669");
                strokeColor = Color.parseColor("#A7F3D0");
                break;
        }

        card.setStrokeColor(strokeColor);

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(badgeBgColor);
        iconBg.setBackground(circle);

        ivIcon.setImageResource(iconRes != 0 ? iconRes : R.drawable.ic_check);
        ivIcon.setColorFilter(iconTintColor);

        tvTitle.setText(title);
        if (subtitle != null && !subtitle.trim().isEmpty()) {
            tvSubtitle.setText(subtitle);
            tvSubtitle.setVisibility(View.VISIBLE);
        } else {
            tvSubtitle.setVisibility(View.GONE);
        }

        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.TOP
        );
        root.addView(banner, lp);

        float offsetPx = 80f * activity.getResources().getDisplayMetrics().density;
        banner.setTranslationY(-offsetPx);
        banner.setAlpha(0f);

        Runnable dismissAction = () -> dismissBanner(root, banner, offsetPx);

        banner.animate()
                .translationY(0f)
                .alpha(1f)
                .setDuration(260L)
                .setInterpolator(new DecelerateInterpolator())
                .start();

        card.setOnClickListener(v -> {
            HANDLER.removeCallbacks(dismissAction);
            dismissAction.run();
        });

        HANDLER.postDelayed(dismissAction, durationMs);
    }

    private static void dismissBanner(ViewGroup root, View banner, float offsetPx) {
        if (banner.getParent() == null) {
            return;
        }
        banner.animate()
                .translationY(-offsetPx * 0.75f)
                .alpha(0f)
                .setDuration(200L)
                .withEndAction(() -> {
                    if (banner.getParent() == root) {
                        root.removeView(banner);
                    }
                })
                .start();
    }
}
