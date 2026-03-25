package com.gramanop.evadoball;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class GameOverActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_over);

        int score = getIntent().getIntExtra("score", 0);
        int highScore = getIntent().getIntExtra("high_score", 0);

        TextView tvFinalScore = findViewById(R.id.tvFinalScore);
        TextView tvHighScoreDisplay = findViewById(R.id.tvHighScoreDisplay);
        Button btnRetry = findViewById(R.id.btnRetry);
        Button btnMenu = findViewById(R.id.btnMenu);

        tvFinalScore.setText(String.valueOf(score));
        tvHighScoreDisplay.setText(String.valueOf(highScore));

        btnRetry.setOnClickListener(v -> {
            startActivity(new Intent(this, GameActivity.class));
            finish();
        });

        btnMenu.setOnClickListener(v -> {
            Intent intent = new Intent(this, MenuActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    @Override
    public void onBackPressed() {
        Intent intent = new Intent(this, MenuActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}
