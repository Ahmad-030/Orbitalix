package com.rangpuridevelopers.quizner;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.Gravity;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class HistoryActivity extends AppCompatActivity {

    private LinearLayout historyContainer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        historyContainer = findViewById(R.id.historyContainer);
        Button btnBack = findViewById(R.id.btnBack);
        Button btnClear = findViewById(R.id.btnClear);

        loadHistory();

        btnBack.setOnClickListener(v -> finish());

        btnClear.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("OrbitalixPrefs", MODE_PRIVATE);
            prefs.edit().remove("score_history").apply();
            historyContainer.removeAllViews();
            showEmptyMessage();
            Toast.makeText(this, "History cleared", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadHistory() {
        historyContainer.removeAllViews();
        SharedPreferences prefs = getSharedPreferences("OrbitalixPrefs", MODE_PRIVATE);
        String history = prefs.getString("score_history", "");

        if (history.isEmpty()) {
            showEmptyMessage();
            return;
        }

        String[] scores = history.split(",");
        // Show most recent first
        int rank = scores.length;
        for (int i = scores.length - 1; i >= 0; i--) {
            String scoreStr = scores[i].trim();
            if (!scoreStr.isEmpty()) {
                addScoreRow(rank, scoreStr);
                rank--;
            }
        }
    }

    private void addScoreRow(int rank, String score) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(32, 28, 32, 28);
        row.setBackgroundColor(0xFF1A1A2E);

        LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        rowParams.setMargins(0, 0, 0, 6);
        row.setLayoutParams(rowParams);

        TextView tvRank = new TextView(this);
        tvRank.setText("#" + rank);
        tvRank.setTextColor(0xFF7C4DFF);
        tvRank.setTextSize(16f);
        tvRank.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams rankParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        tvRank.setLayoutParams(rankParams);

        TextView tvScore = new TextView(this);
        tvScore.setText(score + " orbs");
        tvScore.setTextColor(0xFFEEEEFF);
        tvScore.setTextSize(16f);
        tvScore.setGravity(Gravity.END);
        LinearLayout.LayoutParams scoreParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 2f);
        tvScore.setLayoutParams(scoreParams);

        row.addView(tvRank);
        row.addView(tvScore);
        historyContainer.addView(row);
    }

    private void showEmptyMessage() {
        TextView tv = new TextView(this);
        tv.setText("No scores yet. Play a game!");
        tv.setTextColor(0xFF888899);
        tv.setTextSize(16f);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(32, 64, 32, 64);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        tv.setLayoutParams(p);
        historyContainer.addView(tv);
    }
}
