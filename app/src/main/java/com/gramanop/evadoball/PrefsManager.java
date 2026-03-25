package com.gramanop.evadoball;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class PrefsManager {

    private static final String PREFS_NAME = "EvadoBallPrefs";
    private static final String KEY_HIGH_SCORE = "high_score";
    private static final String KEY_HISTORY = "score_history";
    private static final int MAX_HISTORY = 5;

    private final SharedPreferences prefs;

    public PrefsManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public int getHighScore() {
        return prefs.getInt(KEY_HIGH_SCORE, 0);
    }

    public void saveHighScore(int score) {
        if (score > getHighScore()) {
            prefs.edit().putInt(KEY_HIGH_SCORE, score).apply();
        }
    }

    public void resetHighScore() {
        prefs.edit().putInt(KEY_HIGH_SCORE, 0).apply();
    }

    public void addHistory(int score) {
        List<String> history = getHistoryList();
        history.add(0, String.valueOf(score));
        if (history.size() > MAX_HISTORY) {
            history = history.subList(0, MAX_HISTORY);
        }
        String joined = android.text.TextUtils.join(",", history);
        prefs.edit().putString(KEY_HISTORY, joined).apply();
    }

    public List<String> getHistoryList() {
        String raw = prefs.getString(KEY_HISTORY, "");
        if (raw == null || raw.isEmpty()) return new ArrayList<>();
        return new ArrayList<>(Arrays.asList(raw.split(",")));
    }

    public void clearHistory() {
        prefs.edit().remove(KEY_HISTORY).apply();
    }
}
