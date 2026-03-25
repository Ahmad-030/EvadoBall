package com.gramanop.evadoball;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class HighScoreActivity extends AppCompatActivity {

    private PrefsManager prefsManager;
    private TextView tvHighScore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_high_score);

        prefsManager = new PrefsManager(this);
        tvHighScore = findViewById(R.id.tvHighScore);
        Button btnReset = findViewById(R.id.btnReset);
        Button btnBack = findViewById(R.id.btnBack);

        loadHighScore();

        btnReset.setOnClickListener(v -> {
            prefsManager.resetHighScore();
            loadHighScore();
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadHighScore() {
        tvHighScore.setText(String.valueOf(prefsManager.getHighScore()));
    }
}
