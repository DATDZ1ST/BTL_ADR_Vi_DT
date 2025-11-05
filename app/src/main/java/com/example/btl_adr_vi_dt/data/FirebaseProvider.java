package com.example.btl_adr_vi_dt.data;

import android.content.Context;
import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.example.btl_adr_vi_dt.BuildConfig;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

/**
 * Central place to bootstrap Firebase and build typed references.
 */
public final class FirebaseProvider {
    private static volatile FirebaseApp firebaseApp;

    private FirebaseProvider() {
        throw new IllegalStateException("FirebaseProvider should not be instantiated");
    }

    public static synchronized void init(@NonNull Context context) {
        if (firebaseApp != null) {
            return;
        }

        Context appContext = context.getApplicationContext();
        try {
            firebaseApp = FirebaseApp.getInstance();
        } catch (IllegalStateException ignored) {
            firebaseApp = null;
        }
        if (firebaseApp != null) {
            return;
        }

        FirebaseOptions options = FirebaseOptions.fromResource(appContext);
        if (options == null || TextUtils.isEmpty(options.getApplicationId())) {
            options = buildOptionsFallback();
        }

        firebaseApp = FirebaseApp.initializeApp(appContext, options);
        if (firebaseApp == null) {
            throw new IllegalStateException("Unable to initialise FirebaseApp");
        }
    }

    private static FirebaseOptions buildOptionsFallback() {
        FirebaseOptions.Builder builder = new FirebaseOptions.Builder()
                .setApplicationId(BuildConfig.FIREBASE_APP_ID)
                .setProjectId(BuildConfig.FIREBASE_PROJECT_ID)
                .setApiKey(BuildConfig.FIREBASE_API_KEY);

        if (!TextUtils.isEmpty(BuildConfig.FIREBASE_DB_URL)) {
            builder.setDatabaseUrl(BuildConfig.FIREBASE_DB_URL);
        }
        if (!TextUtils.isEmpty(BuildConfig.FIREBASE_STORAGE_BUCKET)) {
            builder.setStorageBucket(BuildConfig.FIREBASE_STORAGE_BUCKET);
        }
        if (!TextUtils.isEmpty(BuildConfig.FIREBASE_SENDER_ID)) {
            builder.setGcmSenderId(BuildConfig.FIREBASE_SENDER_ID);
        }
        return builder.build();
    }

    private static FirebaseApp app() {
        FirebaseApp app = firebaseApp;
        if (app != null) {
            return app;
        }
        synchronized (FirebaseProvider.class) {
            if (firebaseApp == null) {
                try {
                    firebaseApp = FirebaseApp.getInstance();
                } catch (IllegalStateException error) {
                    throw new IllegalStateException(
                            "FirebaseProvider.init must be called before accessing Firebase", error);
                }
            }
            return firebaseApp;
        }
    }

    public static FirebaseAuth auth() {
        return FirebaseAuth.getInstance(app());
    }

    public static FirebaseDatabase database() {
        return FirebaseDatabase.getInstance(app());
    }

    public static DatabaseReference usersRef() {
        return database().getReference("users");
    }

    public static DatabaseReference transactionsRef() {
        return database().getReference("transactions");
    }
}
