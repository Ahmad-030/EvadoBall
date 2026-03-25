package com.gramanop.evadoball;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GameView extends View {

    public interface GameListener {
        void onScoreUpdate(int score);
        void onGameOver(int score);
    }

    // Player
    private float playerX;
    private float playerY;
    private float playerRadius = 36f;
    private float targetX;

    // Obstacles
    private static class Obstacle {
        float x, y, width, height, speed;
        int colorIndex;
    }

    private final List<Obstacle> obstacles = new ArrayList<>();
    private final Random random = new Random();

    // Game state
    private boolean gameRunning = false;
    private boolean gameOver = false;
    private int score = 0;
    private long startTime;
    private long lastObstacleTime = 0;
    private float obstacleInterval = 1200f; // ms between spawns
    private float baseSpeed = 8f;
    private float speedMultiplier = 1f;

    // Paints
    private final Paint playerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint playerGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint obstaclePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bgPaint = new Paint();
    private final Paint scorePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint trailPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final int[] obstacleColors = {
        0xFF7C3AFF, 0xFFEF4444, 0xFFF59E0B, 0xFF10B981, 0xFFEC4899
    };

    // Trail
    private final float[] trailX = new float[8];
    private final float[] trailY = new float[8];
    private int trailIndex = 0;

    private GameListener listener;
    private Thread gameThread;

    public GameView(Context context) {
        super(context);
        init();
    }

    public GameView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        bgPaint.setColor(0xFF0D0D1A);

        playerPaint.setColor(0xFFA78BFA);
        playerPaint.setStyle(Paint.Style.FILL);

        playerGlowPaint.setColor(0x407C3AFF);
        playerGlowPaint.setStyle(Paint.Style.FILL);

        obstaclePaint.setStyle(Paint.Style.FILL);

        gridPaint.setColor(0x0FFFFFFF);
        gridPaint.setStrokeWidth(1f);
        gridPaint.setStyle(Paint.Style.STROKE);

        trailPaint.setStyle(Paint.Style.FILL);

        for (int i = 0; i < trailX.length; i++) {
            trailX[i] = -999;
            trailY[i] = -999;
        }
    }

    public void setGameListener(GameListener listener) {
        this.listener = listener;
    }

    public void startGame() {
        gameOver = false;
        gameRunning = true;
        score = 0;
        obstacles.clear();
        speedMultiplier = 1f;
        obstacleInterval = 1200f;
        startTime = System.currentTimeMillis();
        lastObstacleTime = startTime;

        playerX = getWidth() / 2f;
        playerY = getHeight() - playerRadius - 60f;
        targetX = playerX;

        gameThread = new Thread(this::gameLoop);
        gameThread.start();
    }

    public void stopGame() {
        gameRunning = false;
    }

    private void gameLoop() {
        final long targetFrameTime = 16; // ~60fps
        while (gameRunning && !gameOver) {
            long loopStart = System.currentTimeMillis();

            update();
            postInvalidate();

            long elapsed = System.currentTimeMillis() - loopStart;
            long sleepTime = targetFrameTime - elapsed;
            if (sleepTime > 0) {
                try { Thread.sleep(sleepTime); } catch (InterruptedException ignored) {}
            }
        }
    }

    private void update() {
        if (!gameRunning || gameOver) return;

        long now = System.currentTimeMillis();
        long elapsed = now - startTime;

        // Score = seconds survived
        score = (int)(elapsed / 1000);

        if (listener != null) {
            post(() -> listener.onScoreUpdate(score));
        }

        // Increase difficulty over time
        speedMultiplier = 1f + (elapsed / 8000f);
        if (speedMultiplier > 4f) speedMultiplier = 4f;

        obstacleInterval = Math.max(400f, 1200f - (elapsed / 30f));

        // Smooth player movement
        float dx = targetX - playerX;
        playerX += dx * 0.18f;

        // Keep player in bounds
        if (playerX < playerRadius) playerX = playerRadius;
        if (getWidth() > 0 && playerX > getWidth() - playerRadius) playerX = getWidth() - playerRadius;

        // Update trail
        trailX[trailIndex % trailX.length] = playerX;
        trailY[trailIndex % trailY.length] = playerY;
        trailIndex++;

        // Spawn obstacles
        if (now - lastObstacleTime >= obstacleInterval) {
            spawnObstacle();
            lastObstacleTime = now;
        }

        // Move obstacles
        for (int i = obstacles.size() - 1; i >= 0; i--) {
            Obstacle obs = obstacles.get(i);
            obs.y += obs.speed * speedMultiplier;

            // Check collision
            if (checkCollision(obs)) {
                gameOver = true;
                gameRunning = false;
                if (listener != null) {
                    final int finalScore = score;
                    post(() -> listener.onGameOver(finalScore));
                }
                return;
            }

            // Remove off-screen
            if (getHeight() > 0 && obs.y > getHeight() + obs.height) {
                obstacles.remove(i);
            }
        }
    }

    private void spawnObstacle() {
        if (getWidth() == 0) return;

        Obstacle obs = new Obstacle();
        obs.width = 60f + random.nextInt(100);
        obs.height = 22f + random.nextInt(18);
        obs.x = random.nextFloat() * (getWidth() - obs.width);
        obs.y = -obs.height;
        obs.speed = baseSpeed + random.nextFloat() * 4f;
        obs.colorIndex = random.nextInt(obstacleColors.length);
        obstacles.add(obs);
    }

    private boolean checkCollision(Obstacle obs) {
        // Circle-rect collision
        float closestX = Math.max(obs.x, Math.min(playerX, obs.x + obs.width));
        float closestY = Math.max(obs.y, Math.min(playerY, obs.y + obs.height));
        float dx = playerX - closestX;
        float dy = playerY - closestY;
        float distSq = dx * dx + dy * dy;
        float r = playerRadius - 6f; // slight forgiveness
        return distSq < (r * r);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int w = getWidth();
        int h = getHeight();

        // Background
        canvas.drawRect(0, 0, w, h, bgPaint);

        // Grid lines
        for (int gx = 0; gx < w; gx += 60) {
            canvas.drawLine(gx, 0, gx, h, gridPaint);
        }
        for (int gy = 0; gy < h; gy += 60) {
            canvas.drawLine(0, gy, w, gy, gridPaint);
        }

        // Draw obstacles
        for (Obstacle obs : obstacles) {
            obstaclePaint.setColor(obstacleColors[obs.colorIndex]);
            RectF rect = new RectF(obs.x, obs.y, obs.x + obs.width, obs.y + obs.height);
            canvas.drawRoundRect(rect, 8f, 8f, obstaclePaint);

            // Obstacle shine
            obstaclePaint.setColor(0x30FFFFFF);
            RectF shine = new RectF(obs.x + 4, obs.y + 2, obs.x + obs.width - 4, obs.y + obs.height / 2f);
            canvas.drawRoundRect(shine, 4f, 4f, obstaclePaint);
        }

        // Draw trail
        for (int i = 0; i < trailX.length; i++) {
            float tx = trailX[(trailIndex - 1 - i + trailX.length) % trailX.length];
            float ty = trailY[(trailIndex - 1 - i + trailY.length) % trailY.length];
            if (tx < -100) continue;
            float alpha = (1f - (float) i / trailX.length) * 0.3f;
            trailPaint.setColor(Color.argb((int)(alpha * 255), 167, 139, 250));
            float r = playerRadius * (1f - (float) i / trailX.length) * 0.7f;
            canvas.drawCircle(tx, ty, r, trailPaint);
        }

        // Draw player glow
        canvas.drawCircle(playerX, playerY, playerRadius + 12f, playerGlowPaint);

        // Draw player
        playerPaint.setColor(0xFFA78BFA);
        canvas.drawCircle(playerX, playerY, playerRadius, playerPaint);

        // Player highlight
        playerPaint.setColor(0x60FFFFFF);
        canvas.drawCircle(playerX - playerRadius * 0.3f, playerY - playerRadius * 0.3f, playerRadius * 0.35f, playerPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (!gameRunning) return true;
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE:
                targetX = event.getX();
                break;
        }
        return true;
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        playerX = w / 2f;
        playerY = h - playerRadius - 60f;
        targetX = playerX;
    }
}
