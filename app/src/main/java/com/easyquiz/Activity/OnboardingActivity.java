package com.easyquiz.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.easyquiz.Helper.SessionManager;
import com.easyquiz.databinding.ActivityOnboardingBinding;

public class OnboardingActivity extends AppCompatActivity {

  private ActivityOnboardingBinding binding;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    if (new SessionManager(this).isLoggedIn()) {
      startActivity(new Intent(this, MainActivity.class));
      finish();
      return;
    }
    binding = ActivityOnboardingBinding.inflate(getLayoutInflater());
    setContentView(binding.getRoot());

    // Light status bar
    getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

    initListeners();
  }

  private void initListeners() {
    binding.skipBtn.setOnClickListener(v -> {
      new SessionManager(this).logout();
      Intent intent = new Intent(this, MainActivity.class);
      startActivity(intent);
      finish();
    });

    binding.getStartedBtn.setOnClickListener(v -> {
      Intent intent = new Intent(this, AuthActivity.class);
      startActivity(intent);
      finish();
    });

    binding.createAccountBtn.setOnClickListener(v -> {
      Intent intent = new Intent(this, AuthActivity.class);
      intent.putExtra("TARGET_TAB", "REGISTER");
      startActivity(intent);
      finish();
    });
  }
}
