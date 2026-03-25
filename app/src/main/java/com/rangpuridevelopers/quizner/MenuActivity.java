package com.rangpuridevelopers.quizner;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        Button btnPlay = findViewById(R.id.btnPlay);
        Button btnHistory = findViewById(R.id.btnHistory);
        Button btnTips = findViewById(R.id.btnTips);
        Button btnAbout = findViewById(R.id.btnAbout);
        TextView tvBestScore = findViewById(R.id.tvBestScore);

        updateBestScore(tvBestScore);

        btnPlay.setOnClickListener(v -> {
            startActivity(new Intent(this, GameActivity.class));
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
    }

    @Override
    protected void onResume() {
        super.onResume();
        TextView tvBestScore = findViewById(R.id.tvBestScore);
        updateBestScore(tvBestScore);
    }

    private void updateBestScore(TextView tv) {
        SharedPreferences prefs = getSharedPreferences("OrbitalixPrefs", MODE_PRIVATE);
        String history = prefs.getString("score_history", "");
        int best = 0;
        if (!history.isEmpty()) {
            String[] scores = history.split(",");
            for (String s : scores) {
                try {
                    int val = Integer.parseInt(s.trim());
                    if (val > best) best = val;
                } catch (NumberFormatException ignored) {}
            }
        }
        if (best > 0) {
            tv.setText("Best Score: " + best);
        } else {
            tv.setText("No scores yet");
        }
    }
}
