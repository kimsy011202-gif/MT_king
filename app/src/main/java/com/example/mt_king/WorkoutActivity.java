package com.example.mt_king;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class WorkoutActivity extends AppCompatActivity {
    private TextView tvName, tvTarget, tvTimer;
    private ImageView ivGuide;
    private LinearLayout layoutTimer;
    private Button btnAction, btnExit;
    private CountDownTimer timer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout);

        tvName = findViewById(R.id.tv_exercise_name);
        tvTarget = findViewById(R.id.tv_target_muscle);
        tvTimer = findViewById(R.id.tv_timer_display);
        ivGuide = findViewById(R.id.iv_guide_image);
        layoutTimer = findViewById(R.id.layout_timer);
        btnAction = findViewById(R.id.btn_action);
        btnExit = findViewById(R.id.btn_exit);

        String exercise = getIntent().getStringExtra("EXERCISE_NAME");
        if (exercise == null) exercise = "";
        
        tvName.setText(exercise);
        setExerciseGuide(exercise);

        btnAction.setOnClickListener(v -> startRestTimer());

        btnExit.setOnClickListener(v -> {
            if(timer != null) timer.cancel();
            finish();
        });
    }

    private void setExerciseGuide(String exercise) {
        int resId = 0;
        String targetText = "";

        // 1. 카테고리별 타겟 부위 및 이미지 매칭
        if (exercise.contains("벤치프레스") || exercise.contains("푸쉬업") || exercise.contains("플라이") || exercise.contains("크로스 오버") || exercise.contains("덤벨 프레스")) {
            targetText = "🎯 타겟: 대흉근 (가슴)";
            if (exercise.contains("벤치프레스")) resId = R.drawable.bench;
            else if (exercise.contains("푸쉬업")) resId = R.drawable.pushup;
            else resId = R.mipmap.ic_launcher; // 나머지 가슴 운동 기본 이미지
        } else if (exercise.contains("레이즈") || exercise.contains("숄더 프레스") || exercise.contains("밀리터리 프레스")) {
            targetText = "🎯 타겟: 삼각근 (어깨)";
            resId = R.mipmap.ic_launcher; // 어깨 운동 기본 이미지
        } else if (exercise.contains("데드리프트") || exercise.contains("로우") || exercise.contains("풀업")) {
            targetText = "🎯 타겟: 광배근, 승모근 (등)";
            if (exercise.contains("데드리프트")) resId = R.drawable.deadlift;
            else if (exercise.contains("풀업")) resId = R.drawable.pullup;
            else resId = R.mipmap.ic_launcher;
        } else if (exercise.contains("스쿼트") || exercise.contains("프레스") || exercise.contains("런지") || exercise.contains("익스텐션") || exercise.contains("컬")) {
            if (exercise.contains("레그")) {
                targetText = "🎯 타겟: 대퇴사두근, 햄스트링 (하체)";
                resId = R.mipmap.ic_launcher;
            } else if (exercise.contains("바벨 컬") || exercise.contains("덤벨 컬") || exercise.contains("해머 컬")) {
                 targetText = "🎯 타겟: 이두근 (팔)";
                 resId = R.mipmap.ic_launcher;
            } else if (exercise.contains("트라이셉스")) {
                 targetText = "🎯 타겟: 삼두근 (팔)";
                 resId = R.mipmap.ic_launcher;
            } else if (exercise.contains("스쿼트")) {
                targetText = "🎯 타겟: 대퇴사두근, 둔근 (하체)";
                resId = R.drawable.squat;
            } else {
                targetText = "🎯 타겟: 하체/팔";
                resId = R.mipmap.ic_launcher;
            }
        }

        tvTarget.setText(targetText);

        // 2. 이미지 표시 (정지 이미지 상태 유지)
        if (resId != 0) {
            Glide.with(this)
                    .load(resId)
                    .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
                    .into(ivGuide);
        } else {
            ivGuide.setImageResource(R.mipmap.ic_launcher);
        }
    }

    private void startRestTimer() {
        btnAction.setVisibility(View.GONE);
        layoutTimer.setVisibility(View.VISIBLE);

        timer = new CountDownTimer(90000, 1000) {
            public void onTick(long millis) {
                tvTimer.setText(String.format(Locale.getDefault(), "%02d:%02d", 
                        millis / 60000, (millis / 1000) % 60));
            }
            public void onFinish() {
                saveStamp();
                Toast.makeText(WorkoutActivity.this, "휴식 끝! 오운완 스탬프가 찍혔습니다. 💪", Toast.LENGTH_LONG).show();
                finish(); 
            }
        }.start();
    }

    private void saveStamp() {
        SharedPreferences sp = getSharedPreferences("GymData", MODE_PRIVATE);
        Set<String> stamps = new HashSet<>(sp.getStringSet("stamps", new HashSet<>()));
        String today = new SimpleDateFormat("yyyy-M-d", Locale.getDefault()).format(new Date());
        stamps.add(today);
        sp.edit().putStringSet("stamps", stamps).apply();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) timer.cancel();
    }
}