package com.example.btl_adr_vi_dt.repository;

import android.content.Context;
import android.util.Log;

import androidx.annotation.Nullable;

import com.example.btl_adr_vi_dt.data.FirebaseProvider;
import com.example.btl_adr_vi_dt.model.User;
import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;

public class AuthRepository {
    private static final String TAG = "AuthRepository";

    public interface ErrorCallback {
        void onError(@Nullable Exception error);
    }

    private final FirebaseAuth auth;
    private final DatabaseReference usersRef;

    public AuthRepository() {
        this(null);
    }

    public AuthRepository(@Nullable Context context) {
        if (context != null) {
            FirebaseProvider.init(context.getApplicationContext());
        }
        this.auth = FirebaseProvider.auth();
        this.usersRef = FirebaseProvider.usersRef();
    }

    public void register(String email, String pass, String name,
                         Runnable onSuccess,
                         ErrorCallback onError) {
        auth.createUserWithEmailAndPassword(email, pass)
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        onError.onError(task.getException());
                        return;
                    }

                    AuthResult result = task.getResult();
                    FirebaseUser user = result != null ? result.getUser() : auth.getCurrentUser();
                    if (user == null) {
                        onError.onError(new IllegalStateException("Missing Firebase user after registration."));
                        return;
                    }

                    String uid = user.getUid();
                    User profile = new User(uid, name, email, 0L);
                    usersRef.child(uid)
                            .setValue(profile)
                            .addOnCompleteListener(profileTask -> {
                                if (!profileTask.isSuccessful()) {
                                    Exception error = profileTask.getException();
                                    Log.e(TAG, "Failed to persist user profile", error);
                                }
                                onSuccess.run();
                            });
                });
    }

    public void register(String email, String pass, String name,
                         Runnable onSuccess,
                         Runnable onFail) {
        register(email, pass, name, onSuccess, ignored -> onFail.run());
    }

    public void login(String email, String pass, Runnable onSuccess, Runnable onFail) {
        auth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener(unused -> onSuccess.run())
                .addOnFailureListener(error -> onFail.run());
    }

    public void logout() {
        auth.signOut();
    }

    public String extractMessage(@Nullable Exception error) {
        if (error instanceof FirebaseNetworkException) {
            return "Khong the ket noi den may chu. Vui long kiem tra ket noi mang.";
        }
        if (error instanceof IllegalStateException) {
            return "Khong the tao tai khoan nguoi dung.";
        }
        String message = error != null ? error.getMessage() : null;
        if (message == null || message.trim().isEmpty()) {
            return "Dang ky that bai do loi khong xac dinh.";
        }
        return message;
    }
}
