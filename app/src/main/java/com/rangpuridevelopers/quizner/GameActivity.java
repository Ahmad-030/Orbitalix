package com.rangpuridevelopers.quizner;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class GameActivity extends AppCompatActivity implements GameView.GameListener {

    private GameView gameView;
    private TextView tvScore;
    private TextView tvTimer;
    private int currentScore = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        gameView = findViewById(R.id.gameView);
        tvScore = findViewById(R.id.tvScore);
        tvTimer = findViewById(R.id.tvTimer);

        gameView.setGameListener(this);
        gameView.post(() -> gameView.startGame());
    }

    @Override
    public void onScoreChanged(int score) {
        currentScore = score;
        runOnUiThread(() -> tvScore.setText("Score: " + score));
    }

    @Override
    public void onTimeChanged(int timeLeft) {
        runOnUiThread(() -> tvTimer.setText("Time: " + timeLeft + "s"));
    }

    @Override
    public void onGameOver(int finalScore) {
        saveScore(finalScore);
        runOnUiThread(() -> {
            Intent intent = new Intent(this, GameOverActivity.class);
            intent.putExtra("score", finalScore);
            startActivity(intent);
            finish();
        });
    }

    private void saveScore(int score) {
        SharedPreferences prefs = getSharedPreferences("OrbitalixPrefs", MODE_PRIVATE);
        String history = prefs.getString("score_history", "");
        String newEntry = String.valueOf(score);
        if (history.isEmpty()) {
            history = newEntry;
        } else {
            String[] parts = history.split(",");
            if (parts.length >= 20) {
                StringBuilder sb = new StringBuilder();
                for (int i = 1; i < parts.length; i++) {
                    if (sb.length() > 0) sb.append(",");
                    sb.append(parts[i].trim());
                }
                history = sb.toString();
            }
            history = history.isEmpty() ? newEntry : history + "," + newEntry;
        }
        prefs.edit().putString("score_history", history).apply();
    }

    @Override
    protected void onPause() {
        super.onPause();
        gameView.stopGame();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        gameView.stopGame();
    }
}
