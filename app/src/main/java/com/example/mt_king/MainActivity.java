package com.example.mt_king;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CalendarView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.SwitchCompat;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class MainActivity extends AppCompatActivity {
    private TextView tvEventAlert, tvDateStatus;
    private SharedPreferences sharedPrefs;
    private Set<String> stampSet = new HashSet<>();
    private Spinner spinnerCategory, spinnerExercises;
    private Map<String, String[]> exerciseMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        sharedPrefs = getSharedPreferences("GymData", MODE_PRIVATE);
        boolean isDark = sharedPrefs.getBoolean("DarkMode", true);
        
        if (isDark) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvEventAlert = findViewById(R.id.tv_event_alert);
        tvDateStatus = findViewById(R.id.tv_selected_date_status);
        CalendarView calendarView = findViewById(R.id.calendar_view);
        spinnerCategory = findViewById(R.id.spinner_category);
        spinnerExercises = findViewById(R.id.spinner_exercises);

        // 1. 운동 데이터 구성
        setupExerciseData();

        // 2. 카테고리 스피너 설정
        String[] categories = {"가슴 운동", "어깨 운동", "등 운동", "하체 운동", "팔 운동"};
        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(categoryAdapter);

        // 3. 카테고리 선택에 따른 세부 운동 변경
        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCategory = categories[position];
                String[] exercises = exerciseMap.get(selectedCategory);
                if (exercises != null) {
                    ArrayAdapter<String> exerciseAdapter = new ArrayAdapter<>(MainActivity.this, android.R.layout.simple_spinner_dropdown_item, exercises);
                    spinnerExercises.setAdapter(exerciseAdapter);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // 4. 유튜브 뮤직 연동 버튼 (복구 완료!)
        findViewById(R.id.btn_youtube).setOnClickListener(v -> {
            try {
                // 유튜브 뮤직 앱 실행 시도, 없으면 웹으로 이동
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://music.youtube.com"));
                intent.setPackage("com.google.android.apps.youtube.music");
                
                // 앱이 있는지 확인 후 실행, 없으면 패키지 명 제거 후 웹으로 재시도
                if (intent.resolveActivity(getPackageManager()) != null) {
                    startActivity(intent);
                } else {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://music.youtube.com")));
                }
            } catch (Exception e) {
                Toast.makeText(this, "유튜브 뮤직을 열 수 없습니다.", Toast.LENGTH_SHORT).show();
            }
        });

        // 다크모드 스위치
        SwitchCompat themeSwitch = findViewById(R.id.switch_theme);
        themeSwitch.setChecked(isDark);
        themeSwitch.setOnCheckedChangeListener((btn, isChecked) -> {
            sharedPrefs.edit().putBoolean("DarkMode", isChecked).apply();
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        // 운동 시작 버튼
        findViewById(R.id.btn_start_workout).setOnClickListener(v -> {
            Intent intent = new Intent(this, WorkoutActivity.class);
            intent.putExtra("EXERCISE_NAME", spinnerExercises.getSelectedItem().toString());
            startActivity(intent);
        });

        // 달력 날짜 변경
        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            String dateKey = year + "-" + (month + 1) + "-" + dayOfMonth;
            if (stampSet != null && stampSet.contains(dateKey)) {
                tvDateStatus.setText("📅 " + dateKey + " : 오운완 스탬프 획득 완료! 득근! 💪");
            } else {
                tvDateStatus.setText("📅 " + dateKey + " : 운동 기록이 없습니다. 분발하세요!");
            }
        });
    }

    private void setupExerciseData() {
        exerciseMap = new HashMap<>();
        exerciseMap.put("가슴 운동", new String[]{"벤치프레스", "푸쉬업", "팩 덱 플라이", "케이블 크로스 오버", "인클라인 덤벨 프레스"});
        exerciseMap.put("어깨 운동", new String[]{"사이드 레터럴 레이즈", "덤벨 숄더 프레스", "밀리터리 프레스", "프런트 레이즈", "벤트 오버 레터럴 레이즈"});
        exerciseMap.put("등 운동", new String[]{"데드리프트", "바벨 로우", "시티드 케이블 로우", "풀업"});
        exerciseMap.put("하체 운동", new String[]{"스쿼트", "레그 프레스", "런지", "레그 익스텐션", "레그 컬"});
        exerciseMap.put("팔 운동", new String[]{"바벨 컬", "덤벨 컬", "해머 컬", "트라이셉스 푸시다운", "오버헤드 트라이셉스 익스텐션"});
    }

    @Override
    protected void onResume() {
        super.onResume();
        Set<String> savedStamps = sharedPrefs.getStringSet("stamps", new HashSet<>());
        stampSet = new HashSet<>(savedStamps); 
        updateAlertSystem(stampSet.size());
    }

    private void updateAlertSystem(int stamps) {
        String msg;
        if (stamps < 10) {
            msg = "현재 스탬프 " + stamps + "개! [7일 무료]까지 " + (10 - stamps) + "개 남았습니다!";
        } else if (stamps < 20) {
            msg = "🔥 7일 무료 달성! [1달 무료]까지 " + (20 - stamps) + "개 남음!";
        } else if (stamps < 30) {
            msg = "💪 1달 무료 달성! [회원복 3달]까지 " + (30 - stamps) + "개 남음!";
        } else {
            msg = "👑 30개 달성! 3달 무료+회원복 혜택 적용 중! 당신은 진정한 헬창입니다!";
        }
        tvEventAlert.setText(msg);
    }
}