package com.example.btl_adr_vi_dt;

import android.app.Application;

import com.example.btl_adr_vi_dt.data.FirebaseProvider;

/**
 * Ensures Firebase is initialised before any component needs it.
 */
public class BTLApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        FirebaseProvider.init(this);
    }
}
