package com.example.medalerta.data.local;

import android.content.Context;
import android.content.SharedPreferences;

/** Acesso ao histórico local fictício; mantém o arquivo e os registros anteriores. */
public final class DemoHistoryStore {
    public static final String PREFS_NAME = "medalerta_demo_history";

    private DemoHistoryStore() {}

    public static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}
