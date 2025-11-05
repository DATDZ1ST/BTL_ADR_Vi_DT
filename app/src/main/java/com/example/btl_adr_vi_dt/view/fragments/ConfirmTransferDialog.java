package com.example.btl_adr_vi_dt.view.fragments;

import android.app.Dialog;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import com.example.btl_adr_vi_dt.R;
import com.example.btl_adr_vi_dt.data.FirebaseProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.HashMap;

public class ConfirmTransferDialog extends DialogFragment {
    private EditText etReceiverName, etReceiverBank, etReceiverAccount, etAmount, etMessage;
    private Button btnConfirm, btnCancel;
    private DatabaseReference usersRef, transRef;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle b) {
        View v = inf.inflate(R.layout.dialog_confirm_transfer, c, false);
        etReceiverName = v.findViewById(R.id.etReceiverName);
        etReceiverBank = v.findViewById(R.id.etReceiverBank);
        etReceiverAccount = v.findViewById(R.id.etReceiverAccount);
        etAmount = v.findViewById(R.id.etAmount);
        etMessage = v.findViewById(R.id.etMessage);
        btnConfirm = v.findViewById(R.id.btnConfirm);
        btnCancel = v.findViewById(R.id.btnCancel);

        usersRef = FirebaseProvider.usersRef();
        transRef  = FirebaseProvider.transactionsRef();

        // Parse dữ liệu QR (demo)
        String raw = getArguments()!=null ? getArguments().getString("qr_raw", "") : "";
        // Ví dụ raw: bank=VCB;account=0123456789;name=Nguyen Van A;amount=100000;message=Thanh toan
        for (String part : raw.split(";")) {
            String[] kv = part.split("=");
            if (kv.length==2) {
                switch (kv[0].trim().toLowerCase()) {
                    case "bank": etReceiverBank.setText(kv[1]); break;
                    case "account": etReceiverAccount.setText(kv[1]); break;
                    case "name": etReceiverName.setText(kv[1]); break;
                    case "amount": etAmount.setText(kv[1]); break;
                    case "message": etMessage.setText(kv[1]); break;
                }
            }
        }

        btnCancel.setOnClickListener(v1 -> dismiss());
        btnConfirm.setOnClickListener(v12 -> doTransfer());

        return v;
    }

    private void doTransfer() {
        FirebaseAuth auth = FirebaseProvider.auth();
        if (auth.getCurrentUser() == null) {
            toast("Vui lòng đăng nhập lại");
            return;
        }
        String uid = auth.getCurrentUser().getUid();
        long amount;
        try { amount = Long.parseLong(etAmount.getText().toString().trim()); }
        catch (Exception e) { toast("Số tiền không hợp lệ"); return; }
        if (amount <= 0) { toast("Số tiền phải > 0"); return; }

        DatabaseReference myBalRef = usersRef.child(uid).child("balance");
        myBalRef.runTransaction(new Transaction.Handler() {
            @NonNull @Override
            public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                Long cur = currentData.getValue(Long.class);
                if (cur == null) cur = 0L;
                if (cur < amount) return Transaction.abort();
                currentData.setValue(cur - amount);
                return Transaction.success(currentData);
            }
            @Override
            public void onComplete(@Nullable DatabaseError e, boolean c, @Nullable DataSnapshot s) {
                if (e != null || !c) { toast("Số dư không đủ"); return; }
                // Ghi giao dịch (chi)
                String id = transRef.push().getKey();
                HashMap<String,Object> tx = new HashMap<>();
                tx.put("uid", uid);
                tx.put("type", "TRANSFER_OUT");
                tx.put("toName", etReceiverName.getText().toString());
                tx.put("toBank", etReceiverBank.getText().toString());
                tx.put("toAccount", etReceiverAccount.getText().toString());
                tx.put("amount", amount);
                tx.put("message", etMessage.getText().toString());
                tx.put("time", System.currentTimeMillis());
                transRef.child(uid).child(id).setValue(tx);
                toast("Đã chuyển tiền!");
                dismiss();
            }
        });
    }

    private void toast(String m) { if (getContext()!=null) Toast.makeText(getContext(), m, Toast.LENGTH_SHORT).show(); }
}
