package com.example.btl_adr_vi_dt.view.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.btl_adr_vi_dt.R;
import com.example.btl_adr_vi_dt.data.FirebaseProvider;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

public class ForgotPasswordActivity extends AppCompatActivity {

    private TextInputEditText etEmail;
    private MaterialButton btnSubmit;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        etEmail = findViewById(R.id.etEmail);
        btnSubmit = findViewById(R.id.btnSubmit);
        auth = FirebaseProvider.auth();

        btnSubmit.setOnClickListener(v -> sendResetEmail());
    }

    private void sendResetEmail() {
        String email = getText(etEmail);
        if (TextUtils.isEmpty(email)) {
            Toast.makeText(this, R.string.forgot_error_empty, Toast.LENGTH_SHORT).show();
            return;
        }

        auth.sendPasswordResetEmail(email)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, R.string.forgot_success, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(error ->
                        Toast.makeText(this,
                                getString(R.string.forgot_error_failed, error.getMessage()),
                                Toast.LENGTH_SHORT).show());
    }

    private String getText(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }
}
