package com.easyquiz.Activity;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.easyquiz.Database.AppDatabase;
import com.easyquiz.Database.Entity.CategoryEntity;
import com.easyquiz.Database.Entity.QuestionEntity;
import com.easyquiz.Domain.CategoryModel;
import com.easyquiz.Domain.QuestionModel;
import com.easyquiz.Network.ApiClient;
import com.easyquiz.Network.Dto.AiQuizDto;
import com.easyquiz.R;
import com.easyquiz.databinding.ActivityCreateQuizBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CreateQuizActivity extends AppCompatActivity {

    private ActivityCreateQuizBinding binding;
    private int questionCount = 10;
    private String selectedDifficulty = "Vừa";
    private int previewIndex = 0;
    private final List<QuestionModel> generatedQuestions = new ArrayList<>();

    private enum MethodMode { AI, WORD, MANUAL }
    private MethodMode currentMethod = MethodMode.AI;
    private int manualCorrectOption = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateQuizBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

        setupListeners();
        updateDifficultyStyle();
        selectMethod(MethodMode.AI);
        updateEmptyPreviewState();
    }

    private void setupListeners() {
        binding.backBtn.setOnClickListener(v -> finish());

        binding.helpPill.setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setTitle("Hướng dẫn tạo bộ đề")
                .setMessage("1. Tạo bằng AI: Nhập chủ đề hoặc dán nội dung bài học, chọn số câu và độ khó rồi bấm Tạo câu hỏi.\n\n"
                        + "2. Nhập Word: Chọn tệp .docx mẫu để trích xuất nhanh danh sách câu hỏi.\n\n"
                        + "3. Thủ công: Tự nhập tên bộ đề, câu hỏi và 4 đáp án A, B, C, D.\n\n"
                        + "Sau khi xem trước và chỉnh sửa (nếu cần), bấm Lưu bộ đề để lưu vào máy.")
                .setPositiveButton("Đã hiểu", null)
                .show());

        // Chuyển đổi 3 phương thức
        binding.methodAiCard.setOnClickListener(v -> selectMethod(MethodMode.AI));
        binding.methodWordCard.setOnClickListener(v -> selectMethod(MethodMode.WORD));
        binding.methodManualCard.setOnClickListener(v -> selectMethod(MethodMode.MANUAL));

        // Đếm ký tự nhập chủ đề AI
        binding.topicInput.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                int len = s != null ? s.length() : 0;
                binding.charCountTxt.setText(len + " / 3000 ký tự");
            }
            @Override public void afterTextChanged(Editable s) {}
        });

        binding.quickPasteBtn.setOnClickListener(v -> {
            binding.topicInput.setText("Mô hình mạng máy tính OSI 7 tầng, giao thức TCP/IP và lập trình hướng đối tượng OOP.");
            Toast.makeText(this, "Đã dán chủ đề mẫu", Toast.LENGTH_SHORT).show();
        });

        // Độ khó
        binding.diffEasyBtn.setOnClickListener(v -> { selectedDifficulty = "Dễ"; updateDifficultyStyle(); });
        binding.diffMediumBtn.setOnClickListener(v -> { selectedDifficulty = "Vừa"; updateDifficultyStyle(); });
        binding.diffHardBtn.setOnClickListener(v -> { selectedDifficulty = "Khó"; updateDifficultyStyle(); });

        // Số lượng câu hỏi (5 -> 30)
        binding.decreaseCountBtn.setOnClickListener(v -> {
            if (questionCount > 5) {
                questionCount -= 5;
                binding.questionCountTxt.setText(String.valueOf(questionCount));
            }
        });
        binding.increaseCountBtn.setOnClickListener(v -> {
            if (questionCount < 30) {
                questionCount += 5;
                binding.questionCountTxt.setText(String.valueOf(questionCount));
            }
        });

        // Gọi AI tạo câu hỏi
        binding.generateAiBtn.setOnClickListener(v -> generateAiQuestions());

        // Chế độ Word
        binding.sampleToeicWordBtn.setOnClickListener(v -> loadWordSample("toeic"));
        binding.sampleNetworkWordBtn.setOnClickListener(v -> loadWordSample("network"));
        binding.sampleMathWordBtn.setOnClickListener(v -> loadWordSample("math"));
        binding.uploadDropzoneBox.setOnClickListener(v -> binding.browseFileBtn.performClick());
        binding.browseFileBtn.setOnClickListener(v -> showWordPickerDialog());

        // Chế độ Thủ công
        setupManualModeListeners();

        // Điều hướng xem trước
        binding.prevPreviewBtn.setOnClickListener(v -> {
            if (!generatedQuestions.isEmpty()) {
                previewIndex = (previewIndex - 1 + generatedQuestions.size()) % generatedQuestions.size();
                showPreviewQuestion(previewIndex);
            }
        });
        binding.nextPreviewBtn.setOnClickListener(v -> {
            if (!generatedQuestions.isEmpty()) {
                previewIndex = (previewIndex + 1) % generatedQuestions.size();
                showPreviewQuestion(previewIndex);
            }
        });
        binding.deletePreviewBtn.setOnClickListener(v -> deleteCurrentPreviewQuestion());
        binding.editPreviewCardBtn.setOnClickListener(v -> openEditPreviewDialog());

        binding.previewOptACard.setOnClickListener(v -> setPreviewCorrectOption(0));
        binding.previewOptBCard.setOnClickListener(v -> setPreviewCorrectOption(1));
        binding.previewOptCCard.setOnClickListener(v -> setPreviewCorrectOption(2));
        binding.previewOptDCard.setOnClickListener(v -> setPreviewCorrectOption(3));

        // Lưu bộ đề vào Room DB
        binding.saveQuizBtn.setOnClickListener(v -> saveQuizToDatabase());
    }

    private void generateAiQuestions() {
        String topic = getText(binding.topicInput);
        if (topic.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập chủ đề hoặc nội dung bài học", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog loading = new MaterialAlertDialogBuilder(this)
                .setTitle("Đang tạo câu hỏi...")
                .setMessage("Đang xử lý " + questionCount + " câu hỏi cho chủ đề: " + topic)
                .setCancelable(false)
                .show();

        AiQuizDto.GenerateRequest req = new AiQuizDto.GenerateRequest(topic, questionCount, selectedDifficulty);
        ApiClient.getApiService(this).generateAiQuiz(req).enqueue(new Callback<AiQuizDto.GenerateResponse>() {
            @Override
            public void onResponse(Call<AiQuizDto.GenerateResponse> call, Response<AiQuizDto.GenerateResponse> response) {
                if (!isFinishing() && !isDestroyed()) loading.dismiss();
                if (response.isSuccessful() && response.body() != null
                        && response.body().getQuestions() != null && !response.body().getQuestions().isEmpty()) {
                    generatedQuestions.clear();
                    generatedQuestions.addAll(response.body().getQuestions());
                    showPreviewList();
                    Toast.makeText(CreateQuizActivity.this, "Đã tạo xong " + generatedQuestions.size() + " câu hỏi", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(CreateQuizActivity.this, "Máy chủ AI không trả về câu hỏi. Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AiQuizDto.GenerateResponse> call, Throwable t) {
                if (!isFinishing() && !isDestroyed()) loading.dismiss();
                Toast.makeText(CreateQuizActivity.this, "Không thể kết nối máy chủ AI. Vui lòng kiểm tra mạng và thử lại.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showWordPickerDialog() {
        String[] files = {
                "De_Thi_TOEIC_Part5_Tu_Vung.docx",
                "Kien_Thuc_Mang_May_Tinh_OSI.docx",
                "Bai_Tap_Toan_Cao_Cap_Giai_Tich.docx"
        };
        new MaterialAlertDialogBuilder(this)
                .setTitle("Chọn tệp Word mẫu")
                .setItems(files, (dialog, which) -> {
                    if (which == 0) loadWordSample("toeic");
                    else if (which == 1) loadWordSample("network");
                    else loadWordSample("math");
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void loadWordSample(String type) {
        generatedQuestions.clear();
        if ("toeic".equals(type)) {
            binding.wordFileNameTxt.setText("De_Thi_TOEIC_Part5_Tu_Vung.docx");
            binding.wordFileSubtitleTxt.setText("Đã trích xuất 5 câu ngữ pháp & từ vựng");
            populateToeicSample();
        } else if ("network".equals(type)) {
            binding.wordFileNameTxt.setText("Kien_Thuc_Mang_May_Tinh_OSI.docx");
            binding.wordFileSubtitleTxt.setText("Đã trích xuất 5 câu mạng máy tính & OSI");
            populateNetworkSample();
        } else {
            binding.wordFileNameTxt.setText("Bai_Tap_Toan_Cao_Cap_Giai_Tich.docx");
            binding.wordFileSubtitleTxt.setText("Đã trích xuất 5 câu giải tích & ma trận");
            populateMathSample();
        }
        binding.wordStatusBadge.setText("Đã nạp " + generatedQuestions.size() + " câu");
        showPreviewList();
        Toast.makeText(this, "Đã nạp " + generatedQuestions.size() + " câu từ tệp Word", Toast.LENGTH_SHORT).show();
    }

    private void setupManualModeListeners() {
        binding.rbOptionA.setOnClickListener(v -> selectManualCorrectOption(0));
        binding.rbOptionB.setOnClickListener(v -> selectManualCorrectOption(1));
        binding.rbOptionC.setOnClickListener(v -> selectManualCorrectOption(2));
        binding.rbOptionD.setOnClickListener(v -> selectManualCorrectOption(3));
        binding.manualOptionARow.setOnClickListener(v -> selectManualCorrectOption(0));
        binding.manualOptionBRow.setOnClickListener(v -> selectManualCorrectOption(1));
        binding.manualOptionCRow.setOnClickListener(v -> selectManualCorrectOption(2));
        binding.manualOptionDRow.setOnClickListener(v -> selectManualCorrectOption(3));

        binding.manualAddQuestionBtn.setOnClickListener(v -> {
            String qText = getText(binding.manualQuestionEdt);
            String optA = getText(binding.edtOptionA);
            String optB = getText(binding.edtOptionB);
            String optC = getText(binding.edtOptionC);
            String optD = getText(binding.edtOptionD);
            String exp = getText(binding.manualExplanationEdt);

            if (qText.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập nội dung câu hỏi", Toast.LENGTH_SHORT).show();
                return;
            }
            if (optA.isEmpty() || optB.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập ít nhất phương án A và B", Toast.LENGTH_SHORT).show();
                return;
            }
            if (optC.isEmpty()) optC = "Phương án C";
            if (optD.isEmpty()) optD = "Phương án D";

            QuestionModel q = new QuestionModel();
            q.setContent(qText);
            q.setOptionA(optA);
            q.setOptionB(optB);
            q.setOptionC(optC);
            q.setOptionD(optD);
            q.setCorrectOption(manualCorrectOption);
            q.setExplanation(!exp.isEmpty() ? exp : "Đáp án đúng là " + (char) ('A' + manualCorrectOption));
            generatedQuestions.add(q);

            binding.manualQuestionsCountBadge.setText(generatedQuestions.size() + " câu");
            showPreviewList();
            previewIndex = generatedQuestions.size() - 1;
            showPreviewQuestion(previewIndex);

            binding.manualQuestionEdt.setText("");
            binding.edtOptionA.setText("");
            binding.edtOptionB.setText("");
            binding.edtOptionC.setText("");
            binding.edtOptionD.setText("");
            binding.manualExplanationEdt.setText("");
            selectManualCorrectOption(0);
            Toast.makeText(this, "Đã thêm câu " + generatedQuestions.size(), Toast.LENGTH_SHORT).show();
        });

        binding.clearManualQuestionsBtn.setOnClickListener(v -> {
            if (generatedQuestions.isEmpty()) return;
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Xóa toàn bộ câu đã soạn?")
                    .setMessage("Thao tác này sẽ xóa " + generatedQuestions.size() + " câu hỏi hiện có.")
                    .setPositiveButton("Xóa hết", (d, w) -> {
                        generatedQuestions.clear();
                        previewIndex = 0;
                        binding.manualQuestionsCountBadge.setText("0 câu");
                        updateEmptyPreviewState();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
    }

    private void saveQuizToDatabase() {
        if (generatedQuestions.isEmpty()) {
            Toast.makeText(this, "Chưa có câu hỏi nào để lưu", Toast.LENGTH_SHORT).show();
            return;
        }

        String title;
        if (currentMethod == MethodMode.MANUAL) {
            String manualTitle = getText(binding.manualQuizTitleEdt);
            title = !manualTitle.isEmpty() ? manualTitle : "Bộ đề tự soạn";
        } else if (currentMethod == MethodMode.WORD) {
            String file = binding.wordFileNameTxt.getText().toString().trim();
            title = file.replace(".docx", "").replace(".doc", "").replace("_", " ");
        } else {
            String topic = getText(binding.topicInput);
            title = topic.length() > 35 ? topic.substring(0, 35) + "..." : topic;
        }

        int catId = 100 + (int) (System.currentTimeMillis() % 1000);
        int totalQ = generatedQuestions.size();
        String sourceLabel = currentMethod == MethodMode.MANUAL ? "Thủ công"
                : (currentMethod == MethodMode.WORD ? "tệp Word" : "AI");

        CategoryEntity cat = new CategoryEntity();
        cat.id = catId;
        cat.name = title;
        cat.description = "Tạo bởi " + sourceLabel + " (" + totalQ + " câu hỏi)";
        cat.iconName = "ic_quiz_default";
        cat.colorHex = "#2563EB";
        cat.questionCount = totalQ;
        cat.ownerUserId = new com.easyquiz.Helper.SessionManager(this).getCurrentUserId();
        cat.highScore = 0;

        List<QuestionEntity> qEntities = new ArrayList<>();
        for (int i = 0; i < totalQ; i++) {
            QuestionModel src = generatedQuestions.get(i);
            QuestionEntity q = new QuestionEntity();
            q.id = catId * 100 + (i + 1);
            q.categoryId = catId;
            q.content = src.getContent();
            q.optionA = src.getOptionA();
            q.optionB = src.getOptionB();
            q.optionC = src.getOptionC();
            q.optionD = src.getOptionD();
            q.correctOption = src.getCorrectOption();
            q.explanation = src.getExplanation() != null ? src.getExplanation() : "Đáp án đúng.";
            q.difficulty = selectedDifficulty;
            q.isBookmarked = false;
            qEntities.add(q);
        }

        AppDatabase.databaseWriteExecutor.execute(() -> {
            AppDatabase db = AppDatabase.getInstance(CreateQuizActivity.this);
            List<CategoryEntity> cats = new ArrayList<>();
            cats.add(cat);
            db.categoryDao().insertAll(cats);
            db.questionDao().insertAll(qEntities);
        });

        CategoryModel createdModel = new CategoryModel(catId, title, cat.description, cat.iconName, cat.colorHex, totalQ, 0);
        new MaterialAlertDialogBuilder(this)
                .setTitle("Lưu bộ đề thành công")
                .setMessage("Bộ đề '" + title + "' (" + totalQ + " câu hỏi) đã được lưu vào Kho đề.")
                .setCancelable(false)
                .setPositiveButton("Vào thi ngay", (d, w) -> {
                    Intent intent = new Intent(this, QuizPlayActivity.class);
                    intent.putExtra("category", createdModel);
                    startActivity(intent);
                    finish();
                })
                .setNeutralButton("Xem Kho đề", (d, w) -> {
                    startActivity(new Intent(this, QuizLibraryActivity.class));
                    finish();
                })
                .setNegativeButton("Đóng", (d, w) -> finish())
                .show();
    }

    private void showPreviewList() {
        binding.emptyPreviewPlaceholder.setVisibility(View.GONE);
        binding.previewSectionContainer.setVisibility(View.VISIBLE);
        previewIndex = 0;
        showPreviewQuestion(previewIndex);
        updateSaveButtonText();
        binding.nestedScrollView.post(() ->
                binding.nestedScrollView.smoothScrollTo(0, binding.previewSectionContainer.getTop()));
    }

    private void updateEmptyPreviewState() {
        binding.emptyPreviewPlaceholder.setVisibility(View.VISIBLE);
        binding.previewSectionContainer.setVisibility(View.GONE);
        binding.previewCountBadge.setText("0 câu");
        updateSaveButtonText();

        if (currentMethod == MethodMode.AI) {
            binding.emptyPlaceholderHintTxt.setText("Nhập chủ đề rồi bấm 'Tạo câu hỏi' để xem trước tại đây.");
        } else if (currentMethod == MethodMode.WORD) {
            binding.emptyPlaceholderHintTxt.setText("Chọn một tệp Word mẫu ở trên để xem trước câu hỏi.");
        } else {
            binding.emptyPlaceholderHintTxt.setText("Soạn câu hỏi rồi bấm 'Thêm câu hỏi' để xem trước.");
        }
    }

    private void updateSaveButtonText() {
        binding.saveQuizBtn.setText("Lưu bộ đề (" + generatedQuestions.size() + " câu)");
        binding.previewCountBadge.setText(generatedQuestions.size() + " câu");
    }

    private void selectMethod(MethodMode mode) {
        currentMethod = mode;
        binding.methodAiCard.setBackgroundResource(mode == MethodMode.AI ? R.drawable.bg_method_ai_active : R.drawable.bg_card_mini_stat);
        binding.methodWordCard.setBackgroundResource(mode == MethodMode.WORD ? R.drawable.bg_method_word_active : R.drawable.bg_card_mini_stat);
        binding.methodManualCard.setBackgroundResource(mode == MethodMode.MANUAL ? R.drawable.bg_method_manual_active : R.drawable.bg_card_mini_stat);

        binding.panelAiMode.setVisibility(mode == MethodMode.AI ? View.VISIBLE : View.GONE);
        binding.panelWordMode.setVisibility(mode == MethodMode.WORD ? View.VISIBLE : View.GONE);
        binding.panelManualMode.setVisibility(mode == MethodMode.MANUAL ? View.VISIBLE : View.GONE);

        if (generatedQuestions.isEmpty()) {
            updateEmptyPreviewState();
        }
    }

    private void selectManualCorrectOption(int index) {
        manualCorrectOption = index;
        binding.rbOptionA.setChecked(index == 0);
        binding.rbOptionB.setChecked(index == 1);
        binding.rbOptionC.setChecked(index == 2);
        binding.rbOptionD.setChecked(index == 3);

        binding.manualOptionARow.setBackgroundResource(index == 0 ? R.drawable.bg_method_card_active : R.drawable.bg_card_result_stats);
        binding.manualOptionBRow.setBackgroundResource(index == 1 ? R.drawable.bg_method_card_active : R.drawable.bg_card_result_stats);
        binding.manualOptionCRow.setBackgroundResource(index == 2 ? R.drawable.bg_method_card_active : R.drawable.bg_card_result_stats);
        binding.manualOptionDRow.setBackgroundResource(index == 3 ? R.drawable.bg_method_card_active : R.drawable.bg_card_result_stats);
    }

    private void updateDifficultyStyle() {
        boolean isEasy = "Dễ".equals(selectedDifficulty);
        boolean isMed = "Vừa".equals(selectedDifficulty);
        boolean isHard = "Khó".equals(selectedDifficulty);

        binding.diffEasyBtn.setBackgroundResource(isEasy ? R.drawable.bg_pill_reward_gold : 0);
        binding.diffEasyBtn.setTextColor(isEasy ? 0xFF854D0E : 0xFF64748B);
        binding.diffMediumBtn.setBackgroundResource(isMed ? R.drawable.bg_pill_reward_gold : 0);
        binding.diffMediumBtn.setTextColor(isMed ? 0xFF854D0E : 0xFF64748B);
        binding.diffHardBtn.setBackgroundResource(isHard ? R.drawable.bg_pill_reward_gold : 0);
        binding.diffHardBtn.setTextColor(isHard ? 0xFF854D0E : 0xFF64748B);

        binding.previewDiffBadge.setText("Mức độ: " + selectedDifficulty);
    }

    private void showPreviewQuestion(int index) {
        if (index < 0 || index >= generatedQuestions.size()) return;
        QuestionModel q = generatedQuestions.get(index);

        binding.q1Header.setText("Câu " + (index + 1));
        binding.previewIndexBadge.setText((index + 1) + " / " + generatedQuestions.size());
        binding.previewDiffBadge.setText("Mức độ: " + selectedDifficulty);
        binding.previewQuestionTxt.setText(q.getContent());
        binding.previewOptATxt.setText(q.getOptionA());
        binding.previewOptBTxt.setText(q.getOptionB());
        binding.previewOptCTxt.setText(q.getOptionC());
        binding.previewOptDTxt.setText(q.getOptionD());

        int correct = q.getCorrectOption();
        updatePreviewOptionStyle(binding.previewOptABadge, binding.previewOptATxt, binding.previewOptACheck, binding.previewOptACard, correct == 0);
        updatePreviewOptionStyle(binding.previewOptBBadge, binding.previewOptBTxt, binding.previewOptBCheck, binding.previewOptBCard, correct == 1);
        updatePreviewOptionStyle(binding.previewOptCBadge, binding.previewOptCTxt, binding.previewOptCCheck, binding.previewOptCCard, correct == 2);
        updatePreviewOptionStyle(binding.previewOptDBadge, binding.previewOptDTxt, binding.previewOptDCheck, binding.previewOptDCard, correct == 3);

        binding.previewExplanationTxt.setText(q.getExplanation() != null ? q.getExplanation() : "Đáp án đúng.");
    }

    private void updatePreviewOptionStyle(TextView badge, TextView text, TextView check, LinearLayout card, boolean isCorrect) {
        card.setBackgroundResource(isCorrect ? R.drawable.bg_pill_reward_blue : R.drawable.bg_card_result_stats);
        badge.setBackgroundResource(isCorrect ? R.drawable.bg_btn_pill_green : R.drawable.bg_badge_answer_neutral);
        badge.setTextColor(isCorrect ? 0xFFFFFFFF : 0xFF64748B);
        text.setTextColor(isCorrect ? 0xFF1D4ED8 : 0xFF475569);
        text.setTypeface(null, isCorrect ? Typeface.BOLD : Typeface.NORMAL);
        check.setVisibility(isCorrect ? View.VISIBLE : View.GONE);
    }

    private void setPreviewCorrectOption(int correct) {
        if (!generatedQuestions.isEmpty() && previewIndex < generatedQuestions.size()) {
            generatedQuestions.get(previewIndex).setCorrectOption(correct);
            showPreviewQuestion(previewIndex);
        }
    }

    private void deleteCurrentPreviewQuestion() {
        if (generatedQuestions.isEmpty()) return;
        generatedQuestions.remove(previewIndex);
        if (previewIndex >= generatedQuestions.size()) {
            previewIndex = Math.max(0, generatedQuestions.size() - 1);
        }
        binding.manualQuestionsCountBadge.setText(generatedQuestions.size() + " câu");
        if (generatedQuestions.isEmpty()) {
            updateEmptyPreviewState();
        } else {
            showPreviewQuestion(previewIndex);
            updateSaveButtonText();
        }
    }

    private void openEditPreviewDialog() {
        if (generatedQuestions.isEmpty() || previewIndex >= generatedQuestions.size()) return;
        QuestionModel q = generatedQuestions.get(previewIndex);

        ScrollView scrollView = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dpToPx(20), dpToPx(16), dpToPx(20), dpToPx(16));
        scrollView.addView(layout);

        EditText edtContent = new EditText(this);
        edtContent.setText(q.getContent());
        edtContent.setTextSize(13.5f);
        edtContent.setBackgroundResource(R.drawable.bg_card_result_stats);
        edtContent.setPadding(dpToPx(12), dpToPx(10), dpToPx(12), dpToPx(10));
        layout.addView(edtContent);

        EditText[] optEdts = new EditText[4];
        RadioButton[] optRbs = new RadioButton[4];
        final int[] selectedCorrect = { q.getCorrectOption() };
        String[] optTexts = { q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD() };
        String[] letters = { "A", "B", "C", "D" };

        for (int i = 0; i < 4; i++) {
            final int idx = i;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackgroundResource(i == selectedCorrect[0] ? R.drawable.bg_pill_reward_blue : R.drawable.bg_card_result_stats);
            row.setPadding(dpToPx(8), dpToPx(6), dpToPx(8), dpToPx(6));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, dpToPx(8), 0, 0);
            row.setLayoutParams(lp);

            RadioButton rb = new RadioButton(this);
            rb.setText(letters[i]);
            rb.setChecked(i == selectedCorrect[0]);
            optRbs[i] = rb;
            row.addView(rb);

            EditText edt = new EditText(this);
            edt.setText(optTexts[i] != null ? optTexts[i] : "");
            edt.setTextSize(12.5f);
            edt.setBackground(null);
            edt.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            optEdts[i] = edt;
            row.addView(edt);

            View.OnClickListener click = v -> {
                selectedCorrect[0] = idx;
                for (int j = 0; j < 4; j++) {
                    optRbs[j].setChecked(j == idx);
                    ((View) optRbs[j].getParent()).setBackgroundResource(j == idx ? R.drawable.bg_pill_reward_blue : R.drawable.bg_card_result_stats);
                }
            };
            rb.setOnClickListener(click);
            row.setOnClickListener(click);
            layout.addView(row);
        }

        EditText edtExp = new EditText(this);
        edtExp.setText(q.getExplanation() != null ? q.getExplanation() : "");
        edtExp.setHint("Giải thích đáp án");
        edtExp.setTextSize(12.5f);
        edtExp.setBackgroundResource(R.drawable.bg_card_result_stats);
        edtExp.setPadding(dpToPx(12), dpToPx(8), dpToPx(12), dpToPx(8));
        LinearLayout.LayoutParams expLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        expLp.setMargins(0, dpToPx(10), 0, 0);
        edtExp.setLayoutParams(expLp);
        layout.addView(edtExp);

        new MaterialAlertDialogBuilder(this)
                .setTitle("Chỉnh sửa câu " + (previewIndex + 1))
                .setView(scrollView)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String c = getText(edtContent);
                    if (!c.isEmpty()) q.setContent(c);
                    if (!getText(optEdts[0]).isEmpty()) q.setOptionA(getText(optEdts[0]));
                    if (!getText(optEdts[1]).isEmpty()) q.setOptionB(getText(optEdts[1]));
                    if (!getText(optEdts[2]).isEmpty()) q.setOptionC(getText(optEdts[2]));
                    if (!getText(optEdts[3]).isEmpty()) q.setOptionD(getText(optEdts[3]));
                    q.setCorrectOption(selectedCorrect[0]);
                    q.setExplanation(getText(edtExp));
                    showPreviewQuestion(previewIndex);
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private void populateToeicSample() {
        addQ("Từ 'postpone' trong TOEIC đồng nghĩa với từ nào?",
                "delay (hoãn lại)", "cancel (hủy bỏ)", "continue (tiếp tục)", "accelerate (tăng tốc)",
                0, "'Postpone' và 'delay' đều mang nghĩa hoãn lại.");
        addQ("Chọn từ đúng: 'The board approved the _____ proposal.'",
                "financial", "finance", "financially", "financing",
                0, "Cần tính từ 'financial' đứng trước danh từ 'proposal'.");
        addQ("Từ nào mang nghĩa 'hạn chót hoàn thành công việc'?",
                "deadline", "departure", "discount", "delivery",
                0, "'Deadline' là thời hạn cuối cùng phải hoàn thành.");
        addQ("'Negotiation' trong kinh doanh nghĩa là gì?",
                "Đàm phán, thương lượng", "Thanh toán tiền mặt", "Giao hàng", "Chấm dứt hợp đồng",
                0, "'Negotiation' là quá trình đàm phán để đạt thỏa thuận.");
        addQ("Chọn đáp án đúng: 'All staff must _____ the meeting.'",
                "attend", "participate", "present", "arrive",
                0, "Động từ 'attend' đi trực tiếp với tân ngữ 'the meeting'.");
    }

    private void populateNetworkSample() {
        addQ("Mô hình OSI có bao nhiêu tầng và tầng nào định tuyến gói tin?",
                "7 tầng - Tầng Mạng (Network)", "4 tầng - Tầng Giao vận", "5 tầng - Tầng Liên kết", "7 tầng - Tầng Ứng dụng",
                0, "OSI gồm 7 tầng, tầng Network (Layer 3) phụ trách định tuyến IP.");
        addQ("Trong Java, từ khóa nào dùng để triển khai một Interface?",
                "implements", "extends", "inherits", "abstract",
                0, "'implements' dùng cho interface, 'extends' dùng cho kế thừa class.");
        addQ("Cổng mặc định của giao thức HTTPS là cổng nào?",
                "Port 443", "Port 80", "Port 21", "Port 8080",
                0, "HTTPS mặc định dùng Port 443, HTTP dùng Port 80.");
        addQ("Giao thức DNS có chức năng gì?",
                "Phân giải tên miền thành địa chỉ IP", "Mã hóa dữ liệu", "Cấp phát IP động", "Chặn tấn công DDoS",
                0, "DNS chuyển đổi tên miền sang địa chỉ IP tương ứng.");
        addQ("Mã trạng thái HTTP 404 có ý nghĩa gì?",
                "Không tìm thấy tài nguyên (Not Found)", "Thành công (OK)", "Lỗi máy chủ", "Không có quyền truy cập",
                0, "HTTP 404 báo server không tìm thấy tài nguyên theo URL.");
    }

    private void populateMathSample() {
        addQ("Đạo hàm của f(x) = x^3 - 4x + 7 tại x = 2 bằng bao nhiêu?",
                "8", "12", "4", "0",
                0, "f'(x) = 3x^2 - 4 => f'(2) = 12 - 4 = 8.");
        addQ("Nguyên hàm của f(x) = 2x + cos(x) là:",
                "x^2 + sin(x) + C", "2x^2 - sin(x) + C", "x^2 - cos(x) + C", "2 + sin(x) + C",
                0, "Nguyên hàm của 2x là x^2, của cos(x) là sin(x).");
        addQ("Định thức ma trận A = [[2, 3], [1, 5]] bằng bao nhiêu?",
                "7", "13", "10", "3",
                0, "det(A) = 2*5 - 3*1 = 7.");
        addQ("Giới hạn lim(x->0) của sin(x)/x bằng bao nhiêu?",
                "1", "0", "Vô cùng", "Không tồn tại",
                0, "Giới hạn lượng giác cơ bản lim(x->0) sin(x)/x = 1.");
        addQ("Số phức z = 3 + 4i có mô-đun |z| bằng bao nhiêu?",
                "5", "7", "25", "1",
                0, "|z| = sqrt(3^2 + 4^2) = 5.");
    }

    private void addQ(String content, String a, String b, String c, String d, int correct, String exp) {
        QuestionModel q = new QuestionModel();
        q.setContent(content);
        q.setOptionA(a);
        q.setOptionB(b);
        q.setOptionC(c);
        q.setOptionD(d);
        q.setCorrectOption(correct);
        q.setExplanation(exp);
        generatedQuestions.add(q);
    }

    private String getText(EditText edt) {
        return edt.getText() != null ? edt.getText().toString().trim() : "";
    }

    private int dpToPx(int dp) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }
}
