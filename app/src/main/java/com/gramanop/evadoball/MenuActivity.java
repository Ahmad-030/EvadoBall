package com.gramanop.evadoball;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        Button btnPlay = findViewById(R.id.btnPlay);
        Button btnHighScore = findViewById(R.id.btnHighScore);
        Button btnHistory = findViewById(R.id.btnHistory);
        Button btnTips = findViewById(R.id.btnTips);
        Button btnAbout = findViewById(R.id.btnAbout);
        Button btnExit = findViewById(R.id.btnExit);

        btnPlay.setOnClickListener(v -> {
            startActivity(new Intent(this, GameActivity.class));
        });

        btnHighScore.setOnClickListener(v -> {
            startActivity(new Intent(this, HighScoreActivity.class));
        });

        btnHistory.setOnClickListener(v -> {
            startActivity(new Intent(this, HistoryActivity.class));
        });

        btnTips.setOnClickListener(v -> {
            startActivity(new Intent(this, TipsActivity.class));
        });

        btnAbout.setOnClickListener(v -> {
            startActivity(new Intent(this, AboutActivity.class));
        });

        btnExit.setOnClickListener(v -> {
            finishAffinity();
        });
    }

    @Override
    public void onBackPressed() {
        finishAffinity();
    }
}
