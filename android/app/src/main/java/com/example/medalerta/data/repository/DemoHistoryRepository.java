package com.example.medalerta.data.repository;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.medalerta.data.local.DemoHistoryStore;

/** Fronteira transitória da persistência fictícia; mantém os registros anteriores. */
public final class DemoHistoryRepository {
    private DemoHistoryRepository() {}
    public static final String PREFS_NAME = DemoHistoryStore.PREFS_NAME;
    public static SharedPreferences preferences(Context context) {
        return DemoHistoryStore.preferences(context);
    }
}
