package com.example.mobiledevelopment_front;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class GameActivity extends AppCompatActivity implements View.OnClickListener {

    private GameSurfaceView gameSurfaceView;
    private TextView tvScore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        gameSurfaceView = findViewById(R.id.gameField);
        tvScore = findViewById(R.id.tvScore);

        findViewById(R.id.btnBack).setOnClickListener(this);

        new CountDownTimer(Integer.MAX_VALUE, 100) {
            @Override
            public void onFinish() {}

            @Override
            public void onTick(long millisUntilFinished) {
                if (gameSurfaceView != null) {
                    tvScore.setText("Score: " + gameSurfaceView.getScore());
                }
            }
        }.start();
    }

    @Override
    public void onClick(View v) {
        if (v.getId() == R.id.btnBack) {
            if (gameSurfaceView != null) {
                gameSurfaceView.stopGame();
            }
            finish();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (gameSurfaceView != null) {
            gameSurfaceView.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (gameSurfaceView != null) {
            gameSurfaceView.resume();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (gameSurfaceView != null) {
            gameSurfaceView.stopGame();
        }
    }
}