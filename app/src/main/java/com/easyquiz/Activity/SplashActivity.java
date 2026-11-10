package com.easyquiz.Activity;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;

import androidx.appcompat.app.AppCompatActivity;

import com.easyquiz.Helper.AnimHelper;
import com.easyquiz.Helper.SessionManager;
import com.easyquiz.databinding.ActivitySplashBinding;

public class SplashActivity extends AppCompatActivity {
    private ActivitySplashBinding binding;
    private AnimatorSet idleAnimatorSet;
    private boolean isNavigating = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        SessionManager sessionManager = new SessionManager(this);

        // Nút toggle âm thanh góc phải (Touch bounce)
        AnimHelper.applyTouchBounce(binding.btnSoundToggle);
        binding.btnSoundToggle.setOnClickListener(v -> {
            // Hiệu ứng bấm nhẹ
            binding.soundIcon.animate().rotationBy(15f).setDuration(120).withEndAction(() ->
                    binding.soundIcon.animate().rotation(0f).setDuration(120).start()
            ).start();
        });

        // 1. Bắt đầu giai đoạn 1: Xe/Phi thuyền nhấp nhô tại chỗ (Idle Float)
        idleAnimatorSet = AnimHelper.createIdleBobbing(binding.heroFlightImg, binding.groundShadowView);
        idleAnimatorSet.start();

        // 2. Sau 1.4s, kích hoạt giai đoạn 2: Lấy đà (Anticipation) rồi lao vút qua màn hình (Blast-off)
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (isDestroyed() || isFinishing()) return;
            triggerBlastOffAndNavigate(sessionManager);
        }, 1400);
    }

    private void triggerBlastOffAndNavigate(SessionManager sessionManager) {
        if (isNavigating) return;
        isNavigating = true;

        // Dừng nhấp nhô
        if (idleAnimatorSet != null && idleAnimatorSet.isRunning()) {
            idleAnimatorSet.cancel();
        }

        // Bước 2a: Kéo nhẹ về sau lấy đà (-25dp) trong 140ms
        binding.heroFlightImg.animate()
                .translationX(-30f)
                .rotation(-1f)
                .setDuration(140)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(() -> {
                    // Bước 2b: Lao vút qua màn hình sang phải (+1500dp) với gia tốc tăng dần
                    binding.heroFlightImg.animate()
                            .translationX(1500f)
                            .translationY(-40f)
                            .rotation(-8f)
                            .setDuration(480)
                            .setInterpolator(new AccelerateInterpolator(2.2f))
                            .setListener(new AnimatorListenerAdapter() {
                                @Override
                                public void onAnimationEnd(Animator animation) {
                                    // Chuyển màn hình khi đã phóng qua
                                    navigateToNextScreen(sessionManager);
                                }
                            })
                            .start();

                    // Bóng đổ và chữ mờ dần
                    binding.groundShadowView.animate().alpha(0f).scaleX(0.2f).setDuration(280).start();
                    binding.brandLayout.animate().alpha(0.3f).setDuration(300).start();
                    binding.sloganText.animate().alpha(0.3f).setDuration(300).start();
                })
                .start();
    }

    private void navigateToNextScreen(SessionManager sessionManager) {
        Intent intent;
        if (sessionManager.isLoggedIn()) {
            intent = new Intent(SplashActivity.this, MainActivity.class);
        } else {
            // Luôn ưu tiên hiển thị màn hình Onboarding tuyệt đẹp trước khi vào Đăng nhập/Đăng ký
            intent = new Intent(SplashActivity.this, OnboardingActivity.class);
        }
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (idleAnimatorSet != null && idleAnimatorSet.isRunning()) {
            idleAnimatorSet.cancel();
        }
    }
}
