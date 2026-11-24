package com.easyquiz.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import com.easyquiz.R;
import com.easyquiz.Repository.UserRepository;
import com.easyquiz.databinding.ActivityAuthBinding;

public class AuthActivity extends AppCompatActivity {
    private ActivityAuthBinding binding;
    private UserRepository userRepository;
    private boolean isRegisterMode = false;
    private boolean isPasswordVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAuthBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        userRepository = new UserRepository(this);

        initHeaderActions();
        initTabControls();
        initPasswordToggle();
        initAuthAction();
        initTouchBounceAnimations();

        if ("REGISTER".equalsIgnoreCase(getIntent().getStringExtra("TARGET_TAB"))) {
            setAuthMode(true);
        }
    }

    private void initHeaderActions() {
        binding.backBtn.setOnClickListener(v -> finish());
        binding.skipBtn.setOnClickListener(v -> {
            new com.easyquiz.Helper.SessionManager(this).logout();
            startActivity(new Intent(AuthActivity.this, MainActivity.class));
            finish();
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
            binding.tabRegisterBtn.setBackgroundResource(R.drawable.bg_btn_primary);
            binding.tabRegisterTxt.setTextColor(getColor(R.color.white));
            binding.tabRegisterIcon.setColorFilter(getColor(R.color.white));

            binding.tabLoginBtn.setBackgroundResource(R.drawable.bg_tab_inactive);
            binding.tabLoginTxt.setTextColor(getColor(R.color.text_secondary));
            binding.tabLoginIcon.setColorFilter(getColor(R.color.text_secondary));

            // Form inputs
            binding.fullNameGroup.setVisibility(View.VISIBLE);
            binding.welcomeTitle.setText("Tạo tài khoản mới");
            binding.welcomeSubtitle.setText("Đăng ký ngay hôm nay để lưu lại hành trình học tập!");
            binding.authActionTxt.setText("Đăng ký ngay");
            binding.switchModePrefixTxt.setText("Đã có tài khoản? ");
            binding.switchModeTxt.setText("Đăng nhập ngay");
        } else {
            // Tab states
            binding.tabLoginBtn.setBackgroundResource(R.drawable.bg_btn_primary);
            binding.tabLoginTxt.setTextColor(getColor(R.color.white));
            binding.tabLoginIcon.setColorFilter(getColor(R.color.white));

            binding.tabRegisterBtn.setBackgroundResource(R.drawable.bg_tab_inactive);
            binding.tabRegisterTxt.setTextColor(getColor(R.color.text_on_surface_variant));
            binding.tabRegisterIcon.setColorFilter(getColor(R.color.text_on_surface_variant));

            // Form inputs
            binding.fullNameGroup.setVisibility(View.GONE);
            binding.welcomeTitle.setText("Chào mừng trở lại!");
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

    private void initTouchBounceAnimations() {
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

                userRepository.register(email, password, fullName, "").observe(this, auth -> {
                    binding.authActionBtn.setEnabled(true);
                    if (auth != null && auth.getUser() != null) {
                        Toast.makeText(AuthActivity.this, "Đăng ký thành công! Vui lòng đăng nhập.", Toast.LENGTH_SHORT).show();
                        setAuthMode(false);
                        binding.emailEdt.setText(email);
                        binding.passwordEdt.requestFocus();
                    } else {
                        handleAuthError(auth, "Đăng ký thất bại!");
                    }
                });
            } else {
                userRepository.login(email, password).observe(this, auth -> {
                    binding.authActionBtn.setEnabled(true);
                    if (auth != null && auth.getAccessToken() != null && auth.getUser() != null) {
                        Toast.makeText(AuthActivity.this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(AuthActivity.this, MainActivity.class));
                        finish();
                    } else {
                        handleAuthError(auth, "Email hoặc mật khẩu không chính xác!");
                    }
                });
            }
        });
    }

    private void handleAuthError(com.easyquiz.Network.Dto.AuthDto.AuthResponse auth, String fallbackErr) {
        String errMsg = (auth != null && auth.getMessage() != null) ? auth.getMessage() : fallbackErr;
        if (errMsg.contains("Bỏ qua")) {
            new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                    .setTitle("Chưa kết nối được máy chủ")
                    .setMessage(errMsg)
                    .setPositiveButton("Vào chế độ Khách", (d, w) -> {
                        new com.easyquiz.Helper.SessionManager(this).logout();
                        startActivity(new Intent(AuthActivity.this, MainActivity.class));
                        finish();
                    })
                    .setNegativeButton("Đóng", null)
                    .show();
        } else {
            Toast.makeText(AuthActivity.this, errMsg, Toast.LENGTH_SHORT).show();
        }
    }
}
