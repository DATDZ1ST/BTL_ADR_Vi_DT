package com.example.btl_adr_vi_dt.view.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.btl_adr_vi_dt.R;
import com.example.btl_adr_vi_dt.repository.AuthRepository;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;

public class RegisterActivity extends AppCompatActivity {

    private TextInputEditText etName;
    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private MaterialButton btnRegister;
    private AuthRepository authRepository;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnRegister = findViewById(R.id.btnRegister);
        authRepository = new AuthRepository(getApplicationContext());

        btnRegister.setOnClickListener(v -> register());
    }

    private void register() {
        String name = getText(etName);
        String email = getText(etEmail);
        String password = getText(etPassword);

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, R.string.register_error_empty, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            Toast.makeText(this, R.string.register_error_email_format, Toast.LENGTH_SHORT).show();
            return;
        }
        if (password.length() < 6) {
            Toast.makeText(this, R.string.register_error_password_length, Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);
        authRepository.register(email, password, name,
                () -> runOnUiThread(() -> {
                    setLoading(false);
                    Toast.makeText(this, R.string.register_success, Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(this, HomeActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                }),
                error -> runOnUiThread(() -> {
                    setLoading(false);
                    if (error instanceof FirebaseAuthUserCollisionException) {
                        Toast.makeText(this, R.string.register_error_email_exists, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String message = authRepository.extractMessage(error);
                    Toast.makeText(this,
                            getString(R.string.register_error_failed, message),
                            Toast.LENGTH_SHORT).show();
                }));
    }

    private String getText(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    private void setLoading(boolean loading) {
        btnRegister.setEnabled(!loading);
        etName.setEnabled(!loading);
        etEmail.setEnabled(!loading);
        etPassword.setEnabled(!loading);
    }
}
