package com.gramanop.evadoball;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class GameActivity extends AppCompatActivity implements GameView.GameListener {

    private GameView gameView;
    private TextView tvScore;
    private TextView tvBest;
    private PrefsManager prefsManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        prefsManager = new PrefsManager(this);
        gameView = findViewById(R.id.gameView);
        tvScore = findViewById(R.id.tvScore);
        tvBest = findViewById(R.id.tvBest);

        tvBest.setText("BEST: " + prefsManager.getHighScore());

        gameView.setGameListener(this);
        gameView.post(() -> gameView.startGame());
    }

    @Override
    public void onScoreUpdate(int score) {
        tvScore.setText("SCORE: " + score);
    }

    @Override
    public void onGameOver(int score) {
        prefsManager.saveHighScore(score);
        prefsManager.addHistory(score);

        Intent intent = new Intent(this, GameOverActivity.class);
        intent.putExtra("score", score);
        intent.putExtra("high_score", prefsManager.getHighScore());
        startActivity(intent);
        finish();
    }

    @Override
    protected void onPause() {
        super.onPause();
        gameView.stopGame();
    }

    @Override
    public void onBackPressed() {
        gameView.stopGame();
        super.onBackPressed();
    }
}
