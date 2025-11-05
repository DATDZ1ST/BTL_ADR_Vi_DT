package com.example.btl_adr_vi_dt.view.activities;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import com.example.btl_adr_vi_dt.R;
import com.example.btl_adr_vi_dt.view.fragments.*;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class HomeActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setOnItemSelectedListener(item -> {
            Fragment selected;
            int id = item.getItemId();
            if (id == R.id.menu_home) selected = new HomeFragment();
            else if (id == R.id.menu_qr) selected = new QrFragment();
            else if (id == R.id.menu_history) selected = new HistoryFragment();
            else selected = new ProfileFragment();

            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragmentContainer, selected)
                    .commit();
            return true;
        });

        bottomNav.setSelectedItemId(R.id.menu_home);
    }
}
