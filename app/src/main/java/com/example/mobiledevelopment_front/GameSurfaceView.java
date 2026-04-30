package com.example.mobiledevelopment_front;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

import java.util.Random;

public class GameSurfaceView extends SurfaceView implements SurfaceHolder.Callback, Runnable {

    private SurfaceHolder surfaceHolder;
    private Thread gameThread;
    private boolean isRunning = false;
    private boolean isPaused = false;

    private Bird bird;
    private Enemy enemy;
    private Random random = new Random();
    private Context context;
    private int score = 0;

    private static final int ENEMY_SPAWN_X = 2400;
    private static final long UPDATE_DELAY_MS = 20;

    public GameSurfaceView(Context context, AttributeSet attrs) {
        super(context, attrs);
        this.context = context;
        surfaceHolder = getHolder();
        surfaceHolder.addCallback(this);
        setFocusable(true);
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        startGame();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        // Не требуется
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        stopGame();
    }

    public void startGame() {
        bird = new Bird(300, 300, getResources());
        enemy = new Enemy(ENEMY_SPAWN_X, random.nextInt(800), getResources());

        isRunning = true;
        isPaused = false;
        gameThread = new Thread(this);
        gameThread.start();
    }

    public void stopGame() {
        isRunning = false;
        if (gameThread != null) {
            try {
                gameThread.join();
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public void pause() {
        isPaused = true;
        saveGameState();
    }

    public void resume() {
        isPaused = false;
    }

    private void saveGameState() {
        if (bird != null) {
            SharedPreferences sp = context.getSharedPreferences("BIRD", Context.MODE_PRIVATE);
            SharedPreferences.Editor editor = sp.edit();
            editor.putInt("BirdX", bird.getCenterX());
            editor.putInt("BirdY", bird.getCenterY());
            editor.putInt("Score", score);
            editor.apply();
        }
    }

    private void updateGame() {
        if (isPaused) return;

        if (enemy == null || enemy.getCenterX() < -200) {
            enemy = new Enemy(ENEMY_SPAWN_X, random.nextInt(800), getResources());
        }

        if (bird != null && enemy != null && bird.intersect(enemy)) {
            enemy = new Enemy(ENEMY_SPAWN_X, random.nextInt(800), getResources());
            score++;
        }

        if (bird != null) bird.move();
        if (enemy != null) enemy.move();
    }

    private void drawGame() {
        Canvas canvas = null;
        try {
            canvas = surfaceHolder.lockCanvas();
            if (canvas != null) {
                synchronized (surfaceHolder) {
                    canvas.drawColor(Color.WHITE);

                    if (bird != null) bird.draw(canvas);
                    if (enemy != null) enemy.draw(canvas);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (canvas != null) {
                surfaceHolder.unlockCanvasAndPost(canvas);
            }
        }
    }

    @Override
    public void run() {
        while (isRunning) {
            long startTime = System.currentTimeMillis();
            updateGame();
            drawGame();

            long elapsedTime = System.currentTimeMillis() - startTime;
            long sleepTime = UPDATE_DELAY_MS - elapsedTime;
            if (sleepTime > 0) {
                try {
                    Thread.sleep(sleepTime);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN ||
                event.getAction() == MotionEvent.ACTION_MOVE) {
            if (bird != null) {
                bird.setXY((int) event.getX(), (int) event.getY());
            }
        }
        return true;
    }

    public int getScore() {
        return score;
    }
}