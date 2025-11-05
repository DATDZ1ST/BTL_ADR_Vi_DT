package com.example.btl_adr_vi_dt.view.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.btl_adr_vi_dt.R;
import com.example.btl_adr_vi_dt.data.FirebaseProvider;
import com.example.btl_adr_vi_dt.model.User;
import com.example.btl_adr_vi_dt.utils.FormatUtils;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

public class HomeFragment extends Fragment {
    private MaterialToolbar toolbar;
    private MenuItem toggleItem;
    private boolean showBalance = true;
    private DatabaseReference userRef;
    private ValueEventListener userListener;
    private long currentBalance = 0L;
    private String displayName = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        toolbar = view.findViewById(R.id.homeToolbar);
        toolbar.inflateMenu(R.menu.menu_home_balance);
        toggleItem = toolbar.getMenu().findItem(R.id.action_toggle_balance);
        toolbar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_toggle_balance) {
                showBalance = !showBalance;
                updateToolbar();
                updateToggleIcon();
                return true;
            }
            return false;
        });

        MaterialButton btnAdd = view.findViewById(R.id.btnAddMoney);
        MaterialButton btnWithdraw = view.findViewById(R.id.btnWithdraw);
        MaterialButton btnTransfer = view.findViewById(R.id.btnTransfer);
        MaterialButton btnTopup = view.findViewById(R.id.btnTopupPhone);

        btnAdd.setOnClickListener(v -> updateAmount(50_000));
        btnWithdraw.setOnClickListener(v -> updateAmount(-50_000));
        btnTransfer.setOnClickListener(v ->
                new ConfirmTransferDialog().show(getParentFragmentManager(), "ConfirmTransferDialog"));
        btnTopup.setOnClickListener(v ->
                toast(getString(R.string.home_action_pay_phone_coming_soon)));

        FirebaseAuth auth = FirebaseProvider.auth();
        if (auth.getCurrentUser() == null) {
            updateToolbar();
            updateToggleIcon();
            return view;
        }

        String uid = auth.getCurrentUser().getUid();
        userRef = FirebaseProvider.usersRef().child(uid);
        userListener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                User user = snapshot.getValue(User.class);
                if (user != null) {
                    displayName = user.name != null ? user.name : "";
                    currentBalance = user.balance;
                } else {
                    displayName = "";
                    currentBalance = 0L;
                }
                updateToolbar();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                toast(getString(R.string.home_load_failed));
            }
        };
        userRef.addValueEventListener(userListener);

        updateToolbar();
        updateToggleIcon();
        return view;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (userRef != null && userListener != null) {
            userRef.removeEventListener(userListener);
        }
    }

    private void updateToolbar() {
        if (toolbar == null) {
            return;
        }
        String name = displayName.isEmpty()
                ? getString(R.string.home_guest_placeholder)
                : displayName;
        toolbar.setTitle(getString(R.string.home_greeting, name));
        String balanceText = showBalance
                ? FormatUtils.toCurrency(currentBalance)
                : getString(R.string.home_balance_hidden);
        toolbar.setSubtitle(getString(R.string.home_balance, balanceText));
    }

    private void updateToggleIcon() {
        if (toggleItem == null) {
            return;
        }
        toggleItem.setIcon(showBalance ? R.drawable.ic_visibility_off : R.drawable.ic_visibility);
        toggleItem.setTitle(showBalance
                ? R.string.action_hide_balance
                : R.string.action_show_balance);
    }

    private void updateAmount(long delta) {
        if (userRef == null) {
            toast(getString(R.string.home_need_login));
            return;
        }
        userRef.child("balance").runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                Long current = currentData.getValue(Long.class);
                if (current == null) {
                    current = 0L;
                }
                long next = Math.max(0, current + delta);
                currentData.setValue(next);
                return Transaction.success(currentData);
            }

            @Override
            public void onComplete(@Nullable DatabaseError error, boolean committed,
                                   @Nullable DataSnapshot currentData) {
                if (error != null) {
                    toast(getString(R.string.home_balance_update_failed));
                    return;
                }
                toast(delta > 0
                        ? getString(R.string.home_add_money_success)
                        : getString(R.string.home_withdraw_success));
            }
        });
    }

    private void toast(String message) {
        if (getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }
}
