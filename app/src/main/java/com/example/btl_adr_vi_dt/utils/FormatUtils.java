package com.example.btl_adr_vi_dt.utils;

import java.text.NumberFormat;
import java.util.Locale;

public final class FormatUtils {
    private FormatUtils() {
        // Utility class
    }

    public static String toCurrency(long amount) {
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        return formatter.format(amount);
    }
}
