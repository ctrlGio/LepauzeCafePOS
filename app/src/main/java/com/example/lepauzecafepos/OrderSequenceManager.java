package com.example.lepauzecafepos;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Locale;

public class OrderSequenceManager {
    private static final String PREF_NAME = "pos_order_seq_prefs";
    private static final String KEY_NEXT_ID = "key_next_order_id";

    public static synchronized String getNextOrderId(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        int nextId = prefs.getInt(KEY_NEXT_ID, 1);
        if (nextId > 9999) {
            nextId = 0;
        }
        int updatedNext = (nextId + 1) % 10000;
        prefs.edit().putInt(KEY_NEXT_ID, updatedNext).apply();
        return String.format(Locale.US, "%04d", nextId);
    }
}
