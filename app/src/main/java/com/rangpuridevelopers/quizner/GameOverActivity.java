package com.rangpuridevelopers.quizner;

import android.content.Intent;
import android.content.SharedPreferences;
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

        TextView tvScore = findViewById(R.id.tvFinalScore);
        TextView tvBest = findViewById(R.id.tvBestScore);
        Button btnPlayAgain = findViewById(R.id.btnPlayAgain);
        Button btnMenu = findViewById(R.id.btnMenu);

        tvScore.setText(String.valueOf(score));

        // Get best score
        SharedPreferences prefs = getSharedPreferences("OrbitalixPrefs", MODE_PRIVATE);
        String history = prefs.getString("score_history", "");
        int best = 0;
        if (!history.isEmpty()) {
            for (String s : history.split(",")) {
                try {
                    int v = Integer.parseInt(s.trim());
                    if (v > best) best = v;
                } catch (NumberFormatException ignored) {}
            }
        }
        tvBest.setText("Best: " + best);

        btnPlayAgain.setOnClickListener(v -> {
            startActivity(new Intent(this, GameActivity.class));
            finish();
        });

        btnMenu.setOnClickListener(v -> {
            startActivity(new Intent(this, MenuActivity.class));
            finish();
        });
    }

    @Override
    public void onBackPressed() {
        startActivity(new Intent(this, MenuActivity.class));
        finish();
    }
}
