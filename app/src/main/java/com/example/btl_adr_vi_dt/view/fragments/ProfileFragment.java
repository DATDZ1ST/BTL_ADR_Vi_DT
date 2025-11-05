package com.example.btl_adr_vi_dt.view.fragments;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.*;
import android.widget.*;
import com.example.btl_adr_vi_dt.R;
import com.example.btl_adr_vi_dt.data.FirebaseProvider;
import com.example.btl_adr_vi_dt.view.activities.LoginActivity;
import com.google.firebase.auth.*;

public class ProfileFragment extends Fragment {
    private TextView tvEmail;
    private EditText etOld, etNew;
    private Button btnChange, btnLogout;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle b) {
        View v = inf.inflate(R.layout.fragment_profile, c, false);
        tvEmail = v.findViewById(R.id.tvEmail);
        etOld = v.findViewById(R.id.etOld);
        etNew = v.findViewById(R.id.etNew);
        btnChange = v.findViewById(R.id.btnChange);
        btnLogout = v.findViewById(R.id.btnLogout);

        FirebaseUser user = FirebaseProvider.auth().getCurrentUser();
        if (user != null) tvEmail.setText(user.getEmail());

        btnChange.setOnClickListener(x -> changePassword());
        btnLogout.setOnClickListener(x -> {
            FirebaseProvider.auth().signOut();
            startActivity(new Intent(getActivity(), LoginActivity.class));
            if (getActivity() != null) getActivity().finish();
        });
        return v;
    }

    private void changePassword() {
        String oldP = etOld.getText().toString().trim();
        String newP = etNew.getText().toString().trim();
        FirebaseUser user = FirebaseProvider.auth().getCurrentUser();

        if (user == null || user.getEmail() == null) return;
        AuthCredential cred = EmailAuthProvider.getCredential(user.getEmail(), oldP);

        user.reauthenticate(cred).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                user.updatePassword(newP).addOnCompleteListener(t -> {
                    Toast.makeText(getContext(), t.isSuccessful() ? "Đổi mật khẩu thành công" : "Thất bại", Toast.LENGTH_SHORT).show();
                });
            } else {
                Toast.makeText(getContext(), "Mật khẩu hiện tại sai", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
