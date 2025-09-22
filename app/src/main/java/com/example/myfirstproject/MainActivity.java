package com.example.myfirstproject;

import android.content.DialogInterface;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Random;

public class MainActivity extends AppCompatActivity {

    TextView tvTask, tvLives, tvTimer;
    EditText edNumber;
    Button btnGuess, btnHint;

    int key = 0;
    int range = 10;
    int hints =3;

    // для режимов
    String gameMode = "NOSAVE";
    int lives = 0;
    int lastSavePoint = 10;
    CountDownTimer timer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvTask = findViewById(R.id.tvTask);
        edNumber = findViewById(R.id.edNumber);
        btnGuess = findViewById(R.id.btnGuess);
        tvLives = findViewById(R.id.tvLives);
        tvTimer = findViewById(R.id.tvTimer);
        btnHint = findViewById(R.id.btnHint);
        btnHint.setOnClickListener(v -> useHint());

        // получаем режим
        gameMode = getIntent().getStringExtra("MODE");
        if (gameMode == null) gameMode = "NOSAVE";

        setKeyValue();

        // выбираем количество жизней (только для SAVE и NOSAVE)
        if (gameMode.equals("SAVE") || gameMode.equals("NOSAVE")) {
            showLivesDialog();
        }

        // таймер для режима TIMER
        if (gameMode.equals("TIMER")) {
            showTimerDialog();
        }

        btnGuess.setOnClickListener(v -> {
            String value = edNumber.getText().toString();
            if (value.isEmpty()) {
                Toast.makeText(getApplicationContext(),
                        "Введите значение!",
                        Toast.LENGTH_SHORT).show();
            } else {
                int intValue = Integer.parseInt(value);
                chekUserValue(intValue);
            }
        });
    }

    void setKeyValue() {
        Random random = new Random();
        key = random.nextInt(range) + 1;
        tvTask.setText("Отгадай число в диапазоне от 1 до " + range);
        Log.i("ключ", key + "");
    }

    void chekUserValue(int userValue) {
        if (userValue < 1 || userValue > range) {
            Toast.makeText(getApplicationContext(),
                    "Число от 1 до " + range,
                    Toast.LENGTH_SHORT).show();
            edNumber.getText().clear();
            return;
        }
        if (userValue == key) {
            loadAlertForWin();
        } else {
            // уменьшение жизней
            if (gameMode.equals("SAVE") || gameMode.equals("NOSAVE")) {
                lives--;
                tvLives.setText("Осталось попыток: " + lives);
                if (lives <= 0) {
                    handleGameOver();
                    return;
                }
            }

            if (userValue > key) {
                Toast.makeText(getApplicationContext(),
                        "Ваше значение больше ключа. Попробуйте еще раз!",
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getApplicationContext(),
                        "Ваше значение меньше ключа. Попробуйте еще раз!",
                        Toast.LENGTH_SHORT).show();
            }
            edNumber.getText().clear();
        }
    }

    void loadAlertForWin() {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setMessage("Правильно!!!\nХотите ещё раз?")
                .setTitle("Победа!")
                .setCancelable(false)
                .setPositiveButton("Да, продолжить",
                        (DialogInterface dialog, int which) -> {
                            range += 10;

                            if (gameMode.equals("SAVE") && range % 30 == 0) {
                                lastSavePoint = range; // сохраняем
                            }

                            setKeyValue();
                            edNumber.getText().clear();
                            dialog.dismiss();
                        })
                .setNegativeButton("Покинуть игру",
                        (dialog, which) -> finish());
        builder.create().show();
    }

    void handleGameOver() {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setMessage("Игра окончена!")
                .setTitle("Поражение")
                .setCancelable(false)
                .setPositiveButton("Начать заново",
                        (dialog, which) -> {
                            if (gameMode.equals("SAVE")) {
                                range = lastSavePoint; // возвращаемся к сохранению
                                setKeyValue();
                                showLivesDialog();
                            } else if (gameMode.equals("NOSAVE")) {
                                range = 10; // сброс
                                setKeyValue();
                                showLivesDialog();
                            } else if (gameMode.equals("TIMER")) {
                                range = 10; // сброс диапазона
                                setKeyValue();
                                showTimerDialog();
                            }
                        })
                .setNegativeButton("Выход", (dialog, which) -> finish());
        builder.create().show();
    }

    // выбор жизней (10 или 15)
    void showLivesDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setTitle("Выберите количество попыток")
                .setItems(new CharSequence[]{"10 попыток", "15 попыток"}, (dialog, which) -> {
                    lives = (which == 0) ? 10 : 15;
                    tvLives.setText("Осталось попыток: " + lives);
                });
        builder.show();
    }

    // выбор времени для таймера
    void showTimerDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
        builder.setTitle("Выберите время игры")
                .setItems(new CharSequence[]{"1 минута", "2 минуты"}, (dialog, which) -> {
                    int minutes = (which == 0) ? 1 : 2;
                    startTimer(minutes * 60 * 1000);
                });
        builder.show();
    }

    // таймер
    void startTimer(long millis) {
        timer = new CountDownTimer(millis, 1000) {
            public void onTick(long millisUntilFinished) {
                tvTimer.setText("Осталось: " + millisUntilFinished / 1000 + " сек");
            }

            public void onFinish() {
                tvTimer.setText("Время вышло!");
                handleGameOver();
            }
        }.start();
    }
    void useHint() {
        if (hints <= 0) {
            Toast.makeText(this, "Подсказки закончились!", Toast.LENGTH_SHORT).show();
            btnHint.setEnabled(false);
            return;
        }
        int half = range / 2;
        String hintMsg;
        if (key <= half) {
            hintMsg = "Число между 1 и " + half;
        } else {
            hintMsg = "Число между " + (half + 1) + " и " + range;
        }
        hints--;

        Toast.makeText(this, hintMsg + "\nОсталось подсказок: " + hints,
                Toast.LENGTH_SHORT).show();
        if (hints <= 0) {
            btnHint.setEnabled(false);
        }
        btnHint.setText("Подсказка (осталось " + hints + ")");
    }
}
