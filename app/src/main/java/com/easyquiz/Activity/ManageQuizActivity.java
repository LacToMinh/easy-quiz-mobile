package com.easyquiz.Activity;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.easyquiz.Database.AppDatabase;
import com.easyquiz.Database.Entity.QuestionEntity;
import com.easyquiz.Domain.CategoryModel;
import com.easyquiz.Domain.UserModel;
import com.easyquiz.Helper.MascotHelper;
import com.easyquiz.Helper.SessionManager;
import com.easyquiz.R;
import com.easyquiz.databinding.ActivityManageQuizBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ManageQuizActivity extends AppCompatActivity {

    private ActivityManageQuizBinding binding;
    private final List<QuestionEntity> allQuestions = new ArrayList<>();
    private final List<QuestionEntity> displayedQuestions = new ArrayList<>();
    private QuestionEntity currentEditingQuestion = null;
    private int editingCorrectOption = 0;
    private int currentCategoryId = -1;
    private CategoryModel currentCategory = null;
    private String currentSelectedFilter = "ALL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityManageQuizBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        binding.editBottomSheet.setVisibility(View.GONE);
        setupCategoryData();
        initListeners();

        getOnBackPressedDispatcher().addCallback(this, new androidx.activity.OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (binding.editBottomSheet.getVisibility() == View.VISIBLE) {
                    binding.editBottomSheet.setVisibility(View.GONE);
                } else {
                    finish();
                }
            }
        });
    }

    private void setupCategoryData() {
        currentCategory = (CategoryModel) getIntent().getSerializableExtra("category");
        currentCategoryId = getIntent().getIntExtra("categoryId", currentCategory != null ? currentCategory.getId() : -1);

        if (currentCategory != null) {
            binding.manageQuizTitleTxt.setText(currentCategory.getName());
            binding.manageQuizHeroTitleTxt.setText(currentCategory.getName());
            binding.manageQuizCountTxt.setText("⏱  " + currentCategory.getQuestionCount() + " câu hỏi");
        }

        binding.playQuizNowBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, QuizPlayActivity.class);
            if (currentCategory != null) {
                intent.putExtra("category", currentCategory);
            }
            startActivity(intent);
        });

        loadQuestionsFromDb();
    }

    private void loadQuestionsFromDb() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(ManageQuizActivity.this);
            
            // Nếu mở trực tiếp từ menu "Kho đề" mà chưa có Category cụ thể:
            // Tự động tìm bộ đề do người dùng tạo (hoặc bộ đề đầu tiên trong DB)
            if (currentCategoryId <= 0) {
                List<com.easyquiz.Database.Entity.CategoryEntity> allCats = db.categoryDao().getAllCategories();
                if (allCats != null && !allCats.isEmpty()) {
                    com.easyquiz.Database.Entity.CategoryEntity chosen = allCats.get(0);
                    currentCategoryId = chosen.id;
                    currentCategory = chosen.toModel();
                    final com.easyquiz.Database.Entity.CategoryEntity finalChosen = chosen;
                    runOnUiThread(() -> {
                        binding.manageQuizTitleTxt.setText(finalChosen.name);
                        binding.manageQuizHeroTitleTxt.setText(finalChosen.name);
                        binding.manageQuizCountTxt.setText("⏱  " + finalChosen.questionCount + " câu hỏi");
                    });
                }
            }

            List<QuestionEntity> questions = null;
            if (currentCategoryId > 0) {
                questions = db.questionDao().getQuestionsByCategory(currentCategoryId);
            }

            if (questions == null || questions.isEmpty()) {
                questions = createDefaultFallbackQuestions();
            }

            final List<QuestionEntity> loaded = questions;
            runOnUiThread(() -> {
                allQuestions.clear();
                allQuestions.addAll(loaded);
                displayedQuestions.clear();
                displayedQuestions.addAll(loaded);
                renderQuestionsList();
            });
        });
    }

    private List<QuestionEntity> createDefaultFallbackQuestions() {
        List<QuestionEntity> list = new ArrayList<>();
        list.add(createEntity(1, currentCategoryId > 0 ? currentCategoryId : 1,
                "Trong Java, từ khóa nào dùng để kế thừa một lớp (class)?",
                "extends", "implements", "inherits", "super", 0, "Trung bình",
                "Giải thích: Trong Java dùng từ khóa extends để kế thừa class, implements dùng cho interface."));
        list.add(createEntity(2, currentCategoryId > 0 ? currentCategoryId : 1,
                "Biến static trong ngôn ngữ Java có đặc điểm gì?",
                "Thuộc về lớp (Class)", "Thuộc về đối tượng (Object)", "Cả hai", "Không thuộc về cái nào", 0, "Dễ",
                "Giải thích: Biến static là biến tĩnh thuộc về phạm vi class, được chia sẻ chung giữa các instance."));
        list.add(createEntity(3, currentCategoryId > 0 ? currentCategoryId : 1,
                "Interface trong Java có thể chứa phương thức có thân hàm không (Java 8+)?",
                "Có, thông qua default/static method", "Không bao giờ", "Chỉ trong abstract class", "Tùy vào IDE", 0, "Khó",
                "Giải thích: Từ Java 8, interface có thể chứa default method và static method có thân hàm."));
        return list;
    }

    private QuestionEntity createEntity(int id, int catId, String content, String a, String b, String c, String d, int correct, String diff, String exp) {
        QuestionEntity q = new QuestionEntity();
        q.id = id;
        q.categoryId = catId;
        q.content = content;
        q.optionA = a;
        q.optionB = b;
        q.optionC = c;
        q.optionD = d;
        q.correctOption = correct;
        q.difficulty = diff;
        q.explanation = exp;
        return q;
    }

    private void renderQuestionsList() {
        // Hide fallback static cards
        binding.qCard1.setVisibility(View.GONE);
        binding.qCard2.setVisibility(View.GONE);
        binding.qCard3.setVisibility(View.GONE);

        binding.questionsContainer.removeAllViews();
        binding.displayCountBadge.setText(displayedQuestions.size() + " hiển thị");
        binding.manageQuizCountTxt.setText("⏱  " + allQuestions.size() + " câu hỏi");

        if (displayedQuestions.isEmpty()) {
            TextView emptyTxt = new TextView(this);
            emptyTxt.setText("Không tìm thấy câu hỏi phù hợp với điều kiện tìm kiếm/lọc.");
            emptyTxt.setTextColor(Color.parseColor("#94A3B8"));
            emptyTxt.setTextSize(13f);
            emptyTxt.setGravity(Gravity.CENTER);
            emptyTxt.setPadding(0, 40, 0, 40);
            binding.questionsContainer.addView(emptyTxt);
            return;
        }

        for (int i = 0; i < displayedQuestions.size(); i++) {
            QuestionEntity q = displayedQuestions.get(i);
            int displayIndex = i + 1;

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, dpToPx(12));
            card.setLayoutParams(lp);
            card.setPadding(dpToPx(14), dpToPx(14), dpToPx(14), dpToPx(14));
            card.setElevation(dpToPx(2));

            // Alternating accent styling
            if (i % 3 == 0) {
                card.setBackgroundResource(R.drawable.bg_accent_card_left_red);
            } else if (i % 3 == 1) {
                card.setBackgroundResource(R.drawable.bg_accent_card_left_blue);
            } else {
                card.setBackgroundResource(R.drawable.bg_accent_card_left_purple);
            }

            // Top Header: Number, Difficulty Tag, Edit Button, Delete Button
            LinearLayout headerRow = new LinearLayout(this);
            headerRow.setOrientation(LinearLayout.HORIZONTAL);
            headerRow.setGravity(Gravity.CENTER_VERTICAL);

            TextView numBadge = new TextView(this);
            numBadge.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(24), dpToPx(24)));
            numBadge.setBackgroundResource(R.drawable.bg_pill_terracotta_active);
            numBadge.setText(String.valueOf(displayIndex));
            numBadge.setTextColor(Color.WHITE);
            numBadge.setTextSize(11f);
            numBadge.setGravity(Gravity.CENTER);
            headerRow.addView(numBadge);

            TextView diffTag = new TextView(this);
            LinearLayout.LayoutParams diffLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            diffLp.setMargins(dpToPx(8), 0, 0, 0);
            diffTag.setLayoutParams(diffLp);
            diffTag.setBackgroundResource(R.drawable.bg_tag_wrong);
            diffTag.setText(q.difficulty != null ? q.difficulty : "Trung bình");
            diffTag.setTextColor(Color.parseColor("#C2410C"));
            diffTag.setTextSize(10f);
            diffTag.setPadding(dpToPx(8), dpToPx(2), dpToPx(8), dpToPx(2));
            headerRow.addView(diffTag);

            View spacer = new View(this);
            LinearLayout.LayoutParams spacerLp = new LinearLayout.LayoutParams(0, 1, 1.0f);
            spacer.setLayoutParams(spacerLp);
            headerRow.addView(spacer);

            TextView editBtn = new TextView(this);
            editBtn.setText("✎");
            editBtn.setTextSize(16f);
            editBtn.setTextColor(Color.parseColor("#64748B"));
            editBtn.setPadding(dpToPx(6), dpToPx(4), dpToPx(6), dpToPx(4));
            editBtn.setOnClickListener(v -> openEditQuestion(q));
            headerRow.addView(editBtn);

            TextView delBtn = new TextView(this);
            delBtn.setText("🗑");
            delBtn.setTextSize(15f);
            delBtn.setTextColor(Color.parseColor("#EF4444"));
            delBtn.setPadding(dpToPx(6), dpToPx(4), dpToPx(6), dpToPx(4));
            delBtn.setOnClickListener(v -> confirmDeleteQuestion(q));
            headerRow.addView(delBtn);

            card.addView(headerRow);

            // Question Content
            TextView contentTxt = new TextView(this);
            LinearLayout.LayoutParams contentLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            contentLp.setMargins(0, dpToPx(8), 0, 0);
            contentTxt.setLayoutParams(contentLp);
            contentTxt.setText(q.content);
            contentTxt.setTextColor(Color.parseColor("#1E1B18"));
            contentTxt.setTextSize(13.5f);
            card.addView(contentTxt);

            // Bottom Correct Answer Tag & Timing
            LinearLayout bottomRow = new LinearLayout(this);
            bottomRow.setOrientation(LinearLayout.HORIZONTAL);
            bottomRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams bottomLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            bottomLp.setMargins(0, dpToPx(8), 0, 0);
            bottomRow.setLayoutParams(bottomLp);

            String correctLetter = "A";
            String correctText = q.optionA != null ? q.optionA : "";
            if (q.correctOption == 1) { correctLetter = "B"; correctText = q.optionB != null ? q.optionB : ""; }
            else if (q.correctOption == 2) { correctLetter = "C"; correctText = q.optionC != null ? q.optionC : ""; }
            else if (q.correctOption == 3) { correctLetter = "D"; correctText = q.optionD != null ? q.optionD : ""; }

            TextView ansTag = new TextView(this);
            ansTag.setBackgroundResource(R.drawable.bg_pill_correct_tag);
            ansTag.setText("✓  Đáp án: " + correctLetter + " (" + (correctText.length() > 24 ? correctText.substring(0, 24) + "..." : correctText) + ")");
            ansTag.setTextColor(Color.parseColor("#16A34A"));
            ansTag.setTextSize(11f);
            ansTag.setPadding(dpToPx(10), dpToPx(3), dpToPx(10), dpToPx(3));
            bottomRow.addView(ansTag);

            card.addView(bottomRow);

            card.setOnClickListener(v -> openEditQuestion(q));
            binding.questionsContainer.addView(card);
        }
    }

    private void confirmDeleteQuestion(QuestionEntity q) {
        new MaterialAlertDialogBuilder(this)
                .setTitle("Xác nhận xóa câu hỏi 🗑")
                .setMessage("Bạn có chắc chắn muốn xóa câu hỏi này khỏi bộ đề không?\n\n\"" + q.content + "\"")
                .setPositiveButton("Xóa câu này", (dialog, which) -> {
                    allQuestions.remove(q);
                    displayedQuestions.remove(q);
                    if (currentCategory != null) {
                        currentCategory.setQuestionCount(allQuestions.size());
                    }
                    AppDatabase.databaseWriteExecutor.execute(() -> {
                        AppDatabase db = AppDatabase.getInstance(ManageQuizActivity.this);
                        db.questionDao().delete(q);
                        if (currentCategoryId > 0) {
                            db.categoryDao().updateQuestionCount(currentCategoryId, allQuestions.size());
                        }
                    });
                    renderQuestionsList();
                    Toast.makeText(this, "🗑 Đã xóa câu hỏi khỏi bộ đề!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void initListeners() {
        binding.backBtn.setOnClickListener(v -> finish());
        binding.navHomeBtn.setOnClickListener(v -> finish());

        binding.menuBtn.setOnClickListener(v -> {
            String[] options = {"🔄 Đổi sang bộ đề khác trong kho", "📄 Xuất đề thi (.PDF)", "🔗 Chia sẻ liên kết bộ đề"};
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Tùy chọn bộ đề")
                    .setItems(options, (dialog, which) -> {
                        if (which == 0) {
                            showSwitchQuizDialog();
                        } else {
                            Toast.makeText(this, "Đã chọn: " + options[which], Toast.LENGTH_SHORT).show();
                        }
                    })
                    .show();
        });

        binding.manageQuizTitleTxt.setOnClickListener(v -> showSwitchQuizDialog());
        binding.manageQuizHeroTitleTxt.setOnClickListener(v -> showSwitchQuizDialog());

        // Search questions real-time filter
        binding.searchQuestionEdt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterQuestionsByQuery(s != null ? s.toString().trim().toLowerCase() : "");
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.filterBtn.setOnClickListener(v -> showCustomFilterBottomSheet());

        binding.shuffleBtn.setOnClickListener(v -> {
            Collections.shuffle(displayedQuestions);
            renderQuestionsList();
            Toast.makeText(this, "🔀 Đã xáo trộn thứ tự các câu hỏi!", Toast.LENGTH_SHORT).show();
        });

        // Close edit sheet
        binding.closeEditSheetBtn.setOnClickListener(v -> {
            binding.editBottomSheet.setVisibility(View.GONE);
        });

        // Radio click listeners in edit bottom sheet
        binding.rbEditA.setOnClickListener(v -> setEditingCorrectOption(0));
        binding.rbEditB.setOnClickListener(v -> setEditingCorrectOption(1));
        binding.rbEditC.setOnClickListener(v -> setEditingCorrectOption(2));
        binding.rbEditD.setOnClickListener(v -> setEditingCorrectOption(3));

        binding.editOptionARow.setOnClickListener(v -> setEditingCorrectOption(0));
        binding.editOptionBRow.setOnClickListener(v -> setEditingCorrectOption(1));
        binding.editOptionCRow.setOnClickListener(v -> setEditingCorrectOption(2));
        binding.editOptionDRow.setOnClickListener(v -> setEditingCorrectOption(3));

        // Save edit button
        binding.saveEditBtn.setOnClickListener(v -> {
            if (currentEditingQuestion != null) {
                String editedContent = binding.editQuestionContent.getText() != null ? binding.editQuestionContent.getText().toString().trim() : "";
                String optA = binding.editOptionAEdt.getText() != null ? binding.editOptionAEdt.getText().toString().trim() : "";
                String optB = binding.editOptionBEdt.getText() != null ? binding.editOptionBEdt.getText().toString().trim() : "";
                String optC = binding.editOptionCEdt.getText() != null ? binding.editOptionCEdt.getText().toString().trim() : "";
                String optD = binding.editOptionDEdt.getText() != null ? binding.editOptionDEdt.getText().toString().trim() : "";
                String exp = binding.editExplanationEdt.getText() != null ? binding.editExplanationEdt.getText().toString().trim() : "";

                if (editedContent.isEmpty()) {
                    Toast.makeText(this, "Nội dung câu hỏi không được để trống!", Toast.LENGTH_SHORT).show();
                    return;
                }

                currentEditingQuestion.content = editedContent;
                currentEditingQuestion.optionA = !optA.isEmpty() ? optA : "Phương án A";
                currentEditingQuestion.optionB = !optB.isEmpty() ? optB : "Phương án B";
                currentEditingQuestion.optionC = !optC.isEmpty() ? optC : "Phương án C";
                currentEditingQuestion.optionD = !optD.isEmpty() ? optD : "Phương án D";
                currentEditingQuestion.correctOption = editingCorrectOption;
                currentEditingQuestion.explanation = exp;

                if (currentEditingQuestion.id == 0) {
                    int maxId = 0;
                    for (QuestionEntity q : allQuestions) {
                        if (q.id > maxId) maxId = q.id;
                    }
                    currentEditingQuestion.id = maxId + 1;
                    currentEditingQuestion.categoryId = currentCategoryId > 0 ? currentCategoryId : 1;
                    if (currentEditingQuestion.difficulty == null) {
                        currentEditingQuestion.difficulty = "Trung bình";
                    }
                    allQuestions.add(currentEditingQuestion);
                    displayedQuestions.add(currentEditingQuestion);
                    AppDatabase.databaseWriteExecutor.execute(() -> {
                        AppDatabase db = AppDatabase.getInstance(ManageQuizActivity.this);
                        db.questionDao().insert(currentEditingQuestion);
                    });
                    Toast.makeText(this, "✓ Đã thêm câu hỏi mới thành công!", Toast.LENGTH_SHORT).show();
                } else {
                    AppDatabase.databaseWriteExecutor.execute(() -> {
                        AppDatabase db = AppDatabase.getInstance(ManageQuizActivity.this);
                        db.questionDao().update(currentEditingQuestion);
                    });
                    Toast.makeText(this, "✓ Đã lưu thay đổi câu hỏi thành công!", Toast.LENGTH_SHORT).show();
                }

                renderQuestionsList();
                binding.editBottomSheet.setVisibility(View.GONE);
            }
        });

        // Quick Add Question Button
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.btnAddQuestionQuick);
        binding.btnAddQuestionQuick.setOnClickListener(v -> {
            QuestionEntity newQ = new QuestionEntity();
            newQ.id = 0;
            newQ.correctOption = 0;
            openEditQuestion(newQ);
        });

        // Unified 5-Tab Floating Bottom Navigation Bar
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.navHomeBtn);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.navHistoryBtn);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.fabBtn);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.navQuizzesBtn);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.navProfileBtn);
        com.easyquiz.Helper.AnimHelper.applyTouchBounce(binding.playQuizNowBtn);

        binding.navHomeBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        binding.navHistoryBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, HistoryActivity.class);
            startActivity(intent);
            finish();
        });

        binding.fabBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, CreateQuizActivity.class);
            startActivity(intent);
        });

        binding.navQuizzesBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, QuizLibraryActivity.class);
            startActivity(intent);
            finish();
        });

        binding.navProfileBtn.setOnClickListener(v -> {
            Intent intent = new Intent(this, ProfileActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void openEditQuestion(QuestionEntity question) {
        currentEditingQuestion = question;
        editingCorrectOption = question.correctOption;

        if (question.id > 0) {
            binding.codeBadge.setText("ID: #" + question.id);
            binding.editQuestionContent.setText(question.content != null ? question.content : "");
            binding.editOptionAEdt.setText(question.optionA != null ? question.optionA : "Phương án A");
            binding.editOptionBEdt.setText(question.optionB != null ? question.optionB : "Phương án B");
            binding.editOptionCEdt.setText(question.optionC != null ? question.optionC : "Phương án C");
            binding.editOptionDEdt.setText(question.optionD != null ? question.optionD : "Phương án D");
            binding.editExplanationEdt.setText(question.explanation != null ? question.explanation : "");
        } else {
            binding.codeBadge.setText("Câu hỏi mới ✨");
            binding.editQuestionContent.setText("");
            binding.editOptionAEdt.setText("");
            binding.editOptionBEdt.setText("");
            binding.editOptionCEdt.setText("");
            binding.editOptionDEdt.setText("");
            binding.editExplanationEdt.setText("");
        }

        UserModel user = new SessionManager(this).getUser();
        String companion = user != null ? user.getAvatarUrl() : "fox";
        binding.editMascotImg.setImageResource(MascotHelper.getAvatarResId(companion));
        binding.editMascotSubtitleTxt.setText("Linh vật " + MascotHelper.getMascotName(companion) + " đồng hành");

        setEditingCorrectOption(editingCorrectOption);
        binding.editBottomSheet.setVisibility(View.VISIBLE);
    }

    private void setEditingCorrectOption(int index) {
        editingCorrectOption = index;
        binding.rbEditA.setChecked(index == 0);
        binding.rbEditB.setChecked(index == 1);
        binding.rbEditC.setChecked(index == 2);
        binding.rbEditD.setChecked(index == 3);

        binding.badgeEditA.setVisibility(index == 0 ? View.VISIBLE : View.GONE);
        binding.badgeEditB.setVisibility(index == 1 ? View.VISIBLE : View.GONE);
        binding.badgeEditC.setVisibility(index == 2 ? View.VISIBLE : View.GONE);
        binding.badgeEditD.setVisibility(index == 3 ? View.VISIBLE : View.GONE);

        binding.editOptionARow.setBackgroundResource(index == 0 ? R.drawable.bg_method_card_active : R.drawable.bg_card_result_stats);
        binding.editOptionBRow.setBackgroundResource(index == 1 ? R.drawable.bg_method_card_active : R.drawable.bg_card_result_stats);
        binding.editOptionCRow.setBackgroundResource(index == 2 ? R.drawable.bg_method_card_active : R.drawable.bg_card_result_stats);
        binding.editOptionDRow.setBackgroundResource(index == 3 ? R.drawable.bg_method_card_active : R.drawable.bg_card_result_stats);
    }

    private void filterQuestionsByQuery(String query) {
        displayedQuestions.clear();
        for (QuestionEntity q : allQuestions) {
            if (query.isEmpty() || (q.content != null && q.content.toLowerCase().contains(query))) {
                displayedQuestions.add(q);
            }
        }
        renderQuestionsList();
    }

    private void showProfileMenu() {
        Intent intent = new Intent(this, ProfileActivity.class);
        startActivity(intent);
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
                        Toast.makeText(this, "Đã chọn " + items[which] + " làm bạn đồng hành! 🎉", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void showCustomFilterBottomSheet() {
        com.google.android.material.bottomsheet.BottomSheetDialog sheet =
                new com.google.android.material.bottomsheet.BottomSheetDialog(this);
        View view = getLayoutInflater().inflate(R.layout.bottom_sheet_filter_difficulty, null);
        sheet.setContentView(view);

        View optAll = view.findViewById(R.id.optFilterAll);
        View optEasy = view.findViewById(R.id.optFilterEasy);
        View optMedium = view.findViewById(R.id.optFilterMedium);
        View optHard = view.findViewById(R.id.optFilterHard);

        View checkAll = view.findViewById(R.id.checkFilterAll);
        View checkEasy = view.findViewById(R.id.checkFilterEasy);
        View checkMedium = view.findViewById(R.id.checkFilterMedium);
        View checkHard = view.findViewById(R.id.checkFilterHard);

        View closeBtn = view.findViewById(R.id.closeFilterSheetBtn);
        if (closeBtn != null) closeBtn.setOnClickListener(v -> sheet.dismiss());

        Runnable updateUI = () -> {
            optAll.setBackgroundResource("ALL".equals(currentSelectedFilter) ? R.drawable.bg_filter_option_active : R.drawable.bg_filter_option_normal);
            optEasy.setBackgroundResource("Dễ".equalsIgnoreCase(currentSelectedFilter) ? R.drawable.bg_filter_option_active : R.drawable.bg_filter_option_normal);
            optMedium.setBackgroundResource("Trung bình".equalsIgnoreCase(currentSelectedFilter) ? R.drawable.bg_filter_option_active : R.drawable.bg_filter_option_normal);
            optHard.setBackgroundResource("Khó".equalsIgnoreCase(currentSelectedFilter) ? R.drawable.bg_filter_option_active : R.drawable.bg_filter_option_normal);

            checkAll.setVisibility("ALL".equals(currentSelectedFilter) ? View.VISIBLE : View.GONE);
            checkEasy.setVisibility("Dễ".equalsIgnoreCase(currentSelectedFilter) ? View.VISIBLE : View.GONE);
            checkMedium.setVisibility("Trung bình".equalsIgnoreCase(currentSelectedFilter) ? View.VISIBLE : View.GONE);
            checkHard.setVisibility("Khó".equalsIgnoreCase(currentSelectedFilter) ? View.VISIBLE : View.GONE);
        };
        updateUI.run();

        optAll.setOnClickListener(v -> {
            currentSelectedFilter = "ALL";
            applyFilterByDifficulty();
            updateUI.run();
            sheet.dismiss();
        });
        optEasy.setOnClickListener(v -> {
            currentSelectedFilter = "Dễ";
            applyFilterByDifficulty();
            updateUI.run();
            sheet.dismiss();
        });
        optMedium.setOnClickListener(v -> {
            currentSelectedFilter = "Trung bình";
            applyFilterByDifficulty();
            updateUI.run();
            sheet.dismiss();
        });
        optHard.setOnClickListener(v -> {
            currentSelectedFilter = "Khó";
            applyFilterByDifficulty();
            updateUI.run();
            sheet.dismiss();
        });

        sheet.show();
    }

    private void applyFilterByDifficulty() {
        displayedQuestions.clear();
        if ("ALL".equals(currentSelectedFilter)) {
            displayedQuestions.addAll(allQuestions);
            binding.filterBtnTxt.setText("Lọc độ khó");
        } else {
            for (QuestionEntity q : allQuestions) {
                if (currentSelectedFilter.equalsIgnoreCase(q.difficulty) ||
                    ("Trung bình".equalsIgnoreCase(currentSelectedFilter) && "Vừa".equalsIgnoreCase(q.difficulty))) {
                    displayedQuestions.add(q);
                }
            }
            binding.filterBtnTxt.setText(currentSelectedFilter);
        }
        renderQuestionsList();
        Toast.makeText(this, "Đang hiển thị: " + ("ALL".equals(currentSelectedFilter) ? "Tất cả mức độ" : currentSelectedFilter), Toast.LENGTH_SHORT).show();
    }

    private void showSwitchQuizDialog() {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(ManageQuizActivity.this);
            List<com.easyquiz.Database.Entity.CategoryEntity> allCats = db.categoryDao().getAllCategories();
            if (allCats == null || allCats.isEmpty()) {
                runOnUiThread(() -> Toast.makeText(ManageQuizActivity.this, "Kho đề chưa có bộ đề nào!", Toast.LENGTH_SHORT).show());
                return;
            }

            String[] titles = new String[allCats.size()];
            for (int i = 0; i < allCats.size(); i++) {
                com.easyquiz.Database.Entity.CategoryEntity c = allCats.get(i);
                titles[i] = (c.id >= 100 ? "✨ [Tự tạo] " : "📚 ") + c.name + " (" + c.questionCount + " câu)";
            }

            runOnUiThread(() -> {
                new MaterialAlertDialogBuilder(ManageQuizActivity.this)
                        .setTitle("📚 Chọn bộ đề trong kho để quản lý")
                        .setItems(titles, (dialog, which) -> {
                            com.easyquiz.Database.Entity.CategoryEntity chosen = allCats.get(which);
                            currentCategoryId = chosen.id;
                            currentCategory = chosen.toModel();
                            binding.manageQuizTitleTxt.setText(chosen.name);
                            binding.manageQuizHeroTitleTxt.setText(chosen.name);
                            binding.manageQuizCountTxt.setText("⏱  " + chosen.questionCount + " câu hỏi");
                            loadQuestionsFromDb();
                            Toast.makeText(ManageQuizActivity.this, "Đang mở: " + chosen.name, Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Đóng", null)
                        .show();
            });
        });
    }

    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }
}
