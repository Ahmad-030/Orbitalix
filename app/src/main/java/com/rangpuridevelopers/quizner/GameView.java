package com.rangpuridevelopers.quizner;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.os.Handler;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameView extends View {

    public interface GameListener {
        void onScoreChanged(int score);
        void onTimeChanged(int timeLeft);
        void onGameOver(int finalScore);
    }

    private static class Orb {
        float x, y, radius;
        int color;
        long spawnTime;
        float lifetime; // ms before orb disappears

        Orb(float x, float y, float radius, int color, long spawnTime, float lifetime) {
            this.x = x; this.y = y; this.radius = radius;
            this.color = color; this.spawnTime = spawnTime;
            this.lifetime = lifetime;
        }
    }

    private static final int GAME_DURATION = 30000; // 30 seconds
    private static final int TICK_MS = 16;
    private static final int BASE_SPAWN_INTERVAL = 1200;
    private static final int BASE_ORB_LIFETIME = 2500;

    private final List<Orb> orbs = new ArrayList<>();
    private final Paint orbPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint playerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint timerBarPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bgPaint = new Paint();
    private final Random random = new Random();
    private final Handler handler = new Handler();

    private float playerX, playerY;
    private float playerRadius = 48f;
    private int score = 0;
    private int timeLeft = 30;
    private long gameStartTime;
    private long lastSpawnTime;
    private boolean running = false;
    private GameListener listener;

    private final int[] orbColors = {
            0xFFB266FF, 0xFF66B2FF, 0xFFFF66B2,
            0xFF66FFB2, 0xFFFFD966, 0xFFFF9966
    };

    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        bgPaint.setColor(0xFF0D0D1A);
        playerPaint.setColor(0xFFFFFFFF);
        glowPaint.setColor(0x44FFFFFF);
        timerBarPaint.setColor(0xFF7C4DFF);
        timerBarPaint.setStrokeWidth(8f);
        timerBarPaint.setStrokeCap(Paint.Cap.ROUND);
    }

    public void setGameListener(GameListener listener) {
        this.listener = listener;
    }

    public void startGame() {
        orbs.clear();
        score = 0;
        timeLeft = 30;
        gameStartTime = System.currentTimeMillis();
        lastSpawnTime = gameStartTime;
        running = true;
        handler.post(gameLoop);
    }

    public void stopGame() {
        running = false;
        handler.removeCallbacks(gameLoop);
    }

    private final Runnable gameLoop = new Runnable() {
        @Override
        public void run() {
            if (!running) return;

            long now = System.currentTimeMillis();
            long elapsed = now - gameStartTime;

            // Update timer
            int newTimeLeft = Math.max(0, 30 - (int)(elapsed / 1000));
            if (newTimeLeft != timeLeft) {
                timeLeft = newTimeLeft;
                if (listener != null) listener.onTimeChanged(timeLeft);
            }

            if (elapsed >= GAME_DURATION) {
                running = false;
                orbs.clear();
                if (listener != null) listener.onGameOver(score);
                invalidate();
                return;
            }

            // Difficulty: spawn interval gets shorter over time
            float difficultyFactor = 1f - (elapsed / (float) GAME_DURATION) * 0.5f;
            int spawnInterval = (int)(BASE_SPAWN_INTERVAL * difficultyFactor);
            float orbLifetime = BASE_ORB_LIFETIME * difficultyFactor;

            // Spawn new orb
            if (now - lastSpawnTime > spawnInterval) {
                spawnOrb(now, orbLifetime);
                lastSpawnTime = now;
            }

            // Remove expired orbs
            orbs.removeIf(orb -> (now - orb.spawnTime) > orb.lifetime);

            invalidate();
            handler.postDelayed(this, TICK_MS);
        }
    };

    private void spawnOrb(long now, float lifetime) {
        if (getWidth() == 0 || getHeight() == 0) return;
        float margin = 80f;
        float x = margin + random.nextFloat() * (getWidth() - 2 * margin);
        float y = 120f + random.nextFloat() * (getHeight() - 200f);
        float radius = 32f + random.nextFloat() * 20f;
        int color = orbColors[random.nextInt(orbColors.length)];
        orbs.add(new Orb(x, y, radius, color, now, lifetime));
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        playerX = w / 2f;
        playerY = h / 2f;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth(), h = getHeight();

        // Background
        canvas.drawRect(0, 0, w, h, bgPaint);

        // Draw grid dots for atmosphere
        Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dotPaint.setColor(0x1AFFFFFF);
        for (int i = 0; i < w; i += 60) {
            for (int j = 0; j < h; j += 60) {
                canvas.drawCircle(i, j, 2, dotPaint);
            }
        }

        long now = System.currentTimeMillis();

        // Draw orbs
        for (Orb orb : new ArrayList<>(orbs)) {
            long age = now - orb.spawnTime;
            float lifeRatio = 1f - (age / orb.lifetime);

            // Glow effect
            glowPaint.setAlpha((int)(80 * lifeRatio));
            canvas.drawCircle(orb.x, orb.y, orb.radius + 18f, glowPaint);

            // Orb with alpha fade
            orbPaint.setAlpha((int)(255 * lifeRatio));
            orbPaint.setColor(orb.color);

            // Radial gradient for glow look
            RadialGradient gradient = new RadialGradient(
                    orb.x, orb.y - orb.radius * 0.3f,
                    orb.radius * 0.7f,
                    Color.WHITE,
                    orb.color,
                    Shader.TileMode.CLAMP
            );
            orbPaint.setShader(gradient);
            canvas.drawCircle(orb.x, orb.y, orb.radius, orbPaint);
            orbPaint.setShader(null);
        }

        // Draw player (white orb with glow)
        glowPaint.setAlpha(60);
        canvas.drawCircle(playerX, playerY, playerRadius + 16, glowPaint);
        playerPaint.setColor(0xFFFFFFFF);
        canvas.drawCircle(playerX, playerY, playerRadius, playerPaint);
        playerPaint.setColor(0xFF7C4DFF);
        canvas.drawCircle(playerX, playerY, playerRadius * 0.45f, playerPaint);

        // Timer bar at top
        float barWidth = w * (timeLeft / 30f);
        Paint barBg = new Paint();
        barBg.setColor(0x33FFFFFF);
        canvas.drawRect(0, 0, w, 20, barBg);
        timerBarPaint.setColor(timeLeft > 10 ? 0xFF7C4DFF : 0xFFFF4444);
        canvas.drawRect(0, 0, barWidth, 20, timerBarPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!running) return true;
        if (event.getAction() == MotionEvent.ACTION_DOWN ||
                event.getAction() == MotionEvent.ACTION_MOVE) {
            playerX = event.getX();
            playerY = event.getY();
            checkCollisions();
        }
        return true;
    }

    private void checkCollisions() {
        List<Orb> toRemove = new ArrayList<>();
        for (Orb orb : orbs) {
            float dx = playerX - orb.x;
            float dy = playerY - orb.y;
            float dist = (float) Math.sqrt(dx * dx + dy * dy);
            if (dist < playerRadius + orb.radius) {
                toRemove.add(orb);
                score++;
                if (listener != null) listener.onScoreChanged(score);
            }
        }
        orbs.removeAll(toRemove);
        if (!toRemove.isEmpty()) invalidate();
    }
}
