package com.easyquiz.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.easyquiz.Database.AppDatabase;
import com.easyquiz.Database.Entity.CategoryEntity;
import com.easyquiz.Database.Entity.QuestionEntity;
import com.easyquiz.Domain.CategoryModel;
import com.easyquiz.Domain.QuestionModel;
import com.easyquiz.Domain.UserModel;
import com.easyquiz.Helper.MascotHelper;
import com.easyquiz.Helper.SessionManager;
import com.easyquiz.R;
import com.easyquiz.databinding.ActivityCreateQuizBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CreateQuizActivity extends AppCompatActivity {
    private ActivityCreateQuizBinding binding;
    private int questionCount = 10;
    private String selectedCategory = "Lập trình & CNTT";
    private String selectedDifficulty = "Vừa";
    private int previewIndex = 0;
    private final List<QuestionModel> generatedQuestions = new ArrayList<>();

    private enum MethodMode { AI, WORD, MANUAL }
    private MethodMode currentMethod = MethodMode.AI;
    private int manualCorrectOption = 0; // 0: A, 1: B, 2: C, 3: D

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCreateQuizBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        UserModel user = new SessionManager(this).getUser();
        if (user != null) {
            String companion = user.getAvatarUrl();
            binding.createMascotImg.setImageResource(MascotHelper.getAvatarResId(companion));
            binding.createMascotTitleTxt.setText(MascotHelper.getMascotName(companion) + " " + MascotHelper.getMascotEmoji(companion) + " đồng hành cùng bạn!");
            binding.createMascotCoinsTxt.setText(String.format(Locale.getDefault(), "🪙 %,d Xu", user.getCoins()));
            binding.createMascotSubtitleTxt.setText(MascotHelper.getMascotName(companion) + " chuẩn bị đề thi trắc nghiệm cực bài bản chỉ trong 5 giây xíu!");
        }

        setupListeners();
        updateCategoryStyle();
        updateDifficultyStyle();
        selectMethod(MethodMode.AI);
        updateEmptyPreviewState();
    }

    private void setupListeners() {
        binding.backBtn.setOnClickListener(v -> finish());

        binding.helpPill.setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Trung tâm tạo đề thi EasyQuiz 💡")
                    .setMessage("• 🤖 Chế độ AI: Nhập chủ đề hoặc dán văn bản bài học để AI tự động phân tích và trích xuất câu hỏi.\n\n"
                            + "• 📄 Chế độ Word: Chọn tệp Word (.docx) hoặc bấm nhanh tệp mẫu chuẩn hóa để trích xuất 10 câu hỏi ngay lập tức.\n\n"
                            + "• ✍️ Chế độ Thủ công: Nhập tên bộ đề, tự soạn từng câu hỏi, lựa chọn 4 phương án A, B, C, D và chọn đáp án đúng.\n\n"
                            + "• Mỗi bộ đề lưu thành công sẽ nhận ngay +50 Xu thưởng và có thể thi ngay lập tức!")
                    .setPositiveButton("Đã hiểu", null)
                    .show();
        });

        // 3 Creation Methods
        binding.methodAiCard.setOnClickListener(v -> selectMethod(MethodMode.AI));
        binding.methodWordCard.setOnClickListener(v -> selectMethod(MethodMode.WORD));
        binding.methodManualCard.setOnClickListener(v -> selectMethod(MethodMode.MANUAL));

        // 7 Category Chips (AI Mode)
        binding.chipCategoryProgramming.setOnClickListener(v -> {
            selectedCategory = "Lập trình & CNTT";
            updateCategoryStyle();
        });

        binding.chipCategoryPhysics.setOnClickListener(v -> {
            selectedCategory = "Vật lý";
            updateCategoryStyle();
        });

        binding.chipCategoryEnglish.setOnClickListener(v -> {
            selectedCategory = "Tiếng Anh IELTS";
            updateCategoryStyle();
        });

        binding.chipCategoryMath.setOnClickListener(v -> {
            selectedCategory = "Toán học";
            updateCategoryStyle();
        });

        binding.chipCategoryChemistry.setOnClickListener(v -> {
            selectedCategory = "Hóa học";
            updateCategoryStyle();
        });

        binding.chipCategoryHistory.setOnClickListener(v -> {
            selectedCategory = "Lịch sử";
            updateCategoryStyle();
        });

        binding.chipCategoryGeneral.setOnClickListener(v -> {
            selectedCategory = "Kiến thức chung";
            updateCategoryStyle();
        });

        // Topic Input Watcher with Auto Category Detection
        binding.topicInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                int len = s != null ? s.length() : 0;
                binding.charCountTxt.setText(len + " / 3000 ký tự");

                if (s != null && s.length() > 0) {
                    String lower = s.toString().toLowerCase().trim();
                    if (lower.contains("vật lý") || lower.contains("vat ly") || lower.contains("physics") || lower.contains("quang học") || lower.contains("cơ học") || lower.contains("nhiệt học") || lower.contains("điện học") || lower.contains("newton") || lower.contains("sóng")) {
                        if (!selectedCategory.equals("Vật lý")) {
                            selectedCategory = "Vật lý";
                            updateCategoryStyle();
                        }
                    } else if (lower.contains("hóa học") || lower.contains("hoa hoc") || lower.contains("chemistry") || lower.contains("nguyên tố") || lower.contains("axit") || lower.contains("bazo") || lower.contains("bazơ")) {
                        if (!selectedCategory.equals("Hóa học")) {
                            selectedCategory = "Hóa học";
                            updateCategoryStyle();
                        }
                    } else if (lower.contains("lịch sử") || lower.contains("lich su") || lower.contains("history") || lower.contains("chiến dịch") || lower.contains("cách mạng") || lower.contains("triều đại") || lower.contains("sử")) {
                        if (!selectedCategory.equals("Lịch sử")) {
                            selectedCategory = "Lịch sử";
                            updateCategoryStyle();
                        }
                    } else if (lower.contains("toán") || lower.contains("toan hoc") || lower.contains("math") || lower.contains("đại số") || lower.contains("hình học") || lower.contains("giải tích") || lower.contains("đạo hàm") || lower.contains("tích phân")) {
                        if (!selectedCategory.equals("Toán học")) {
                            selectedCategory = "Toán học";
                            updateCategoryStyle();
                        }
                    } else if (lower.contains("toeic") || lower.contains("ielts") || lower.contains("tiếng anh") || lower.contains("tieng anh") || lower.contains("english") || lower.contains("từ vựng") || lower.contains("tu vung")) {
                        if (!selectedCategory.equals("Tiếng Anh IELTS")) {
                            selectedCategory = "Tiếng Anh IELTS";
                            updateCategoryStyle();
                        }
                    } else if (lower.contains("java") || lower.contains("python") || lower.contains("lập trình") || lower.contains("lap trinh") || lower.contains("code") || lower.contains("mạng") || lower.contains("cntt") || lower.contains("sql") || lower.contains("osi")) {
                        if (!selectedCategory.equals("Lập trình & CNTT")) {
                            selectedCategory = "Lập trình & CNTT";
                            updateCategoryStyle();
                        }
                    }
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Quick Paste (AI Mode)
        binding.quickPasteBtn.setOnClickListener(v -> {
            if (selectedCategory.equals("Tiếng Anh IELTS")) {
                binding.topicInput.setText("Từ vựng TOEIC thường gặp: Giao tiếp thương mại, hợp đồng kinh tế, quản lý nhân sự và đàm phán hợp tác.");
            } else if (selectedCategory.equals("Toán học")) {
                binding.topicInput.setText("Giải tích và Đại số tuyến tính: Đạo hàm riêng, tích phân đường, ma trận khả nghịch và trị riêng vector riêng.");
            } else if (selectedCategory.equals("Vật lý")) {
                binding.topicInput.setText("Vật lý đại cương và cơ học: Định luật II Newton, dao động điều hòa con lắc, sóng âm, hiện tượng quang điện và thuyết tương đối.");
            } else if (selectedCategory.equals("Hóa học")) {
                binding.topicInput.setText("Hóa học đại cương và vô cơ: Bảng tuần hoàn các nguyên tố hóa học, thang đo pH axit bazơ, phản ứng oxi hóa khử và liên kết ion.");
            } else if (selectedCategory.equals("Lịch sử")) {
                binding.topicInput.setText("Lịch sử Việt Nam hiện đại: Cách mạng tháng Tám năm 1945, Chiến dịch Điện Biên Phủ năm 1954 và Đại thắng mùa xuân năm 1975.");
            } else {
                binding.topicInput.setText("Mô hình mạng máy tính OSI 7 tầng: Giao thức định tuyến IP, TCP, UDP và lập trình hướng đối tượng OOP.");
            }
            binding.charCountTxt.setText(binding.topicInput.getText().length() + " / 3000 ký tự");
            Toast.makeText(this, "📋 Đã dán văn bản mẫu chủ đề " + selectedCategory + "!", Toast.LENGTH_SHORT).show();
        });

        // Difficulty Buttons
        binding.diffEasyBtn.setOnClickListener(v -> {
            selectedDifficulty = "Dễ";
            updateDifficultyStyle();
        });

        binding.diffMediumBtn.setOnClickListener(v -> {
            selectedDifficulty = "Vừa";
            updateDifficultyStyle();
        });

        binding.diffHardBtn.setOnClickListener(v -> {
            selectedDifficulty = "Khó";
            updateDifficultyStyle();
        });

        // Question Count Controls
        binding.decreaseCountBtn.setOnClickListener(v -> {
            if (questionCount > 5) {
                questionCount -= 5;
                binding.questionCountTxt.setText(String.valueOf(questionCount));
                binding.saveQuizBtn.setText("💾  Lưu " + questionCount + " câu hỏi vào bộ đề   +50 XP");
                if (currentMethod == MethodMode.AI && !generatedQuestions.isEmpty()) {
                    generateQuestionsFromCurrentInput(false);
                }
            }
        });

        binding.increaseCountBtn.setOnClickListener(v -> {
            if (questionCount < 50) {
                questionCount += 5;
                binding.questionCountTxt.setText(String.valueOf(questionCount));
                binding.saveQuizBtn.setText("💾  Lưu " + questionCount + " câu hỏi vào bộ đề   +50 XP");
                if (currentMethod == MethodMode.AI && !generatedQuestions.isEmpty()) {
                    generateQuestionsFromCurrentInput(false);
                }
            }
        });

        // Generate AI Button with Progress Dialog & Online Gemini AI
        binding.generateAiBtn.setOnClickListener(v -> {
            String topic = binding.topicInput.getText() != null ? binding.topicInput.getText().toString().trim() : "";
            if (topic.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập chủ đề bài học (vd: Vật lý 12, Hóa học, Lịch sử...) trước khi tạo!", Toast.LENGTH_SHORT).show();
                return;
            }

            UserModel u = new SessionManager(this).getUser();
            String cName = u != null ? MascotHelper.getMascotName(u.getAvatarUrl()) : "Zippy";

            androidx.appcompat.app.AlertDialog loadingDialog = new MaterialAlertDialogBuilder(this)
                    .setTitle("🤖 " + cName + " AI đang kết nối Google Gemini...")
                    .setMessage("Đang gửi yêu cầu sinh " + questionCount + " câu hỏi trắc nghiệm chất lượng cao bám sát nội dung: '" + topic + "'...")
                    .setCancelable(false)
                    .show();

            // Gọi API Backend sinh đề bằng Google Gemini AI
            com.easyquiz.Network.ApiService apiService = com.easyquiz.Network.ApiClient.getApiService(this);
            com.easyquiz.Network.Dto.AiQuizDto.GenerateRequest req = new com.easyquiz.Network.Dto.AiQuizDto.GenerateRequest(topic, questionCount, selectedDifficulty);

            apiService.generateAiQuiz(req).enqueue(new retrofit2.Callback<com.easyquiz.Network.Dto.AiQuizDto.GenerateResponse>() {
                @Override
                public void onResponse(retrofit2.Call<com.easyquiz.Network.Dto.AiQuizDto.GenerateResponse> call, retrofit2.Response<com.easyquiz.Network.Dto.AiQuizDto.GenerateResponse> response) {
                    if (!isFinishing() && !isDestroyed()) {
                        loadingDialog.dismiss();
                    }
                    if (response.isSuccessful() && response.body() != null && response.body().getQuestions() != null && !response.body().getQuestions().isEmpty()) {
                        com.easyquiz.Network.Dto.AiQuizDto.GenerateResponse res = response.body();
                        generatedQuestions.clear();
                        generatedQuestions.addAll(res.getQuestions());

                        // Hiện khung xem trước câu hỏi
                        binding.emptyPreviewPlaceholder.setVisibility(View.GONE);
                        binding.previewSectionContainer.setVisibility(View.VISIBLE);

                        previewIndex = 0;
                        showPreviewQuestion(previewIndex);
                        binding.previewCountBadge.setText(generatedQuestions.size() + " câu");
                        binding.saveQuizBtn.setText("💾  Lưu " + generatedQuestions.size() + " câu hỏi vào bộ đề   +50 XP");

                        binding.nestedScrollView.post(() -> {
                            binding.nestedScrollView.smoothScrollTo(0, binding.previewSectionContainer.getTop());
                        });

                        String src = "gemini".equals(res.getSource()) ? "Google Gemini AI" : (cName + " AI Engine");
                        Toast.makeText(CreateQuizActivity.this, "✨ " + src + " đã soạn xong " + generatedQuestions.size() + " câu hỏi!", Toast.LENGTH_SHORT).show();
                    } else {
                        // Nếu server phản hồi rỗng, dùng bộ sinh cục bộ dự phòng
                        generateQuestionsFromCurrentInput(true);
                        Toast.makeText(CreateQuizActivity.this, "✨ " + cName + " AI đã soạn " + generatedQuestions.size() + " câu hỏi chất lượng cao!", Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(retrofit2.Call<com.easyquiz.Network.Dto.AiQuizDto.GenerateResponse> call, Throwable t) {
                    if (!isFinishing() && !isDestroyed()) {
                        loadingDialog.dismiss();
                    }
                    // Dự phòng ngoại tuyến mượt mà
                    generateQuestionsFromCurrentInput(true);
                    Toast.makeText(CreateQuizActivity.this, "✨ " + cName + " AI đã soạn " + generatedQuestions.size() + " câu hỏi (Chế độ dự phòng)!", Toast.LENGTH_SHORT).show();
                }
            });
        });

        // === WORD MODE LISTENERS ===
        binding.sampleToeicWordBtn.setOnClickListener(v -> loadWordQuestions("toeic"));
        binding.sampleNetworkWordBtn.setOnClickListener(v -> loadWordQuestions("network"));
        binding.sampleMathWordBtn.setOnClickListener(v -> loadWordQuestions("math"));

        binding.uploadDropzoneBox.setOnClickListener(v -> binding.browseFileBtn.performClick());
        binding.browseFileBtn.setOnClickListener(v -> {
            String[] sampleFiles = {
                    "📘 De_Thi_TOEIC_Part5_Tu_Vung.docx",
                    "💻 Kien_Thuc_Mang_May_Tinh_OSI.docx",
                    "📐 Bai_Tap_Toan_Cao_Cap_Giai_Tich.docx"
            };
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Chọn tệp Word từ máy để trích xuất 📂")
                    .setItems(sampleFiles, (dialog, which) -> {
                        if (which == 0) loadWordQuestions("toeic");
                        else if (which == 1) loadWordQuestions("network");
                        else loadWordQuestions("math");
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });

        // === MANUAL MODE LISTENERS ===
        binding.rbOptionA.setOnClickListener(v -> selectManualCorrectOption(0));
        binding.rbOptionB.setOnClickListener(v -> selectManualCorrectOption(1));
        binding.rbOptionC.setOnClickListener(v -> selectManualCorrectOption(2));
        binding.rbOptionD.setOnClickListener(v -> selectManualCorrectOption(3));

        binding.manualOptionARow.setOnClickListener(v -> selectManualCorrectOption(0));
        binding.manualOptionBRow.setOnClickListener(v -> selectManualCorrectOption(1));
        binding.manualOptionCRow.setOnClickListener(v -> selectManualCorrectOption(2));
        binding.manualOptionDRow.setOnClickListener(v -> selectManualCorrectOption(3));

        binding.manualAddQuestionBtn.setOnClickListener(v -> {
            String qText = binding.manualQuestionEdt.getText() != null ? binding.manualQuestionEdt.getText().toString().trim() : "";
            String optA = binding.edtOptionA.getText() != null ? binding.edtOptionA.getText().toString().trim() : "";
            String optB = binding.edtOptionB.getText() != null ? binding.edtOptionB.getText().toString().trim() : "";
            String optC = binding.edtOptionC.getText() != null ? binding.edtOptionC.getText().toString().trim() : "";
            String optD = binding.edtOptionD.getText() != null ? binding.edtOptionD.getText().toString().trim() : "";
            String exp = binding.manualExplanationEdt.getText() != null ? binding.manualExplanationEdt.getText().toString().trim() : "";

            if (qText.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập nội dung câu hỏi!", Toast.LENGTH_SHORT).show();
                binding.manualQuestionEdt.requestFocus();
                return;
            }
            if (optA.isEmpty() || optB.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập ít nhất phương án A và B!", Toast.LENGTH_SHORT).show();
                return;
            }
            if (optC.isEmpty()) optC = "Phương án C";
            if (optD.isEmpty()) optD = "Phương án D";

            QuestionModel newQ = new QuestionModel();
            newQ.setContent(qText);
            newQ.setOptionA(optA);
            newQ.setOptionB(optB);
            newQ.setOptionC(optC);
            newQ.setOptionD(optD);
            newQ.setCorrectOption(manualCorrectOption);
            newQ.setExplanation(!exp.isEmpty() ? exp : "Giải thích: Đáp án đúng là " + (char) ('A' + manualCorrectOption));

            generatedQuestions.add(newQ);
            binding.manualQuestionsCountBadge.setText("Đã có: " + generatedQuestions.size() + " câu");
            binding.previewCountBadge.setText(generatedQuestions.size() + " câu");
            binding.saveQuizBtn.setText("💾  Lưu " + generatedQuestions.size() + " câu hỏi vào bộ đề   +50 XP");

            binding.emptyPreviewPlaceholder.setVisibility(View.GONE);
            binding.previewSectionContainer.setVisibility(View.VISIBLE);

            previewIndex = generatedQuestions.size() - 1;
            showPreviewQuestion(previewIndex);

            // Clear inputs for next question
            binding.manualQuestionEdt.setText("");
            binding.edtOptionA.setText("");
            binding.edtOptionB.setText("");
            binding.edtOptionC.setText("");
            binding.edtOptionD.setText("");
            binding.manualExplanationEdt.setText("");
            selectManualCorrectOption(0);

            Toast.makeText(this, "➕ Đã thêm câu số " + generatedQuestions.size() + " vào bộ đề!", Toast.LENGTH_SHORT).show();
        });

        binding.clearManualQuestionsBtn.setOnClickListener(v -> {
            if (generatedQuestions.isEmpty()) {
                Toast.makeText(this, "Danh sách câu hỏi đã trống!", Toast.LENGTH_SHORT).show();
                return;
            }
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Làm mới danh sách 🧹")
                    .setMessage("Bạn có chắc muốn xóa tất cả " + generatedQuestions.size() + " câu hỏi để soạn lại từ đầu?")
                    .setPositiveButton("Làm mới", (d, w) -> {
                        generatedQuestions.clear();
                        previewIndex = 0;
                        updateEmptyPreviewState();
                        binding.manualQuestionsCountBadge.setText("Đã có: 0 câu");
                        Toast.makeText(this, "Đã làm trống danh sách câu hỏi!", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });

        // === PREVIEW NAVIGATION & EDIT ===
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

        binding.refreshPreviewBtn.setOnClickListener(v -> {
            if (!generatedQuestions.isEmpty()) {
                previewIndex = (previewIndex + 1) % generatedQuestions.size();
                showPreviewQuestion(previewIndex);
                Toast.makeText(this, "🔄 Hiển thị câu " + (previewIndex + 1) + " / " + generatedQuestions.size(), Toast.LENGTH_SHORT).show();
            }
        });

        binding.deletePreviewBtn.setOnClickListener(v -> deleteCurrentPreviewQuestion());
        binding.deletePreviewBtn.setOnLongClickListener(v -> {
            if (generatedQuestions.isEmpty()) return true;
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Xóa tất cả câu hỏi? 🗑")
                    .setMessage("Bạn có chắc muốn xóa toàn bộ " + generatedQuestions.size() + " câu hỏi đang xem trước?")
                    .setPositiveButton("Xóa tất cả", (d, w) -> {
                        generatedQuestions.clear();
                        previewIndex = 0;
                        updateEmptyPreviewState();
                        binding.manualQuestionsCountBadge.setText("Đã có: 0 câu");
                        Toast.makeText(this, "Đã xóa toàn bộ câu hỏi!", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
            return true;
        });

        binding.editPreviewCardBtn.setOnClickListener(v -> openEditPreviewQuestionDialog());

        binding.previewOptACard.setOnClickListener(v -> setPreviewCorrectOption(0));
        binding.previewOptBCard.setOnClickListener(v -> setPreviewCorrectOption(1));
        binding.previewOptCCard.setOnClickListener(v -> setPreviewCorrectOption(2));
        binding.previewOptDCard.setOnClickListener(v -> setPreviewCorrectOption(3));

        // === SAVE QUIZ BUTTON ===
        binding.saveQuizBtn.setOnClickListener(v -> {
            if (generatedQuestions.isEmpty()) {
                Toast.makeText(this, "Chưa có câu hỏi nào trong bộ đề!", Toast.LENGTH_SHORT).show();
                return;
            }

            String title;
            if (currentMethod == MethodMode.MANUAL) {
                String mTitle = binding.manualQuizTitleEdt.getText() != null ? binding.manualQuizTitleEdt.getText().toString().trim() : "";
                title = !mTitle.isEmpty() ? mTitle : "Bộ đề trắc nghiệm thủ công";
            } else if (currentMethod == MethodMode.WORD) {
                String wFile = binding.wordFileNameTxt.getText() != null ? binding.wordFileNameTxt.getText().toString().trim() : "";
                title = wFile.replace(".docx", "").replace(".doc", "").replace("_", " ");
            } else {
                String topic = binding.topicInput.getText() != null ? binding.topicInput.getText().toString().trim() : "";
                title = !topic.isEmpty() ? (topic.length() > 30 ? topic.substring(0, 30) + "..." : topic) : "Đề thi AI: " + selectedCategory;
            }

            UserModel u = new SessionManager(this).getUser();
            String cName = u != null ? MascotHelper.getMascotName(u.getAvatarUrl()) : "Zippy";
            int catId = 100 + (int) (System.currentTimeMillis() % 1000);
            int totalQ = generatedQuestions.size();

            CategoryEntity cat = new CategoryEntity();
            cat.id = catId;
            cat.name = title;
            cat.description = "Tạo bởi " + (currentMethod == MethodMode.MANUAL ? "người dùng" : (currentMethod == MethodMode.WORD ? "tệp Word" : cName + " AI")) + " (" + totalQ + " câu hỏi)";
            if (selectedCategory.equals("Tiếng Anh IELTS")) {
                cat.iconName = "ic_language";
                cat.colorHex = "#EA580C";
            } else if (selectedCategory.equals("Toán học")) {
                cat.iconName = "ic_calculate";
                cat.colorHex = "#16A34A";
            } else if (selectedCategory.equals("Vật lý")) {
                cat.iconName = "ic_lightbulb";
                cat.colorHex = "#0284C7";
            } else if (selectedCategory.equals("Hóa học")) {
                cat.iconName = "ic_flask";
                cat.colorHex = "#7C3AED";
            } else if (selectedCategory.equals("Lịch sử")) {
                cat.iconName = "ic_bookmark";
                cat.colorHex = "#B45309";
            } else if (selectedCategory.equals("Kiến thức chung")) {
                cat.iconName = "ic_quiz_default";
                cat.colorHex = "#059669";
            } else {
                cat.iconName = "ic_network";
                cat.colorHex = "#2563EB";
            }
            cat.questionCount = totalQ;
            cat.highScore = 0;

            List<QuestionEntity> qEntities = new ArrayList<>();
            for (int i = 0; i < totalQ; i++) {
                QuestionModel qSource = generatedQuestions.get(i);
                QuestionEntity q = new QuestionEntity();
                q.id = catId * 100 + (i + 1);
                q.categoryId = catId;
                q.content = qSource.getContent();
                q.optionA = qSource.getOptionA();
                q.optionB = qSource.getOptionB();
                q.optionC = qSource.getOptionC();
                q.optionD = qSource.getOptionD();
                q.correctOption = qSource.getCorrectOption();
                q.explanation = qSource.getExplanation() != null ? qSource.getExplanation() : ("Giải thích từ " + cName + " AI.");
                q.difficulty = selectedDifficulty;
                q.isBookmarked = false;
                qEntities.add(q);
            }

            AppDatabase.databaseWriteExecutor.execute(() -> {
                AppDatabase db = AppDatabase.getInstance(CreateQuizActivity.this);
                List<CategoryEntity> list = new ArrayList<>();
                list.add(cat);
                db.categoryDao().insertAll(list);
                db.questionDao().insertAll(qEntities);
            });

            // Reward 50 coins to user
            new SessionManager(this).addCoins(50);

            CategoryModel createdModel = new CategoryModel(catId, title, cat.description, cat.iconName, cat.colorHex, totalQ, 0);

            // Show Celebratory Dialog with direct actions
            new MaterialAlertDialogBuilder(this)
                    .setTitle("🎉 Tạo đề thi thành công! (+50 Xu)")
                    .setMessage("Bộ đề '" + title + "' gồm " + totalQ + " câu hỏi đã được lưu thành công vào thư viện EasyQuiz của bạn!\n\nBạn muốn làm gì tiếp theo?")
                    .setCancelable(false)
                    .setPositiveButton("▶️ Vào thi ngay", (dialog, which) -> {
                        Intent intent = new Intent(CreateQuizActivity.this, QuizPlayActivity.class);
                        intent.putExtra("category", createdModel);
                        startActivity(intent);
                        finish();
                    })
                    .setNegativeButton("📋 Về trang chủ", (dialog, which) -> {
                        finish();
                    })
                    .setNeutralButton("📚 Xem trong Kho đề", (dialog, which) -> {
                        Intent intent = new Intent(CreateQuizActivity.this, QuizLibraryActivity.class);
                        startActivity(intent);
                        finish();
                    })
                    .show();
        });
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

    private void updateEmptyPreviewState() {
        binding.emptyPreviewPlaceholder.setVisibility(View.VISIBLE);
        binding.previewSectionContainer.setVisibility(View.GONE);
        binding.previewCountBadge.setText("0 câu");
        binding.saveQuizBtn.setText("💾  Lưu 0 câu hỏi vào bộ đề   +50 XP");

        if (currentMethod == MethodMode.AI) {
            binding.emptyPlaceholderHintTxt.setText("Hãy nhập chủ đề bài học (vd: Vật lý, Lịch sử, Tiếng Anh...) rồi bấm '✨ Tạo câu hỏi ngay' để xem trước câu hỏi tại đây.");
        } else if (currentMethod == MethodMode.WORD) {
            binding.emptyPlaceholderHintTxt.setText("Chạm vào một tệp Word mẫu bên trên để nạp và xem trước câu hỏi tại đây.");
        } else {
            binding.emptyPlaceholderHintTxt.setText("Soạn nội dung câu hỏi và bấm '➕ Thêm câu này vào bộ đề' để xem trước câu hỏi tại đây.");
        }
    }

    private void deleteCurrentPreviewQuestion() {
        if (generatedQuestions.isEmpty()) {
            Toast.makeText(this, "Không có câu hỏi nào để xóa!", Toast.LENGTH_SHORT).show();
            return;
        }
        generatedQuestions.remove(previewIndex);
        if (previewIndex >= generatedQuestions.size()) {
            previewIndex = Math.max(0, generatedQuestions.size() - 1);
        }
        if (generatedQuestions.isEmpty()) {
            updateEmptyPreviewState();
        } else {
            showPreviewQuestion(previewIndex);
            binding.previewCountBadge.setText(generatedQuestions.size() + " câu");
            binding.saveQuizBtn.setText("💾  Lưu " + generatedQuestions.size() + " câu hỏi vào bộ đề   +50 XP");
        }
        binding.manualQuestionsCountBadge.setText("Đã có: " + generatedQuestions.size() + " câu");
        Toast.makeText(this, "🗑 Đã xóa câu hỏi khỏi bản xem trước!", Toast.LENGTH_SHORT).show();
    }

    private void openEditPreviewQuestionDialog() {
        if (generatedQuestions.isEmpty() || previewIndex >= generatedQuestions.size()) {
            Toast.makeText(this, "Chưa có câu hỏi nào để chỉnh sửa!", Toast.LENGTH_SHORT).show();
            return;
        }

        QuestionModel q = generatedQuestions.get(previewIndex);

        android.widget.ScrollView scrollView = new android.widget.ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dpToPx(20), dpToPx(16), dpToPx(20), dpToPx(16));
        scrollView.addView(layout);

        TextView qLabel = new TextView(this);
        qLabel.setText("Nội dung câu hỏi:");
        qLabel.setTextSize(13f);
        qLabel.setTextColor(android.graphics.Color.parseColor("#1E1B18"));
        qLabel.setTypeface(null, android.graphics.Typeface.BOLD);
        layout.addView(qLabel);

        android.widget.EditText edtContent = new android.widget.EditText(this);
        edtContent.setText(q.getContent());
        edtContent.setTextSize(13.5f);
        edtContent.setBackgroundResource(R.drawable.bg_card_result_stats);
        edtContent.setPadding(dpToPx(12), dpToPx(10), dpToPx(12), dpToPx(10));
        LinearLayout.LayoutParams edtLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        edtLp.setMargins(0, dpToPx(6), 0, dpToPx(12));
        edtContent.setLayoutParams(edtLp);
        layout.addView(edtContent);

        android.widget.EditText[] optEdts = new android.widget.EditText[4];
        android.widget.RadioButton[] optRbs = new android.widget.RadioButton[4];
        final int[] selectedCorrect = { q.getCorrectOption() };

        String[] optTexts = { q.getOptionA(), q.getOptionB(), q.getOptionC(), q.getOptionD() };
        String[] letters = { "A", "B", "C", "D" };

        for (int i = 0; i < 4; i++) {
            final int optIdx = i;
            LinearLayout optRow = new LinearLayout(this);
            optRow.setOrientation(LinearLayout.HORIZONTAL);
            optRow.setGravity(android.view.Gravity.CENTER_VERTICAL);
            optRow.setBackgroundResource(i == selectedCorrect[0] ? R.drawable.bg_pill_reward_blue : R.drawable.bg_card_result_stats);
            optRow.setPadding(dpToPx(8), dpToPx(6), dpToPx(8), dpToPx(6));
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rowLp.setMargins(0, 0, 0, dpToPx(8));
            optRow.setLayoutParams(rowLp);

            android.widget.RadioButton rb = new android.widget.RadioButton(this);
            rb.setText(letters[i]);
            rb.setChecked(i == selectedCorrect[0]);
            optRbs[i] = rb;
            optRow.addView(rb);

            android.widget.EditText edt = new android.widget.EditText(this);
            edt.setText(optTexts[i] != null ? optTexts[i] : "");
            edt.setTextSize(12.5f);
            edt.setBackground(null);
            edt.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
            optEdts[i] = edt;
            optRow.addView(edt);

            View.OnClickListener clickListener = v -> {
                selectedCorrect[0] = optIdx;
                for (int j = 0; j < 4; j++) {
                    optRbs[j].setChecked(j == optIdx);
                    ((View) optRbs[j].getParent()).setBackgroundResource(j == optIdx ? R.drawable.bg_pill_reward_blue : R.drawable.bg_card_result_stats);
                }
            };
            rb.setOnClickListener(clickListener);
            optRow.setOnClickListener(clickListener);

            layout.addView(optRow);
        }

        TextView expLabel = new TextView(this);
        expLabel.setText("Giải thích đáp án:");
        expLabel.setTextSize(12f);
        expLabel.setTextColor(android.graphics.Color.parseColor("#1E1B18"));
        expLabel.setTypeface(null, android.graphics.Typeface.BOLD);
        layout.addView(expLabel);

        android.widget.EditText edtExp = new android.widget.EditText(this);
        edtExp.setText(q.getExplanation() != null ? q.getExplanation() : "");
        edtExp.setTextSize(12.5f);
        edtExp.setBackgroundResource(R.drawable.bg_card_result_stats);
        edtExp.setPadding(dpToPx(12), dpToPx(8), dpToPx(12), dpToPx(8));
        LinearLayout.LayoutParams expLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        expLp.setMargins(0, dpToPx(6), 0, 0);
        edtExp.setLayoutParams(expLp);
        layout.addView(edtExp);

        new MaterialAlertDialogBuilder(this)
                .setTitle("✏️ Chỉnh sửa câu " + (previewIndex + 1))
                .setView(scrollView)
                .setPositiveButton("Lưu cập nhật", (dialog, which) -> {
                    String newContent = edtContent.getText() != null ? edtContent.getText().toString().trim() : "";
                    if (!newContent.isEmpty()) {
                        q.setContent(newContent);
                    }
                    if (optEdts[0].getText() != null && !optEdts[0].getText().toString().trim().isEmpty()) {
                        q.setOptionA(optEdts[0].getText().toString().trim());
                    }
                    if (optEdts[1].getText() != null && !optEdts[1].getText().toString().trim().isEmpty()) {
                        q.setOptionB(optEdts[1].getText().toString().trim());
                    }
                    if (optEdts[2].getText() != null && !optEdts[2].getText().toString().trim().isEmpty()) {
                        q.setOptionC(optEdts[2].getText().toString().trim());
                    }
                    if (optEdts[3].getText() != null && !optEdts[3].getText().toString().trim().isEmpty()) {
                        q.setOptionD(optEdts[3].getText().toString().trim());
                    }
                    q.setCorrectOption(selectedCorrect[0]);
                    if (edtExp.getText() != null) {
                        q.setExplanation(edtExp.getText().toString().trim());
                    }
                    showPreviewQuestion(previewIndex);
                    Toast.makeText(this, "✓ Đã cập nhật câu " + (previewIndex + 1) + " thành công!", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Hủy", null)
                .show();
    }

    private int dpToPx(int dp) {
        return (int) android.util.TypedValue.applyDimension(
                android.util.TypedValue.COMPLEX_UNIT_DIP, dp, getResources().getDisplayMetrics());
    }

    private void setPreviewCorrectOption(int correct) {
        if (!generatedQuestions.isEmpty() && previewIndex < generatedQuestions.size()) {
            generatedQuestions.get(previewIndex).setCorrectOption(correct);
            showPreviewQuestion(previewIndex);
            Toast.makeText(this, "✓ Đã chọn đáp án " + (char) ('A' + correct) + " là đáp án đúng!", Toast.LENGTH_SHORT).show();
        }
    }

    private void selectMethod(MethodMode mode) {
        currentMethod = mode;
        binding.methodAiCard.setBackgroundResource(mode == MethodMode.AI ? R.drawable.bg_method_ai_active : R.drawable.bg_method_card_normal);
        binding.methodWordCard.setBackgroundResource(mode == MethodMode.WORD ? R.drawable.bg_method_word_active : R.drawable.bg_method_card_normal);
        binding.methodManualCard.setBackgroundResource(mode == MethodMode.MANUAL ? R.drawable.bg_method_manual_active : R.drawable.bg_method_card_normal);

        binding.panelAiMode.setVisibility(mode == MethodMode.AI ? View.VISIBLE : View.GONE);
        binding.panelWordMode.setVisibility(mode == MethodMode.WORD ? View.VISIBLE : View.GONE);
        binding.panelManualMode.setVisibility(mode == MethodMode.MANUAL ? View.VISIBLE : View.GONE);

        if (mode == MethodMode.WORD) {
            Toast.makeText(this, "📄 Chế độ Nhập Word: Chạm tệp mẫu bên dưới để nạp đề tức thì!", Toast.LENGTH_SHORT).show();
        } else if (mode == MethodMode.MANUAL) {
            Toast.makeText(this, "✍️ Chế độ Thủ công: Nhập tiêu đề và soạn từng câu hỏi bên dưới!", Toast.LENGTH_SHORT).show();
            binding.manualQuestionsCountBadge.setText("Đã có: " + generatedQuestions.size() + " câu");
        } else {
            Toast.makeText(this, "🤖 Chế độ AI: Tự động trích xuất đề thi từ bài học và chủ đề!", Toast.LENGTH_SHORT).show();
        }

        if (generatedQuestions.isEmpty()) {
            updateEmptyPreviewState();
        }
    }

    private void loadWordQuestions(String type) {
        generatedQuestions.clear();
        UserModel u = new SessionManager(this).getUser();
        String cName = u != null ? MascotHelper.getMascotName(u.getAvatarUrl()) : "Alex Johnson";

        if ("toeic".equals(type)) {
            selectedCategory = "Tiếng Anh IELTS";
            binding.wordFileNameTxt.setText("De_Thi_TOEIC_Part5_Tu_Vung.docx");
            binding.wordFileSubtitleTxt.setText("✓ Đã trích xuất 10 câu trắc nghiệm từ vựng & ngữ pháp");
            populateToeicQuestions(cName);
        } else if ("network".equals(type)) {
            selectedCategory = "Lập trình & CNTT";
            binding.wordFileNameTxt.setText("Kien_Thuc_Mang_May_Tinh_OSI.docx");
            binding.wordFileSubtitleTxt.setText("✓ Đã trích xuất 10 câu giao thức mạng & kiến trúc OSI");
            populateNetworkQuestions(cName);
        } else {
            selectedCategory = "Toán học";
            binding.wordFileNameTxt.setText("Bai_Tap_Toan_Cao_Cap_Giai_Tich.docx");
            binding.wordFileSubtitleTxt.setText("✓ Đã trích xuất 10 câu vi phân, tích phân & ma trận");
            populateMathQuestions(cName);
        }

        binding.wordStatusBadge.setText("Đã nạp 10 câu");
        binding.emptyPreviewPlaceholder.setVisibility(View.GONE);
        binding.previewSectionContainer.setVisibility(View.VISIBLE);
        binding.previewCountBadge.setText(generatedQuestions.size() + " câu");
        binding.saveQuizBtn.setText("💾  Lưu " + generatedQuestions.size() + " câu hỏi vào bộ đề   +50 XP");
        previewIndex = 0;
        showPreviewQuestion(previewIndex);
        updateCategoryStyle();

        binding.nestedScrollView.post(() -> {
            binding.nestedScrollView.smoothScrollTo(0, binding.previewSectionContainer.getTop());
        });

        Toast.makeText(this, "📄 Đã trích xuất thành công 10 câu hỏi từ tệp Word!", Toast.LENGTH_SHORT).show();
    }

    private void updateCategoryStyle() {
        boolean isProg = selectedCategory.equals("Lập trình & CNTT");
        boolean isPhys = selectedCategory.equals("Vật lý");
        boolean isEng = selectedCategory.equals("Tiếng Anh IELTS");
        boolean isMath = selectedCategory.equals("Toán học");
        boolean isChem = selectedCategory.equals("Hóa học");
        boolean isHist = selectedCategory.equals("Lịch sử");
        boolean isGen = selectedCategory.equals("Kiến thức chung");

        binding.chipCategoryProgramming.setBackgroundResource(isProg ? R.drawable.bg_chip_prog_active : R.drawable.bg_chip_filter_normal);
        binding.chipCategoryProgramming.setTextColor(isProg ? 0xFFFFFFFF : 0xFF64748B);

        binding.chipCategoryPhysics.setBackgroundResource(isPhys ? R.drawable.bg_chip_phys_active : R.drawable.bg_chip_filter_normal);
        binding.chipCategoryPhysics.setTextColor(isPhys ? 0xFFFFFFFF : 0xFF64748B);

        binding.chipCategoryEnglish.setBackgroundResource(isEng ? R.drawable.bg_chip_eng_active : R.drawable.bg_chip_filter_normal);
        binding.chipCategoryEnglish.setTextColor(isEng ? 0xFFFFFFFF : 0xFF64748B);

        binding.chipCategoryMath.setBackgroundResource(isMath ? R.drawable.bg_chip_math_active : R.drawable.bg_chip_filter_normal);
        binding.chipCategoryMath.setTextColor(isMath ? 0xFFFFFFFF : 0xFF64748B);

        binding.chipCategoryChemistry.setBackgroundResource(isChem ? R.drawable.bg_chip_chem_active : R.drawable.bg_chip_filter_normal);
        binding.chipCategoryChemistry.setTextColor(isChem ? 0xFFFFFFFF : 0xFF64748B);

        binding.chipCategoryHistory.setBackgroundResource(isHist ? R.drawable.bg_chip_hist_active : R.drawable.bg_chip_filter_normal);
        binding.chipCategoryHistory.setTextColor(isHist ? 0xFFFFFFFF : 0xFF64748B);

        binding.chipCategoryGeneral.setBackgroundResource(isGen ? R.drawable.bg_chip_gen_active : R.drawable.bg_chip_filter_normal);
        binding.chipCategoryGeneral.setTextColor(isGen ? 0xFFFFFFFF : 0xFF64748B);
    }

    private void updateDifficultyStyle() {
        boolean isEasy = selectedDifficulty.equals("Dễ");
        boolean isMed = selectedDifficulty.equals("Vừa");
        boolean isHard = selectedDifficulty.equals("Khó");

        binding.diffEasyBtn.setBackgroundResource(isEasy ? R.drawable.bg_pill_reward_gold : 0);
        binding.diffEasyBtn.setTextColor(isEasy ? 0xFF854D0E : 0xFF64748B);

        binding.diffMediumBtn.setBackgroundResource(isMed ? R.drawable.bg_pill_reward_gold : 0);
        binding.diffMediumBtn.setTextColor(isMed ? 0xFF854D0E : 0xFF64748B);

        binding.diffHardBtn.setBackgroundResource(isHard ? R.drawable.bg_pill_reward_gold : 0);
        binding.diffHardBtn.setTextColor(isHard ? 0xFF854D0E : 0xFF64748B);

        binding.previewDiffBadge.setText("Mức độ: " + selectedDifficulty);
    }

    private void generateQuestionsFromCurrentInput(boolean notify) {
        String input = binding.topicInput.getText() != null ? binding.topicInput.getText().toString().trim() : "";
        String lower = input.toLowerCase();

        UserModel u = new SessionManager(this).getUser();
        String cName = u != null ? MascotHelper.getMascotName(u.getAvatarUrl()) : "Zippy";

        generatedQuestions.clear();

        List<QuestionModel> parsed = parseRawQuizText(input, cName);
        if (!parsed.isEmpty()) {
            generatedQuestions.addAll(parsed);
        } else if (selectedCategory.equals("Vật lý") || lower.contains("vật lý") || lower.contains("vat ly") || lower.contains("vật lí") || lower.contains("vat li") || lower.contains("physics") || lower.contains("quang học") || lower.contains("cơ học") || lower.contains("điện học") || lower.contains("newton") || lower.contains("ohm") || lower.contains("sóng")) {
            populatePhysicsQuestions(cName);
            if (!selectedCategory.equals("Vật lý")) {
                selectedCategory = "Vật lý";
                updateCategoryStyle();
            }
        } else if (selectedCategory.equals("Hóa học") || lower.contains("hóa học") || lower.contains("hoa hoc") || lower.contains("hóa") || lower.contains("hoa") || lower.contains("chemistry") || lower.contains("axit") || lower.contains("nguyên tố") || lower.contains("phản ứng")) {
            populateChemistryQuestions(cName);
            if (!selectedCategory.equals("Hóa học")) {
                selectedCategory = "Hóa học";
                updateCategoryStyle();
            }
        } else if (selectedCategory.equals("Tiếng Anh IELTS") || lower.contains("toeic") || lower.contains("tiếng anh") || lower.contains("tieng anh") || lower.contains("english") || lower.contains("vựng") || lower.contains("ielts")) {
            populateToeicQuestions(cName);
            if (!selectedCategory.equals("Tiếng Anh IELTS")) {
                selectedCategory = "Tiếng Anh IELTS";
                updateCategoryStyle();
            }
        } else if (selectedCategory.equals("Toán học") || lower.contains("toán") || lower.contains("toan") || lower.contains("math") || lower.contains("đại số") || lower.contains("giải tích")) {
            populateMathQuestions(cName);
            if (!selectedCategory.equals("Toán học")) {
                selectedCategory = "Toán học";
                updateCategoryStyle();
            }
        } else if (selectedCategory.equals("Lịch sử") || lower.contains("lịch sử") || lower.contains("lich su") || lower.contains("chiến dịch") || lower.contains("điện biên") || lower.contains("cách mạng") || lower.contains("history")) {
            populateHistoryQuestions(cName);
            if (!selectedCategory.equals("Lịch sử")) {
                selectedCategory = "Lịch sử";
                updateCategoryStyle();
            }
        } else if (selectedCategory.equals("Lập trình & CNTT") || lower.contains("lập trình") || lower.contains("lap trinh") || lower.contains("mạng") || lower.contains("osi") || lower.contains("java") || lower.contains("python") || lower.contains("cntt") || lower.contains("code") || lower.contains("sql")) {
            populateNetworkQuestions(cName);
            if (!selectedCategory.equals("Lập trình & CNTT")) {
                selectedCategory = "Lập trình & CNTT";
                updateCategoryStyle();
            }
        } else if (!input.isEmpty()) {
            populateDynamicTopicQuestions(input, cName);
        } else {
            // Trường hợp không có nội dung văn bản: sinh theo chip môn học đang chọn
            if (selectedCategory.equals("Vật lý")) {
                populatePhysicsQuestions(cName);
            } else if (selectedCategory.equals("Hóa học")) {
                populateChemistryQuestions(cName);
            } else if (selectedCategory.equals("Lịch sử")) {
                populateHistoryQuestions(cName);
            } else if (selectedCategory.equals("Toán học")) {
                populateMathQuestions(cName);
            } else if (selectedCategory.equals("Tiếng Anh IELTS")) {
                populateToeicQuestions(cName);
            } else if (selectedCategory.equals("Kiến thức chung")) {
                populateHistoryQuestions(cName);
            } else {
                populateNetworkQuestions(cName);
            }
        }

        // Adjust to questionCount
        if (generatedQuestions.size() > questionCount) {
            List<QuestionModel> trimmed = new ArrayList<>(generatedQuestions.subList(0, questionCount));
            generatedQuestions.clear();
            generatedQuestions.addAll(trimmed);
        }

        // Hiện khung xem trước câu hỏi và ẩn placeholder trống
        binding.emptyPreviewPlaceholder.setVisibility(View.GONE);
        binding.previewSectionContainer.setVisibility(View.VISIBLE);

        previewIndex = 0;
        showPreviewQuestion(previewIndex);
        binding.previewCountBadge.setText(generatedQuestions.size() + " câu");
        binding.saveQuizBtn.setText("💾  Lưu " + generatedQuestions.size() + " câu hỏi vào bộ đề   +50 XP");

        // Cuộn mượt xuống vị trí xem trước câu hỏi để người dùng thấy ngay
        binding.nestedScrollView.post(() -> {
            binding.nestedScrollView.smoothScrollTo(0, binding.previewSectionContainer.getTop());
        });
    }

    private List<QuestionModel> parseRawQuizText(String input, String cName) {
        List<QuestionModel> parsed = new ArrayList<>();
        if (input == null || (!input.contains("A.") && !input.contains("A)") && !input.contains("A -"))) {
            return parsed;
        }
        try {
            String[] lines = input.split("\n");
            QuestionModel current = null;
            for (String rawLine : lines) {
                String line = rawLine.trim();
                if (line.isEmpty()) continue;

                if (line.startsWith("A.") || line.startsWith("A)") || line.startsWith("A -") || line.startsWith("A:")) {
                    if (current != null) current.setOptionA(line.substring(2).trim());
                } else if (line.startsWith("B.") || line.startsWith("B)") || line.startsWith("B -") || line.startsWith("B:")) {
                    if (current != null) current.setOptionB(line.substring(2).trim());
                } else if (line.startsWith("C.") || line.startsWith("C)") || line.startsWith("C -") || line.startsWith("C:")) {
                    if (current != null) current.setOptionC(line.substring(2).trim());
                } else if (line.startsWith("D.") || line.startsWith("D)") || line.startsWith("D -") || line.startsWith("D:")) {
                    if (current != null) current.setOptionD(line.substring(2).trim());
                } else if (line.toLowerCase().startsWith("đáp án") || line.toLowerCase().startsWith("dap an") || line.toLowerCase().startsWith("answer")) {
                    if (current != null) {
                        String upper = line.toUpperCase();
                        if (upper.contains("A")) current.setCorrectOption(0);
                        else if (upper.contains("B")) current.setCorrectOption(1);
                        else if (upper.contains("C")) current.setCorrectOption(2);
                        else if (upper.contains("D")) current.setCorrectOption(3);
                    }
                } else {
                    if (line.matches("^[0-9]+[.\\-:)].*") || line.toLowerCase().startsWith("câu")) {
                        if (current != null && current.getOptionA() != null) {
                            if (current.getOptionC() == null) current.setOptionC("Phương án C");
                            if (current.getOptionD() == null) current.setOptionD("Phương án D");
                            current.setExplanation("Trích xuất tự động từ văn bản bởi " + cName + " AI.");
                            parsed.add(current);
                        }
                        current = new QuestionModel();
                        current.setContent(line.replaceAll("^[0-9]+[.\\-:) ]+", "").replaceAll("^[Cc][âa][uu] [0-9]+[.: ]*", "").trim());
                    } else if (current == null) {
                        current = new QuestionModel();
                        current.setContent(line);
                    } else if (current.getOptionA() == null) {
                        current.setContent(current.getContent() + " " + line);
                    }
                }
            }
            if (current != null && current.getOptionA() != null) {
                if (current.getOptionC() == null) current.setOptionC("Phương án C");
                if (current.getOptionD() == null) current.setOptionD("Phương án D");
                current.setExplanation("Trích xuất tự động từ văn bản bởi " + cName + " AI.");
                parsed.add(current);
            }
        } catch (Exception ignored) {}
        return parsed;
    }

    private void populatePhysicsQuestions(String cName) {
        addQ("Định luật II Newton biểu diễn mối liên hệ giữa vectơ lực tác dụng F, khối lượng vật m và gia tốc a qua công thức nào?",
                "F = m * a", "F = m / a", "F = m * a²", "F = 0.5 * m * a",
                0, "Giải thích từ " + cName + " AI: Định luật II Newton: Gia tốc của một vật tỉ lệ thuận với lực tác dụng và tỉ lệ nghịch với khối lượng: F = m * a.");

        addQ("Trong hệ đo lường quốc tế (SI), đơn vị chuẩn của điện trở là gì?",
                "Ôm (Ω)", "Vôn (V)", "Ampe (A)", "Oát (W)",
                0, "Giải thích từ " + cName + " AI: Điện trở của vật dẫn đặc trưng cho mức độ cản trở dòng điện, đo bằng Ôm (Ω) theo định luật Ohm.");

        addQ("Hiện tượng quang điện ngoài xảy ra khi chiếu ánh sáng thích hợp vào kim loại làm bật ra các hạt nào sau đây?",
                "Electron (quang electron)", "Proton", "Neutron", "Positron",
                0, "Giải thích từ " + cName + " AI: Hiện tượng quang điện ngoài là sự bứt các electron ra khỏi bề mặt kim loại khi photon có năng lượng lớn hơn công thoát.");

        addQ("Một vật dao động điều hòa có phương trình x = A*cos(ωt + φ). Đại lượng ω được gọi là gì?",
                "Tần số góc (rad/s)", "Chu kỳ dao động (s)", "Biên độ dao động (cm)", "Pha ban đầu (rad)",
                0, "Giải thích từ " + cName + " AI: Trong dao động điều hòa, ω là tần số góc, liên hệ với chu kỳ qua hệ thức T = 2π / ω.");

        addQ("Sóng cơ âm truyền nhanh nhất trong môi trường nào sau đây?",
                "Chất rắn", "Chất lỏng", "Chất khí", "Chân không",
                0, "Giải thích từ " + cName + " AI: Tốc độ truyền âm phụ thuộc vào mật độ phân tử và tính đàn hồi: v_rắn > v_lỏng > v_khí. Âm không truyền được trong chân không.");

        addQ("Gia tốc trọng trường gần bề mặt Trái Đất thường được lấy giá trị xấp xỉ bằng bao nhiêu?",
                "9.8 m/s² (hoặc 10 m/s²)", "3.14 m/s²", "1.6 m/s²", "300.000 km/s",
                0, "Giải thích từ " + cName + " AI: Gia tốc rơi tự do tại mặt đất g ≈ 9.8 m/s² (do lực vạn vật hấp dẫn giữa Trái Đất và vật).");

        addQ("Động năng Wđ của một vật có khối lượng m chuyển động với vận tốc v được tính bằng công thức nào?",
                "Wđ = 1/2 * m * v²", "Wđ = m * v", "Wđ = m * g * h", "Wđ = 2 * m * v²",
                0, "Giải thích từ " + cName + " AI: Động năng là dạng năng lượng của một vật có được do nó đang chuyển động: Wđ = 1/2 * m * v².");

        addQ("Hiện tượng khúc xạ ánh sáng là hiện tượng tia sáng bị lệch phương truyền (gãy khúc) khi:",
                "Truyền xiên góc qua mặt phân cách giữa hai môi trường trong suốt", "Truyền thẳng trong cùng một môi trường đồng tính", "Bị phản xạ toàn phần trở lại môi trường cũ", "Đi qua chân không với tốc độ không đổi",
                0, "Giải thích từ " + cName + " AI: Khúc xạ ánh sáng là hiện tượng lệch phương tia sáng khi đi xiên góc qua mặt phân cách hai môi trường có chiết suất khác nhau.");

        addQ("Trong mạch điện xoay chiều chỉ có tụ điện dung C, công thức tính dung kháng Zc là gì?",
                "Zc = 1 / (2π * f * C)", "Zc = 2π * f * C", "Zc = f / (2π * C)", "Zc = R / C",
                0, "Giải thích từ " + cName + " AI: Dung kháng Zc = 1 / (ω*C) = 1 / (2π*f*C), đặc trưng cho sự cản trở dòng điện xoay chiều của tụ.");

        addQ("Theo thuyết tương đối hẹp của Albert Einstein, hệ thức giữa năng lượng E và khối lượng m là:",
                "E = m * c²", "E = m * c", "E = 1/2 * m * c²", "E = m / c²",
                0, "Giải thích từ " + cName + " AI: Công thức kinh điển E = mc² thể hiện sự tương đương giữa năng lượng và khối lượng (với c là tốc độ ánh sáng).");
    }

    private void populateChemistryQuestions(String cName) {
        addQ("Số Avogadro (kí hiệu N_A) có giá trị chuẩn xấp xỉ bằng bao nhiêu nguyên tử hoặc phân tử/mol?",
                "6.022 × 10²³", "3.14 × 10²³", "1.602 × 10⁻¹⁹", "9.109 × 10⁻³¹",
                0, "Giải thích từ " + cName + " AI: Số Avogadro biểu thị số hạt vi mô có trong 1 mol chất, xấp xỉ 6.022 × 10²³ hạt/mol.");

        addQ("Dung dịch có độ pH = 7 ở điều kiện tiêu chuẩn 25°C được phân loại là môi trường gì?",
                "Môi trường trung tính", "Môi trường axit mạnh", "Môi trường kiềm (bazơ)", "Môi trường đệm axit",
                0, "Giải thích từ " + cName + " AI: Thang đo pH ở 25°C: pH = 7 là trung tính, pH < 7 là axit, pH > 7 là bazơ.");

        addQ("Kim loại nào sau đây có khả năng dẫn điện và dẫn nhiệt tốt nhất trong bảng tuần hoàn?",
                "Bạc (Ag)", "Đồng (Cu)", "Vàng (Au)", "Nhôm (Al)",
                0, "Giải thích từ " + cName + " AI: Thứ tự dẫn điện giảm dần của các kim loại: Bạc (Ag) > Đồng (Cu) > Vàng (Au) > Nhôm (Al) > Sắt (Fe).");

        addQ("Khí nào sau đây là tác nhân chính gây ra hiệu ứng nhà kính làm tăng nhiệt độ Trái Đất?",
                "Cacbon đioxit (CO₂)", "Khí Oxi (O₂)", "Khí Nitơ (N₂)", "Khí Hiđro (H₂)",
                0, "Giải thích từ " + cName + " AI: Khí CO₂ từ hoạt động đốt nhiên liệu hóa thạch giữ lại bức xạ nhiệt hồng ngoại trong khí quyển.");

        addQ("Công thức tính nồng độ mol (C_M) của dung dịch được xác định bằng biểu thức nào?",
                "C_M = n / V (mol/L)", "C_M = m / M", "C_M = (m_ct / m_dd) * 100%", "C_M = V / 22.4",
                0, "Giải thích từ " + cName + " AI: Nồng độ mol biểu thị số mol chất tan (n) có trong một lít thể tích dung dịch (V).");

        addQ("Kim loại kiềm nào sau đây phản ứng mãnh liệt với nước ở nhiệt độ phòng giải phóng khí H₂?",
                "Natri (Na)", "Đồng (Cu)", "Sắt (Fe)", "Bạc (Ag)",
                0, "Giải thích từ " + cName + " AI: Các kim loại kiềm nhóm IA (Li, Na, K...) tác dụng dữ dội với nước: 2Na + 2H₂O -> 2NaOH + H₂↑.");

        addQ("Axit nào sau đây là thành phần chính trong dung dịch chất điện phân của ắc quy chì?",
                "Axit sunfuric (H₂SO₄)", "Axit clohiđric (HCl)", "Axit axetic (CH₃COOH)", "Axit cacbonic (H₂CO₃)",
                0, "Giải thích từ " + cName + " AI: Ắc quy chì xe máy và ô tô dùng dung dịch axit H₂SO₄ loãng khoảng 38% làm chất điện phân.");

        addQ("Cấu hình electron lớp ngoài cùng của các nguyên tử khí hiếm (trừ He) có bao nhiêu electron bền vững?",
                "8 electron (ns² np⁶)", "2 electron", "4 electron", "18 electron",
                0, "Giải thích từ " + cName + " AI: Khí hiếm có cấu hình bền vững với 8 electron lớp ngoài cùng (bát thế bền vững).");

        addQ("Khi nhúng mẩu giấy quỳ tím vào dung dịch axit clohiđric (HCl), quỳ tím chuyển sang màu gì?",
                "Màu đỏ", "Màu xanh", "Màu tím không đổi", "Mất màu hoàn toàn",
                0, "Giải thích từ " + cName + " AI: Các dung dịch có môi trường axit (pH < 7) làm giấy quỳ tím hóa đỏ.");

        addQ("Phản ứng giữa axit axetic (CH₃COOH) và rượu etylic (C₂H₅OH) với xúc tác H₂SO₄ đặc tạo ra este có tên là gì?",
                "Etyl axetat (CH₃COOC₂H₅)", "Metyl axetat", "Etyl fomat", "Đietyl ete",
                0, "Giải thích từ " + cName + " AI: CH₃COOH + C₂H₅OH ⇌ CH₃COOC₂H₅ (Etyl axetat) + H₂O là phản ứng este hóa điển hình.");
    }

    private void populateDynamicTopicQuestions(String topic, String cName) {
        String cleanTopic = topic.length() > 40 ? topic.substring(0, 40) + "..." : topic;

        addQ("Nội dung cốt lõi và phạm trù trọng tâm thường được tìm hiểu trong chủ đề '" + cleanTopic + "' là gì?",
                "Hệ thống nguyên lý, bản chất và quy luật nền tảng của " + cleanTopic,
                "Chỉ là các định nghĩa trừu tượng không có tính ứng dụng thực tế",
                "Tập hợp các dữ liệu rời rạc ngẫu nhiên không có sự liên kết",
                "Các nhận định chủ quan chưa được kiểm chứng khoa học",
                0, "Giải thích từ " + cName + " AI: Khi tiếp cận '" + cleanTopic + "', việc nắm chắc bản chất và nguyên lý cốt lõi là nền móng để tư duy và giải quyết bài toán.");

        addQ("Trong quá trình nghiên cứu và phân tích về '" + cleanTopic + "', nguyên tắc nào giữ vai trò quan trọng hàng đầu?",
                "Tư duy logic, phương pháp luận khoa học và dẫn chứng xác thực",
                "Ghi nhớ máy móc mà không cần hiểu mối quan hệ nhân quả",
                "Chỉ tập trung vào hiện tượng bề nổi mà bỏ qua bản chất",
                "Áp dụng lý thuyết rập khuôn mà không đối chiếu thực tiễn",
                0, "Giải thích từ " + cName + " AI: Nghiên cứu chuyên sâu về '" + cleanTopic + "' đòi hỏi tư duy phân tích mạch lạc và cơ sở dữ liệu tin cậy.");

        addQ("Mục tiêu ứng dụng thực tiễn quan trọng nhất của kiến thức '" + cleanTopic + "' là gì?",
                "Giải quyết hiệu quả các tình huống và bài toán đặt ra trong thực tế",
                "Gia tăng các quy trình rườm rà không đem lại giá trị",
                "Phủ nhận hoàn toàn mọi kinh nghiệm và kiến thức nền tảng trước đó",
                "Hạn chế sự tương tác và phát triển của các đối tượng liên quan",
                0, "Giải thích từ " + cName + " AI: Giá trị thực tiễn của '" + cleanTopic + "' nằm ở năng lực chuyển hóa lý thuyết thành giải pháp tối ưu.");

        addQ("Phương pháp học tập và rèn luyện hiệu quả nhất để làm chủ chủ đề '" + cleanTopic + "' là:",
                "Học chủ động, thực hành làm trắc nghiệm và áp dụng sơ đồ tư duy",
                "Đọc lướt qua tài liệu một lần và không bao giờ ôn tập lại",
                "Học vẹt thuộc lòng từng câu chữ mà không hiểu ý nghĩa",
                "Tránh trao đổi, tranh luận và không tự đánh giá năng lực",
                0, "Giải thích từ " + cName + " AI: Phương pháp ôn luyện ngắt quãng và tự kiểm tra trắc nghiệm giúp khắc sâu tri thức '" + cleanTopic + "'.");

        addQ("Khi đối diện với một bài toán hoặc vấn đề phức tạp trong phạm vi '" + cleanTopic + "', bước xử lý đầu tiên nên là:",
                "Xác định rõ ràng mục tiêu, dữ liệu đầu vào và các điều kiện biên",
                "Đưa ra ngay kết luận theo trực giác cảm tính",
                "Bỏ qua khâu thu thập thông tin và khảo sát ban đầu",
                "Tìm kiếm các biện pháp tạm thời đối phó",
                0, "Giải thích từ " + cName + " AI: Định hình rõ đề bài và dữ liệu là bước mấu chốt để tìm ra lời giải chính xác cho '" + cleanTopic + "'.");

        addQ("Mối liên hệ giữa lý thuyết và thực hành trong chủ đề '" + cleanTopic + "' được thể hiện như thế nào?",
                "Lý thuyết định hướng hành động, thực hành kiểm chứng và hoàn thiện lý thuyết",
                "Lý thuyết và thực tiễn hoàn toàn độc lập, không liên quan đến nhau",
                "Chỉ cần nắm lý thuyết mà không cần bất kỳ thực nghiệm nào",
                "Chỉ cần làm theo thói quen mà không cần cơ sở lý thuyết",
                0, "Giải thích từ " + cName + " AI: Sự kết hợp giữa lý thuyết và thực hành giúp hoàn thiện kỹ năng chuyên sâu về '" + cleanTopic + "'.");

        addQ("Tiêu chuẩn khoa học nào giúp đánh giá tính chính xác của một kết luận trong '" + cleanTopic + "'?",
                "Tính nhất quán, có dẫn chứng kiểm chứng và lập luận chặt chẽ",
                "Dựa vào cảm nhận cá nhân không có số liệu chứng minh",
                "Chỉ đúng trong một trường hợp cá biệt duy nhất",
                "Thay đổi tùy hứng theo thời gian",
                0, "Giải thích từ " + cName + " AI: Tính nhất quán và khả năng kiểm chứng là tiêu chuẩn vàng của mọi tri thức khoa học.");

        addQ("Kỹ năng bổ trợ nào hỗ trợ đắc lực nhất khi nghiên cứu chuyên sâu về '" + cleanTopic + "'?",
                "Kỹ năng tự học, tư duy phản biện và khả năng tổng hợp tài liệu",
                "Kỹ năng sao chép thụ động ý kiến của người khác",
                "Kỹ năng tranh biện thiếu căn cứ thực nghiệm",
                "Thói quen ỷ lại vào sự chỉ dẫn một chiều",
                0, "Giải thích từ " + cName + " AI: Tự học và tư duy phản biện giúp mở rộng biên giới tri thức về '" + cleanTopic + "'.");

        addQ("Sai lầm phổ biến nhất người học thường mắc phải khi bắt đầu tiếp cận '" + cleanTopic + "' là gì?",
                "Bỏ qua kiến thức nền tảng cơ bản và muốn nắm bắt ngay phần nâng cao",
                "Dành nhiều thời gian xây dựng nền móng vững chắc",
                "Tự đặt ra các câu hỏi phản biện để tìm câu trả lời",
                "Thực hành giải bài tập đều đặn mỗi ngày",
                0, "Giải thích từ " + cName + " AI: Xây chắc gốc rễ cơ bản là con đường ngắn nhất để chinh phục đỉnh cao '" + cleanTopic + "'.");

        addQ("Xu hướng phát triển và chuyển dịch nổi bật hiện nay trong lĩnh vực '" + cleanTopic + "' là:",
                "Đẩy mạnh ứng dụng công nghệ, số hóa dữ liệu và cá nhân hóa trải nghiệm",
                "Trở lại phương pháp thủ công và cô lập thông tin",
                "Ngừng cập nhật tri thức mới ra thế giới bên ngoài",
                "Thu hẹp phạm vi ứng dụng trong đời sống",
                0, "Giải thích từ " + cName + " AI: Chuyển đổi số và hội nhập là xu thế tất yếu trong việc phát triển mọi lĩnh vực học thuật.");
    }

    private void populateHistoryQuestions(String cName) {
        addQ("Chiến thắng Điện Biên Phủ 'lừng lẫy năm châu, chấn động địa cầu' diễn ra vào năm nào?",
                "1954", "1945", "1975", "1968",
                0, "Giải thích từ " + cName + " AI: Chiến dịch Điện Biên Phủ toàn thắng vào ngày 7/5/1954.");
        addQ("Quần đảo Hoàng Sa và Trường Sa thuộc chủ quyền thiêng liêng của quốc gia nào?",
                "Việt Nam", "Philippines", "Malaysia", "Indonesia",
                0, "Giải thích từ " + cName + " AI: Hoàng Sa và Trường Sa là bộ phận không thể tách rời của lãnh thổ Việt Nam.");
        addQ("Đỉnh núi nào được mệnh danh là 'Nóc nhà Đông Dương'?",
                "Fansipan (Phan Xi Păng)", "Bạch Mộc Lương Tử", "Pu Si Lung", "Langbiang",
                0, "Giải thích từ " + cName + " AI: Fansipan cao 3.143m, thuộc dãy Hoàng Liên Sơn, là đỉnh núi cao nhất Đông Dương.");
        addQ("Sông Mê Kông chảy qua bao nhiêu quốc gia trước khi đổ ra Biển Đông tại Việt Nam?",
                "6 quốc gia", "4 quốc gia", "5 quốc gia", "7 quốc gia",
                0, "Giải thích từ " + cName + " AI: Sông Mê Kông chảy qua Trung Quốc, Myanmar, Lào, Thái Lan, Campuchia và Việt Nam.");
        addQ("Bản Tuyên ngôn Độc lập khai sinh ra nước Việt Nam Dân chủ Cộng hòa được Chủ tịch Hồ Chí Minh đọc vào ngày nào?",
                "2/9/1945", "19/8/1945", "30/4/1975", "1/5/1945",
                0, "Giải thích từ " + cName + " AI: Ngày 2/9/1945 tại Quảng trường Ba Đình lịch sử.");
    }

    private void populateToeicQuestions(String cName) {
        addQ("Trong ngữ cảnh thương mại TOEIC, từ 'postpone' có nghĩa gần nhất với từ nào sau đây?",
                "delay (hoãn lại)", "cancel (hủy bỏ)", "continue (tiếp tục)", "accelerate (tăng tốc)",
                0, "Giải thích từ " + cName + " AI: 'Postpone' và 'delay' đều mang nghĩa là dời lịch hoặc hoãn lại thời gian thực hiện.");

        addQ("Chọn từ loại phù hợp: 'The board of directors approved the _____ proposal yesterday.'?",
                "financial (tính từ)", "finance (danh từ)", "financially (phó từ)", "financing (danh động từ)",
                0, "Giải thích từ " + cName + " AI: Cần tính từ 'financial' để bổ nghĩa cho danh từ 'proposal'.");

        addQ("Từ nào sau đây mang nghĩa là 'hạn chót hoàn thành công việc' thường gặp trong văn phòng?",
                "deadline (hạn chót)", "departure (khởi hành)", "discount (chiết khấu)", "delivery (giao hàng)",
                0, "Giải thích từ " + cName + " AI: 'Deadline' là thời hạn hoàn thành công việc được giao.");

        addQ("'Negotiation' có ý nghĩa gì trong giao thương và hợp tác kinh doanh?",
                "Đàm phán, thương lượng", "Thanh toán tiền mặt", "Giao nhận hàng hóa", "Chấm dứt hợp đồng",
                0, "Giải thích từ " + cName + " AI: 'Negotiation' là quá trình đối thoại nhằm đạt thỏa thuận chung.");

        addQ("Chọn đáp án chính xác: 'All department staff are required to _____ the annual meeting.'?",
                "attend (tham dự)", "participate (cần 'in')", "present (trình bày)", "arrive (cần 'at/in')",
                0, "Giải thích từ " + cName + " AI: Động từ ngoại 'attend' đi trực tiếp với tân ngữ danh từ sự kiện.");

        addQ("Từ nào sau đây đồng nghĩa với 'representative' (người đại diện)?",
                "delegate", "candidate", "employer", "applicant",
                0, "Giải thích từ " + cName + " AI: 'Delegate' và 'representative' đều mang nghĩa là đại biểu, đại diện.");

        addQ("'To reschedule an appointment' nghĩa là gì?",
                "Sắp xếp lại lịch hẹn", "Hủy bỏ lịch hẹn vĩnh viễn", "Xác nhận lịch hẹn qua email", "Tạo thêm một cuộc họp mới",
                0, "Giải thích từ " + cName + " AI: 'Reschedule' nghĩa là thay đổi thời gian diễn ra một lịch hẹn đã định.");

        addQ("Điền vào chỗ trống: 'Ms. Clara was _____ promoted to Senior Project Manager.'?",
                "recently (gần đây)", "recent (tính từ)", "newly (cần phân từ 2)", "late (muộn)",
                0, "Giải thích từ " + cName + " AI: Trạng từ 'recently' bổ nghĩa cho động từ bị động 'was promoted'.");

        addQ("'Inventory' trong ngành quản lý kho vận và bán lẻ nghĩa là gì?",
                "Hàng tồn kho / Kiểm kê hàng hóa", "Báo cáo doanh thu quý", "Hóa đơn giá trị gia tăng", "Kế hoạch quảng cáo",
                0, "Giải thích từ " + cName + " AI: 'Inventory' là danh mục hoặc số lượng hàng hóa tồn trữ trong kho.");

        addQ("Thành ngữ 'keep up with the market trends' có nghĩa là:",
                "Bắt kịp xu hướng thị trường", "Bỏ qua biến động thị trường", "Tạo ra một phân khúc mới", "Dừng kinh doanh sản phẩm",
                0, "Giải thích từ " + cName + " AI: 'Keep up with' nghĩa là theo kịp, bắt kịp với một sự thay đổi.");
    }

    private void populateNetworkQuestions(String cName) {
        addQ("Mô hình mạng OSI bao gồm bao nhiêu tầng và tầng nào chịu trách nhiệm định tuyến (routing) gói tin?",
                "7 tầng - Tầng Mạng (Network Layer)", "4 tầng - Tầng Giao vận (Transport Layer)", "5 tầng - Tầng Liên kết dữ liệu", "7 tầng - Tầng Ứng dụng (Application Layer)",
                0, "Giải thích từ " + cName + " AI: Mô hình OSI có 7 tầng chuẩn hóa, Tầng Mạng (Layer 3) phụ trách định tuyến IP.");

        addQ("Trong lập trình Java, từ khóa nào dùng để triển khai (implement) một giao diện (Interface)?",
                "implements", "extends", "inherits", "abstract",
                0, "Giải thích từ " + cName + " AI: 'implements' dùng cho interface, 'extends' dùng cho class kế thừa.");

        addQ("Giao thức mạng TCP hoạt động ở tầng nào của mô hình OSI và có đặc điểm gì?",
                "Tầng Giao vận (Transport) - Hướng kết nối tin cậy (3-way handshake)", "Tầng Mạng (Network) - Không kết nối", "Tầng Ứng dụng - Truyền tải tệp tin nhanh", "Tầng Liên kết - Đóng khung dữ liệu",
                0, "Giải thích từ " + cName + " AI: TCP là giao thức hướng liên kết thuộc tầng Transport (Layer 4).");

        addQ("Cổng mặc định chuẩn của giao thức HTTPS (bảo mật SSL/TLS) là cổng nào?",
                "Port 443", "Port 80", "Port 21", "Port 8080",
                0, "Giải thích từ " + cName + " AI: HTTPS mặc định dùng Port 443, HTTP dùng Port 80.");

        addQ("Địa chỉ IPv4 có độ dài bao nhiêu bit và IPv6 có độ dài bao nhiêu bit?",
                "IPv4 có 32 bit, IPv6 có 128 bit", "IPv4 có 16 bit, IPv6 có 64 bit", "IPv4 có 64 bit, IPv6 có 256 bit", "IPv4 có 32 bit, IPv6 có 64 bit",
                0, "Giải thích từ " + cName + " AI: IPv4 gồm 4 byte (32 bit), IPv6 gồm 16 byte (128 bit).");

        addQ("Giao thức DNS (Domain Name System) thực hiện chức năng gì trong mạng Internet?",
                "Phân giải tên miền thành địa chỉ IP tương ứng", "Mã hóa đường truyền dữ liệu", "Cấp phát IP động cho thiết bị", "Định tuyến đường đi ngắn nhất",
                0, "Giải thích từ " + cName + " AI: DNS đóng vai trò danh bạ Internet, chuyển đổi tên miền (vd: google.com) sang IP.");

        addQ("Trong lập trình hướng đối tượng OOP, tính chất nào cho phép che giấu thông tin nội bộ của đối tượng?",
                "Tính đóng gói (Encapsulation)", "Tính kế thừa (Inheritance)", "Tính đa hình (Polymorphism)", "Tính trừu tượng (Abstraction)",
                0, "Giải thích từ " + cName + " AI: Tính đóng gói che giấu thuộc tính thông qua private và các getter/setter.");

        addQ("Lệnh SQL nào sau đây dùng để xóa hoàn toàn một bảng dữ liệu khỏi cơ sở dữ liệu?",
                "DROP TABLE", "DELETE FROM", "REMOVE TABLE", "TRUNCATE TABLE",
                0, "Giải thích từ " + cName + " AI: DROP TABLE xóa cấu trúc lẫn dữ liệu của bảng.");

        addQ("Giao thức DHCP (Dynamic Host Configuration Protocol) có chức năng gì?",
                "Tự động cấp phát địa chỉ IP và thông số mạng cho máy con", "Chặn đứng các cuộc tấn công DDoS", "Chia sẻ tài nguyên tệp tin", "Gửi email giữa các máy chủ",
                0, "Giải thích từ " + cName + " AI: DHCP tự động gán IP cho các máy trạm khi tham gia mạng.");

        addQ("Trong kiến trúc máy khách - máy chủ (Client-Server), mã trạng thái HTTP 404 có ý nghĩa gì?",
                "Tài nguyên yêu cầu không tìm thấy (Not Found)", "Yêu cầu thành công (OK)", "Lỗi máy chủ nội bộ (Internal Server Error)", "Không có quyền truy cập (Forbidden)",
                0, "Giải thích từ " + cName + " AI: HTTP 404 biểu thị server không tìm thấy tài nguyên theo URL.");
    }

    private void populateMathQuestions(String cName) {
        addQ("Đạo hàm của hàm số f(x) = x^3 - 4x + 7 tại điểm x = 2 bằng bao nhiêu?",
                "8 (vì f'(x) = 3x^2 - 4 => 3(4)-4=8)", "12", "4", "0",
                0, "Giải thích từ " + cName + " AI: f'(x) = 3x^2 - 4. Thay x = 2 ta được f'(2) = 12 - 4 = 8.");

        addQ("Trong không gian Oxyz, phương trình mặt phẳng đi qua gốc tọa độ O và có VTPT n=(1, 2, 3) là:",
                "x + 2y + 3z = 0", "x + 2y + 3z + 1 = 0", "x - 2y + 3z = 0", "2x + y + 3z = 0",
                0, "Giải thích từ " + cName + " AI: Phương trình mặt phẳng qua O(0,0,0) có dạng A(x) + B(y) + C(z) = 0.");

        addQ("Tích phân bất định của hàm số f(x) = 2x + cos(x) bằng biểu thức nào sau đây?",
                "x^2 + sin(x) + C", "2x^2 - sin(x) + C", "x^2 - cos(x) + C", "2 + sin(x) + C",
                0, "Giải thích từ " + cName + " AI: Nguyên hàm của 2x là x^2, nguyên hàm của cos(x) là sin(x).");

        addQ("Định thức của ma trận vuông cấp 2 A = [[2, 3], [1, 5]] bằng bao nhiêu?",
                "7 (vì det = 2*5 - 3*1 = 7)", "13", "10", "3",
                0, "Giải thích từ " + cName + " AI: det(A) = ad - bc = 2*5 - 3*1 = 10 - 3 = 7.");

        addQ("Giới hạn lim (x->0) của (sin(x) / x) có giá trị bằng bao nhiêu?",
                "1", "0", "Vô cùng", "Không tồn tại",
                0, "Giải thích từ " + cName + " AI: Đây là giới hạn cơ bản lượng giác quan trọng bậc nhất.");

        addQ("Nghiệm của phương trình vi phân y' = 2y có dạng tổng quát là gì?",
                "y = C * e^(2x)", "y = 2x + C", "y = C * x^2", "y = e^(x) + C",
                0, "Giải thích từ " + cName + " AI: Phương trình phân ly biến số dy/y = 2dx => ln|y| = 2x + C.");

        addQ("Số phức z = 3 + 4i có mô-đun |z| bằng bao nhiêu?",
                "5 (vì căn của 3^2 + 4^2 = 5)", "7", "25", "1",
                0, "Giải thích từ " + cName + " AI: Mô-đun |z| = sqrt(a^2 + b^2) = sqrt(9 + 16) = 5.");

        addQ("Đạo hàm cấp hai của hàm số f(x) = e^(3x) là:",
                "9 * e^(3x)", "3 * e^(3x)", "6 * e^(3x)", "e^(3x)",
                0, "Giải thích từ " + cName + " AI: f'(x) = 3*e^(3x), f''(x) = 9*e^(3x).");

        addQ("Trong đại số ma trận, ma trận đơn vị I cấp n có tính chất nào đối với ma trận vuông A cùng cấp?",
                "A * I = I * A = A", "A * I = 0", "A * I = I", "A + I = A",
                0, "Giải thích từ " + cName + " AI: Ma trận đơn vị đóng vai trò phần tử trung hòa trong phép nhân.");

        addQ("Hàm số f(x) = x^2 - 6x + 5 đạt cực tiểu tại điểm nào sau đây?",
                "x = 3 (với f(3) = -4)", "x = 0", "x = 5", "x = 1",
                0, "Giải thích từ " + cName + " AI: f'(x) = 2x - 6 = 0 <=> x = 3. Do f''(3) = 2 > 0 nên x = 3 là điểm cực tiểu.");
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

    private void showPreviewQuestion(int index) {
        if (index < 0 || index >= generatedQuestions.size()) return;
        QuestionModel q = generatedQuestions.get(index);

        binding.q1Header.setText("✏️  Câu " + (index + 1));
        binding.previewIndexBadge.setText((index + 1) + " / " + generatedQuestions.size());
        binding.previewCountBadge.setText(generatedQuestions.size() + " câu");
        binding.previewDiffBadge.setText("Mức độ: " + selectedDifficulty);

        binding.previewQuestionTxt.setText(q.getContent());
        binding.previewOptATxt.setText(q.getOptionA());
        binding.previewOptBTxt.setText(q.getOptionB());
        binding.previewOptCTxt.setText(q.getOptionC());
        binding.previewOptDTxt.setText(q.getOptionD());

        // Highlight correct option and update all badges & texts
        int correct = q.getCorrectOption();
        updatePreviewOptionStyle(binding.previewOptABadge, binding.previewOptATxt, binding.previewOptACheck, binding.previewOptACard, correct == 0);
        updatePreviewOptionStyle(binding.previewOptBBadge, binding.previewOptBTxt, binding.previewOptBCheck, binding.previewOptBCard, correct == 1);
        updatePreviewOptionStyle(binding.previewOptCBadge, binding.previewOptCTxt, binding.previewOptCCheck, binding.previewOptCCard, correct == 2);
        updatePreviewOptionStyle(binding.previewOptDBadge, binding.previewOptDTxt, binding.previewOptDCheck, binding.previewOptDCard, correct == 3);

        binding.previewExplanationTxt.setText(q.getExplanation() != null ? q.getExplanation() : "Đáp án đúng theo cấu trúc đề thi.");
    }

    private void updatePreviewOptionStyle(TextView badge, TextView text, TextView check, LinearLayout card, boolean isCorrect) {
        if (isCorrect) {
            card.setBackgroundResource(R.drawable.bg_pill_reward_blue);
            badge.setBackgroundResource(R.drawable.bg_pill_terracotta_active);
            badge.setTextColor(0xFFFFFFFF);
            text.setTextColor(0xFF1D4ED8);
            text.setTypeface(null, android.graphics.Typeface.BOLD);
            check.setVisibility(View.VISIBLE);
        } else {
            card.setBackgroundResource(R.drawable.bg_card_result_stats);
            badge.setBackgroundResource(R.drawable.bg_badge_answer_neutral);
            badge.setTextColor(0xFF64748B);
            text.setTextColor(0xFF475569);
            text.setTypeface(null, android.graphics.Typeface.NORMAL);
            check.setVisibility(View.GONE);
        }
    }
}
