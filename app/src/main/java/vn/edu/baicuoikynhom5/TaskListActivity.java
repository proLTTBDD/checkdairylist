package vn.edu.baicuoikynhom5;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.datepicker.MaterialDatePicker;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import vn.edu.baicuoikynhom5.api.ApiClient;
import vn.edu.baicuoikynhom5.api.ApiService;
import vn.edu.baicuoikynhom5.api.Models;
import vn.edu.baicuoikynhom5.api.TokenStore;
import vn.edu.baicuoikynhom5.reminder.NotificationHelper;
import vn.edu.baicuoikynhom5.reminder.ReminderScheduler;

/**
 * Màn hình danh sách công việc giao diện mới:
 * Thiết kế chuẩn UI mẫu To Do List thanh lịch, hỗ trợ song song 2 phong cách:
 * 1. Mộng mơ (Aesthetic Pastel Gradient)
 * 2. Tối giản (Minimalist Light)
 */
public class TaskListActivity extends AppCompatActivity implements TaskAdapter.Listener {

    private static final long TICK_MS = 30_000;

    private ApiService api;
    private TokenStore store;
    private TaskAdapter adapter;

    // View references
    private View rootLayout;
    private View layoutQuickAdd;
    private View layoutSearchBox;
    private ProgressBar pbQuickAdd;
    private View tvEmpty;
    private ImageView ivEmptyIcon, ivSearchIcon;
    private TextView tvEmptyTitle, tvEmptySub;

    private TextView tvAppTitle, tvCategoryTitle, tvTaskCount;
    private EditText etQuickTask, etSearchQuery;
    private ImageButton btnMenu, btnRefresh, btnSearch, btnEditList, btnMoreOptions, btnAddQuick, btnCloseSearch;
    private ChipGroup chipGroup;

    private final List<Models.Task> allTasks = new ArrayList<>();
    private final List<Models.Category> categories = new ArrayList<>();

    // Filters
    private String filterDate = null;       // yyyy-MM-dd hoac null
    private String filterStatus = null;     // TODO / IN_PROGRESS / DONE hoac null
    private boolean filterStarred = false;  // chi loc viec HIGH priority
    private Long filterCategoryId = null;   // loc theo danh muc cu the
    private String filterCategoryName = null;
    private String searchQuery = "";
    private boolean updatingChips = false;
    private boolean overdueNotifiedInThisResume = false;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable ticker = new Runnable() {
        @Override
        public void run() {
            adapter.refreshCountdown();
            handler.postDelayed(this, TICK_MS);
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_list);

        api = ApiClient.get(this);
        store = new TokenStore(this);
        NotificationHelper.createChannel(this);
        requestNotificationPermission();

        initViews();
        setupEvents();
        applyTheme(store.getTheme());

        filterDate = null; // mac dinh xem tat ca de hien thi day du
    }

