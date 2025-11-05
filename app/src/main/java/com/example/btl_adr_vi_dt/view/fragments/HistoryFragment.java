package com.example.btl_adr_vi_dt.view.fragments;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.*;
import android.view.*;
import com.example.btl_adr_vi_dt.R;
import com.example.btl_adr_vi_dt.data.FirebaseProvider;
import com.example.btl_adr_vi_dt.model.Transaction;
import com.example.btl_adr_vi_dt.view.adapters.TransactionAdapter;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import java.util.*;

public class HistoryFragment extends Fragment {
    private RecyclerView rv;
    private TransactionAdapter adapter;
    private List<Transaction> list = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inf, @Nullable ViewGroup c, @Nullable Bundle b) {
        View v = inf.inflate(R.layout.fragment_history, c, false);
        rv = v.findViewById(R.id.rvHistory);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new TransactionAdapter(list);
        rv.setAdapter(adapter);

        FirebaseAuth auth = FirebaseProvider.auth();
        if (auth.getCurrentUser() == null) {
            return v;
        }
        String uid = auth.getCurrentUser().getUid();
        DatabaseReference ref = FirebaseProvider.transactionsRef().child(uid);

        ref.addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot s) {
                list.clear();
                for (DataSnapshot d : s.getChildren()) {
                    Transaction t = d.getValue(Transaction.class);
                    if (t != null) list.add(t);
                }
                Collections.reverse(list);
                adapter.notifyDataSetChanged();
            }
            @Override public void onCancelled(@NonNull DatabaseError e) {}
        });
        return v;
    }
}
