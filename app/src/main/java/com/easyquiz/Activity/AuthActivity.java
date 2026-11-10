package com.easyquiz.Activity;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.easyquiz.Helper.AnimHelper;
import com.easyquiz.R;
import com.easyquiz.Repository.UserRepository;
import com.easyquiz.databinding.ActivityAuthBinding;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class AuthActivity extends AppCompatActivity {
    private ActivityAuthBinding binding;
    private UserRepository userRepository;
    private boolean isRegisterMode = false;
    private boolean isPasswordVisible = false;
    private String selectedCompanion = "fox"; // default "fox" (Cáo)

    private AnimatorSet mascotAnimSet;
    private ObjectAnimator levelBadgeAnim;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAuthBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        userRepository = new UserRepository(this);

        initHeaderActions();
        initTabControls();
        initPasswordToggle();
        initCompanionSelector();
        initAuthAction();
        initTouchBounceAnimations();
        startMascotAnimations();

        if ("REGISTER".equalsIgnoreCase(getIntent().getStringExtra("TARGET_TAB"))) {
            setAuthMode(true);
        }
    }

    private void initHeaderActions() {
        binding.backBtn.setOnClickListener(v -> finish());
        binding.skipBtn.setOnClickListener(v -> {
            startActivity(new Intent(AuthActivity.this, MainActivity.class));
            finish();
        });
        binding.forgotPasswordTxt.setOnClickListener(v -> {
            new MaterialAlertDialogBuilder(this)
                    .setTitle("Quên mật khẩu")
                    .setMessage("Hệ thống khôi phục mật khẩu sẽ gửi mã OTP đến email đăng ký của bạn. Vui lòng kiểm tra hộp thư đến hoặc thư mục Spam.")
                    .setPositiveButton("Đã hiểu", (dialog, which) -> dialog.dismiss())
                    .show();
        });

        binding.emailEdt.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (!isRegisterMode && s != null) {
                    String em = s.toString().toLowerCase().trim();
                    if (em.contains("kobayashi")) selectCompanion("panda");
                    else if (em.contains("minh")) selectCompanion("lion");
                    else if (em.contains("elijah")) selectCompanion("rocket");
                    else if (em.contains("chihiro")) selectCompanion("cat");
                }
            }
            @Override public void afterTextChanged(android.text.Editable s) {}
        });
    }

    private void initTabControls() {
        binding.tabLoginBtn.setOnClickListener(v -> setAuthMode(false));
        binding.tabRegisterBtn.setOnClickListener(v -> setAuthMode(true));
        binding.switchModeTxt.setOnClickListener(v -> setAuthMode(!isRegisterMode));
    }

    private void setAuthMode(boolean register) {
        isRegisterMode = register;
        if (isRegisterMode) {
            // Tab states
            binding.tabRegisterBtn.setBackgroundResource(R.drawable.bg_tab_active);
            binding.tabRegisterTxt.setTextColor(getColor(R.color.white));
            binding.tabRegisterIcon.setColorFilter(getColor(R.color.white));

            binding.tabLoginBtn.setBackgroundResource(R.drawable.bg_tab_inactive);
            binding.tabLoginTxt.setTextColor(getColor(R.color.text_secondary));
            binding.tabLoginIcon.setColorFilter(getColor(R.color.text_secondary));

            // Form inputs
            binding.fullNameGroup.setVisibility(View.VISIBLE);
            binding.welcomeTitle.setText("Tạo tài khoản mới 🚀");
            binding.welcomeSubtitle.setText("Đăng ký ngay hôm nay để nhận +100 xu thưởng khởi đầu!");
            binding.authActionTxt.setText("Đăng ký ngay");
            binding.switchModePrefixTxt.setText("Đã có tài khoản? ");
            binding.switchModeTxt.setText("Đăng nhập ngay");
        } else {
            // Tab states
            binding.tabLoginBtn.setBackgroundResource(R.drawable.bg_tab_active);
            binding.tabLoginTxt.setTextColor(getColor(R.color.white));
            binding.tabLoginIcon.setColorFilter(getColor(R.color.white));

            binding.tabRegisterBtn.setBackgroundResource(R.drawable.bg_tab_inactive);
            binding.tabRegisterTxt.setTextColor(getColor(R.color.text_on_surface_variant));
            binding.tabRegisterIcon.setColorFilter(getColor(R.color.text_on_surface_variant));

            // Form inputs
            binding.fullNameGroup.setVisibility(View.GONE);
            binding.welcomeTitle.setText("Chào mừng trở lại! 👋");
            binding.welcomeSubtitle.setText("Cùng EasyQuiz chinh phục kiến thức và tích lũy huy hiệu mỗi ngày nào!");
            binding.authActionTxt.setText("Đăng nhập ngay");
            binding.switchModePrefixTxt.setText("Chưa có tài khoản? ");
            binding.switchModeTxt.setText("Đăng ký ngay");
        }
        binding.fullNameEdt.setText("");
        binding.emailEdt.setText("");
        binding.passwordEdt.setText("");
    }

    private void initPasswordToggle() {
        binding.togglePasswordVisibility.setOnClickListener(v -> {
            isPasswordVisible = !isPasswordVisible;
            if (isPasswordVisible) {
                binding.passwordEdt.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                binding.togglePasswordVisibility.setColorFilter(getColor(R.color.primary));
            } else {
                binding.passwordEdt.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                binding.togglePasswordVisibility.setColorFilter(getColor(R.color.text_secondary));
            }
            binding.passwordEdt.setSelection(binding.passwordEdt.getText().length());
        });
    }

    private void initCompanionSelector() {
        binding.companionFox.setOnClickListener(v -> selectCompanion("fox"));
        binding.companionPanda.setOnClickListener(v -> selectCompanion("panda"));
        binding.companionRocket.setOnClickListener(v -> selectCompanion("rocket"));
        binding.companionLion.setOnClickListener(v -> selectCompanion("lion"));
        binding.companionCat.setOnClickListener(v -> selectCompanion("cat"));
    }

    private void selectCompanion(String companionKey) {
        selectedCompanion = companionKey;

        // Reset all
        binding.companionFox.setBackgroundResource(R.drawable.bg_companion_normal);
        binding.checkFox.setVisibility(View.GONE);
        binding.labelFox.setTextColor(getColor(R.color.text_on_surface_variant));

        binding.companionPanda.setBackgroundResource(R.drawable.bg_companion_normal);
        binding.checkPanda.setVisibility(View.GONE);
        binding.labelPanda.setTextColor(getColor(R.color.text_on_surface_variant));

        binding.companionRocket.setBackgroundResource(R.drawable.bg_companion_normal);
        binding.checkRocket.setVisibility(View.GONE);
        binding.labelRocket.setTextColor(getColor(R.color.text_on_surface_variant));

        binding.companionLion.setBackgroundResource(R.drawable.bg_companion_normal);
        binding.checkLion.setVisibility(View.GONE);
        binding.labelLion.setTextColor(getColor(R.color.text_on_surface_variant));

        binding.companionCat.setBackgroundResource(R.drawable.bg_companion_normal);
        binding.checkCat.setVisibility(View.GONE);
        binding.labelCat.setTextColor(getColor(R.color.text_on_surface_variant));

        // Highlight selected
        switch (companionKey) {
            case "fox":
                binding.companionFox.setBackgroundResource(R.drawable.bg_companion_selected);
                binding.checkFox.setVisibility(View.VISIBLE);
                binding.labelFox.setTextColor(getColor(R.color.brand_primary));
                break;
            case "panda":
                binding.companionPanda.setBackgroundResource(R.drawable.bg_companion_selected);
                binding.checkPanda.setVisibility(View.VISIBLE);
                binding.labelPanda.setTextColor(getColor(R.color.brand_primary));
                break;
            case "rocket":
                binding.companionRocket.setBackgroundResource(R.drawable.bg_companion_selected);
                binding.checkRocket.setVisibility(View.VISIBLE);
                binding.labelRocket.setTextColor(getColor(R.color.brand_primary));
                break;
            case "lion":
                binding.companionLion.setBackgroundResource(R.drawable.bg_companion_selected);
                binding.checkLion.setVisibility(View.VISIBLE);
                binding.labelLion.setTextColor(getColor(R.color.brand_primary));
                break;
            case "cat":
                binding.companionCat.setBackgroundResource(R.drawable.bg_companion_selected);
                binding.checkCat.setVisibility(View.VISIBLE);
                binding.labelCat.setTextColor(getColor(R.color.brand_primary));
                break;
        }

        // Cập nhật ảnh đại diện linh vật Hero trên màn hình đăng ký kèm hiệu ứng nảy vui tươi
        binding.mascotImg.setImageResource(R.drawable.img_student_avatar_2d);
        binding.mascotImg.animate().scaleX(1.15f).scaleY(1.15f).setDuration(120).withEndAction(() -> {
            binding.mascotImg.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120).start();
        }).start();
    }

    private void initTouchBounceAnimations() {
        AnimHelper.applyTouchBounce(binding.backBtn);
        AnimHelper.applyTouchBounce(binding.skipBtn);
        AnimHelper.applyTouchBounce(binding.tabLoginBtn);
        AnimHelper.applyTouchBounce(binding.tabRegisterBtn);
        AnimHelper.applyTouchBounce(binding.authActionBtn);
        AnimHelper.applyTouchBounce(binding.companionFox);
        AnimHelper.applyTouchBounce(binding.companionPanda);
        AnimHelper.applyTouchBounce(binding.companionRocket);
        AnimHelper.applyTouchBounce(binding.companionLion);
        AnimHelper.applyTouchBounce(binding.companionCat);
    }

    private void initAuthAction() {
        binding.authActionBtn.setOnClickListener(v -> {
            String email = binding.emailEdt.getText() != null ? binding.emailEdt.getText().toString().trim() : "";
            String password = binding.passwordEdt.getText() != null ? binding.passwordEdt.getText().toString().trim() : "";

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ email và mật khẩu", Toast.LENGTH_SHORT).show();
                return;
            }

            binding.authActionBtn.setEnabled(false);

            if (isRegisterMode) {
                String fullName = binding.fullNameEdt.getText() != null ? binding.fullNameEdt.getText().toString().trim() : "";
                if (fullName.isEmpty()) {
                    Toast.makeText(this, "Vui lòng nhập họ và tên", Toast.LENGTH_SHORT).show();
                    binding.authActionBtn.setEnabled(true);
                    return;
                }

                userRepository.register(email, password, fullName, selectedCompanion).observe(this, auth -> {
                    binding.authActionBtn.setEnabled(true);
                    if (auth != null) {
                        Toast.makeText(AuthActivity.this, "Đăng ký thành công! Nhận 100 xu khởi đầu 🎉", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(AuthActivity.this, MainActivity.class));
                        finish();
                    } else {
                        Toast.makeText(AuthActivity.this, "Đăng ký thất bại. Email có thể đã tồn tại!", Toast.LENGTH_SHORT).show();
                    }
                });
            } else {
                userRepository.login(email, password, selectedCompanion).observe(this, auth -> {
                    binding.authActionBtn.setEnabled(true);
                    if (auth != null) {
                        Toast.makeText(AuthActivity.this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(AuthActivity.this, MainActivity.class));
                        finish();
                    } else {
                        Toast.makeText(AuthActivity.this, "Email hoặc mật khẩu không chính xác!", Toast.LENGTH_SHORT).show();
                    }
                });
            }
        });
    }

    /**
     * Khởi tạo hiệu ứng chuyển động vi mô (Micro-animations):
     * 1. Mascot Avatar: Dao động bồng bềnh nhẹ nhàng lên xuống (float-gentle: 3.4s, góc xoay 1.5°).
     * 2. Huy hiệu Cấp độ 1: Nhấp nhô lên xuống nhanh hơn (bounce: 1.2s).
     */
    private void startMascotAnimations() {
        if (mascotAnimSet == null) {
            float mascotShift = -dpToPx(7f);
            ObjectAnimator transY = ObjectAnimator.ofFloat(binding.mascotImg, View.TRANSLATION_Y, 0f, mascotShift);
            transY.setDuration(3400);
            transY.setRepeatMode(ValueAnimator.REVERSE);
            transY.setRepeatCount(ValueAnimator.INFINITE);
            transY.setInterpolator(new AccelerateDecelerateInterpolator());

            ObjectAnimator rot = ObjectAnimator.ofFloat(binding.mascotImg, View.ROTATION, 0f, 1.5f);
            rot.setDuration(3400);
            rot.setRepeatMode(ValueAnimator.REVERSE);
            rot.setRepeatCount(ValueAnimator.INFINITE);
            rot.setInterpolator(new AccelerateDecelerateInterpolator());

            mascotAnimSet = new AnimatorSet();
            mascotAnimSet.playTogether(transY, rot);
        }
        if (!mascotAnimSet.isStarted()) {
            mascotAnimSet.start();
        }

        if (levelBadgeAnim == null) {
            float badgeShift = -dpToPx(8f);
            levelBadgeAnim = ObjectAnimator.ofFloat(binding.levelBadge, View.TRANSLATION_Y, 0f, badgeShift);
            levelBadgeAnim.setDuration(1200);
            levelBadgeAnim.setRepeatMode(ValueAnimator.REVERSE);
            levelBadgeAnim.setRepeatCount(ValueAnimator.INFINITE);
            levelBadgeAnim.setInterpolator(new AccelerateDecelerateInterpolator());
        }
        if (!levelBadgeAnim.isStarted()) {
            levelBadgeAnim.start();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mascotAnimSet != null && mascotAnimSet.isPaused()) {
            mascotAnimSet.resume();
        }
        if (levelBadgeAnim != null && levelBadgeAnim.isPaused()) {
            levelBadgeAnim.resume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mascotAnimSet != null && mascotAnimSet.isRunning()) {
            mascotAnimSet.pause();
        }
        if (levelBadgeAnim != null && levelBadgeAnim.isRunning()) {
            levelBadgeAnim.pause();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mascotAnimSet != null) {
            mascotAnimSet.cancel();
            mascotAnimSet = null;
        }
        if (levelBadgeAnim != null) {
            levelBadgeAnim.cancel();
            levelBadgeAnim = null;
        }
    }

    private float dpToPx(float dp) {
        return dp * getResources().getDisplayMetrics().density;
    }
}