    private void initViews() {
        rootLayout = findViewById(R.id.rootLayout);
        layoutQuickAdd = findViewById(R.id.layoutQuickAdd);
        layoutSearchBox = findViewById(R.id.layoutSearchBox);
        pbQuickAdd = findViewById(R.id.pbQuickAdd);

        tvAppTitle = findViewById(R.id.tvAppTitle);
        tvCategoryTitle = findViewById(R.id.tvCategoryTitle);
        tvTaskCount = findViewById(R.id.tvTaskCount);

        etQuickTask = findViewById(R.id.etQuickTask);
        etSearchQuery = findViewById(R.id.etSearchQuery);

        btnMenu = findViewById(R.id.btnMenu);
        btnRefresh = findViewById(R.id.btnRefresh);
        btnSearch = findViewById(R.id.btnSearch);
        btnEditList = findViewById(R.id.btnEditList);
        btnMoreOptions = findViewById(R.id.btnMoreOptions);
        btnAddQuick = findViewById(R.id.btnAddQuick);
        btnCloseSearch = findViewById(R.id.btnCloseSearch);

        chipGroup = findViewById(R.id.chipGroup);
        tvEmpty = findViewById(R.id.tvEmpty);
        ivEmptyIcon = findViewById(R.id.ivEmptyIcon);
        ivSearchIcon = findViewById(R.id.ivSearchIcon);
        tvEmptyTitle = findViewById(R.id.tvEmptyTitle);
        tvEmptySub = findViewById(R.id.tvEmptySub);

        adapter = new TaskAdapter(this);
        RecyclerView rv = findViewById(R.id.rvTasks);
        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);
    }

    private void setupEvents() {
        VietnameseTelexHelper.attach(etQuickTask);

        // Quick Add Task khi an Enter tren ban phim
        etQuickTask.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                performQuickAdd();
                return true;
            }
            return false;
        });

        btnAddQuick.setOnClickListener(v -> performQuickAdd());

        // Nut Lam moi du lieu truc tiep
        btnRefresh.setOnClickListener(v -> performRefresh());

        // Nut Menu mo tuy chon
        btnMenu.setOnClickListener(v -> showMenuDialog());
        btnMoreOptions.setOnClickListener(v -> showMenuDialog());

        // Nut Doi/Chon danh muc
        btnEditList.setOnClickListener(v -> showCategoryPicker());
        tvCategoryTitle.setOnClickListener(v -> showCategoryPicker());

        // Nut Search
        btnSearch.setOnClickListener(v -> {
            if (layoutSearchBox.getVisibility() == View.VISIBLE) {
                hideSearchBox();
            } else {
                showSearchBox();
            }
        });

        btnCloseSearch.setOnClickListener(v -> hideSearchBox());

        etSearchQuery.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchQuery = s.toString().trim();
                applyFilter();
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        // Chip group filter
        chipGroup.setOnCheckedStateChangeListener((group, ids) -> {
            if (updatingChips) return;
            filterDate = null;
            filterStatus = null;
            filterStarred = false;

            if (!ids.isEmpty()) {
                int id = ids.get(0);
                if (id == R.id.chipToday) {
                    filterDate = TimeUtil.today();
                } else if (id == R.id.chipStarred) {
                    filterStarred = true;
                } else if (id == R.id.chipTodo) {
                    filterStatus = "TODO";
                } else if (id == R.id.chipDone) {
                    filterStatus = "DONE";
                }
            }
            applyFilter();
        });

        // FAB Them viec chi tiet
        findViewById(R.id.fabAdd).setOnClickListener(v -> {
            Intent intent = new Intent(this, TaskEditActivity.class);
            if (filterDate != null) {
                intent.putExtra("initial_date", filterDate);
            } else {
                intent.putExtra("initial_date", TimeUtil.today());
            }
            if (filterCategoryId != null) {
                intent.putExtra("initial_category_id", filterCategoryId);
            }
            startActivity(intent);
        });
    }

    private void showSearchBox() {
        layoutSearchBox.setVisibility(View.VISIBLE);
        etSearchQuery.requestFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.showSoftInput(etSearchQuery, InputMethodManager.SHOW_IMPLICIT);
    }

    private void hideSearchBox() {
        layoutSearchBox.setVisibility(View.GONE);
        etSearchQuery.setText("");
        searchQuery = "";
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(etSearchQuery.getWindowToken(), 0);
        applyFilter();
    }

    /**
     * Thao tác làm mới dữ liệu trực tiếp khi bấm nút Refresh trên thanh tiêu đề:
     * - Hiệu ứng xoay biểu tượng 360 độ
     * - Tải lại danh sách công việc và danh mục từ Backend
     */
    private void performRefresh() {
        android.view.animation.RotateAnimation rotate = new android.view.animation.RotateAnimation(
                0, 360,
                android.view.animation.Animation.RELATIVE_TO_SELF, 0.5f,
                android.view.animation.Animation.RELATIVE_TO_SELF, 0.5f
        );
        rotate.setDuration(500);
        if (btnRefresh != null) btnRefresh.startAnimation(rotate);

        loadTasks();
        loadCategories();
        Toast.makeText(this, "Đang làm mới dữ liệu...", Toast.LENGTH_SHORT).show();
    }

    /**
     * Áp dụng chủ đề giao diện trong 6 chủ đề phong phú:
     * 1. Mộng mơ (Pastel Lavender)
     * 2. Tối giản (Minimalist Light)
     * 3. Đại dương (Ocean Breeze)
     * 4. Hoàng hôn (Sunset Glow)
     * 5. Thiên nhiên (Emerald Mint)
     * 6. Đêm huyền bí (Midnight Dark)
     */
    private void applyTheme(String themeId) {
        store.setTheme(themeId);
        WindowInsetsControllerCompat controller = new WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());

        int textPrimary = ContextCompat.getColor(this, R.color.text_primary);
        int textSec = ContextCompat.getColor(this, R.color.text_secondary);
        int textMuted = ContextCompat.getColor(this, R.color.text_muted);
        int primary = ContextCompat.getColor(this, R.color.primary);

        switch (themeId) {
            case TokenStore.THEME_MINIMAL:
                rootLayout.setBackgroundResource(R.drawable.bg_minimal_light);
                getWindow().setStatusBarColor(Color.parseColor("#F7F7FB"));
                controller.setAppearanceLightStatusBars(true);

                tvAppTitle.setTextColor(textSec);
                tvCategoryTitle.setTextColor(textPrimary);
                tvTaskCount.setTextColor(textMuted);

                btnMenu.setColorFilter(textSec);
                if (btnRefresh != null) btnRefresh.setColorFilter(textSec);
                btnSearch.setColorFilter(textSec);
                btnEditList.setColorFilter(textSec);
                btnMoreOptions.setColorFilter(textSec);

<<<<<<< Updated upstream
            layoutSearchBox.setBackgroundResource(R.drawable.bg_quick_add_glass);
            ivSearchIcon.setColorFilter(Color.WHITE);
            btnCloseSearch.setColorFilter(Color.WHITE);
            etSearchQuery.setTextColor(Color.WHITE);
            etSearchQuery.setHintTextColor(Color.parseColor("#CCFFFFFF"));

            ivEmptyIcon.setColorFilter(Color.WHITE);
            tvEmptyTitle.setTextColor(Color.WHITE);
            tvEmptySub.setTextColor(Color.parseColor("#E6FFFFFF"));
        } else {
            rootLayout.setBackgroundResource(R.drawable.bg_minimal_light);
            getWindow().setStatusBarColor(Color.parseColor("#F7F7FB"));
            controller.setAppearanceLightStatusBars(true);
=======
                layoutQuickAdd.setBackgroundResource(R.drawable.bg_quick_add_light);
                btnAddQuick.setColorFilter(primary);
                etQuickTask.setTextColor(textPrimary);
                etQuickTask.setHintTextColor(textMuted);
>>>>>>> Stashed changes

                layoutSearchBox.setBackgroundResource(R.drawable.bg_quick_add_light);
                etSearchQuery.setTextColor(textPrimary);
                etSearchQuery.setHintTextColor(textMuted);
                btnCloseSearch.setColorFilter(textSec);

                ivEmptyIcon.setColorFilter(textMuted);
                tvEmptyTitle.setTextColor(textPrimary);
                tvEmptySub.setTextColor(textSec);
                break;

            case TokenStore.THEME_MIDNIGHT:
                rootLayout.setBackgroundResource(R.drawable.bg_gradient_midnight);
                getWindow().setStatusBarColor(Color.parseColor("#0F172A"));
                controller.setAppearanceLightStatusBars(false);

                setupVibrantThemeHeader(R.drawable.bg_quick_add_dark);
                break;

<<<<<<< Updated upstream
            layoutSearchBox.setBackgroundResource(R.drawable.bg_quick_add_light);
            ivSearchIcon.setColorFilter(primary);
            btnCloseSearch.setColorFilter(textSec);
            etSearchQuery.setTextColor(textPrimary);
            etSearchQuery.setHintTextColor(textMuted);

            ivEmptyIcon.setColorFilter(textMuted);
            tvEmptyTitle.setTextColor(textPrimary);
            tvEmptySub.setTextColor(textSec);
=======
            case TokenStore.THEME_OCEAN:
                rootLayout.setBackgroundResource(R.drawable.bg_gradient_ocean);
                getWindow().setStatusBarColor(Color.parseColor("#2563EB"));
                controller.setAppearanceLightStatusBars(false);

                setupVibrantThemeHeader(R.drawable.bg_quick_add_glass);
                break;

            case TokenStore.THEME_SUNSET:
                rootLayout.setBackgroundResource(R.drawable.bg_gradient_sunset);
                getWindow().setStatusBarColor(Color.parseColor("#EA580C"));
                controller.setAppearanceLightStatusBars(false);

                setupVibrantThemeHeader(R.drawable.bg_quick_add_glass);
                break;

            case TokenStore.THEME_EMERALD:
                rootLayout.setBackgroundResource(R.drawable.bg_gradient_emerald);
                getWindow().setStatusBarColor(Color.parseColor("#059669"));
                controller.setAppearanceLightStatusBars(false);

                setupVibrantThemeHeader(R.drawable.bg_quick_add_glass);
                break;

            case TokenStore.THEME_DREAMY:
            default:
                rootLayout.setBackgroundResource(R.drawable.bg_gradient_pastel);
                getWindow().setStatusBarColor(Color.parseColor("#B29FE3"));
                controller.setAppearanceLightStatusBars(false);

                setupVibrantThemeHeader(R.drawable.bg_quick_add_glass);
                break;
>>>>>>> Stashed changes
        }
    }

    private void setupVibrantThemeHeader(int boxBackground) {
        tvAppTitle.setTextColor(Color.WHITE);
        tvCategoryTitle.setTextColor(Color.WHITE);
        tvTaskCount.setTextColor(Color.parseColor("#CCFFFFFF"));

        btnMenu.setColorFilter(Color.WHITE);
        if (btnRefresh != null) btnRefresh.setColorFilter(Color.WHITE);
        btnSearch.setColorFilter(Color.WHITE);
        btnEditList.setColorFilter(Color.WHITE);
        btnMoreOptions.setColorFilter(Color.WHITE);

        layoutQuickAdd.setBackgroundResource(boxBackground);
        btnAddQuick.setColorFilter(Color.WHITE);
        etQuickTask.setTextColor(Color.WHITE);
        etQuickTask.setHintTextColor(Color.parseColor("#B3FFFFFF"));

        layoutSearchBox.setBackgroundResource(boxBackground);
        etSearchQuery.setTextColor(Color.WHITE);
        etSearchQuery.setHintTextColor(Color.parseColor("#CCFFFFFF"));
        btnCloseSearch.setColorFilter(Color.WHITE);

        ivEmptyIcon.setColorFilter(Color.WHITE);
        tvEmptyTitle.setTextColor(Color.WHITE);
        tvEmptySub.setTextColor(Color.parseColor("#E6FFFFFF"));
    }

    /** Them nhanh cong viec qua thanh Quick Add */
    private void performQuickAdd() {
        String title = etQuickTask.getText().toString().trim();
        if (title.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tên công việc", Toast.LENGTH_SHORT).show();
            return;
        }
        title = VietnameseTelexHelper.autoAccentSentence(title);

        pbQuickAdd.setVisibility(View.VISIBLE);
        btnAddQuick.setVisibility(View.GONE);
        etQuickTask.setEnabled(false);

        Models.TaskRequest req = new Models.TaskRequest();
        req.title = title;
        req.taskDate = filterDate != null ? filterDate : TimeUtil.today();
        req.status = "TODO";
        req.priority = filterStarred ? "HIGH" : "MEDIUM";
        req.categoryId = filterCategoryId;

        api.createTask(req).enqueue(new Callback<Models.Task>() {
            @Override
            public void onResponse(Call<Models.Task> call, Response<Models.Task> r) {
                pbQuickAdd.setVisibility(View.GONE);
                btnAddQuick.setVisibility(View.VISIBLE);
                etQuickTask.setEnabled(true);

                if (r.isSuccessful() && r.body() != null) {
                    etQuickTask.setText("");
                    InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) imm.hideSoftInputFromWindow(etQuickTask.getWindowToken(), 0);
                    Toast.makeText(TaskListActivity.this, "✨ Đã thêm việc mới!", Toast.LENGTH_SHORT).show();
                    loadTasks();
                } else {
                    handleError(r);
                }
            }

            @Override
            public void onFailure(Call<Models.Task> call, Throwable t) {
                pbQuickAdd.setVisibility(View.GONE);
                btnAddQuick.setVisibility(View.VISIBLE);
                etQuickTask.setEnabled(true);
                networkError(t);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        overdueNotifiedInThisResume = false;
        loadTasks();
        loadCategories();
        handler.postDelayed(ticker, TICK_MS);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(ticker);
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
    }

    private void loadCategories() {
        api.getCategories().enqueue(new Callback<List<Models.Category>>() {
            @Override
            public void onResponse(Call<List<Models.Category>> call, Response<List<Models.Category>> r) {
                if (r.isSuccessful() && r.body() != null) {
                    categories.clear();
                    categories.addAll(r.body());
                }
            }
            @Override public void onFailure(Call<List<Models.Category>> call, Throwable t) {}
        });
    }

    private void loadTasks() {
        api.getTasks(null, null, null).enqueue(new Callback<List<Models.Task>>() {
            @Override
            public void onResponse(Call<List<Models.Task>> call, Response<List<Models.Task>> r) {
                if (r.isSuccessful() && r.body() != null) {
                    allTasks.clear();
                    allTasks.addAll(r.body());
                    ReminderScheduler.scheduleAll(TaskListActivity.this, allTasks);
                    applyFilter();
                    checkAndNotifyOverdue();
                } else {
                    handleError(r);
                }
            }

            @Override
            public void onFailure(Call<List<Models.Task>> call, Throwable t) {
                networkError(t);
            }
        });
    }

    private void checkAndNotifyOverdue() {
        if (overdueNotifiedInThisResume) return;
        int overdue = 0;
        Models.Task firstOverdue = null;
        long now = System.currentTimeMillis();
        for (Models.Task t : allTasks) {
            if ("DONE".equals(t.status)) continue;
            long due = TimeUtil.dueMillis(t.taskDate, t.taskTime);
            if (due > 0 && due < now) {
                overdue++;
                if (firstOverdue == null) firstOverdue = t;
            }
        }
        if (overdue > 0 && firstOverdue != null) {
            overdueNotifiedInThisResume = true;
            NotificationHelper.showOverdueNotification(this, overdue, firstOverdue.title);
        }
    }

        /**
     * Lọc và cập nhật danh sách công việc, tìm kiếm thông minh có dấu/không dấu và số đếm:
     * - Khi tìm kiếm: tìm kiếm toàn diện xuyên suốt mọi ngày và danh mục, không bị giới hạn bộ lọc ngày.
     * - Khi không tìm kiếm: áp dụng các bộ lọc ngày, trạng thái, gắn sao, danh mục.
     */
    private void applyFilter() {
        List<Models.Task> shown = new ArrayList<>();
        int doneCount = 0;
        boolean isSearching = !searchQuery.isEmpty();

        for (Models.Task t : allTasks) {
            if (isSearching) {
                // Tìm kiếm thông minh: tiêu đề và mô tả
                if (!matchesSearch(t.title, t.description, searchQuery)) {
                    continue;
                }
            } else {
                if (filterDate != null && !filterDate.equals(t.taskDate)) continue;
                if (filterStatus != null && !filterStatus.equals(t.status)) continue;
                if (filterStarred && !"HIGH".equals(t.priority)) continue;
                if (filterCategoryId != null && !filterCategoryId.equals(t.categoryId)) continue;
            }

            shown.add(t);
            if ("DONE".equals(t.status)) doneCount++;
        }

        adapter.setItems(shown);
        tvEmpty.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);

<<<<<<< Updated upstream
        // Cap nhat tieu de danh sach
        if (filterCategoryName != null) {
            tvCategoryTitle.setText(filterCategoryName);
        } else if (filterDate != null) {
            tvCategoryTitle.setText(TimeUtil.today().equals(filterDate)
                    ? "Hôm nay"
                    : "Ngày " + TimeUtil.prettyDate(filterDate));
        } else if (filterStarred) {
            tvCategoryTitle.setText("Quan trọng");
=======
        if (isSearching) {
            tvCategoryTitle.setText("Tìm: \"" + searchQuery + "\"");
            tvTaskCount.setText(shown.size() + " kết quả");
            tvEmptyTitle.setText("Không tìm thấy kết quả");
            tvEmptySub.setText("Không có công việc nào khớp với từ khóa \"" + searchQuery + "\"");
>>>>>>> Stashed changes
        } else {
            // Cập nhật tiêu đề danh sách
            if (filterCategoryName != null) {
                tvCategoryTitle.setText(filterCategoryName);
            } else if (filterDate != null) {
                tvCategoryTitle.setText("Hôm nay");
            } else if (filterStarred) {
                tvCategoryTitle.setText("Quan trọng");
            } else {
                tvCategoryTitle.setText("Công việc");
            }

            // Cập nhật số đếm "0/9" theo đúng thiết kế
            tvTaskCount.setText(doneCount + "/" + shown.size());
            tvEmptyTitle.setText("Danh sách trống");
            tvEmptySub.setText("Nhập việc vào ô 'Add a task...' ở trên\nhoặc bấm nút ＋ bên dưới.");
        }
    }

    /**
     * So khớp tìm kiếm thông minh:
     * - Hỗ trợ cả gõ có dấu lẫn không dấu (hoc -> Học, do an -> Đồ án, bao cao -> Báo cáo)
     * - Tìm kiếm theo từng từ khóa (multi-token search)
     * - So khớp cả tiêu đề lẫn phần mô tả chi tiết
     */
    private boolean matchesSearch(String title, String desc, String query) {
        if (query == null || query.trim().isEmpty()) return true;

        String qNorm = VietnameseTelexHelper.stripAccents(query);
        String titleNorm = VietnameseTelexHelper.stripAccents(title);
        String descNorm = VietnameseTelexHelper.stripAccents(desc);

        // So khớp trực tiếp chuỗi không dấu
        if (titleNorm.contains(qNorm) || descNorm.contains(qNorm)) {
            return true;
        }

        // So khớp theo từng từ đơn (tất cả các từ khóa gõ vào đều phải xuất hiện trong tiêu đề hoặc mô tả)
        String[] tokens = qNorm.split("\\s+");
        boolean allMatch = true;
        for (String token : tokens) {
            if (token.isEmpty()) continue;
            if (!titleNorm.contains(token) && !descNorm.contains(token)) {
                allMatch = false;
                break;
            }
        }
        if (allMatch) return true;

        // Thử giải mã Telex nếu người dùng đang gõ Telex dở dang (ví dụ: hocj, toanf)
        String telexConverted = VietnameseTelexHelper.convertTelex(query);
        if (!telexConverted.equals(query)) {
            String qTelexNorm = VietnameseTelexHelper.stripAccents(telexConverted);
            if (titleNorm.contains(qTelexNorm) || descNorm.contains(qTelexNorm)) {
                return true;
            }
        }

        return false;
    }

    /** Click 1 cham nut Star de danh dau viec quan trong (High Priority) */
    @Override
    public void onStarClick(Models.Task task) {
        final String oldPriority = task.priority;
        final String newPriority = "HIGH".equals(task.priority) ? "MEDIUM" : "HIGH";

        Models.TaskRequest req = new Models.TaskRequest();
        req.title = task.title;
        req.description = task.description;
        req.taskDate = task.taskDate;
        req.taskTime = task.taskTime;
        req.status = task.status;
        req.categoryId = task.categoryId;
        req.priority = newPriority;

        // Cap nhat ngay tren giao dien va sap xep / loc lai
        task.priority = newPriority;
        applyFilter();

        api.updateTask(task.id, req).enqueue(new Callback<Models.Task>() {
            @Override
            public void onResponse(Call<Models.Task> call, Response<Models.Task> r) {
                if (r.isSuccessful()) {
                    if ("HIGH".equals(newPriority)) {
                        Toast.makeText(TaskListActivity.this, "⭐ Đã gắn sao quan trọng!", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    task.priority = oldPriority;
                    applyFilter();
                    handleError(r);
                }
            }
            @Override public void onFailure(Call<Models.Task> call, Throwable t) {
                task.priority = oldPriority;
                applyFilter();
                networkError(t);
            }
        });
    }

    /** Click 1 cham vao checkbox tron tim: chuyen doi Hoan thanh <-> Chua xong */
    @Override
    public void onStatusClick(Models.Task task) {
        String next = "DONE".equals(task.status) ? "TODO" : "DONE";

        api.updateStatus(task.id, new Models.StatusRequest(next)).enqueue(new Callback<Models.Task>() {
            @Override
            public void onResponse(Call<Models.Task> call, Response<Models.Task> r) {
                if (r.isSuccessful()) {
                    if ("DONE".equals(next)) {
                        ReminderScheduler.cancel(TaskListActivity.this, task.id);
                    }
                    loadTasks();
                } else {
                    handleError(r);
                }
            }
            @Override public void onFailure(Call<Models.Task> call, Throwable t) { networkError(t); }
        });
    }

    @Override
    public void onClick(Models.Task task) {
        showTaskActionDialog(task);
    }

    /** Mo hop thoai chi tiet va thao tac cong viec */
    private void showTaskActionDialog(Models.Task task) {
        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.dialog_task_action, null);
        dialog.setContentView(view);

        TextView tvSheetTitle = view.findViewById(R.id.tvSheetTitle);
        TextView tvSheetTime = view.findViewById(R.id.tvSheetTime);
        ImageView ivSheetTimeIcon = view.findViewById(R.id.ivSheetTimeIcon);
        TextView tvSheetDescription = view.findViewById(R.id.tvSheetDescription);
        TextView tvSheetStatusBadge = view.findViewById(R.id.tvSheetStatusBadge);
        TextView tvSheetPriorityBadge = view.findViewById(R.id.tvSheetPriorityBadge);
        TextView tvSheetCategoryBadge = view.findViewById(R.id.tvSheetCategoryBadge);
        MaterialButton btnSheetToggleDone = view.findViewById(R.id.btnSheetToggleDone);
        MaterialButton btnSheetEdit = view.findViewById(R.id.btnSheetEdit);
        MaterialButton btnSheetDelete = view.findViewById(R.id.btnSheetDelete);

        tvSheetTitle.setText(task.title);

        if (task.description != null && !task.description.trim().isEmpty()) {
            tvSheetDescription.setVisibility(View.VISIBLE);
            tvSheetDescription.setText(task.description);
        } else {
            tvSheetDescription.setVisibility(View.GONE);
        }

        String dateStr = TimeUtil.prettyDate(task.taskDate);
        String timeStr = task.taskTime != null ? " lúc " + TimeUtil.hhmm(task.taskTime) : " (Cả ngày)";
        long due = TimeUtil.dueMillis(task.taskDate, task.taskTime);
        long now = System.currentTimeMillis();
        boolean isOverdue = (due > 0 && due < now && !"DONE".equals(task.status));

        if (isOverdue) {
            tvSheetTime.setText(dateStr + timeStr + " • ĐÃ QUÁ HẠN!");
            tvSheetTime.setTextColor(getColor(R.color.rose_primary));
            ivSheetTimeIcon.setImageTintList(ColorStateList.valueOf(getColor(R.color.rose_primary)));
        } else {
            tvSheetTime.setText(dateStr + timeStr);
            tvSheetTime.setTextColor(getColor(R.color.indigo_primary));
            ivSheetTimeIcon.setImageTintList(ColorStateList.valueOf(getColor(R.color.indigo_primary)));
        }

        if ("DONE".equals(task.status)) {
            tvSheetStatusBadge.setText("Đã hoàn thành");
            tvSheetStatusBadge.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.emerald_container)));
            tvSheetStatusBadge.setTextColor(getColor(R.color.emerald_primary));
        } else if ("IN_PROGRESS".equals(task.status)) {
            tvSheetStatusBadge.setText("Đang làm");
            tvSheetStatusBadge.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.amber_container)));
            tvSheetStatusBadge.setTextColor(getColor(R.color.amber_primary));
        } else {
            tvSheetStatusBadge.setText("Cần làm");
            tvSheetStatusBadge.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.slate_100)));
            tvSheetStatusBadge.setTextColor(getColor(R.color.slate_700));
        }

        if ("HIGH".equals(task.priority)) {
            tvSheetPriorityBadge.setText("Ưu tiên Cao");
            tvSheetPriorityBadge.setTextColor(getColor(R.color.primary));
        } else if ("LOW".equals(task.priority)) {
            tvSheetPriorityBadge.setText("Ưu tiên Thấp");
            tvSheetPriorityBadge.setTextColor(getColor(R.color.emerald_primary));
        } else {
            tvSheetPriorityBadge.setText("Ưu tiên Trung bình");
            tvSheetPriorityBadge.setTextColor(getColor(R.color.slate_700));
        }

        if (task.categoryName != null) {
            tvSheetCategoryBadge.setText(task.categoryName);
        } else {
            tvSheetCategoryBadge.setText("Chưa phân loại");
        }

        if (!"DONE".equals(task.status)) {
            btnSheetToggleDone.setText("Đánh dấu ĐÃ HOÀN THÀNH");
            btnSheetToggleDone.setIconResource(R.drawable.ic_check);
            btnSheetToggleDone.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.primary)));
            btnSheetToggleDone.setOnClickListener(v -> {
                dialog.dismiss();
                updateTaskStatus(task.id, "DONE");
            });
        } else {
            btnSheetToggleDone.setText("Đánh dấu CHƯA HOÀN THÀNH");
            btnSheetToggleDone.setIconResource(R.drawable.ic_clock);
            btnSheetToggleDone.setBackgroundTintList(ColorStateList.valueOf(getColor(R.color.amber_primary)));
            btnSheetToggleDone.setOnClickListener(v -> {
                dialog.dismiss();
                updateTaskStatus(task.id, "TODO");
            });
        }

        btnSheetEdit.setOnClickListener(v -> {
            dialog.dismiss();
            Intent i = new Intent(TaskListActivity.this, TaskEditActivity.class);
            i.putExtra(TaskEditActivity.EXTRA_TASK_ID, task.id);
            startActivity(i);
        });

        btnSheetDelete.setOnClickListener(v -> {
            dialog.dismiss();
            onLongClick(task);
        });

        dialog.show();
    }

    private void updateTaskStatus(long taskId, String newStatus) {
        api.updateStatus(taskId, new Models.StatusRequest(newStatus)).enqueue(new Callback<Models.Task>() {
            @Override
            public void onResponse(Call<Models.Task> call, Response<Models.Task> r) {
                if (r.isSuccessful()) {
                    if ("DONE".equals(newStatus)) {
                        ReminderScheduler.cancel(TaskListActivity.this, taskId);
                        Toast.makeText(TaskListActivity.this, "🎉 Đã hoàn thành!", Toast.LENGTH_SHORT).show();
                    }
                    loadTasks();
                } else {
                    handleError(r);
                }
            }
            @Override public void onFailure(Call<Models.Task> call, Throwable t) { networkError(t); }
        });
    }

    @Override
    public void onLongClick(Models.Task task) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa công việc?")
                .setMessage(task.title)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (d, w) -> api.deleteTask(task.id).enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> r) {
                        if (r.isSuccessful()) {
                            ReminderScheduler.cancel(TaskListActivity.this, task.id);
                            loadTasks();
                        } else {
                            handleError(r);
                        }
                    }
                    @Override public void onFailure(Call<Void> call, Throwable t) { networkError(t); }
                })).show();
    }

    /** Chon danh muc de loc cong viec (nhu Groceries) */
    private void showCategoryPicker() {
        List<String> items = new ArrayList<>();
        items.add("Tất cả danh mục");
        for (Models.Category c : categories) {
            items.add(c.name);
        }
        items.add("Quản lý / Thêm danh mục mới...");

        new AlertDialog.Builder(this)
                .setTitle("Chọn danh sách / Danh mục")
                .setItems(items.toArray(new String[0]), (dialog, which) -> {
                    if (which == 0) {
                        filterCategoryId = null;
                        filterCategoryName = null;
                        applyFilter();
                    } else if (which == items.size() - 1) {
                        startActivity(new Intent(this, CategoryActivity.class));
                    } else {
                        Models.Category selected = categories.get(which - 1);
                        filterCategoryId = selected.id;
                        filterCategoryName = selected.name;
                        applyFilter();
                    }
                })
                .show();
    }

        /** Menu tùy chọn chính của app */
    private void showMenuDialog() {
        String[] options = {
                "🎨 Đổi giao diện (6 chủ đề)",
                "📁 Quản lý danh mục",
                "📅 Lọc công việc theo ngày",
                "🚪 Đăng xuất"
        };

        new AlertDialog.Builder(this)
                .setTitle("Tùy chọn To Do List")
                .setItems(options, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            showThemePickerDialog();
                            break;
                        case 1:
                            startActivity(new Intent(this, CategoryActivity.class));
                            break;
                        case 2:
                            pickDate();
                            break;
                        case 3:
                            confirmLogout();
                            break;
                    }
                })
                .show();
    }

    /** Hộp thoại chọn trong 6 chủ đề giao diện trực quan */
    private void showThemePickerDialog() {
        String[] themeNames = {
                "🌸 Mộng mơ (Pastel Lavender)",
                "☁️ Tối giản (Minimalist Light)",
                "🌊 Đại dương (Ocean Breeze)",
                "🌅 Hoàng hôn (Sunset Glow)",
                "🍃 Thiên nhiên (Emerald Mint)",
                "🌙 Đêm huyền bí (Midnight Dark)"
        };
        String[] themeIds = {
                TokenStore.THEME_DREAMY,
                TokenStore.THEME_MINIMAL,
                TokenStore.THEME_OCEAN,
                TokenStore.THEME_SUNSET,
                TokenStore.THEME_EMERALD,
                TokenStore.THEME_MIDNIGHT
        };

        String currentTheme = store.getTheme();
        int selectedIndex = 0;
        for (int i = 0; i < themeIds.length; i++) {
            if (themeIds[i].equals(currentTheme)) {
                selectedIndex = i;
                break;
            }
        }

        new AlertDialog.Builder(this)
                .setTitle("Chọn chủ đề giao diện")
                .setSingleChoiceItems(themeNames, selectedIndex, (dialog, which) -> {
                    String chosenTheme = themeIds[which];
                    applyTheme(chosenTheme);
                    Toast.makeText(this, "Đã áp dụng: " + themeNames[which], Toast.LENGTH_SHORT).show();
                    dialog.dismiss();
                })
                .setNegativeButton("Đóng", null)
                .show();
    }

    private void pickDate() {
        MaterialDatePicker<Long> datePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Lọc công việc theo ngày")
                .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
                .build();
        datePicker.addOnPositiveButtonClickListener(selection -> {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
            filterDate = sdf.format(new Date(selection));
            filterStatus = null;
            filterStarred = false;
            updatingChips = true;
            chipGroup.clearCheck();
            updatingChips = false;
            applyFilter();
        });
        datePicker.show(getSupportFragmentManager(), "FILTER_DATE_PICKER");
    }

    private void handleError(Response<?> r) {
        if (r.code() == 401) {
            Toast.makeText(this, "Phiên đăng nhập đã hết hạn, vui lòng đăng nhập lại", Toast.LENGTH_LONG).show();
            logout();
        } else {
            Toast.makeText(this, ApiClient.errorMessage(r), Toast.LENGTH_LONG).show();
        }
    }

    private void networkError(Throwable t) {
        Toast.makeText(this, "Không kết nối được server. Hãy kiểm tra Backend đã chạy chưa.", Toast.LENGTH_LONG).show();
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Đăng xuất?")
                .setMessage("Bạn có chắc chắn muốn đăng xuất khỏi tài khoản?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Đăng xuất", (d, w) -> logout())
                .show();
    }

    private void logout() {
        for (Models.Task t : allTasks) ReminderScheduler.cancel(this, t.id);
        NotificationHelper.cancel(this, 8888);
        store.clear();
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
