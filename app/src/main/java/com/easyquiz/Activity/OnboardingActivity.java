package com.easyquiz.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.easyquiz.Helper.SessionManager;
import com.easyquiz.R;
import com.easyquiz.databinding.ActivityOnboardingBinding;

public class OnboardingActivity extends AppCompatActivity {

  private ActivityOnboardingBinding binding;
  private boolean isMuted = false;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    binding = ActivityOnboardingBinding.inflate(getLayoutInflater());
    setContentView(binding.getRoot());

    // Light status bar
    getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

    initListeners();
  }

  private void initListeners() {
    binding.soundToggleBtn.setOnClickListener(v -> {
      isMuted = !isMuted;
      if (isMuted) {
        binding.soundToggleBtn.setImageResource(R.drawable.ic_close_24);
        Toast.makeText(this, "Đã tắt âm thanh", Toast.LENGTH_SHORT).show();
      } else {
        binding.soundToggleBtn.setImageResource(R.drawable.ic_volume_up);
        Toast.makeText(this, "Đã bật âm thanh", Toast.LENGTH_SHORT).show();
      }
    });

    SessionManager sessionManager = new SessionManager(this);

    binding.skipBtn.setOnClickListener(v -> {
      sessionManager.setSeenOnboarding(true);
      Intent intent = new Intent(this, MainActivity.class);
      startActivity(intent);
      finish();
    });

    binding.getStartedBtn.setOnClickListener(v -> {
      sessionManager.setSeenOnboarding(true);
      Intent intent = new Intent(this, AuthActivity.class);
      startActivity(intent);
      finish();
    });

    binding.createAccountBtn.setOnClickListener(v -> {
      sessionManager.setSeenOnboarding(true);
      Intent intent = new Intent(this, AuthActivity.class);
      intent.putExtra("TARGET_TAB", "REGISTER");
      startActivity(intent);
      finish();
    });
  }
}
