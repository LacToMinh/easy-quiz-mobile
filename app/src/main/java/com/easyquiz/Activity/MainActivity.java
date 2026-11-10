package com.easyquiz.Activity;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.Html;
import android.text.TextWatcher;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.easyquiz.Adapter.CategoryAdapter;
import com.easyquiz.Database.AppDatabase;
import com.easyquiz.Domain.CategoryModel;
import com.easyquiz.Domain.UserModel;
import com.easyquiz.Helper.SessionManager;
import com.easyquiz.R;
import com.easyquiz.ViewModel.MainViewModel;
import com.easyquiz.databinding.ActivityMainBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private MainViewModel viewModel;
    private CategoryAdapter categoryAdapter;
    private final List<CategoryModel> fullCategoryList = new ArrayList<>();
    private ObjectAnimator wavingHandAnim;
    private String currentFilter = "all";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Edge-to-edge immersive status bar & navigation bar (tràn viền như Foodie Hình 2)
        androidx.core.view.WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        getWindow().addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            getWindow().setStatusBarContrastEnforced(false);
            getWindow().setNavigationBarContrastEnforced(false);
        }
        getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);
        getWindow().setNavigationBarColor(android.graphics.Color.TRANSPARENT);

        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        androidx.core.view.WindowInsetsControllerCompat insetsController =
                new androidx.core.view.WindowInsetsControllerCompat(getWindow(), getWindow().getDecorView());
        insetsController.setAppearanceLightStatusBars(false); // Crisp white system icons (clock, wifi, battery)
        insetsController.setAppearanceLightNavigationBars(true);

        // Apply top status bar inset directly to headerLayout padding so contents sit below notch/cutout
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(binding.headerLayout, (v, windowInsets) -> {
            androidx.core.graphics.Insets insets = windowInsets.getInsets(androidx.core.view.WindowInsetsCompat.Type.statusBars());
            v.setPadding(
                    v.getPaddingLeft(),
                    insets.top + (int) (6 * getResources().getDisplayMetrics().density),
                    v.getPaddingRight(),
                    (int) (10 * getResources().getDisplayMetrics().density)
            );
            // Dynamically size canopy background to cover status bar + header + ~75% of banner
            android.view.ViewGroup.LayoutParams lp = binding.canopyBgView.getLayoutParams();
            if (lp != null) {
                lp.height = insets.top + (int) (200 * getResources().getDisplayMetrics().density);
                binding.canopyBgView.setLayoutParams(lp);
            }
            return windowInsets;
        });

        // Dynamic status bar icons when scrolling past lush canopy onto cream background
        binding.contentScrollView.setOnScrollChangeListener((androidx.core.widget.NestedScrollView.OnScrollChangeListener)
                (v, scrollX, scrollY, oldScrollX, oldScrollY) -> {
                    boolean pastCanopy = scrollY > (getResources().getDisplayMetrics().density * 180);
                    insetsController.setAppearanceLightStatusBars(pastCanopy);
                });

        // Apply bottom navigation bar inset to floating bottom bar wrapper
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(binding.bottomNavWrapper, (v, windowInsets) -> {
            androidx.core.graphics.Insets insets = windowInsets.getInsets(androidx.core.view.WindowInsetsCompat.Type.navigationBars());
            android.view.ViewGroup.MarginLayoutParams lp = (android.view.ViewGroup.MarginLayoutParams) v.getLayoutParams();
            lp.bottomMargin = insets.bottom + (int) (8 * getResources().getDisplayMetrics().density);
            v.setLayoutParams(lp);
            return windowInsets;
        });

        initCategory();
        initProfile();
        initNavigation();
        initSearchAndFilter();
        initDailyGoalBanner();
        startWavingHandAnimation();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (wavingHandAnim != null && wavingHandAnim.isPaused()) {
            wavingHandAnim.resume();
        }
        refreshProfile();
        viewModel.loadCategories().observe(this, categories -> {
            if (categories != null && !categories.isEmpty()) {
                fullCategoryList.clear();
                for (CategoryModel cat : categories) {
                    if (cat.getId() < 100) {
                        fullCategoryList.add(cat);
                    }
                }
                applyFilter();
            }
        });
    }

    private void initNavigation() {
        // Áp dụng hiệu ứng nảy đàn hồi (Touch bounce) cực mượt cho các nút & thẻ chính
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.fabBtn);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.dailyGoalCard);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.goalMascotCard);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.resumeLearningBtn);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.miniChallengeBanner);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.registerChallengeBtn);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.navHomeBtn);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.navHistoryBtn);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.navQuizzesBtn);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.navProfileBtn);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.headerAvatarImg);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.recentQuizCard);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.recentReplayBtn);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.recentQuizCard2);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.recentReplayBtn2);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.dealCard2);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.btnDeal2);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.filterAll);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.filterCode);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.filterLang);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.filterGeneral);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.filterScience);

        // Tab 1: Trang chủ
        binding.navHomeBtn.setOnClickListener(v -> {
            binding.contentScrollView.smoothScrollTo(0, 0);
        });

        // Tab 2: Đã luyện (Lịch sử làm bài thi)
        View.OnClickListener openHistoryListener = v -> {
            Intent intent = new Intent(MainActivity.this, HistoryActivity.class);
            startActivity(intent);
        };
        binding.navHistoryBtn.setOnClickListener(openHistoryListener);
        binding.viewHistoryQuickTxt.setOnClickListener(openHistoryListener);

        // Center FAB: Tạo đề thi mới
        binding.fabBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CreateQuizActivity.class);
            startActivity(intent);
        });

        // Tab 4: Kho đề cá nhân (Quản lý các bộ đề đã tạo)
        binding.navQuizzesBtn.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, QuizLibraryActivity.class);
            startActivity(intent);
        });

        // Tab 5: Hồ sơ cá nhân
        View.OnClickListener openProfileListener = v -> {
            Intent intent = new Intent(MainActivity.this, ProfileActivity.class);
            startActivity(intent);
        };
        binding.navProfileBtn.setOnClickListener(openProfileListener);
        binding.headerAvatarImg.setOnClickListener(openProfileListener);

        // Luyện tập gần đây (Foodie style "Order again")
        View.OnClickListener startRecentQuizListener = v -> {
            if (!fullCategoryList.isEmpty()) {
                Intent intent = new Intent(MainActivity.this, QuizPlayActivity.class);
                intent.putExtra("category", fullCategoryList.get(0));
                startActivity(intent);
            } else {
                Toast.makeText(this, "Đang tải bộ đề gần nhất...", Toast.LENGTH_SHORT).show();
            }
        };
        binding.recentQuizCard.setOnClickListener(startRecentQuizListener);
        binding.recentReplayBtn.setOnClickListener(startRecentQuizListener);

        View.OnClickListener startRecentQuiz2Listener = v -> {
            if (fullCategoryList.size() > 1) {
                Intent intent = new Intent(MainActivity.this, QuizPlayActivity.class);
                intent.putExtra("category", fullCategoryList.get(1));
                startActivity(intent);
            } else if (!fullCategoryList.isEmpty()) {
                Intent intent = new Intent(MainActivity.this, QuizPlayActivity.class);
                intent.putExtra("category", fullCategoryList.get(0));
                startActivity(intent);
            } else {
                Toast.makeText(this, "Đang tải bài thi...", Toast.LENGTH_SHORT).show();
            }
        };
        binding.recentQuizCard2.setOnClickListener(startRecentQuiz2Listener);
        binding.recentReplayBtn2.setOnClickListener(startRecentQuiz2Listener);

        binding.goalMascotCard.setOnClickListener(v -> {
            com.easyquiz.Domain.UserModel user = new com.easyquiz.Helper.SessionManager(this).getUser();
            String comp = user != null ? user.getAvatarUrl() : "fox";
            String mascotName = com.easyquiz.Helper.MascotHelper.getMascotName(comp);
            String emoji = com.easyquiz.Helper.MascotHelper.getMascotEmoji(comp);
            android.widget.Toast.makeText(this, emoji + " " + mascotName + ": Bạn đang học rất chăm chỉ! Cố lên nhé! ⭐", android.widget.Toast.LENGTH_SHORT).show();
            binding.goalMascotCard.animate().scaleX(1.12f).scaleY(1.12f).setDuration(150).withEndAction(() -> {
                binding.goalMascotCard.animate().scaleX(1.0f).scaleY(1.0f).setDuration(150).start();
            }).start();
        });

        binding.miniChallengeBanner.setOnClickListener(v -> {
            Toast.makeText(this, "Đã ghi danh tham gia Đấu trường lúc 20:00! Nhớ vào thi nhé 🏆", Toast.LENGTH_LONG).show();
        });

        binding.registerChallengeBtn.setOnClickListener(v -> {
            Toast.makeText(this, "Đã đăng ký tham gia Đấu trường trí tuệ thành công! +200 xu khi tham gia 🎉", Toast.LENGTH_SHORT).show();
        });

        View.OnClickListener startDeal2Listener = v -> {
            Toast.makeText(this, "Đã kích hoạt Chuỗi 7 ngày! Luyện tập ngay hôm nay để nhân đôi XP ⚡", Toast.LENGTH_SHORT).show();
        };
        binding.dealCard2.setOnClickListener(startDeal2Listener);
        binding.btnDeal2.setOnClickListener(startDeal2Listener);

        binding.viewAllTxt.setOnClickListener(v -> {
            selectFilterChip("all");
            binding.searchEdt.setText("");
        });
    }

    private void initCategory() {
        // Bento 2-column Grid Layout
        binding.categoryRecyclerview.setLayoutManager(new GridLayoutManager(this, 2));
        categoryAdapter = new CategoryAdapter(new ArrayList<>(), category -> {
            if (category.getId() >= 100) {
                String[] options = {
                        "▶️ Vào thi ngay (" + category.getQuestionCount() + " câu)",
                        "⚙️ Quản lý & Chỉnh sửa chi tiết",
                        "🗑 Xóa bộ đề này"
                };
                new MaterialAlertDialogBuilder(this)
                        .setTitle("⭐ " + category.getName())
                        .setItems(options, (dialog, which) -> {
                            if (which == 0) {
                                Intent intent = new Intent(MainActivity.this, QuizPlayActivity.class);
                                intent.putExtra("category", category);
                                startActivity(intent);
                            } else if (which == 1) {
                                Intent intent = new Intent(MainActivity.this, ManageQuizActivity.class);
                                intent.putExtra("category", category);
                                intent.putExtra("categoryId", category.getId());
                                startActivity(intent);
                            } else {
                                new MaterialAlertDialogBuilder(this)
                                        .setTitle("Xác nhận xóa bộ đề 🗑")
                                        .setMessage("Bạn có chắc chắn muốn xóa bộ đề '" + category.getName() + "' không?")
                                        .setPositiveButton("Xóa bộ đề", (d, w) -> {
                                            AppDatabase.databaseWriteExecutor.execute(() -> {
                                                AppDatabase db = AppDatabase.getInstance(MainActivity.this);
                                                db.categoryDao().deleteById(category.getId());
                                                db.questionDao().deleteByCategory(category.getId());
                                            });
                                            fullCategoryList.remove(category);
                                            applyFilter();
                                            Toast.makeText(this, "🗑 Đã xóa bộ đề '" + category.getName() + "'!", Toast.LENGTH_SHORT).show();
                                        })
                                        .setNegativeButton("Hủy", null)
                                        .show();
                            }
                        })
                        .setNegativeButton("Đóng", null)
                        .show();
            } else {
                Intent intent = new Intent(MainActivity.this, QuizPlayActivity.class);
                intent.putExtra("category", category);
                startActivity(intent);
            }
        });
        binding.categoryRecyclerview.setAdapter(categoryAdapter);

        binding.progressBar.setVisibility(View.VISIBLE);
        viewModel.loadCategories().observe(this, categories -> {
            binding.progressBar.setVisibility(View.GONE);
            if (categories != null && !categories.isEmpty()) {
                fullCategoryList.clear();
                for (CategoryModel cat : categories) {
                    // Ngoài Trang chủ chỉ hiển thị các bộ đề mặc định của hệ thống
                    if (cat.getId() < 100) {
                        fullCategoryList.add(cat);
                    }
                }
                applyFilter();
            }
        });
    }

    private void initProfile() {
        refreshProfile();
    }

    private void refreshProfile() {
        SessionManager sessionManager = new SessionManager(this);
        UserModel localUser = sessionManager.getUser();
        if (localUser != null) {
            updateUserUI(localUser);
        }

        viewModel.loadProfile().observe(this, user -> {
            if (user != null) {
                updateUserUI(user);
            }
        });
    }

    private void updateUserUI(UserModel user) {
        String name = user.getFullName() != null && !user.getFullName().trim().isEmpty() ? user.getFullName() : "Alex Johnson";
        binding.greetingTxt.setText(name);
        binding.coinsChip.setText(String.format(java.util.Locale.getDefault(), "%,d", user.getCoins()));
        binding.streakChip.setText(user.getStreakDays() + " ngày");

        String companion = user.getAvatarUrl();
        binding.headerAvatarImg.setImageResource(com.easyquiz.Helper.MascotHelper.getAvatarResId(companion));
        binding.goalMascotImg.setImageResource(com.easyquiz.Helper.MascotHelper.getFullMascotResId(companion));
    }

    private void initSearchAndFilter() {
        binding.searchEdt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.filterAll.setOnClickListener(v -> selectFilterChip("all"));
        binding.filterCode.setOnClickListener(v -> selectFilterChip("code"));
        binding.filterLang.setOnClickListener(v -> selectFilterChip("lang"));
        binding.filterGeneral.setOnClickListener(v -> selectFilterChip("general"));
        binding.filterScience.setOnClickListener(v -> selectFilterChip("science"));
    }

    private void selectFilterChip(String filter) {
        currentFilter = filter;

        setSingleCategoryCard(binding.cardCatAll, binding.boxCatAll, binding.iconCatAll, binding.txtCatAll,
                "all".equals(filter), R.drawable.bg_cat_card_all_active, R.drawable.bg_box_cat_all, 0xFF1B5E20);

        setSingleCategoryCard(binding.cardCatCode, binding.boxCatCode, binding.iconCatCode, binding.txtCatCode,
                "code".equals(filter), R.drawable.bg_cat_card_code_active, R.drawable.bg_box_cat_code, 0xFF2563EB);

        setSingleCategoryCard(binding.cardCatLang, binding.boxCatLang, binding.iconCatLang, binding.txtCatLang,
                "lang".equals(filter), R.drawable.bg_cat_card_lang_active, R.drawable.bg_box_cat_lang, 0xFFEA580C);

        setSingleCategoryCard(binding.cardCatScience, binding.boxCatScience, binding.iconCatScience, binding.txtCatScience,
                "science".equals(filter), R.drawable.bg_cat_card_science_active, R.drawable.bg_box_cat_science, 0xFF9333EA);

        setSingleCategoryCard(binding.cardCatGeneral, binding.boxCatGeneral, binding.iconCatGeneral, binding.txtCatGeneral,
                "general".equals(filter), R.drawable.bg_cat_card_trivia_active, R.drawable.bg_box_cat_trivia, 0xFFD97706);

        applyFilter();
    }

    private void setSingleCategoryCard(android.view.View card, android.view.View box, android.widget.ImageView icon, TextView txt,
                                      boolean isActive, int activeBgRes, int inactiveBoxRes, int activeColor) {
        if (isActive) {
            card.setBackgroundResource(activeBgRes);
            card.setElevation(getResources().getDisplayMetrics().density * 4f);
            txt.setTextColor(0xFFFFFFFF);
        } else {
            card.setBackgroundResource(R.drawable.bg_category_card_inactive);
            card.setElevation(getResources().getDisplayMetrics().density * 1.5f);
            txt.setTextColor(getColor(R.color.text_on_surface));
        }
    }

    private void applyFilter() {
        String keyword = binding.searchEdt.getText() != null ?
                binding.searchEdt.getText().toString().trim().toLowerCase() : "";

        List<CategoryModel> filtered = new ArrayList<>();
        for (CategoryModel item : fullCategoryList) {
            if (item.getId() >= 100) continue;
            String nameLower = item.getName() != null ? item.getName().toLowerCase() : "";

            boolean matchesKeyword = keyword.isEmpty() || nameLower.contains(keyword);
            boolean matchesCategory = true;

            if ("code".equals(currentFilter)) {
                matchesCategory = nameLower.contains("java") || nameLower.contains("lập trình") || nameLower.contains("sql") || nameLower.contains("dữ liệu");
            } else if ("lang".equals(currentFilter)) {
                matchesCategory = nameLower.contains("anh") || nameLower.contains("english") || nameLower.contains("ielts");
            } else if ("general".equals(currentFilter)) {
                matchesCategory = nameLower.contains("chung") || nameLower.contains("xã hội") || nameLower.contains("tri thức");
            } else if ("science".equals(currentFilter)) {
                matchesCategory = nameLower.contains("toán") || nameLower.contains("khoa học") || nameLower.contains("lý");
            }

            if (matchesKeyword && matchesCategory) {
                filtered.add(item);
            }
        }

        categoryAdapter.updateList(filtered);
    }

    private void initDailyGoalBanner() {
        binding.goalTitleTxt.setText("ÔN THI ĐỈNH CAO!\nCHINH PHỤC ĐIỂM 10");
        binding.goalSubtitleTxt.setText("Mục tiêu hôm nay: 2/5 bài · Nhận ngay +50 XP ⚡");
        binding.resumeLearningBtn.setOnClickListener(v -> {
            if (!fullCategoryList.isEmpty()) {
                Intent intent = new Intent(MainActivity.this, QuizPlayActivity.class);
                intent.putExtra("category", fullCategoryList.get(0));
                startActivity(intent);
            } else {
                Toast.makeText(this, "Đang tải danh sách bài thi...", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void startWavingHandAnimation() {
        if (binding.wavingHandTxt != null && binding.wavingHandTxt.getVisibility() == View.VISIBLE) {
            if (wavingHandAnim == null) {
                wavingHandAnim = ObjectAnimator.ofFloat(binding.wavingHandTxt, View.ROTATION, -8f, 15f);
                wavingHandAnim.setDuration(900);
                wavingHandAnim.setRepeatMode(ValueAnimator.REVERSE);
                wavingHandAnim.setRepeatCount(ValueAnimator.INFINITE);
                wavingHandAnim.setInterpolator(new AccelerateDecelerateInterpolator());
            }
            if (!wavingHandAnim.isStarted()) {
                wavingHandAnim.start();
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (wavingHandAnim != null && wavingHandAnim.isRunning()) {
            wavingHandAnim.pause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (wavingHandAnim != null) {
            wavingHandAnim.cancel();
            wavingHandAnim = null;
        }
    }

    private void showProfileMenu() {
        SessionManager sessionManager = new SessionManager(this);
        if (sessionManager.isLoggedIn()) {
            UserModel user = sessionManager.getUser();
            String name = user != null && user.getFullName() != null ? user.getFullName() : "Alex Johnson";
            String email = user != null && user.getEmail() != null ? user.getEmail() : "alex@easyquiz.com";
            int coins = user != null ? user.getCoins() : 150;
            int streak = user != null ? user.getStreakDays() : 5;
            String companion = user != null ? user.getAvatarUrl() : "fox";
            String mascotName = com.easyquiz.Helper.MascotHelper.getMascotName(companion);
            String mascotEmoji = com.easyquiz.Helper.MascotHelper.getMascotEmoji(companion);

            new MaterialAlertDialogBuilder(this)
                    .setTitle("Hồ sơ học viên EasyQuiz")
                    .setMessage("👤 Tên: " + name + "\n📧 Email: " + email + "\n" + mascotEmoji + " Linh vật: " + mascotName + "\n🪙 Điểm tích lũy: " + coins + " xu\n🔥 Streak: " + streak + " ngày liên tiếp")
                    .setPositiveButton("Đổi linh vật", (dialog, which) -> showChangeCompanionDialog())
                    .setNeutralButton("Đăng xuất", (dialog, which) -> {
                        sessionManager.logout();
                        Toast.makeText(MainActivity.this, "Đã đăng xuất tài khoản", Toast.LENGTH_SHORT).show();
                        Intent authIntent = new Intent(MainActivity.this, AuthActivity.class);
                        authIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(authIntent);
                        finish();
                    })
                    .setNegativeButton("Quản lý bộ đề", (dialog, which) -> {
                        startActivity(new Intent(MainActivity.this, QuizLibraryActivity.class));
                    })
                    .show();
        } else {
            startActivity(new Intent(MainActivity.this, AuthActivity.class));
        }
    }

    private void showChangeCompanionDialog() {
        String[] items = new String[] {
            "🎓 Alex Johnson (Thủ khoa Toàn diện)",
            "✨ Mia Linh (Chiến thần Ngoại ngữ)",
            "💡 Minh Triết (Bậc thầy Logic & Code)",
            "🎨 Hải Đăng (Siêu sao Khoa học Tự nhiên)"
        };
        String[] keys = new String[] { "alex", "mia", "minh", "haidang" };

        new MaterialAlertDialogBuilder(this)
            .setTitle("Chọn linh vật đồng hành ✨")
            .setItems(items, (dialog, which) -> {
                String selectedKey = keys[which];
                SessionManager sessionManager = new SessionManager(this);
                UserModel u = sessionManager.getUser();
                if (u != null) {
                    u.setAvatarUrl(selectedKey);
                    sessionManager.saveUser(u);
                    updateUserUI(u);
                    Toast.makeText(this, "Đã chọn " + items[which] + " làm bạn đồng hành! 🎉", Toast.LENGTH_SHORT).show();
                }
            })
            .setNegativeButton("Hủy", null)
            .show();
    }
}
