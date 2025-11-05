package com.example.btl_adr_vi_dt.repository;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.btl_adr_vi_dt.data.FirebaseProvider;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;

import java.util.HashMap;
import java.util.Map;

public class TransactionRepository {
    private final DatabaseReference rootRef = FirebaseProvider.database().getReference();
    private final DatabaseReference usersRef = FirebaseProvider.usersRef();
    private final DatabaseReference transactionsRef = FirebaseProvider.transactionsRef();

    public void transferMoney(String fromUid, String toUid, long amount, Runnable onSuccess, Runnable onFail) {
        DatabaseReference fromRef = usersRef.child(fromUid).child("balance");
        DatabaseReference toRef = usersRef.child(toUid).child("balance");

        rootRef.runTransaction(new Transaction.Handler() {
            @NonNull
            @Override
            public Transaction.Result doTransaction(@NonNull MutableData data) {
                Long fromBalance = data.child("users").child(fromUid).child("balance").getValue(Long.class);
                Long toBalance = data.child("users").child(toUid).child("balance").getValue(Long.class);
                if (fromBalance == null || fromBalance < amount) {
                    return Transaction.abort();
                }

                data.child("users").child(fromUid).child("balance").setValue(fromBalance - amount);
                data.child("users").child(toUid).child("balance")
                        .setValue((toBalance == null ? 0 : toBalance) + amount);

                String key = transactionsRef.push().getKey();
                Map<String, Object> tran = new HashMap<>();
                tran.put("from", fromUid);
                tran.put("to", toUid);
                tran.put("amount", amount);
                tran.put("time", System.currentTimeMillis());
                transactionsRef.child(key).setValue(tran);

                return Transaction.success(data);
            }

            @Override
            public void onComplete(@Nullable DatabaseError e, boolean committed, @Nullable DataSnapshot snapshot) {
                if (e == null && committed) {
                    onSuccess.run();
                } else {
                    onFail.run();
                }
            }
        });
    }
}
