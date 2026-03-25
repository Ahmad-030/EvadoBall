package com.gramanop.evadoball;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private PrefsManager prefsManager;
    private LinearLayout historyContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        prefsManager = new PrefsManager(this);
        historyContainer = findViewById(R.id.historyContainer);
        Button btnDeleteHistory = findViewById(R.id.btnDeleteHistory);
        Button btnBack = findViewById(R.id.btnBack);

        loadHistory();

        btnDeleteHistory.setOnClickListener(v -> {
            prefsManager.clearHistory();
            loadHistory();
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadHistory() {
        historyContainer.removeAllViews();
        List<String> history = prefsManager.getHistoryList();

        if (history.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No scores yet. Play a game!");
            empty.setTextColor(0xFF9CA3AF);
            empty.setTextSize(15f);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, 48, 0, 48);
            historyContainer.addView(empty);
            return;
        }

        for (int i = 0; i < history.size(); i++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setBackgroundColor(0xFF1E1E3A);
            row.setPadding(24, 20, 24, 20);
            row.setGravity(Gravity.CENTER_VERTICAL);

            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            );
            rowParams.setMargins(0, 0, 0, 10);
            row.setLayoutParams(rowParams);

            // Rank label
            TextView tvRank = new TextView(this);
            tvRank.setText("#" + (i + 1));
            tvRank.setTextSize(14f);
            tvRank.setTextColor(0xFF7C3AFF);
            tvRank.setTypeface(null, android.graphics.Typeface.BOLD);
            LinearLayout.LayoutParams rankParams = new LinearLayout.LayoutParams(60, LinearLayout.LayoutParams.WRAP_CONTENT);
            tvRank.setLayoutParams(rankParams);

            // Score label
            TextView tvScoreItem = new TextView(this);
            tvScoreItem.setText(history.get(i) + " pts");
            tvScoreItem.setTextSize(18f);
            tvScoreItem.setTextColor(Color.WHITE);
            tvScoreItem.setTypeface(null, android.graphics.Typeface.BOLD);
            LinearLayout.LayoutParams scoreParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            tvScoreItem.setLayoutParams(scoreParams);

            // Medal for top score
            TextView tvMedal = new TextView(this);
            if (i == 0) {
                tvMedal.setText("🥇");
            } else if (i == 1) {
                tvMedal.setText("🥈");
            } else if (i == 2) {
                tvMedal.setText("🥉");
            } else {
                tvMedal.setText("");
            }
            tvMedal.setTextSize(20f);
            tvMedal.setGravity(Gravity.CENTER);

            row.addView(tvRank);
            row.addView(tvScoreItem);
            row.addView(tvMedal);
            historyContainer.addView(row);
        }
    }
}
