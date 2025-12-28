package com.example.studymaster;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    // تعریف ویوها
    private EditText etInputTime;
    private TextView tvTimer;
    private Button btnStart, btnPause, btnReset;

    // متغیرهای مربوط به تایمر
    private CountDownTimer countDownTimer;
    private long timeLeftInMillis; // زمان باقی‌مانده
    private boolean timerRunning; // آیا تایمر در حال اجراست؟

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // اتصال ویوها به کد جاوا
        initViews();

        // تنظیم لیسترها (دکمه‌ها)
        btnStart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (!timerRunning) {
                    String input = etInputTime.getText().toString();
                    if (input.isEmpty()) {
                        Toast.makeText(MainActivity.this, "Please enter time!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    // اگر تایمر متوقف شده بود و دوباره استارت زده شد، ادامه می‌دهد (Resume)
                    // اگر بار اول است، زمان جدید می‌گیرد
                    if (timeLeftInMillis == 0) {
                        long minutes = Long.parseLong(input) * 60 * 1000;
                        startTimer(minutes);
                    } else {
                        startTimer(timeLeftInMillis);
                    }
                }
            }
        });

        btnPause.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (timerRunning) {
                    pauseTimer();
                }
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetTimer();
            }
        });
    }

    // متد کمکی برای اتصال ویوها
    private void initViews() {
        etInputTime = findViewById(R.id.et_input_time);
        tvTimer = findViewById(R.id.tv_timer);
        btnStart = findViewById(R.id.btn_start);
        btnPause = findViewById(R.id.btn_pause);
        btnReset = findViewById(R.id.btn_reset);
    }

    // شروع تایمر
    private void startTimer(long timeInMillis) {
        // جلوگیری از اجرای همزمان چند تایمر
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        countDownTimer = new CountDownTimer(timeInMillis, 1000) { // هر 1 ثانیه آپدیت می‌شود
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateTimerText(millisUntilFinished);
            }

            @Override
            public void onFinish() {
                timerRunning = false;
                timeLeftInMillis = 0;
                updateTimerText(0);
                updateButtons();
                Toast.makeText(MainActivity.this, "Time is up! Study finished.", Toast.LENGTH_SHORT).show();
            }
        }.start();

        timerRunning = true;
        etInputTime.setEnabled(false); // غیرفعال کردن ورودی زمان هنگام اجرا
        updateButtons();
    }

    // متوقف کردن تایمر
    private void pauseTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        timerRunning = false;
        updateButtons();
    }

    // ریست کردن تایمر
    private void resetTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        timerRunning = false;
        timeLeftInMillis = 0;
        etInputTime.setEnabled(true);
        etInputTime.setText("");
        tvTimer.setText("00:00");
        updateButtons();
    }

    // آپدیت متن نمایشگر زمان
    private void updateTimerText(long millis) {
        int minutes = (int) (millis / 1000) / 60;
        int seconds = (int) (millis / 1000) % 60;

        String timeFormatted = String.format("%02d:%02d", minutes, seconds);
        tvTimer.setText(timeFormatted);
    }

    // مدیریت وضعیت دکمه‌ها (فعال/غیرفعال)
    private void updateButtons() {
        if (timerRunning) {
            btnStart.setEnabled(false);
            btnPause.setEnabled(true);
            btnReset.setEnabled(true);
        } else {
            btnStart.setEnabled(true);
            btnPause.setEnabled(false);
            btnReset.setEnabled(timeLeftInMillis > 0); // دکمه ریست فقط زمانی فعال باشد که زمانی گذشته باشد
        }
    }
}